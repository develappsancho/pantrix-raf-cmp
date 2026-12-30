package com.pantrixapp.raf.domain

/**
 * The languages the app speaks.
 *
 * @property tag The one the shop's texts and its server know it by.
 */
enum class AppLanguage(val tag: String) {
    Turkish("tr"),
    English("en"),
    Arabic("ar");

    companion object {
        /** The language of a tag as `tr-TR`. The app speaks English where it does not know another one. */
        fun of(tag: String): AppLanguage {
            val language = tag.substringBefore('-').substringBefore('_').lowercase()
            return entries.firstOrNull { it.tag == language } ?: English
        }
    }
}
