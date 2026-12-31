package com.pantrixapp.raf.core.analytics

import com.pantrix.kmp.InteractionType
import com.pantrix.kmp.Pantrix
import com.pantrix.kmp.PantrixConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The Pantrix server what is measured goes to.
 *
 * It is no data class: one writes all it holds as it is put into words.
 *
 * @property address Where it is, as the device sees it.
 * @property key The project's SDK key.
 */
class MeasuringTarget(val address: String, val key: String)

/**
 * Measures with Pantrix's SDK. Before the first [start] the SDK is not even begun: it reads nothing, writes nothing and
 * asks no one for anything.
 *
 * @param target Tells the server, once, as it begins. Without one nothing is measured.
 */
class PantrixMeasuring internal constructor(
    private val sdk: Sdk,
    private val target: suspend () -> MeasuringTarget?
) : Measuring {
    constructor(target: suspend () -> MeasuringTarget?) : this(PantrixSdk, target)

    private val lock = Mutex()
    private var isBegun = false
    private val isOn = MutableStateFlow(false)
    private val screen = MutableStateFlow<String?>(null)

    /** Whose what is measured is, once that is told. Until then the SDK goes by whom it knew the last time. */
    private val owner = MutableStateFlow<Owner?>(null)

    /** The SDK does not tell it yet, so a page never says that the app closed by itself. */
    override val didCrashLastTime: Boolean = false

    override suspend fun start(): Unit = lock.withLock {
        if (isOn.value || !begin()) return
        // Before the first event: whoever was in as it was measured the last time may have gone since.
        owner.value?.let(::hand)
        sdk.start()
        isOn.value = true
        // The page that is looked at as the person says yes was not told of when it came.
        screen.value?.let(sdk::screen)
    }

    private suspend fun begin(): Boolean {
        if (isBegun) return true
        val server = target() ?: return false
        sdk.begin(server)
        isBegun = true
        return true
    }

    override fun stop() {
        isOn.value = false
        sdk.stop()
    }

    override fun shown(name: String) {
        if (screen.value == name) return
        screen.value = name
        if (isOn.value) sdk.screen(name)
    }

    override fun track(event: AppEvent) = Pantrix.trackEvent(event.name, event.values)

    override fun track(failure: HandledFailure) = Pantrix.trackException(failure.error(), mapOf("step" to failure.step))

    override fun track(press: Press) =
        Pantrix.trackInteraction(press.kind.type, press.values + (ELEMENT to press.element))

    override fun signedIn(customer: KnownCustomer) = belongTo(Owner(customer))

    override fun signedOut() = belongTo(Owner(customer = null))

    private fun belongTo(next: Owner) {
        owner.value = next
        if (isOn.value) hand(next)
    }

    private fun hand(owner: Owner) = sdk.belongTo(owner.customer)

    /** @property customer Null for a guest. */
    private class Owner(val customer: KnownCustomer?)

    private companion object {
        /** What the SDK's own helpers call what was pressed. */
        const val ELEMENT = "element"
    }
}

/** What the SDK is asked in an order that matters. A test hears of it there. */
internal interface Sdk {
    fun begin(server: MeasuringTarget)

    fun start()

    fun stop()

    /** @param customer Null for a guest. */
    fun belongTo(customer: KnownCustomer?)

    fun screen(name: String)
}

private object PantrixSdk : Sdk {
    override fun begin(server: MeasuringTarget) = Pantrix.init(settingsFor(server))

    override fun start() = Pantrix.start()

    override fun stop() = Pantrix.stop()

    override fun belongTo(customer: KnownCustomer?) {
        if (customer == null) Pantrix.clearUser() else Pantrix.setUser(customer.id, customer.properties)
    }

    override fun screen(name: String) = Pantrix.trackComposeScreen(name)
}

private fun settingsFor(server: MeasuringTarget) = PantrixConfig(token = server.key, url = server.address) {
    // It is begun once the person said yes, and waits for `start` all the same.
    autoStart(false)
    trackHttpBody(true)
    screenBlocklist(listOf(ScreenNames.CHECKOUT))
    redactionKeys(CardNames)
    allowInsecureConnection(isOnThisComputer(server.address))
}

/** What a card's parts are called in a request to the bank. The SDK masks passwords and keys by itself. */
private val CardNames = listOf("number", "expiry", "cvv")

/**
 * Whether an address leads to the computer the app is built on: such a one may do without HTTPS. `10.0.2.2` is that
 * computer as an Android emulator sees it.
 */
internal fun isOnThisComputer(address: String): Boolean =
    address.substringAfter("://").substringBefore('/').substringBefore(':') in
        setOf("localhost", "127.0.0.1", "10.0.2.2")

private val Press.Kind.type: InteractionType
    get() = when (this) {
        Press.Kind.Click -> InteractionType.CLICK
        Press.Kind.LongClick -> InteractionType.LONG_CLICK
        Press.Kind.Focus -> InteractionType.FOCUS
    }

private val HandledFailure.step: String
    get() = when (this) {
        HandledFailure.CardDeclined, HandledFailure.PaymentUnanswered -> "payment"
        HandledFailure.SearchFailed -> "search"
    }

/** Each has a type of its own: Pantrix Console puts those of one type together. */
private fun HandledFailure.error(): Exception = when (this) {
    HandledFailure.CardDeclined -> CardDeclinedException()
    HandledFailure.PaymentUnanswered -> PaymentUnansweredException()
    HandledFailure.SearchFailed -> SearchFailedException()
}

private class CardDeclinedException : Exception("The bank turned the card down.")

private class PaymentUnansweredException : Exception("The bank did not answer the payment.")

private class SearchFailedException : Exception("The server failed at a search.")
