package com.pantrixapp.raf.feature.cart.pages.cart

import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.ChangeCart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Action
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Effect
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Removed
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Shortage
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.State

/**
 * @param watchCart Tells what the cart holds.
 * @param checkCart Gives the cart's products, and brings the cart to what there is of them.
 * @param changeCart Changes the cart.
 * @param addresses Tells where an order goes.
 * @param watchCustomer Tells who is in the shop.
 */
class CartViewModel(
    private val watchCart: WatchCart,
    private val checkCart: CheckCart,
    private val changeCart: ChangeCart,
    private val addresses: Addresses,
    private val watchCustomer: WatchCustomer
) : MviViewModel<State, Action, Effect>(State()) {
    override fun onStart() {
        check()
        observe(watchCart(), "cart", ::show)
        observe(addresses.watch(), "addresses") { book -> setState { copy(address = book.chosen) } }
        observe(watchCustomer(), "customer") { customer -> setState { copy(isGuest = customer == null) } }
    }

    /** The stock may have changed while the person was elsewhere. */
    override fun onReturn() = check()

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Retry -> check()

            is Action.SetQuantity -> {
                forgetSoldOut()
                launchLatest("quantity" to action.id) { changeCart.setQuantity(action.id, action.quantity) }
            }

            is Action.Remove -> {
                forgetSoldOut()
                remove(action.id)
            }

            Action.PutBack -> putBack()

            Action.ForgetRemoved -> setState { copy(removed = null) }

            Action.Checkout -> if (currentState.isGuest == false) open(Effect.Checkout) else ask(true)

            Action.CloseCustomerQuestion -> ask(false)

            is Action.Open -> open(action.place)
        }
    }

    private fun ask(isAsked: Boolean) = setState { copy(asksForCustomer = isAsked) }

    private fun open(place: Effect) {
        forgetSoldOut()
        ask(false)
        setEffect(place)
    }

    private fun show(cart: Cart) = setState {
        // A shortage is told until the person has changed that line.
        val told = shortages.filter { it.left == 0 || cart.quantityOf(it.id) == it.left }
        copy(cart = cart, shortages = told)
    }

    /** What went out of the cart has no line to change: it is told until the person does something here. */
    private fun forgetSoldOut() = setState { copy(shortages = shortages.filter { it.left > 0 }) }

    private fun check() {
        load(
            key = "products",
            into = { copy(products = it) },
            showsLoading = currentState.products.valueOrNull == null,
            onLoaded = ::tellShortages
        ) { checkCart() }
    }

    private fun tellShortages(answer: CheckCart.Answer) {
        if (answer.shortages.isEmpty()) return
        val told = answer.shortages.map { (id, wanted, left) ->
            Shortage(id, answer.products[id]?.name.orEmpty(), wanted, left)
        }
        setState { copy(shortages = told) }
    }

    private fun remove(id: ProductId) {
        val name = currentState.products.valueOrNull?.products?.get(id)?.name.orEmpty()
        launchLatest("remove") {
            val line = changeCart.remove(id) ?: return@launchLatest
            setState { copy(removed = Removed(line, name)) }
        }
    }

    private fun putBack() {
        val removed = currentState.removed ?: return
        setState { copy(removed = null) }
        launchLatest("put back") { changeCart.putBack(removed.line) }
    }
}
