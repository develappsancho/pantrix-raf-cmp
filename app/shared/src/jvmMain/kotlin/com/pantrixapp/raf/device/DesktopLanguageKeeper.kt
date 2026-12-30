package com.pantrixapp.raf.device

import com.pantrixapp.raf.domain.AppLanguage
import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeWriteMode
import java.util.Locale

/** A computer's system knows its own language alone: what was chosen is kept in a file of the app's. */
internal class DesktopLanguageKeeper(private val safe: KSafe) : LanguageKeeper {
    override val tag: String get() = safe.getDirect(LANGUAGE, "").ifEmpty { Locale.getDefault().toLanguageTag() }

    override fun keep(language: AppLanguage) = safe.putDirect(LANGUAGE, language.tag, KSafeWriteMode.Plain)

    private companion object {
        const val LANGUAGE = "language"
    }
}
