package com.pantrixapp.raf.feature.signin.pages.signin.views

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
    RafPreview(window) { SignInScreen(SignInSample.Choosing.state, {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(SignInSamples::class) sample: SignInSample) =
    RafPreview { SignInScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(SignInSamples::class) sample: SignInSample) =
    RafPreview(dark = true) { SignInScreen(sample.state, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { SignInScreen(SignInSample.Choosing.state, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { SignInScreen(SignInSample.Choosing.state, {}) }
