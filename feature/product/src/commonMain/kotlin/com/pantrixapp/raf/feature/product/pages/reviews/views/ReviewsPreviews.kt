package com.pantrixapp.raf.feature.product.pages.reviews.views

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
    RafPreview(window) { ReviewsScreen(ReviewsSample.Loaded.state, {}, {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(ReviewsSamples::class) sample: ReviewsSample) =
    RafPreview { ReviewsScreen(sample.state, {}, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(ReviewsSamples::class) sample: ReviewsSample) =
    RafPreview(dark = true) { ReviewsScreen(sample.state, {}, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { ReviewsScreen(ReviewsSample.Loaded.state, {}, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { ReviewsScreen(ReviewsSample.Loaded.state, {}, {}) }
