package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixui.foundation.l10n.PantrixStrings
import com.pantrixui.foundation.theme.PantrixTheme

/** A text's digits as the language writes them: Arabic has its own. */
fun PantrixStrings.digits(text: String): String =
    text.map { if (it in '0'..'9') number(it.digitToInt()) else it.toString() }.joinToString("")

/** The digits of a card's number at its end, all that is ever shown of it: `•••• 1200`. */
val SavedCard.shownNumber: String
    @Composable get() = "•••• ${PantrixTheme.strings.digits(lastFour)}"

/** The month a card is good until, as its field writes it: `08 / 29`. */
val SavedCard.shownExpiry: String
    @Composable get() = PantrixTheme.strings.digits(expiry.digits).let { "${it.take(2)} / ${it.drop(2)}" }

/** Lets digits alone into a field, whichever ones the keyboard writes: an Arabic keyboard has its own. */
internal data class DigitsAlone(private val most: Int) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        // From the end, so that what is before stays where it is.
        for (place in length - 1 downTo 0) {
            val written = charAt(place)
            when {
                written in '0'..'9' -> Unit
                written.isDigit() -> replace(place, place + 1, written.digitToInt().toString())
                else -> delete(place, place + 1)
            }
        }
        if (length > most) delete(most, length)
    }
}

/** How a field shows the digits that are in it. What is in it stays as it is. */
internal sealed class ShownDigits : OutputTransformation {
    protected abstract val strings: PantrixStrings
    protected abstract val isFromRight: Boolean

    /** What is put between the digits, and in their place. */
    protected abstract fun TextFieldBuffer.arrange()

    final override fun TextFieldBuffer.transformOutput() {
        for (place in 0 until length) {
            val digit = charAt(place)
            val shown = strings.digits(digit.toString())
            if (shown != digit.toString()) replace(place, place + 1, shown)
        }
        arrange()
        // A number runs from the left in every language: the mark says so of a text that has no letter.
        if (isFromRight && length > 0) insert(0, "\u200E")
    }

    /** The digits as they are. */
    data class Plain(override val strings: PantrixStrings, override val isFromRight: Boolean) : ShownDigits() {
        override fun TextFieldBuffer.arrange() = Unit
    }

    /**
     * A card's number, `•••• •••• •••• 0002`. A group of four that is full is shown as dots once the next one is begun,
     * so that the last one alone is ever read.
     */
    data class CardNumber(override val strings: PantrixStrings, override val isFromRight: Boolean) : ShownDigits() {
        override fun TextFieldBuffer.arrange() {
            val hidden = maxOf(0, (length - 1) / GROUP * GROUP)
            for (place in 0 until hidden) replace(place, place + 1, "•")
            for (place in hidden downTo GROUP step GROUP) insert(place, " ")
        }
    }

    /** A card's month, `12 / 30`. */
    data class CardMonth(override val strings: PantrixStrings, override val isFromRight: Boolean) : ShownDigits() {
        override fun TextFieldBuffer.arrange() {
            if (length > 2) insert(2, " / ")
        }
    }

    private companion object {
        const val GROUP = 4
    }
}

/** Remembers how a field shows its digits in the theme's language. */
@Composable
internal fun <Shown : ShownDigits> rememberShown(make: (PantrixStrings, isFromRight: Boolean) -> Shown): Shown {
    val strings = PantrixTheme.strings
    val isFromRight = LocalLayoutDirection.current == LayoutDirection.Rtl
    return remember(strings, isFromRight) { make(strings, isFromRight) }
}
