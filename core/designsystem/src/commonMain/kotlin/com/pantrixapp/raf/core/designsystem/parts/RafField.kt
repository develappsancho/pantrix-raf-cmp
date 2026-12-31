package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pantrixui.components.inputs.filledsecuretextfield.PantrixFilledSecureTextField
import com.pantrixui.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.foundation.platform.numberKeyboardOptions
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A field with its name inside its box.
 *
 * It does not say what it is for to the platform's autofill, which would offer the person's own address or card. Nor is
 * what is typed kept in the screen's saved state: the page's view model alone has it.
 *
 * Pantrix UI finding 5: what is wrong stands under the box as far in as its text and in a heavier type in the drawing,
 * and from the box's edge here.
 *
 * @param label What is written in it.
 * @param value What is written.
 * @param placeholder What it may look like.
 * @param fault What is wrong with it, or null.
 * @param digits How many digits it takes, and nothing but digits; or null for words.
 * @param isSecret Whether what is typed is shown as dots.
 * @param isAddress Whether it is an address on the web, which no keyboard is to write for the person.
 * @param isLast Whether no field comes after it: the keyboard's button closes the keyboard then.
 */
@Composable
fun RafField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    fault: String? = null,
    digits: Int? = null,
    isSecret: Boolean = false,
    isAddress: Boolean = false,
    isLast: Boolean = false
) = RafField(
    label = label,
    value = value,
    onValueChange = onValueChange,
    tagKey = tagKey,
    shown = if (digits == null) null else rememberShown(ShownDigits::Plain),
    modifier = modifier,
    placeholder = placeholder,
    fault = fault,
    digits = digits,
    isSecret = isSecret,
    isAddress = isAddress,
    isLast = isLast
)

/** [RafField] that shows its digits in a way of its own. */
@Composable
internal fun RafField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tagKey: String,
    shown: OutputTransformation?,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    fault: String? = null,
    digits: Int? = null,
    isSecret: Boolean = false,
    isAddress: Boolean = false,
    isLast: Boolean = false
) {
    val text = rememberFieldText(value, onValueChange)
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    // A hairline round it at rest, and twice as much where it is written in or is wrong.
    val style = if (isFocused || fault != null) Marked else AtRest
    val action = if (isLast) ImeAction.Done else ImeAction.Next
    val input = remember(digits) { digits?.let(::DigitsAlone) }
    if (isSecret) {
        PantrixFilledSecureTextField(
            state = text,
            modifier = modifier,
            label = label,
            placeholder = placeholder,
            supportingText = fault,
            error = fault != null,
            showRevealButton = false,
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = if (digits == null) KeyboardType.Password else KeyboardType.NumberPassword,
                imeAction = action
            ),
            inputTransformation = input,
            style = style,
            colors = fieldColors(),
            interactionSource = interactions,
            tagKey = tagKey
        )
    } else {
        PantrixFilledTextField(
            state = text,
            modifier = modifier,
            label = label,
            placeholder = placeholder,
            supportingText = fault,
            error = fault != null,
            keyboardOptions = when {
                digits != null -> numberKeyboardOptions(action)

                isAddress ->
                    KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri, imeAction = action)

                else ->
                    KeyboardOptions(KeyboardCapitalization.Sentences, autoCorrectEnabled = false, imeAction = action)
            },
            inputTransformation = input,
            outputTransformation = shown,
            style = style,
            colors = fieldColors(),
            interactionSource = interactions,
            tagKey = tagKey
        )
    }
}

@Composable
private fun fieldColors() = FilledTextFieldColors(
    container = PantrixTheme.colors.surface,
    focusedContainer = PantrixTheme.colors.surface,
    focusedOutline = PantrixTheme.colors.primary.color,
    outline = PantrixTheme.colors.border
)

private val AtRest = FilledTextFieldStyle(borderWidth = 1.dp)
private val Marked = FilledTextFieldStyle(borderWidth = 2.dp)

/** What stands in a field, in step with the text its page holds. */
@Composable
internal fun rememberFieldText(value: String, onValueChange: (String) -> Unit): TextFieldState {
    val text = remember { FieldText(value) }
    val tell by rememberUpdatedState(onValueChange)
    LaunchedEffect(text) { text.follow { tell(it) } }
    LaunchedEffect(text, value) { text.take(value) }
    return text.state
}

/**
 * A field's text and what its page was told of it.
 *
 * The page gives each text back a moment after it was typed, and the person may have typed on by then: what comes back
 * is no change of the page's own, and does not take the place of what stands in the field.
 */
internal class FieldText(first: String) {
    val state = TextFieldState(first)

    /** What the page has, as far as the field knows. */
    private var held = first

    /** What it was told and has not given back yet. */
    private val told = ArrayDeque<String>()

    suspend fun follow(tell: (String) -> Unit) = snapshotFlow { state.text.toString() }.collect { text ->
        if (text != held) {
            held = text
            told += text
            tell(text)
        }
    }

    fun take(value: String) {
        if (value in told) {
            // It may have left some out in between.
            while (told.removeFirst() != value) Unit
        } else if (value != held) {
            told.clear()
            held = value
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
}
