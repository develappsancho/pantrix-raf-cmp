package com.pantrixapp.raf.feature.product.pages.product.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.BoardWindows
import com.pantrixapp.raf.core.designsystem.preview.PhonePreviews
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.designsystem.preview.WindowPreviews
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixui.foundation.theme.PantrixTheme

@WindowPreviews
@Composable
private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { ProductScreen(ProductSample.Loaded.state, onAction = {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(ProductSamples::class) sample: ProductSample) =
    RafPreview { ProductScreen(sample.state, onAction = {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(ProductSamples::class) sample: ProductSample) =
    RafPreview(dark = true) { ProductScreen(sample.state, onAction = {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) {
    ProductScreen(ProductSample.Loaded.state, onAction = {})
}

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) {
    ProductScreen(ProductSample.Loaded.state, onAction = {})
}

@WindowPreviews
@Composable
private fun PutInTheCart(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { ProductScreen(ProductSample.Loaded.state.copy(added = sampleAdded), onAction = {}) }

@WindowPreviews
@Composable
private fun Photo(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { PhotoOnItsGround(sampleLamp()) }

/** The picture's page without the window of its own it opens in, for a preview to draw. */
@Composable
internal fun PhotoOnItsGround(product: Product) {
    Box(Modifier.background(PantrixTheme.raf[product.tone])) { ProductPhoto(product, onClose = {}) }
}
