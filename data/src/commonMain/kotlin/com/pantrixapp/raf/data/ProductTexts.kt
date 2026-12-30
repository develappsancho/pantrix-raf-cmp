package com.pantrixapp.raf.data

import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.SearchWords
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Some words by their language: `en`, `tr`, `ar`. */
internal typealias Words = Map<String, String>

/** A bay's colour, as the shared files write it. */
@Serializable
internal enum class Tone(val tone: BayTone) {
    @SerialName("sage")
    Sage(BayTone.Sage),

    @SerialName("sky")
    Sky(BayTone.Sky),

    @SerialName("butter")
    Butter(BayTone.Butter),

    @SerialName("coral")
    Coral(BayTone.Coral),

    @SerialName("lilac")
    Lilac(BayTone.Lilac)
}

/** The words in a language, or in English where they are not written in it. */
internal fun Words.inLanguage(language: AppLanguage): String = this[language.tag] ?: this["en"].orEmpty()

/**
 * What the shop's server does not know about its products, or knows in English alone where DummyJSON stands in for it:
 * their names and words in the app's languages, the colour of their bay, the form of their picture, and how much they
 * are bought. It is `files/shared/products.json`, the same file in Raf's three projects.
 *
 * @property popular The products by how much they are bought, the first the most.
 */
@Serializable
internal class ProductTexts private constructor(
    private val popular: List<Int>,
    private val products: List<Entry>,
    private val reviewWords: Map<String, Words>
) {
    /** @property alsoCalled Other words it is looked for by. */
    @Serializable
    data class Entry(
        val id: Int,
        val aspect: Float,
        val tone: Tone,
        val name: Words,
        val shortName: Words? = null,
        val alsoCalled: Words? = null,
        val summary: Words
    )

    private val entries by lazy { products.associateBy { ProductId(it.id) } }
    private val ranks by lazy { popular.withIndex().associate { (rank, id) -> ProductId(id) to rank } }

    /** The products the shop sells. DummyJSON has others, some of a real brand, which are never shown. */
    val ids: Set<ProductId> get() = entries.keys

    operator fun get(id: ProductId): Entry? = entries[id]

    /** A product's place in the shop's own order. One that has none comes last. */
    fun rankOf(id: ProductId): Int = ranks[id] ?: ranks.size

    /** Whether some words are among those a product is called by in a language. */
    fun hold(words: SearchWords, id: ProductId, language: AppLanguage): Boolean {
        val entry = entries[id] ?: return false
        return words.areIn("${entry.name.inLanguage(language)} ${entry.alsoCalled?.inLanguage(language).orEmpty()}")
    }

    /** What a review says in a language, or as it was written where it is not one of the server's own phrases. */
    fun review(comment: String, language: AppLanguage): String = reviewWords[comment]?.get(language.tag) ?: comment

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** @param text What is in `products.json`. */
        fun of(text: String): ProductTexts = json.decodeFromString(text)
    }
}
