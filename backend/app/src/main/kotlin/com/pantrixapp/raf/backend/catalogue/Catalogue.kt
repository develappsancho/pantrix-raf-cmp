package com.pantrixapp.raf.backend.catalogue

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue
import java.util.Locale

/**
 * The shop's 35 products, in each of its languages. They are read once, as the server begins.
 *
 * `catalogue.json` is what DummyJSON says of them, and `shared/products.json` what the shop calls them: the file Raf's
 * apps have too, copied here, since the server shares nothing with the app.
 */
@Component
class Catalogue(mapper: JsonMapper) {
    private val products: Map<Locale, List<ProductAnswer>>

    init {
        val all = mapper.readValue<List<ProductAnswer>>(open("catalogue.json"))
        val names = mapper.readValue<Names>(open("shared/products.json")).products.associateBy { it.id }
        products = Languages.associateWith { language ->
            all.map { product ->
                val named = checkNotNull(names[product.id]) { "The shop has no name for the product ${product.id}" }
                product.copy(
                    title = named.name.getValue(language.language),
                    description = named.summary.getValue(language.language)
                )
            }
        }
    }

    /** Every product, by its number. */
    fun all(language: Locale): List<ProductAnswer> = products[language] ?: products.getValue(Locale.ENGLISH)

    fun find(id: Int, language: Locale): ProductAnswer? = all(language).firstOrNull { it.id == id }

    private fun open(name: String) = ClassPathResource(name).inputStream

    private data class Names(val products: List<Named>)

    private data class Named(val id: Int, val name: Map<String, String>, val summary: Map<String, String>)

    companion object {
        /** The languages the shop speaks. Whoever asks for another one is answered in the first. */
        val Languages: List<Locale> = listOf("en", "tr", "ar").map(Locale::forLanguageTag)
    }
}
