package com.pantrixapp.raf.domain

// The letters of the app's three languages. Each platform has rules of its own for them, and Kotlin's common library
// has none: these are the few the shop's names need, the same everywhere.

/** Whether this is a mark that is written over or under the letter before it. */
internal val Char.isMark: Boolean get() = category == CharCategory.NON_SPACING_MARK

/**
 * A letter as it is compared where a capital, a mark and the way it is written make no difference: `Ç` is `c`, `ı` is
 * `i`, and `أ` is `ا`.
 *
 * @receiver One letter, with the marks that are written by themselves.
 */
internal fun String.plain(): String = lowercase().filterNot { it.isMark }.map { Plain[it] ?: it }.joinToString("")

private val Plain: Map<Char, Char> = listOf(
    "àáâãäå" to 'a',
    "ç" to 'c',
    "èéêë" to 'e',
    "ğ" to 'g',
    "ıìíîï" to 'i',
    "ñ" to 'n',
    "òóôõö" to 'o',
    "ş" to 's',
    "ùúûü" to 'u',
    "أإآٱ" to 'ا',
    "ىئ" to 'ي',
    "ؤ" to 'و',
    "ة" to 'ه'
).flatMap { (letters, plain) -> letters.map { it to plain } }.toMap()

/**
 * Orders names as a dictionary does. A Turkish letter with a mark is a letter of its own, right after the plain one:
 * `Çatal` comes after every word with a `C`. Only `ı` comes before its `i`.
 */
internal object AsInADictionary : Comparator<String> {
    override fun compare(a: String, b: String): Int {
        val one = placesOf(a)
        val other = placesOf(b)
        return one.zip(other) { mine, theirs -> mine - theirs }.firstOrNull { it != 0 } ?: (one.size - other.size)
    }

    private fun placesOf(name: String): List<Int> {
        // `I` is the capital of `ı`: that of `i` is `İ`, whose small form has a mark of its own, which is left out. In
        // English no name has both.
        val letters = name.replace('I', 'ı').lowercase().filterNot { it.isMark }
        return letters.map { letter ->
            val place = (Plain[letter] ?: letter).code * PLACES
            when (letter) {
                in MARKED -> place + 1
                'ı' -> place - 1
                else -> place
            }
        }
    }

    private const val PLACES = 3
    private const val MARKED = "çğöşü"
}
