package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.ProductId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/**
 * The cart on the device. The server is told of every change; what it answers, or whether it does, changes nothing,
 * since it keeps no cart.
 */
internal class LiveCartRepository(
    private val server: ShopServer,
    private val store: DocumentStore,
    private val scope: CoroutineScope
) : CartRepository {
    private val kept = Kept({ store.read<KeptCart>(NAME)?.toCart() ?: Cart() }, { store.write(NAME, it.toKept()) })

    override val carts: Flow<Cart> = kept.values

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
        kept.change { before ->
            val changed = change(before)
            if (changed.cart != before) tell(changed.cart)
            changed.cart to changed
        }

    private fun tell(cart: Cart) {
        scope.launch { server.ask { tellCart(CartRequest(merge = false, products = cart.toLineRequests())) } }
    }

    private companion object {
        const val NAME = "cart"
    }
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
