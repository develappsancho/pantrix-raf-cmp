package com.pantrixapp.raf.feature.catalog.pages.catalog.views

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
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

@WindowPreviews
@Composable
private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { DrawnList(sampleAll) }

@WindowPreviews
@Composable
private fun FilterWindows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { DrawnList(CatalogSample.Filtering.state) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(CatalogSamples::class) sample: CatalogSample) =
    RafPreview { DrawnList(sample.state) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(CatalogSamples::class) sample: CatalogSample) =
    RafPreview(dark = true) { DrawnList(sample.state) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { DrawnList(CatalogSample.Kitchen.state) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { DrawnList(CatalogSample.Kitchen.state) }

@Composable
internal fun DrawnList(state: State) = CatalogScreen(state, {}, chosen = null) { ProductPlace() }

/** Where a product stands beside the list: it is another feature's, and is there in the app's own previews. */
@Composable
internal fun ProductPlace() {
    Box(
        Modifier.fillMaxSize().background(PantrixTheme.colors.neutral.container),
        contentAlignment = Alignment.Center
    ) { PantrixText("The product") }
}
