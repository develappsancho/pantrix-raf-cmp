package com.pantrixapp.raf.feature.orders.pages.orders.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isShort

/** How the page is laid out, by its window alone. */
enum class OrdersArrangement {
    /** The orders alone. One opens in their place. */
    Alone,

    /** The orders, and beside them the one that was chosen. */
    BesideOrder,

    /** The one that was chosen over a fold, the orders under it. */
    Tabletop;

    /** Whether an order is seen without a page of its own. */
    val showsOrder: Boolean get() = this != Alone

    companion object {
        fun of(window: PantrixWindow): OrdersArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.widthClass < WindowWidthClass.Expanded || window.isShort -> Alone
            window.size.width > window.size.height -> BesideOrder
            else -> Alone
        }
    }
}
