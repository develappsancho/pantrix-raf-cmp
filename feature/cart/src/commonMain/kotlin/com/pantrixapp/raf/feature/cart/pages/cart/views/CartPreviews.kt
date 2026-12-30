package com.pantrixapp.raf.feature.cart.pages.cart.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.BoardWindows
import com.pantrixapp.raf.core.designsystem.preview.PhonePreviews
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.designsystem.preview.WindowPreviews
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

@WindowPreviews
@Composable
private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { CartScreen(CartSample.Filled.state, {}) { CheckoutPlace() } }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(CartSamples::class) sample: CartSample) =
    RafPreview { CartScreen(sample.state, {}) { CheckoutPlace() } }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(CartSamples::class) sample: CartSample) =
    RafPreview(dark = true) { CartScreen(sample.state, {}) { CheckoutPlace() } }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) {
    CartScreen(CartSample.Filled.state, {}) { CheckoutPlace() }
}

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) {
    CartScreen(CartSample.Filled.state, {}) { CheckoutPlace() }
}

/** Where the checkout stands beside the cart: it is another feature's, and is there in the app's own previews. */
@Composable
internal fun CheckoutPlace() {
    Box(
        Modifier.fillMaxSize().background(PantrixTheme.colors.neutral.container),
        contentAlignment = Alignment.Center
    ) { PantrixText("The checkout") }
}
