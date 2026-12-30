package com.pantrixapp.raf.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.pantrixapp.raf.core.designsystem.shelf.LocalProductPhotos
import com.pantrixapp.raf.core.designsystem.shelf.PhotoSource
import com.pantrixapp.raf.core.designsystem.theme.RafTheme
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.foundation.l10n.PantrixLocale
import com.pantrixui.foundation.theme.PantrixPreviewTheme
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A screen as a preview shows it: in Raf's look, in one of the boards' windows at its size and with its fold, with
 * drawn products in place of the photos.
 *
 * @param window The window it is drawn in: a phone unless said.
 * @param dark Whether it is dark.
 * @param language The language it is drawn in. The preview's own is not looked at.
 * @param photos Where the products' photos come from: they are drawn unless said.
 */
@Composable
fun RafPreview(
    window: BoardWindow = BoardWindow.Phone,
    dark: Boolean = false,
    language: AppLanguage = AppLanguage.English,
    photos: PhotoSource = PhotoSource.Drawn,
    content: @Composable () -> Unit
) {
    Box(Modifier.requiredSize(window.size)) {
        PantrixPreviewTheme(platform = window.platform, dark = dark, window = window.remembered()) {
            val locale = remember(language) { PantrixLocale.forLanguageTag(language.tag) }
            RafTheme(darkTheme = dark, locale = locale) {
                CompositionLocalProvider(LocalProductPhotos provides photos) {
                    Box(Modifier.fillMaxSize().background(PantrixTheme.colors.background)) { content() }
                }
            }
        }
    }
}
