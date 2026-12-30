package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.foundation.theme.PantrixTheme

/** The shop's name, standing on its shelf. It is written from the left in every language, as a name is. */
@Composable
fun RafLogo(modifier: Modifier = Modifier, height: Dp = 32.dp) {
    val ink = PantrixTheme.colors.textPrimary
    val board = PantrixTheme.colors.primary.color
    Canvas(
        modifier.size(width = height * GRID_WIDTH / GRID_HEIGHT, height = height)
            .semantics {
                contentDescription = "Raf"
                role = Role.Image
            }
    ) {
        scale(size.height / GRID_HEIGHT, pivot = Offset.Zero) {
            drawPath(Letters, ink, style = Stroke(width = 11f))
            drawLine(board, Offset(4f, 69f), Offset(114f, 69f), strokeWidth = 9f, cap = StrokeCap.Round)
        }
    }
}

private const val GRID_WIDTH = 118f
private const val GRID_HEIGHT = 76f

private val Letters = Path().apply {
    // r
    moveTo(12f, 58f)
    lineTo(12f, 22f)
    moveTo(12f, 40f)
    cubicTo(12f, 31f, 18f, 26.5f, 27f, 26.5f)
    // a
    addOval(Rect(38.5f, 27.5f, 65.5f, 54.5f))
    moveTo(65.5f, 22f)
    lineTo(65.5f, 58f)
    // f
    moveTo(88f, 58f)
    lineTo(88f, 17.5f)
    cubicTo(88f, 9.5f, 92.5f, 6.5f, 101f, 6.5f)
    moveTo(78f, 27f)
    lineTo(101f, 27f)
}
