package com.pantrixapp.raf.device

import android.app.LocaleManager
import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import com.pantrixapp.raf.domain.AppLanguage
import java.util.Locale

/**
 * From Android 13 on the system keeps a language for each app: what is chosen here is what its settings show, and the
 * other way round. An older Android knows the device's alone, so what was chosen is kept here.
 */
internal class AndroidLanguageKeeper(private val context: Context) : LanguageKeeper {
    private val own by lazy { context.getSharedPreferences(LANGUAGE, Context.MODE_PRIVATE) }

    override val tag: String get() = chosen ?: Locale.getDefault().toLanguageTag()

    private val chosen: String?
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales[0]?.toLanguageTag()
        } else {
            own.getString(LANGUAGE, null)
        }

    override fun keep(language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                LocaleList.forLanguageTags(language.tag)
        } else {
            own.edit { putString(LANGUAGE, language.tag) }
        }
    }

    override fun follow(onChange: () -> Unit) = context.registerComponentCallbacks(
        object : ComponentCallbacks {
            override fun onConfigurationChanged(configuration: Configuration) = onChange()

            @Deprecated("Android calls it no more.")
            override fun onLowMemory() = Unit
        }
    )

    private companion object {
        const val LANGUAGE = "language"
    }
}
