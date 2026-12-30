package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

/** The orders of this device. The server is told of each one, and keeps none. */
internal class LiveOrderRepository(
    private val server: ShopServer,
    private val store: DocumentStore,
    private val session: SessionRepository,
    private val scope: CoroutineScope,
    private val now: () -> Instant
) : OrderRepository {
    /** The orders, the latest first. */
    private val orders = Kept(
        read = { store.read<List<KeptOrder>>(NAME).orEmpty().map { it.toOrder() } },
        write = { orders -> store.write(NAME, orders.map { it.toKept() }) }
    )

    override suspend fun place(cart: Cart, address: Address, payment: Order.Payment): Order {
        val placedAt = now()
        val order = orders.change { before ->
            val order = Order(
                id = Order.number(placedAt, before.map { it.id }),
                placedAt = placedAt,
                arrivesOn = Order.arrival(placedAt),
                lines = cart.lines,
                bill = Bill(cart),
                address = address,
                payment = payment
            )
            (listOf(order) + before) to order
        }
        scope.launch {
            val customer = session.customers.first()?.id ?: FIRST_CUSTOMER
            server.ask { tellOrder(OrderRequest(customer, cart.toLineRequests())) }
        }
        return order
    }

    override suspend fun order(id: String): Order? = orders.now().firstOrNull { it.id == id }

    private companion object {
        const val NAME = "orders"
        const val FIRST_CUSTOMER = 1
    }
}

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
