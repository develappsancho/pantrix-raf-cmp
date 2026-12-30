package com.pantrixapp.raf.core.designsystem.words

import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals

class WordsTest {
    @Test
    fun a_count_has_the_form_arabic_asks_for() {
        val forms = mapOf(
            0 to "zero",
            1 to "one",
            2 to "two",
            3 to "few",
            10 to "few",
            11 to "many",
            99 to "many",
            100 to "other",
            102 to "other",
            103 to "few",
            111 to "many",
            200 to "other"
        )
        forms.forEach { (count, form) ->
            assertEquals(form, arabicCount(count, "zero", "one", "two", "few", "many", "other"), "$count")
        }
    }

    @Test
    fun each_language_has_its_own_words() {
        val said = AppLanguage.entries.associateWith { shopWords.of(it).products(count = 1, number = "1") }
        val expected = mapOf(
            AppLanguage.English to "1 product",
            AppLanguage.Turkish to "1 ürün",
            AppLanguage.Arabic to "منتج واحد"
        )
        assertEquals(expected, said)
        assertEquals("$49.99", shopWords.of(AppLanguage.English).price("49.99"))
        assertEquals("49,99 $", shopWords.of(AppLanguage.Turkish).price("49,99"))
    }
}
