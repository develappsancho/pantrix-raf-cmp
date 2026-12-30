package com.pantrixapp.raf.feature.account.pages.cards.views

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
    RafPreview(window) { CardsScreen(CardsSample.Known.state, {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(CardsSamples::class) sample: CardsSample) =
    RafPreview { CardsScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(CardsSamples::class) sample: CardsSample) =
    RafPreview(dark = true) { CardsScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { CardsScreen(CardsSample.Known.state, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { CardsScreen(CardsSample.Known.state, {}) }
