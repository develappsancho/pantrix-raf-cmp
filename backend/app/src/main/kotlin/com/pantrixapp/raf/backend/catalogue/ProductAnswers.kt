package com.pantrixapp.raf.backend.catalogue

import tools.jackson.databind.node.ObjectNode
import java.math.BigDecimal

/** A product as DummyJSON writes it. Its numbers are kept as they are written: `49.99`, `4`. */
data class ProductAnswer(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: BigDecimal,
    val discountPercentage: BigDecimal,
    val rating: BigDecimal,
    val stock: Int,
    val tags: List<String>,
    val sku: String,
    val weight: BigDecimal,
    val dimensions: DimensionsAnswer,
    val warrantyInformation: String,
    val shippingInformation: String,
    val availabilityStatus: String,
    val reviews: List<ReviewAnswer>,
    val returnPolicy: String,
    val minimumOrderQuantity: Int,
    val meta: MetaAnswer,
    val images: List<String>,
    val thumbnail: String
)

data class DimensionsAnswer(val width: BigDecimal, val height: BigDecimal, val depth: BigDecimal)

/** Someone's words about a product, as they were written: the app has them in its languages. */
data class ReviewAnswer(
    val rating: Int,
    val comment: String,
    val date: String,
    val reviewerName: String,
    val reviewerEmail: String
)

data class MetaAnswer(val createdAt: String, val updatedAt: String, val barcode: String, val qrCode: String)

/**
 * Some of a list's products.
 *
 * @property products Each with the fields that were asked for, or with all of them.
 * @property total How many there are in the whole list.
 * @property skip How many come before these.
 * @property limit How many these are.
 */
data class ProductPageAnswer(val products: List<ObjectNode>, val total: Int, val skip: Int, val limit: Int)
