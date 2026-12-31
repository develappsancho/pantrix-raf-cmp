package com.pantrixapp.raf.feature.orders.pages.orders.views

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
    RafPreview(window) { DrawnOrders(OrdersSample.Filled) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(OrdersSamples::class) sample: OrdersSample) = RafPreview { DrawnOrders(sample) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(OrdersSamples::class) sample: OrdersSample) =
    RafPreview(dark = true) { DrawnOrders(sample) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { DrawnOrders(OrdersSample.Filled) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { DrawnOrders(OrdersSample.Filled) }
