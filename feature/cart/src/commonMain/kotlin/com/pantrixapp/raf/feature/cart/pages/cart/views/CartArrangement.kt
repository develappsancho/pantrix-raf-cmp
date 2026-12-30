package com.pantrixapp.raf.feature.cart.pages.cart.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isShort

/** How the page is laid out, by its window alone. */
enum class CartArrangement {
    /** What is in the cart, over a bar with its sum. */
    Narrow,

    /** The checkout beside it. */
    BesideCheckout,

    /** Its sum beside it, with the way to the checkout. */
    BesideBill,

    /** What is in it over a fold, its sum below. */
    Tabletop;

    /** Whether the checkout stands beside the cart, and is no page of its own. */
    val showsCheckout: Boolean get() = this == BesideCheckout

    companion object {
        fun of(window: PantrixWindow): CartArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.widthClass < WindowWidthClass.Expanded -> Narrow
            window.isShort || window.widthClass >= WindowWidthClass.Large -> BesideBill
            window.size.height > window.size.width -> Narrow
            else -> BesideCheckout
        }
    }
}
