package com.pantrixapp.raf.feature.checkout.pages.checkout.views

import androidx.compose.ui.unit.dp
import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow

/** How much room the steps have, and what stands beside them. */
internal enum class CheckoutRoom {
    /** A page of its own, with nothing beside the steps. */
    Page,

    /** The outer screen of a folding phone: a page with less said on it. */
    Tight,

    /** Beside the cart, which says what is paid for. */
    Pane,

    /** A page with what is bought and what it costs beside the steps. */
    Wide,

    /** What is bought over a fold, the steps below it. */
    Tabletop;

    companion object {
        fun of(window: PantrixWindow, isBesideCart: Boolean): CheckoutRoom = when {
            isBesideCart -> Pane
            window.posture.isTabletop -> Tabletop
            window.isNarrow -> if (window.size.height < LowBelow) Tight else Page
            window.widthClass == WindowWidthClass.Medium || window.size.height > window.size.width -> Page
            else -> Wide
        }

        private val LowBelow = 700.dp
    }
}
