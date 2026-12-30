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

    /** What each product is called by, small: its name, and the other words someone may look for it by. */
    private val called: Map<Locale, Map<Int, String>>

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
        called = Languages.associateWith { language ->
            names.mapValues { (_, named) ->
                listOfNotNull(named.name[language.language], named.alsoCalled?.get(language.language))
                    .joinToString(" ")
                    .lowercase(language)
            }
        }
    }

    /** Every product, by its number. */
    fun all(language: Locale): List<ProductAnswer> = products[language] ?: products.getValue(Locale.ENGLISH)

    fun find(id: Int, language: Locale): ProductAnswer? = all(language).firstOrNull { it.id == id }

    /**
     * The products that are called by some words, wherever in a name they stand. For no words it is every product, as
     * DummyJSON has it.
     */
    fun search(words: String, language: Locale): List<ProductAnswer> {
        val asked = words.trim().lowercase(language)
        val names = called[language] ?: called.getValue(Locale.ENGLISH)
        return all(language).filter { asked in names.getValue(it.id) }
    }

    private fun open(name: String) = ClassPathResource(name).inputStream

    private data class Names(val products: List<Named>)

    private data class Named(
        val id: Int,
        val name: Map<String, String>,
        val alsoCalled: Map<String, String>?,
        val summary: Map<String, String>
    )

    companion object {
        /** The languages the shop speaks. Whoever asks for another one is answered in the first. */
        val Languages: List<Locale> = listOf("en", "tr", "ar").map(Locale::forLanguageTag)
    }
}
