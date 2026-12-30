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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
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
    /** The cart, or null until it was read. */
    private val cart = MutableStateFlow<Cart?>(null)
    private val lock = Mutex()

    override val carts: Flow<Cart> = flow {
        lock.withLock { current() }
        emitAll(cart.filterNotNull())
    }

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
        // A page that is closed does not stop a change halfway.
        withContext(NonCancellable) {
            lock.withLock {
                val before = current()
                change(before).also { (after, _) ->
                    if (after != before) {
                        cart.value = after
                        store.write(NAME, after.toKept())
                        scope.launch { server.ask { tellCart(after.toRequest()) } }
                    }
                }
            }
        }

    private suspend fun current(): Cart =
        cart.value ?: (store.read<KeptCart>(NAME)?.toCart() ?: Cart()).also { cart.value = it }

    private companion object {
        const val NAME = "cart"
    }
}

/** The cart as the device keeps it. */
@Serializable
internal data class KeptCart(val lines: List<KeptLine>)

@Serializable
internal data class KeptLine(val id: Int, val cents: Int, val quantity: Int)

private fun KeptCart.toCart() = Cart(lines.map { Cart.Line(ProductId(it.id), Money(it.cents), it.quantity) })

private fun Cart.toKept() = KeptCart(lines.map { KeptLine(it.id.number, it.price.cents, it.quantity) })

private fun Cart.toRequest() =
    CartRequest(merge = false, products = lines.map { CartLineRequest(it.id.number, it.quantity) })
