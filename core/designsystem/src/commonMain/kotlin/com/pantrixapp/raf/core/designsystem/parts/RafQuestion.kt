package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.overlay.dialog.DialogColors
import com.pantrixui.components.overlay.dialog.PantrixDialog
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * One of the two answers to a question.
 *
 * @property words What is written on its button.
 * @property tagKey The name a test finds it by.
 * @property isDangerous Whether it takes something away for good.
 */
class Answer(
    val words: String,
    val tagKey: String,
    val isDangerous: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Asks something over the page, with two answers under one another.
 *
 * Pantrix UI finding 6: in the drawing it is 24 in from its edges, and its message is nearer to its title.
 *
 * @param onDismiss Called as the person presses beside it, or goes back.
 * @param title The question.
 * @param message What each answer means.
 * @param icon What it is about.
 * @param tagKey The name a test finds it by.
 * @param first The answer that is offered.
 * @param second The other one.
 */
@Composable
fun RafQuestion(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    message: String,
    icon: ImageVector,
    tagKey: String,
    first: Answer,
    second: Answer
) {
    val line = PantrixTheme.colors.border
    PantrixDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        actions = {
            // As wide as the dialog, one under the other: by themselves they would stand at its end.
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                PantrixButton(
                    first.words,
                    first.onClick,
                    variant = if (first.isDangerous) ButtonVariant.Destructive else ButtonVariant.Solid,
                    fullWidth = true,
                    tagKey = first.tagKey
                )
                PantrixButton(
                    second.words,
                    second.onClick,
                    variant = ButtonVariant.Outline,
                    fullWidth = true,
                    colors = quietButtonColors(),
                    tagKey = second.tagKey
                )
            }
        },
        modifier = if (PantrixTheme.raf.isDark) Modifier.border(1.dp, line, DialogShape) else Modifier,
        title = title,
        message = message,
        icon = icon,
        colors = DialogColors(
            message = PantrixTheme.colors.textSecondary,
            icon = PantrixTheme.colors.textPrimary,
            iconContainer = PantrixTheme.colors.run { if (first.isDangerous) danger else neutral }.container
        ),
        tagKey = tagKey
    )
}

private val DialogShape = RoundedCornerShape(26.dp)
