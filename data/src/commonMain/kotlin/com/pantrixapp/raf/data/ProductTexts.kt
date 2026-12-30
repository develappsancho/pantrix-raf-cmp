package com.pantrixapp.raf.data

import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.ProductId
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
 * their names and words in the app's languages, the colour of their bay and the form of their picture. It is
 * `files/shared/products.json`, the same file in Raf's three projects.
 */
@Serializable
internal class ProductTexts private constructor(
    private val products: List<Entry>,
    private val reviewWords: Map<String, Words>
) {
    @Serializable
    data class Entry(
        val id: Int,
        val aspect: Float,
        val tone: Tone,
        val name: Words,
        val shortName: Words? = null,
        val summary: Words
    )

    private val entries by lazy { products.associateBy { ProductId(it.id) } }

    /** The products the shop sells. DummyJSON has others, some of a real brand, which are never shown. */
    val ids: Set<ProductId> get() = entries.keys

    operator fun get(id: ProductId): Entry? = entries[id]

    /** What a review says in a language, or as it was written where it is not one of the server's own phrases. */
    fun review(comment: String, language: AppLanguage): String = reviewWords[comment]?.get(language.tag) ?: comment

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** @param text What is in `products.json`. */
        fun of(text: String): ProductTexts = json.decodeFromString(text)
    }
}
