package com.pantrixapp.raf.device

import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.LanguageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Where a platform has the language that was chosen for the app. It is read before the app draws anything. */
internal interface LanguageKeeper {
    /** The language the app is to speak, as `tr-TR`: the one that was chosen, or the device's. */
    val tag: String

    fun keep(language: AppLanguage)

    /** Calls back each time the system changes it by itself. */
    fun follow(onChange: () -> Unit) = Unit
}

/** The language of the app: what is chosen here holds at once, and at the next start. */
internal class DeviceLanguages(private val keeper: LanguageKeeper) : LanguageRepository {
    private val told = MutableStateFlow(AppLanguage.of(keeper.tag))

    override val spoken: AppLanguage get() = told.value

    override val changes: Flow<AppLanguage> = told

    init {
        keeper.follow { told.value = AppLanguage.of(keeper.tag) }
    }

    override fun speak(language: AppLanguage) {
        keeper.keep(language)
        told.value = language
    }
}
