package com.pantrixapp.raf.feature.search.pages.search.views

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
    RafPreview(window) { SearchScreen(SearchSample.Idle.state, {}) }

@WindowPreviews
@Composable
private fun FoundWindows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SearchScreen(SearchSample.Found.state, {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(SearchSamples::class) sample: SearchSample) =
    RafPreview { SearchScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(SearchSamples::class) sample: SearchSample) =
    RafPreview(dark = true) { SearchScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { SearchScreen(SearchSample.Idle.state, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { SearchScreen(SearchSample.Idle.state, {}) }
