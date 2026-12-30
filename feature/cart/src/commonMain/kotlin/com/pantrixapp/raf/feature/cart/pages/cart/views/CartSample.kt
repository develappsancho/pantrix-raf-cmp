package com.pantrixapp.raf.feature.cart.pages.cart.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleBought
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleHome
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Removed
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Shortage
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class CartSample(val label: String, val state: State) {
    Filled("Filled", filled),
    Loading("Loading", State()),
    Empty("Empty", State(cart = Cart())),
    FewLeft(
        "Too few left",
        filled.copy(
            cart = sampleCart.withQuantity(MUG, 1),
            shortages = listOf(Shortage(MUG, "Black mug", wanted = 2, left = 1))
        )
    ),
    SoldOut(
        "Sold out",
        filled.copy(
            cart = sampleCart.removing(MUG).cart,
            shortages = listOf(Shortage(MUG, "Black mug", wanted = 2, left = 0))
        )
    ),
    AllSoldOut(
        "All of it sold out",
        State(cart = Cart(), shortages = listOf(Shortage(MUG, "Black mug", wanted = 2, left = 0)))
    ),
    TakenOut("Taken out", takenOut),
    Guest("A guest", filled.copy(isGuest = true)),
    AskedForCustomer("A guest at the checkout", filled.copy(isGuest = true, asksForCustomer = true)),
    Failed("Failed", State(cart = sampleCart, products = LoadState.Failed(ShopFailure.Server)))
}

private val MUG get() = ProductId(49)

/** A lamp, two mugs and a board, on their way to the sample home. */
private val filled
    get() = State(
        cart = sampleCart,
        products = LoadState.Loaded(CheckCart.Answer(sampleBought.associateBy { it.id })),
        address = sampleHome,
        isGuest = false
    )

private val takenOut
    get() = sampleCart.removing(MUG).let { (cart, line) ->
        filled.copy(cart = cart, removed = line?.let { Removed(it, "Black mug") })
    }

internal class CartSamples : PreviewParameterProvider<CartSample> {
    override val values = CartSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = CartSample.entries[index].label
}
