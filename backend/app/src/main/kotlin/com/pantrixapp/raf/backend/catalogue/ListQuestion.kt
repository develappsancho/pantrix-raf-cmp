package com.pantrixapp.raf.backend.catalogue

import com.pantrixapp.raf.backend.common.Refusal
import org.springframework.http.HttpStatus
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import java.text.Collator
import java.util.Locale

/**
 * How a list is asked for.
 *
 * @property limit How many are answered at the most, or null for all of them.
 * @property sortBy The field the list is ordered by, or null for the products' own order.
 * @property fields What is answered of each product, or null for everything. Its number always is.
 */
data class ListQuestion(
    val skip: Int = 0,
    val limit: Int? = DEFAULT_LIMIT,
    val sortBy: String? = null,
    val isDescending: Boolean = false,
    val fields: Set<String>? = null
) {
    fun answer(products: List<ProductAnswer>, language: Locale, mapper: JsonMapper): ProductPageAnswer {
        val nodes = products.map { mapper.valueToTree<ObjectNode>(it) }
        val page = ordered(nodes, language).drop(skip).take(limit ?: nodes.size)
        return ProductPageAnswer(page.map { it.with(fields) }, total = nodes.size, skip = skip, limit = page.size)
    }

    private fun ordered(nodes: List<ObjectNode>, language: Locale): List<ObjectNode> {
        // A field no product has orders nothing.
        val field = sortBy?.takeIf { name -> nodes.all { it.path(name).isValueNode } } ?: return nodes
        val words = Collator.getInstance(language)
        val order = Comparator<JsonNode> { one, other ->
            if (one.isNumber) {
                one.decimalValue().compareTo(other.decimalValue())
            } else {
                words.compare(one.asString(), other.asString())
            }
        }
        return nodes.sortedWith(compareBy(if (isDescending) order.reversed() else order) { it.path(field) })
    }

    companion object {
        private const val DEFAULT_LIMIT = 30

        /** Reads the question as DummyJSON takes it. What it refuses is refused in its words. */
        fun of(asked: ListParameters): ListQuestion = with(asked) {
            if (order != null && order !in setOf("asc", "desc")) {
                throw Refusal(HttpStatus.BAD_REQUEST, "Invalid 'order' - should be either 'asc' or 'desc'")
            }
            return ListQuestion(
                skip = number("skip", skip) ?: 0,
                limit = if (limit == null) DEFAULT_LIMIT else number("limit", limit)?.takeIf { it > 0 },
                sortBy = sortBy,
                isDescending = order == "desc",
                fields = fieldsOf(select)
            )
        }

        fun fieldsOf(select: String?): Set<String>? =
            select?.split(',')?.map(String::trim)?.filter(String::isNotEmpty)?.toSet()?.takeIf { it.isNotEmpty() }

        private fun number(name: String, text: String?): Int? {
            if (text == null) return null
            return text.toIntOrNull()?.takeIf { it >= 0 }
                ?: throw Refusal(HttpStatus.BAD_REQUEST, "Invalid '$name' - should be a positive number")
        }
    }
}

/** What stands behind the `?` of a list's address, as it was written there. */
data class ListParameters(
    val limit: String? = null,
    val skip: String? = null,
    val sortBy: String? = null,
    val order: String? = null,
    val select: String? = null
)

/** The product with some of its fields alone. */
fun ObjectNode.with(fields: Set<String>?): ObjectNode = if (fields == null) this else retain(fields + "id")
