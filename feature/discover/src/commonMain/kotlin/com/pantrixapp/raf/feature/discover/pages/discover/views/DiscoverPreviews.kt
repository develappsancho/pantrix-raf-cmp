package com.pantrixapp.raf.feature.discover.pages.discover.views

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
    RafPreview(window) { DiscoverScreen(DiscoverSample.Filled.state) {} }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(DiscoverSamples::class) sample: DiscoverSample) =
    RafPreview { DiscoverScreen(sample.state) {} }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(DiscoverSamples::class) sample: DiscoverSample) =
    RafPreview(dark = true) { DiscoverScreen(sample.state) {} }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { DiscoverScreen(DiscoverSample.Filled.state) {} }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { DiscoverScreen(DiscoverSample.Filled.state) {} }
