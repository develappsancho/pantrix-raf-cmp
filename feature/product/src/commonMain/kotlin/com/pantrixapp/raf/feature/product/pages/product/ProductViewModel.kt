package com.pantrixapp.raf.feature.product.pages.product

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.Availability
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.Stage
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.map
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Added
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.State

/**
 * @param number The product's number.
 * @param loadProduct Gives it.
 * @param addToCart Puts it in the cart.
 * @param watchCart Tells what the cart holds.
 * @param events Hears that the product was seen, and that it was put in the cart.
 * @param stage Is told that the photo was opened.
 */
class ProductViewModel(
    number: Int,
    private val loadProduct: LoadProduct,
    private val addToCart: AddToCart,
    private val watchCart: WatchCart,
    private val events: EventTracking,
    private val stage: Stage
) : MviViewModel<State, Action, Effect>(State()) {
    private val id = ProductId(number)

    override fun onStart() {
        readProduct()
        observe(watchCart(), "cart") { cart -> setState { copy(cartCount = cart.count) } }
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Retry -> readProduct()

            Action.More -> setState { copy(quantity = minOf(quantity + 1, most)) }

            Action.Fewer -> setState { copy(quantity = maxOf(quantity - 1, 1)) }

            Action.AddToCart -> add()

            Action.CloseAdded -> setState { copy(added = null) }

            Action.OpenPhoto -> {
                setState { copy(showsPhoto = true) }
                stage.reach(StageMark.PhotoOpened)
            }

            Action.ClosePhoto -> setState { copy(showsPhoto = false) }

            Action.AwaitStock -> setState { copy(isAwaited = true) }

            is Action.Open -> {
                setState { copy(added = null) }
                setEffect(action.place)
            }
        }
    }

    private fun readProduct() {
        load(
            key = "product",
            into = { copy(product = it) },
            onLoaded = { events.track(AppEvent.ProductViewed(it.id.number)) }
        ) { loadProduct(id).map { it.value } }
    }

    private fun add() {
        val product = currentState.product.valueOrNull
        // A second press while the first is on its way is the same press.
        if (currentState.isAdding || product == null || product.availability == Availability.SoldOut) return
        val quantity = currentState.quantity
        setState { copy(isAdding = true) }
        launchLatest("add") {
            val (cart, added) = addToCart(product, quantity)
            if (added > 0) events.track(AppEvent.AddedToCart(product.id.number, added))
            setState { copy(isAdding = false, added = Added(product, added, cart), quantity = 1) }
        }
    }
}
