package com.pantrixapp.raf.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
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

/**
 * Every product of a category at once, with what a shelf shows of it.
 *
 * @param sortBy The field they are ordered by, or null for the server's own order.
 * @param order `asc` or `desc`.
 */
internal suspend fun HttpClient.products(category: String, sortBy: String?, order: String?): ProductPageAnswer =
    get("products/category/$category") {
        wholeShelf()
        // One that is null is left out.
        parameter("sortBy", sortBy)
        parameter("order", order)
    }.body()

/** Every product the server finds some words in. */
internal suspend fun HttpClient.search(words: String): ProductPageAnswer = get("products/search") {
    parameter("q", words)
    wholeShelf()
}.body()

private fun HttpRequestBuilder.wholeShelf() {
    parameter("limit", 0)
    parameter("select", "category,price,rating,stock,images")
}

internal suspend fun HttpClient.product(id: Int): ProductAnswer = get("products/$id").body()

/** The one cart the server lets everyone write to. What it answers is not looked at: it keeps nothing. */
internal suspend fun HttpClient.tellCart(cart: CartRequest) {
    put("carts/1") {
        contentType(ContentType.Application.Json)
        setBody(cart)
    }
}

/** The bank of a sample shop. The address answers with the status it names: 200 is a yes, and 402 a no. */
internal suspend fun HttpClient.pay(status: Int, payment: PaymentRequest) {
    post("http/$status") {
        contentType(ContentType.Application.Json)
        setBody(payment)
    }
}

/** The server is told of an order, and keeps none. */
internal suspend fun HttpClient.tellOrder(order: OrderRequest) {
    post("carts/add") {
        contentType(ContentType.Application.Json)
        setBody(order)
    }
}

/** What a sample customer signs in with. The app knows no password: the server is asked as one is needed. */
internal suspend fun HttpClient.account(customer: Int): AccountAnswer = get("users/$customer") {
    parameter("select", "username,password")
}.body()

internal suspend fun HttpClient.signIn(account: SignInRequest): KeysAnswer = post("auth/login") {
    contentType(ContentType.Application.Json)
    setBody(account)
}.body()

/** Asks who a key belongs to. The answer is not looked at: a key that is over brings none. */
internal suspend fun HttpClient.askWho(key: String) {
    get("auth/me") { bearerAuth(key) }
}

internal suspend fun HttpClient.renew(key: RenewRequest): KeysAnswer = post("auth/refresh") {
    contentType(ContentType.Application.Json)
    setBody(key)
}.body()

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

/** @property userId The customer. The server wants one, and a guest buys as its first. */
@Serializable
internal data class OrderRequest(val userId: Int, val products: List<CartLineRequest>)

/**
 * What the bank is asked for.
 *
 * @property card The card that was written: one of the test cards. None for one the bank knows.
 * @property savedCard The one it knows.
 */
@Serializable
internal data class PaymentRequest(
    @Serializable(with = CentsSerializer::class) val amount: Int,
    val currency: String,
    val card: CardRequest? = null,
    val savedCard: String? = null
)

@Serializable
internal data class CardRequest(val number: String, val expiry: String, val cvv: String)

// What follows is no data class: one of those writes all it holds as it is put into words.

@Serializable
internal class AccountAnswer(val username: String, val password: String)

/** @property expiresInMins How long the sign-in holds. */
@Serializable
internal class SignInRequest(val username: String, val password: String, val expiresInMins: Int)

@Serializable
internal class RenewRequest(val refreshToken: String, val expiresInMins: Int)

/** What the server knows a sign-in by. */
@Serializable
internal class KeysAnswer(val accessToken: String, val refreshToken: String)

/** A price as the server writes it, `49.99`, read to the cent. */
internal object CentsSerializer : KSerializer<Int> {
    override val descriptor = PrimitiveSerialDescriptor("com.pantrixapp.raf.data.Cents", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Int = (decoder.decodeDouble() * CENTS_IN_DOLLAR).roundToInt()

    override fun serialize(encoder: Encoder, value: Int): Unit = encoder.encodeDouble(value / CENTS_IN_DOLLAR)

    private const val CENTS_IN_DOLLAR = 100.0
}
