package com.pantrixapp.raf.core.analytics

/** The app's own events. */
interface EventTracking {
    fun track(event: AppEvent)
}

/** What went wrong and was dealt with: the person was told, and could go on. */
interface FailureTracking {
    fun track(failure: HandledFailure)
}

/**
 * It is made where it happens, and told of at once: Pantrix Console shows the line it was made on. Each has a type of
 * its own, and those of one type stand together there.
 *
 * @property step What the person was doing.
 */
sealed class HandledFailure(message: String, val step: String) : Exception(message)

/** The bank turned a card down. */
class CardDeclinedException : HandledFailure("The bank turned the card down.", step = "payment")

/** The bank did not answer a payment. */
class PaymentUnansweredException : HandledFailure("The bank did not answer the payment.", step = "payment")

/** The server answered a search with a failure of its own. */
class SearchFailedException : HandledFailure("The server failed at a search.", step = "search")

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
    /** Begins to measure, and returns once it does. Begun already, it goes on. */
    suspend fun start()

    fun stop()
}

/** Which page is shown. */
interface ScreenTracking {
    /** @param name The page's name in Pantrix Console, the same in Raf's three projects. */
    fun shown(name: String)
}

/** What was pressed, and what took the keyboard. Pantrix UI tells of every press by itself. */
interface PressTracking {
    fun track(press: Press)
}

/**
 * @property element The automation tag of what was pressed.
 * @property values What else is known of it. Nothing a person wrote is among it.
 */
data class Press(val kind: Kind, val element: String, val values: Map<String, String> = emptyMap()) {
    enum class Kind { Click, LongClick, Focus }
}

/** Everything that is measured of the app. */
interface Measuring :
    EventTracking,
    FailureTracking,
    CustomerTracking,
    CrashReporting,
    ConsentKeeping,
    ScreenTracking,
    PressTracking

/**
 * A result worth counting. A press is not among them: Pantrix UI tells of every press by itself.
 *
 * @property name The event's name in Pantrix Console, the same in Raf's three projects.
 * @property values What is told with it, by names that are the same there too. An amount is in cents.
 */
sealed class AppEvent(val name: String, val values: Map<String, Int>) {
    data class ProductViewed(val id: Int) : AppEvent("product_viewed", mapOf("product_id" to id))

    data class AddedToCart(val id: Int, val quantity: Int) :
        AppEvent("add_to_cart", mapOf("product_id" to id, "quantity" to quantity))

    data class CheckoutStarted(val products: Int, val cents: Int) :
        AppEvent("checkout_started", mapOf("products" to products, "total_cents" to cents))

    /** The payment was sent. Of the card nothing is told. */
    data class PaymentSubmitted(val cents: Int) : AppEvent("payment_submitted", mapOf("total_cents" to cents))

    data class OrderCompleted(val products: Int, val cents: Int) :
        AppEvent("order_completed", mapOf("products" to products, "total_cents" to cents))
}

/** Measures nothing: where Pantrix's SDK does not measure yet, the desktop and the web, and in tests and previews. */
object NoMeasuring : Measuring {
    override val didCrashLastTime: Boolean = false

    override fun track(event: AppEvent) = Unit

    override fun track(failure: HandledFailure) = Unit

    override fun track(press: Press) = Unit

    override fun shown(name: String) = Unit

    override fun signedIn(customer: KnownCustomer) = Unit

    override fun signedOut() = Unit

    override suspend fun start() = Unit

    override fun stop() = Unit
}
