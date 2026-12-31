package com.pantrixapp.raf.device

import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.address
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Appearance
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window

/** A browser knows its own language alone: what was chosen is kept in its local storage. */
internal class BrowserLanguageKeeper : LanguageKeeper {
    override val tag: String get() = readPlain(LANGUAGE) ?: window.navigator.language

    override fun keep(language: AppLanguage) {
        writePlain(LANGUAGE, language.tag)
        // The theme tells the page its language, and not which way it is read.
        document.documentElement?.setAttribute("dir", if (language == AppLanguage.Arabic) "rtl" else "ltr")
    }
}

/** What index.html shows while the app loads: `begin.js` reads how light it is to be, and the language above. */
internal object BrowserFirstPicture : FirstPicture {
    override fun tell(appearance: Appearance) = writePlain(APPEARANCE, appearance.name.lowercase())
}

/**
 * Has the page begin where the shop does as it is loaded again. An app that closed does so by itself; a browser loads
 * the address it is at, and what closed it there would do so again.
 */
internal fun beginAtDiscover() = window.history.replaceState(null, "", Route.Root(Place.Discover).address)

/**
 * Loads the page again, where the shop begins. Nothing of the app may go a step back before: a browser that is on its
 * way to another step loads nothing.
 */
fun beginAgain() {
    beginAtDiscover()
    window.location.reload()
}

/** The language the app begins in: its typefaces are waited for before it is drawn. */
fun languageInBrowser(): AppLanguage = AppLanguage.of(BrowserLanguageKeeper().tag)

private const val LANGUAGE = "raf.language"
private const val APPEARANCE = "raf.appearance"

private fun readPlain(name: String): String? = ifKept { localStorage.getItem(name) }

private fun writePlain(name: String, value: String) {
    ifKept { localStorage.setItem(name, value) }
}

/**
 * Asks for what the browser keeps for the page, or gives it something. One that keeps nothing throws as it is asked:
 * what could not be kept holds until the page is closed.
 */
@Suppress("TooGenericExceptionCaught")
internal fun <Answer> ifKept(ask: () -> Answer): Answer? = try {
    ask()
} catch (_: Throwable) {
    null
}
