package com.pantrixapp.raf.domain

/**
 * What a person looks for, read as they mean it: a capital, an accent, the Turkish `ı` and the Arabic `ال` make no
 * difference, and a word is found by its beginning.
 *
 * @property text What was typed, without the empty room round it.
 */
class SearchWords private constructor(val text: String, private val words: List<List<String>>) {
    /** Whether a product's name has every one of the words. */
    fun name(product: Product): Boolean = areIn(product.name)

    /** Whether a text has every one of the words, in any order. */
    fun areIn(text: String): Boolean {
        val there = read(text)
        return words.all { typed -> there.any { it.begunBy(typed) != null } }
    }

    /** Where the words stand in a name, for it to be marked there. */
    fun placesIn(name: String): List<IntRange> = read(name).mapNotNull { word ->
        // The longest of those that begin the word: `ta` and `tava` both begin `Tava`.
        words.mapNotNull(word::begunBy).maxByOrNull { it.last }
    }

    /** The same words are the same search, however they were typed. */
    override fun equals(other: Any?): Boolean = other is SearchWords && other.words == words

    override fun hashCode(): Int = words.hashCode()

    override fun toString(): String = "SearchWords($text)"

    /** @property key The letter as it is compared. */
    private class Letter(val key: String, val place: IntRange)

    private class Word(private val letters: List<Letter>) {
        val keys: List<String> get() = letters.map { it.key }

        /** The Arabic article is written onto its word. */
        private val hasArticle = letters.size > SHORTEST_WITH_ARTICLE && keys.take(2) == Article

        /** The part of the word some typed letters stand for, or null where it begins otherwise. */
        fun begunBy(typed: List<String>): IntRange? =
            partFrom(0, typed) ?: if (hasArticle) partFrom(Article.size, typed) else null

        private fun partFrom(start: Int, typed: List<String>): IntRange? {
            val part = letters.drop(start).take(typed.size)
            if (part.map { it.key } != typed) return null
            return part.first().place.first..part.last().place.last
        }
    }

    companion object {
        /** @return The words in what was typed, or null for empty room or signs alone: there is nothing to look for. */
        fun of(typed: String): SearchWords? {
            val text = typed.trim()
            return read(text).map { it.keys }.takeIf { it.isNotEmpty() }?.let { SearchWords(text, it) }
        }

        private const val SHORTEST_WITH_ARTICLE = 4
        private val Article = listOf("ا", "ل")

        private fun read(text: String): List<Word> {
            val words = mutableListOf<Word>()
            var letters = mutableListOf<Letter>()
            var place = 0
            while (place < text.length) {
                val start = place++
                if (text[start].isLetterOrDigit()) {
                    // A mark over or under a letter that is written by itself is a part of the letter.
                    while (place < text.length && text[place].isMark) place++
                    letters += Letter(text.substring(start, place).plain(), start until place)
                } else if (letters.isNotEmpty()) {
                    words += Word(letters)
                    letters = mutableListOf()
                }
            }
            if (letters.isNotEmpty()) words += Word(letters)
            return words
        }
    }
}

/** The products whose name has the words, for a person who is still typing: those it begins with come first. */
fun List<Product>.suggestedFor(words: SearchWords): List<Product> {
    val (begun, others) = orderedBy(ProductOrder.Popular)
        .filter(words::name)
        .partition { words.placesIn(it.name).first().first == 0 }
    return begun + others
}
