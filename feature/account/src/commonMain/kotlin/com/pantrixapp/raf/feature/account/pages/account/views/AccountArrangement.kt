package com.pantrixapp.raf.feature.account.pages.account.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isShort

/** How the page is laid out, by its window alone. */
internal enum class AccountArrangement {
    /** The page alone. What it leads to opens over it. */
    Alone,

    /** The page, and beside it what is measured or the saved cards. */
    BesidePane,

    /** What is measured over a fold, the page under it. */
    Tabletop;

    companion object {
        fun of(window: PantrixWindow): AccountArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.widthClass < WindowWidthClass.Expanded || window.isShort -> Alone
            window.size.width > window.size.height -> BesidePane
            else -> Alone
        }
    }
}
