package com.pantrixapp.raf.core.analytics

/** The app's own events. */
interface EventTracking {
    fun track(event: AppEvent)
}

/** What went wrong and was dealt with: the person was told, and could go on. */
interface FailureTracking {
    fun track(failure: HandledFailure)
}

enum class HandledFailure {
    /** The bank turned a card down. */
    CardDeclined,

    /** The bank did not answer a payment. */
    PaymentUnanswered,

    /** The server answered a search with a failure of its own. */
    SearchFailed
}

/** Who what is measured belongs to. */
interface CustomerTracking {
    /** Someone has signed in. What is told from now on is theirs. */
    fun signedIn(customer: KnownCustomer)

    /** They have gone. What is told from now on is no one's. */
    fun signedOut()
}

/**
 * What is told of a customer: never a name.
 *
 * @property id The one to look for in Pantrix Console: `raf-emilys`.
 * @property properties What tells customers apart there: how they buy, and the language of the app.
 */
data class KnownCustomer(val id: String, val properties: Map<String, String>) {
    /** @param username What the shop's server calls the customer. */
    constructor(username: String, kind: String, language: String) :
        this(idOf(username), mapOf("kind" to kind, "language" to language))

    companion object {
        /** The name a customer is found by in Pantrix Console, out of the one the shop's server has for them. */
        fun idOf(username: String): String = "raf-$username"
    }
}

/** Whether the app ended by itself the last time it ran. */
interface CrashReporting {
    val didCrashLastTime: Boolean
}

/** What the person allowed to be measured. Nothing is before they said yes. */
interface ConsentKeeping {
    fun start()

    fun stop()
}

/**
 * A result worth counting. A press is not among them: Pantrix UI tells of every press by itself.
 *
 * @property name The event's name in Pantrix Console, the same in Raf's three projects.
 */
sealed class AppEvent(val name: String) {
    data class ProductViewed(val id: Int) : AppEvent("product_viewed")

    data class AddedToCart(val id: Int, val quantity: Int) : AppEvent("add_to_cart")

    data class CheckoutStarted(val products: Int, val cents: Int) : AppEvent("checkout_started")

    /** The payment was sent. Of the card nothing is told. */
    data class PaymentSubmitted(val cents: Int) : AppEvent("payment_submitted")

    data class OrderCompleted(val products: Int, val cents: Int) : AppEvent("order_completed")
}

/** Measures nothing. It stands in until Pantrix's SDK is added, and in tests and previews. */
object NoMeasuring : EventTracking, FailureTracking, CustomerTracking, CrashReporting, ConsentKeeping {
    override val didCrashLastTime: Boolean = false

    override fun track(event: AppEvent) = Unit

    override fun track(failure: HandledFailure) = Unit

    override fun signedIn(customer: KnownCustomer) = Unit

    override fun signedOut() = Unit

    override fun start() = Unit

    override fun stop() = Unit
}
