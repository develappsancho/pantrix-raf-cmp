package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.domain.BayTone
import com.pantrixui.foundation.theme.PantrixTheme

/** Stands where a page is not written yet, and goes as the last of them is. */
@Composable
internal fun UnwrittenPage(title: String, onBack: () -> Unit) {
    FillingPage(
        least = 400.dp,
        spacing = 0.dp,
        contentPadding = insideBars(horizontal = PantrixTheme.layout.margin)
    ) {
        EmptyShelfMessage(
            title = title,
            words = appWords.current.unwritten,
            icon = RafIcons.Box,
            button = appWords.current.toShop,
            onClick = onBack,
            tagKey = "to_shop",
            tones = BayTone.Sage to BayTone.Lilac
        )
    }
}
