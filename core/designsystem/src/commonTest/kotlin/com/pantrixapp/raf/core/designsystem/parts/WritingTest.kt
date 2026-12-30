package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshots.Snapshot
import com.pantrixui.foundation.l10n.PantrixLocale
import com.pantrixui.foundation.l10n.PantrixStrings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** How digits are read out of what is typed, and shown. */
class WritingTest {
    private val english = PantrixStrings.forLocale(PantrixLocale.forLanguageTag("en"))
    private val arabic = PantrixStrings.forLocale(PantrixLocale.forLanguageTag("ar"))

    private fun OutputTransformation.shown(text: String): String =
        TextFieldState(text).apply { edit { transformOutput() } }.text.toString()

    private fun InputTransformation.read(text: String): String =
        TextFieldState(text).apply { edit { transformInput() } }.text.toString()

    @Test
    fun `a group that is full is hidden once the next is begun`() {
        val shown = mapOf(
            "" to "",
            "4000" to "4000",
            "40000" to "•••• 0",
            "40000000" to "•••• 0000",
            "4000000000" to "•••• •••• 00",
            "4000000000000002" to "•••• •••• •••• 0002"
        )
        val number = ShownDigits.CardNumber(english, isFromRight = false)
        shown.forEach { (digits, written) -> assertEquals(written, number.shown(digits)) }
    }

    @Test
    fun `a month is written with its year after a line`() {
        val month = ShownDigits.CardMonth(english, isFromRight = false)
        val shown = mapOf("1" to "1", "12" to "12", "123" to "12 / 3", "1230" to "12 / 30")
        shown.forEach { (digits, written) -> assertEquals(written, month.shown(digits)) }
    }

    @Test
    fun `in Arabic the digits are its own and still run from the left`() {
        assertEquals("\u200E•••• •••• •••• ٠٠٠٢", ShownDigits.CardNumber(arabic, true).shown("4000000000000002"))
        assertEquals("\u200E١٢ / ٣٠", ShownDigits.CardMonth(arabic, true).shown("1230"))
        assertEquals("", ShownDigits.Plain(arabic, true).shown(""))
        assertEquals("شقة ٤", arabic.digits("شقة 4"))
    }

    @Test
    fun `digits alone are read whichever ones the keyboard writes and no more than there may be`() {
        val read = mapOf("3a4-1" to "341", "١٢٣" to "123", "4242 4242" to "42424", "  " to "")
        read.forEach { (typed, digits) -> assertEquals(digits, DigitsAlone(most = 5).read(typed)) }
    }
}

/** A field and the page that holds its text. */
@OptIn(ExperimentalCoroutinesApi::class)
class FieldTextTest {
    private val told = mutableListOf<String>()

    private fun follow(first: String, test: FieldText.() -> Unit) = runTest(UnconfinedTestDispatcher()) {
        val field = FieldText(first)
        backgroundScope.launch { field.follow(told::add) }
        field.test()
    }

    private fun FieldText.type(text: String) {
        state.edit { replace(0, length, text) }
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun `what is typed is told and what stood there is not`() = follow("1") {
        assertEquals(emptyList(), told)
        type("12")
        type("123")
        assertEquals(listOf("12", "123"), told)
    }

    @Test
    fun `a page that gives a text back late does not take what was typed since`() = follow("") {
        type("1")
        type("12")
        take("1")
        assertEquals("12", state.text.toString())
        type("123")
        // It may leave some out.
        take("123")
        assertEquals("123", state.text.toString())
    }

    @Test
    fun `what the page changes itself takes the field's place and is not told back`() = follow("4242") {
        type("42")
        take("42")
        take("4000")
        Snapshot.sendApplyNotifications()
        assertEquals("4000", state.text.toString())
        assertEquals(listOf("42"), told)
        // The same text again is the page's too.
        take("42")
        assertEquals("42", state.text.toString())
    }
}
