package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.BoardWindows
import com.pantrixapp.raf.core.designsystem.preview.PhonePreviews
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.designsystem.preview.WindowPreviews
import com.pantrixapp.raf.domain.AppLanguage

@WindowPreviews
@Composable
private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { DrawnStockroom(StockroomSample.Set) }

@WindowPreviews
@Composable
private fun ScenarioWindows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { DrawnStockroom(StockroomSample.Crash) }

/** It is dark whatever the shop is: there is no light one to look at. */
@PhonePreviews
@Composable
private fun States(@PreviewParameter(StockroomSamples::class) sample: StockroomSample) =
    RafPreview { DrawnStockroom(sample) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { DrawnStockroom(StockroomSample.Set) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { DrawnStockroom(StockroomSample.Set) }

@PhonePreviews
@Composable
private fun ScenarioInTurkish() = RafPreview(language = AppLanguage.Turkish) { DrawnStockroom(StockroomSample.Crash) }

@PhonePreviews
@Composable
private fun ScenarioInArabic() = RafPreview(language = AppLanguage.Arabic) { DrawnStockroom(StockroomSample.Crash) }
