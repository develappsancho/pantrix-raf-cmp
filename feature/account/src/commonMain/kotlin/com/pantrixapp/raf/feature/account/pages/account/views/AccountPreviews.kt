package com.pantrixapp.raf.feature.account.pages.account.views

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
    RafPreview(window) { DrawnAccount(AccountSample.SignedIn) }

@WindowPreviews
@Composable
private fun CardsWindows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { DrawnAccount(AccountSample.Cards) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(AccountSamples::class) sample: AccountSample) =
    RafPreview { DrawnAccount(sample) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(AccountSamples::class) sample: AccountSample) =
    RafPreview(dark = true) { DrawnAccount(sample) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { DrawnAccount(AccountSample.SignedIn) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { DrawnAccount(AccountSample.SignedIn) }
