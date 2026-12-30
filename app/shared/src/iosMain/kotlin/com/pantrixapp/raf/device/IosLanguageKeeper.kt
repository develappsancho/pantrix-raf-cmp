package com.pantrixapp.raf.device

import com.pantrixapp.raf.domain.AppLanguage
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

/**
 * iOS keeps a language for each app: what is chosen here is what its Settings show, and the other way round. It opens
 * the app anew where the language is changed there.
 */
internal class IosLanguageKeeper : LanguageKeeper {
    override val tag: String get() = NSLocale.preferredLanguages.firstOrNull() as? String ?: AppLanguage.English.tag

    override fun keep(language: AppLanguage) =
        NSUserDefaults.standardUserDefaults.setObject(listOf(language.tag), forKey = "AppleLanguages")
}
