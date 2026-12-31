package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/**
 * The orders of this device, by who placed them. The server is told of each one, and keeps none.
 *
 * @param samples Gives what a customer bought before the first time they are here, in the app's language.
 * @param address Writes an address in the app's language, where it is one of the shop's own.
 * @param owner Tells who is in the shop as the orders are first read.
 * @param now The time an order is placed at.
 * @param tell Tells the server of an order. No one waits for it.
 */
internal class LiveOrderRepository(
    private val store: DocumentStore,
    private val samples: suspend (customer: Int?) -> List<SampleOrder>,
    private val address: suspend (Address) -> Address,
    private val owner: suspend () -> Customer?,
    private val now: () -> Instant,
    private val tell: (OrderRequest) -> Unit
) : OrderRepository {
    private val kept = Kept(read = { owner()?.id.let { Owned(it, ordersOf(it)) } }, write = ::write)

    override val orders: Flow<List<Order>> =
        kept.values.map { theirs -> theirs.value.map { inWords(it) } }.distinctUntilChanged()

    override suspend fun countOf(customer: Customer): Int {
        val now = kept.now()
        return if (now.owner == customer.id) now.value.size else ordersOf(customer.id).size
    }

    override suspend fun place(cart: Cart, address: Address, payment: Order.Payment, owner: Customer?): Order =
        kept.change { before ->
            val isHere = before.owner == owner?.id
            val theirs = if (isHere) before else Owned(owner?.id, ordersOf(owner?.id))
            val order = orderOf(cart, address, payment, now(), theirs.value)
            val since = theirs.copy(value = listOf(order) + theirs.value)
            tell(OrderRequest(owner?.id ?: FIRST_CUSTOMER, cart.toLineRequests()))
            if (!isHere) write(since)
            (if (isHere) since else before) to order
        }

    override suspend fun order(id: String): Order? = kept.now().value.firstOrNull { it.id == id }?.let { inWords(it) }

    /** Goes over to the orders of another customer, or to a guest's. */
    suspend fun handTo(customer: Customer?) = kept.change { before ->
        val next = if (before.owner == customer?.id) before else Owned(customer?.id, ordersOf(customer?.id))
        next to Unit
    }

    /** A customer's orders. The samples are dated by the day they are looked at, until they are kept. */
    private suspend fun ordersOf(customer: Int?): List<Order> =
        store.read<List<KeptOrder>>(nameOf(customer))?.map { it.toOrder() }
            ?: samples(customer)
                .sortedByDescending { it.daysAgo }
                .fold(emptyList()) { before, sample ->
                    val day = now() - sample.daysAgo.days
                    listOf(orderOf(sample.cart, sample.address, sample.payment, day, before)) + before
                }

    private fun orderOf(cart: Cart, address: Address, payment: Order.Payment, day: Instant, before: List<Order>) =
        Order(
            id = Order.number(day, before.map { it.id }),
            placedAt = day,
            arrivesOn = Order.arrival(day),
            lines = cart.lines,
            bill = Bill(cart),
            address = address,
            payment = payment
        )

    private suspend fun write(orders: Owned<List<Order>>) =
        store.write(nameOf(orders.owner), orders.value.map { it.toKept() })

    /** An order was kept in the language of its day. One of the shop's own addresses is written in today's. */
    private suspend fun inWords(order: Order): Order = order.copy(address = address(order.address))

    private fun nameOf(customer: Int?) = if (customer == null) "orders" else "orders-$customer"

    private companion object {
        const val FIRST_CUSTOMER = 1
    }
}

/** An order a sample customer comes with. */
internal data class SampleOrder(
    val daysAgo: Int,
    val cart: Cart,
    val address: Address,
    val payment: Order.Payment
)

/**
 * An order as the device keeps it.
 *
 * @property shipping What was taken for bringing it: the rest of the bill is counted from the lines.
 * @property lastFour The last digits of the card it was paid with, or null for one that is paid at the door.
 */
@Serializable
internal data class KeptOrder(
    val id: String,
    val placedAt: Instant,
    val arrivesOn: LocalDate,
    val lines: List<KeptLine>,
    val shipping: Int,
    val address: KeptAddress,
    val lastFour: String? = null
)

private fun KeptOrder.toOrder(): Order {
    val cart = Cart(lines.map { it.toLine() })
    return Order(
        id = id,
        placedAt = placedAt,
        arrivesOn = arrivesOn,
        lines = cart.lines,
        bill = Bill(cart.count, cart.total, Money(shipping)),
        address = address.toAddress(),
        payment = lastFour?.let(Order.Payment::Card) ?: Order.Payment.OnDelivery
    )
}

private fun Order.toKept() = KeptOrder(
    id = id,
    placedAt = placedAt,
    arrivesOn = arrivesOn,
    lines = lines.map { it.toKept() },
    shipping = bill.shipping.cents,
    address = address.toKept(),
    lastFour = (payment as? Order.Payment.Card)?.lastFour
)
