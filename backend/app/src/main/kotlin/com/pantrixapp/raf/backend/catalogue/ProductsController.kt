package com.pantrixapp.raf.backend.catalogue

import com.pantrixapp.raf.backend.common.notFound
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import java.util.Locale

/** The products, named in the language that is asked for by `Accept-Language`. */
@RestController
@RequestMapping("/products")
class ProductsController(private val catalogue: Catalogue, private val mapper: JsonMapper) {
    /** The products of a category. One the shop does not have is an empty list. */
    @GetMapping("/category/{category}")
    fun category(
        @PathVariable category: String,
        asked: ListParameters,
        @RequestHeader(HttpHeaders.ACCEPT_LANGUAGE, required = false) languages: String?
    ): ResponseEntity<ProductPageAnswer> {
        val question = ListQuestion.of(asked)
        val language = languageOf(languages)
        val products = catalogue.all(language).filter { it.category == category }
        return answer(language, question.answer(products, language, mapper))
    }

    /** The products that are called by [q] in the language that is asked for. */
    @GetMapping("/search")
    fun search(
        @RequestParam(required = false) q: String?,
        asked: ListParameters,
        @RequestHeader(HttpHeaders.ACCEPT_LANGUAGE, required = false) languages: String?
    ): ResponseEntity<ProductPageAnswer> {
        val question = ListQuestion.of(asked)
        val language = languageOf(languages)
        return answer(language, question.answer(catalogue.search(q.orEmpty(), language), language, mapper))
    }

    @GetMapping("/{id}")
    fun product(
        @PathVariable id: String,
        @RequestParam(required = false) select: String?,
        @RequestHeader(HttpHeaders.ACCEPT_LANGUAGE, required = false) languages: String?
    ): ResponseEntity<ObjectNode> {
        val language = languageOf(languages)
        val product = id.toIntOrNull()?.let { catalogue.find(it, language) } ?: throw notFound("Product", id)
        return answer(language, mapper.valueToTree<ObjectNode>(product).with(ListQuestion.fieldsOf(select)))
    }

    private fun <Body : Any> answer(language: Locale, body: Body): ResponseEntity<Body> = ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_LANGUAGE, language.toLanguageTag())
        .varyBy(HttpHeaders.ACCEPT_LANGUAGE)
        .body(body)

    /** The first of the asked languages the shop speaks. A header that cannot be read asks for none. */
    private fun languageOf(header: String?): Locale {
        val asked = runCatching { Locale.LanguageRange.parse(header.orEmpty()) }.getOrDefault(emptyList())
        return Locale.lookup(asked, Catalogue.Languages) ?: Catalogue.Languages.first()
    }
}
