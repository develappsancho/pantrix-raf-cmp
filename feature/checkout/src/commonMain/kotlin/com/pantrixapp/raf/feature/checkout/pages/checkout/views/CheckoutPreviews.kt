package com.pantrixapp.raf.feature.checkout.pages.checkout.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.BoardWindows
import com.pantrixapp.raf.core.designsystem.preview.PhonePreviews
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.designsystem.preview.WindowPreviews
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State

/** The checkout as each window has it: where it stands beside the cart, that is where it is drawn. */
@WindowPreviews
@Composable
private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { InItsPlace(CheckoutSample.Card.state, window) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(CheckoutSamples::class) sample: CheckoutSample) =
    RafPreview { CheckoutScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(CheckoutSamples::class) sample: CheckoutSample) =
    RafPreview(dark = true) { CheckoutScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { CheckoutScreen(CheckoutSample.Card.state, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { CheckoutScreen(CheckoutSample.Card.state, {}) }

@WindowPreviews
@Composable
private fun TurnedDown(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { InItsPlace(CheckoutSample.Declined.state, window) }

/** The checkout alone, or at the end of an open fold as wide as beside the cart. */
@Composable
internal fun InItsPlace(state: State, window: BoardWindow) {
    if (window in BesideTheCart) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            Box(Modifier.width(420.dp).fillMaxHeight()) { CheckoutScreen(state, {}, isBesideCart = true) }
        }
    } else {
        CheckoutScreen(state, {})
    }
}

/** The windows that have room for the cart and the checkout. */
private val BesideTheCart = setOf(
    BoardWindow.DuoOpen,
    BoardWindow.DuoAsABook,
    BoardWindow.FoldOpen,
    BoardWindow.FoldAsABook,
    BoardWindow.TabletOnItsSide
)
