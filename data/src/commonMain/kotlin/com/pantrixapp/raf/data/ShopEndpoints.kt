package com.pantrixapp.raf.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlin.math.roundToInt
import kotlin.time.Instant

// The server's addresses, and what each answers. They are DummyJSON's, which Raf's own server answers at as well. The
// server has models of its own: the two share no code, and a test of each holds it to DummyJSON's answers.

/** Every product of a category at once, with what a shelf shows of it. */
internal suspend fun HttpClient.products(category: String): ProductPageAnswer = get("products/category/$category") {
    parameter("limit", 0)
    parameter("select", "category,price,rating,stock,images")
}.body()

internal suspend fun HttpClient.product(id: Int): ProductAnswer = get("products/$id").body()

/** The one cart the server lets everyone write to. What it answers is not looked at: it keeps nothing. */
internal suspend fun HttpClient.tellCart(cart: CartRequest) {
    put("carts/1") {
        contentType(ContentType.Application.Json)
        setBody(cart)
    }
}

@Serializable
internal data class ProductPageAnswer(val products: List<ProductAnswer>)

/** A product as the server writes it. The device keeps it as it came: another language then needs no other copy. */
@Serializable
internal data class ProductAnswer(
    val id: Int,
    val category: String,
    @Serializable(with = CentsSerializer::class) val price: Int,
    val rating: Double,
    val stock: Int,
    val images: List<String>,
    // What follows comes with a product asked for by itself, and not with a list.
    val weight: Double? = null,
    val dimensions: DimensionsAnswer? = null,
    val warrantyInformation: String? = null,
    val returnPolicy: String? = null,
    val reviews: List<ReviewAnswer> = emptyList()
)

@Serializable
internal data class DimensionsAnswer(val width: Double, val height: Double, val depth: Double)

@Serializable
internal data class ReviewAnswer(val rating: Int, val comment: String, val date: Instant, val reviewerName: String)

/** @property merge Whether the lines are added to those the server has. They take their place. */
@Serializable
internal data class CartRequest(val merge: Boolean, val products: List<CartLineRequest>)

@Serializable
internal data class CartLineRequest(val id: Int, val quantity: Int)

/** A price as the server writes it, `49.99`, read to the cent. */
internal object CentsSerializer : KSerializer<Int> {
    override val descriptor = PrimitiveSerialDescriptor("com.pantrixapp.raf.data.Cents", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Int = (decoder.decodeDouble() * CENTS_IN_DOLLAR).roundToInt()

    override fun serialize(encoder: Encoder, value: Int): Unit = encoder.encodeDouble(value / CENTS_IN_DOLLAR)

    private const val CENTS_IN_DOLLAR = 100.0
}
