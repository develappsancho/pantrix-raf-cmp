package com.pantrixapp.raf.feature.orders.pages.order.views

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
    RafPreview(window) { DrawnOrder(OrderSample.OnItsWay) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(OrderSamples::class) sample: OrderSample) = RafPreview { DrawnOrder(sample) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(OrderSamples::class) sample: OrderSample) =
    RafPreview(dark = true) { DrawnOrder(sample) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { DrawnOrder(OrderSample.OnItsWay) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { DrawnOrder(OrderSample.OnItsWay) }
