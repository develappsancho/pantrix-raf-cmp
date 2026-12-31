package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.ProductId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/**
 * The cart on the device, one for each customer and one for a guest. The server is told of every change; what it
 * answers, or whether it does, changes nothing, since it keeps no cart.
 *
 * @param samples Has what a customer left in the cart before the first time they are here.
 * @param owner Tells who is in the shop as the cart is first read.
 */
internal class LiveCartRepository(
    private val server: ShopServer,
    private val store: DocumentStore,
    private val samples: Once<ShopSamples>,
    private val owner: suspend () -> Customer?,
    private val scope: CoroutineScope
) : CartRepository {
    private val kept = Kept(
        read = { owner()?.id.let { Owned(it, cartOf(it)) } },
        write = { store.write(nameOf(it.owner), it.value.toKept()) }
    )

    override val carts: Flow<Cart> = kept.values.map { it.value }.distinctUntilChanged()

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
        kept.change { before ->
            val changed = change(before.value)
            if (changed.cart != before.value) tell(changed.cart)
            before.copy(value = changed.cart) to changed
        }

    override suspend fun takeOut(bought: Cart, owner: Customer?): Unit = kept.change { before ->
        if (before.owner == owner?.id) {
            val left = before.value.without(bought)
            if (left != before.value) tell(left)
            before.copy(value = left) to Unit
        } else {
            store.write(nameOf(owner?.id), cartOf(owner?.id).without(bought).toKept())
            before to Unit
        }
    }

    /** Goes over to the cart of another customer, or to a guest's. What a guest put in goes along to the customer. */
    suspend fun handTo(customer: Customer?) {
        val wasGuest = kept.change { before ->
            if (before.owner == customer?.id) return@change before to false
            val theirs = cartOf(customer?.id)
            val isGuest = before.owner == null
            Owned(customer?.id, if (isGuest) theirs.takingIn(before.value) else theirs) to isGuest
        }
        if (wasGuest) store.remove(nameOf(null))
    }

    private suspend fun cartOf(customer: Int?): Cart = store.read<KeptCart>(nameOf(customer))?.toCart()
        ?: samples.get().cart(customer)
        ?: Cart()

    private fun tell(cart: Cart) {
        scope.launch { server.ask { tellCart(CartRequest(merge = false, products = cart.toLineRequests())) } }
    }

    private fun nameOf(customer: Int?) = if (customer == null) "cart" else "cart-$customer"
}

/** The cart as the device keeps it. */
@Serializable
internal data class KeptCart(val lines: List<KeptLine>)

@Serializable
internal data class KeptLine(val id: Int, val cents: Int, val quantity: Int)

internal fun KeptLine.toLine() = Cart.Line(ProductId(id), Money(cents), quantity)

internal fun Cart.Line.toKept() = KeptLine(id.number, price.cents, quantity)

internal fun Cart.toLineRequests() = lines.map { CartLineRequest(it.id.number, it.quantity) }

private fun KeptCart.toCart() = Cart(lines.map { it.toLine() })

private fun Cart.toKept() = KeptCart(lines.map { it.toKept() })
