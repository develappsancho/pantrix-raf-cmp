package com.pantrixapp.raf.device

import com.pantrixapp.raf.domain.AppLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DeviceLanguagesTest {
    private val keeper = object : LanguageKeeper {
        override var tag = "tr-TR"
        var onChange = {}

        override fun keep(language: AppLanguage) {
            tag = language.tag
        }

        override fun follow(onChange: () -> Unit) {
            this.onChange = onChange
        }
    }

    @Test
    fun `the app speaks the device's language until another one is chosen`() = runTest {
        val languages = DeviceLanguages(keeper)
        assertEquals(AppLanguage.Turkish, languages.spoken)
        languages.speak(AppLanguage.Arabic)
        assertEquals(AppLanguage.Arabic, languages.changes.first())
        assertEquals(AppLanguage.Arabic, DeviceLanguages(keeper).spoken, "at the next start")
    }

    @Test
    fun `what is changed in the system's settings is heard`() {
        val languages = DeviceLanguages(keeper)
        keeper.tag = "de-DE"
        keeper.onChange()
        assertEquals(AppLanguage.English, languages.spoken, "the app does not speak German")
    }
}
