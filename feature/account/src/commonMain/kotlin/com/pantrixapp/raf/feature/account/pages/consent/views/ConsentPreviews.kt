package com.pantrixapp.raf.feature.account.pages.consent.views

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
    RafPreview(window) { ConsentScreen(ConsentSample.Asking.state, {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(ConsentSamples::class) sample: ConsentSample) =
    RafPreview { ConsentScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(ConsentSamples::class) sample: ConsentSample) =
    RafPreview(dark = true) { ConsentScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { ConsentScreen(ConsentSample.Asking.state, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { ConsentScreen(ConsentSample.Asking.state, {}) }
