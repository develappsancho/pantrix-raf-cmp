package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixui.components.overlay.sheet.PantrixSheet
import com.pantrixui.components.overlay.sheet.SheetColors
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A sheet from the bottom over the page. In the dark, where its ground is hardly lighter than what is behind it, it has
 * an edge.
 *
 * @param title What it is for. A screen reader comes to it first.
 * @param content What stands under the title. Its room at the sides is its own.
 */
@Composable
fun RafSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    tagKey: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val line = PantrixTheme.colors.border
    PantrixSheet(
        visible = visible,
        onDismissRequest = onDismiss,
        modifier = if (PantrixTheme.raf.isDark) Modifier.border(1.dp, line, SheetShape) else Modifier,
        title = title,
        colors = SheetColors(handle = line),
        tagKey = tagKey,
        content = content
    )
}

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
