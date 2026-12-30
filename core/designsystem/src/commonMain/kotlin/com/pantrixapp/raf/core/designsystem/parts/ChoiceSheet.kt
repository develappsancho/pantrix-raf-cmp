package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixui.components.overlay.sheet.PantrixSheet
import com.pantrixui.components.overlay.sheet.SheetColors
import com.pantrixui.components.overlay.sheet.SheetEdge
import com.pantrixui.components.overlay.sheet.SheetStyle
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.shape.ShapeSpec

/**
 * A sheet with choices and, under them, the buttons that take them: from the bottom in a window as narrow as a phone,
 * and from the side in a wider one, where the buttons stay at its foot.
 *
 * @param title What is chosen. A screen reader comes to it first.
 * @param foot The buttons.
 * @param choices The choices.
 */
@Composable
fun ChoiceSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    tagKey: String,
    foot: @Composable () -> Unit,
    choices: @Composable () -> Unit
) {
    val window = PantrixTheme.window
    if (window.isNarrow || window.posture.isTabletop) {
        RafSheet(visible, onDismiss, title, tagKey) {
            // The library has 8 under the title.
            Column(
                Modifier.padding(horizontal = PantrixTheme.spacing.xl).padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                choices()
                foot()
            }
        }
        return
    }
    val inset = if (window.isShort) 18.dp else 24.dp
    val line = PantrixTheme.colors.border
    PantrixSheet(
        visible = visible,
        onDismissRequest = onDismiss,
        modifier = if (PantrixTheme.raf.isDark) Modifier.border(1.dp, line) else Modifier,
        title = title,
        edge = SheetEdge.End,
        scrollContent = false,
        style = SheetStyle(
            shape = ShapeSpec.Fixed(RoundedCornerShape(0.dp)),
            sideWidth = if (window.isShort) 380.dp else 400.dp,
            horizontalPadding = inset
        ),
        colors = SheetColors(
            closeIcon = PantrixTheme.colors.textPrimary,
            closeContainer = PantrixTheme.colors.surface,
            closeBorder = line
        ),
        tagKey = tagKey
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = inset, top = inset - 8.dp, end = inset, bottom = PantrixTheme.spacing.md)
        ) { choices() }
        Box(Modifier.padding(inset)) { foot() }
    }
}

/** The last value there was: what a sheet goes on showing while it closes. */
@Composable
fun <Value : Any> rememberLast(value: Value?): Value? {
    var last by remember { mutableStateOf(value) }
    if (value != null && value != last) last = value
    return value ?: last
}
