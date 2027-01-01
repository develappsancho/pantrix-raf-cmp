package com.pantrixapp.raf.feature.checkout.pages.checkout

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.CardDeclinedException
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.PaymentUnansweredException
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.LoadSavedCards
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.PlaceOrder
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Effect
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Step
import kotlin.time.Clock

/**
 * @param watchCart Tells what is paid for.
 * @param checkCart Gives the products in it.
 * @param addresses Tells where an order may go, and keeps new ones.
 * @param loadSavedCards Gives the cards the shop knows.
 * @param placeOrder Pays, and places the order.
 * @param events Hears of the steps.
 * @param failures Hears of a card that was turned down.
 * @param clock Says what day a card is looked at.
 */
class CheckoutViewModel(
    private val watchCart: WatchCart,
    private val checkCart: CheckCart,
    private val addresses: Addresses,
    private val loadSavedCards: LoadSavedCards,
    private val placeOrder: PlaceOrder,
    private val events: EventTracking,
    private val failures: FailureTracking,
    private val clock: Clock
) : MviViewModel<State, Action, Effect>(State()) {
    /** Whether the person has come to pay, and whether that has been counted: not before the cart is read. */
    private var hasCome = false
    private var isCounted = false
    private var isCartRead = false

    override fun onStart() {
        observe(watchCart(), "cart") { cart ->
            setState { copy(cart = cart) }
            isCartRead = true
            countComing()
            readProducts()
        }
        observe(addresses.watch(), "addresses") { book -> setState { copy(book = book) } }
        readCards()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Begin -> begin()

            Action.Back -> back()

            is Action.ChooseAddress -> launchLatest("choose") { addresses.choose(action.id) }

            Action.WriteNewAddress ->
                setState { copy(step = Step.NewAddress, address = AddressDraft(), showsAddressFaults = false) }

            is Action.SetAddress -> setState { copy(address = action.draft) }

            Action.KeepAddress -> keepAddress()

            Action.ToCard -> {
                begin()
                setState { copy(step = Step.Card) }
            }

            is Action.SetCard -> write(action.draft)

            is Action.ChooseCard ->
                setState { copy(step = Step.Card, savedCard = action.card, isOffline = false) }

            Action.WriteCard -> setState { copy(savedCard = null, isOffline = false) }

            Action.Pay -> pay()

            Action.PayOnDelivery -> place(PaymentMethod.OnDelivery)

            Action.Stay -> setState { copy(asksToLeave = false) }

            Action.Leave -> leave(Effect.Cart)

            Action.ToOrders -> leave(Effect.Orders)
        }
    }

    // The steps

    private fun begin() {
        hasCome = true
        countComing()
    }

    private fun countComing() {
        if (!hasCome || isCounted || !isCartRead) return
        val bill = currentState.bill
        if (bill.count == 0) return leaveNothingToPay()
        isCounted = true
        events.track(AppEvent.CheckoutStarted(products = bill.count, cents = bill.total.cents))
    }

    /** A browser opens the checkout by its address, and goes back to it after the order was placed. */
    private fun leaveNothingToPay() {
        if (currentState.step == Step.Address) leave(Effect.Cart)
    }

    private fun back() {
        when (currentState.step) {
            Step.NewAddress -> setState { copy(step = Step.Address) }

            Step.Card ->
                if (currentState.isCardTyped) askToLeave() else setState { copy(step = Step.Address) }

            Step.Address -> if (currentState.isCardTyped) askToLeave() else leave(Effect.Cart)

            Step.Declined, Step.Unanswered -> leave(Effect.Cart)

            // The bank has been asked: there is no way back from that.
            Step.Paying -> Unit
        }
    }

    private fun askToLeave() = setState { copy(asksToLeave = true) }

    /** Goes, and forgets what was written. */
    private fun leave(place: Effect) {
        startOver()
        setEffect(place)
    }

    private fun startOver() {
        hasCome = false
        isCounted = false
        setState { State(cart = cart, products = products, book = book, savedCards = savedCards) }
    }

    private fun keepAddress() {
        val draft = currentState.address
        if (draft.faults.isNotEmpty()) return setState { copy(showsAddressFaults = true) }
        setState { copy(step = Step.Address) }
        launchLatest("choose") { addresses.add(draft) }
    }

    private fun write(card: CardDraft) = setState {
        val faults = card.faults(clock.now())
        copy(
            card = card,
            cardFaults = faults,
            isCardTyped = isCardTyped || card != this.card,
            // A number that is whole and is none of the test cards is told at once: it may be a real one.
            showsCardFaults = showsCardFaults || CardDraft.Fault.NumberIsNoTestCard in faults
        )
    }

    // Paying

    private fun pay() {
        val saved = currentState.savedCard
        if (saved != null) return place(PaymentMethod.Saved(saved))
        val card = currentState.card
        val faults = card.faults(clock.now())
        if (faults.isEmpty()) {
            place(PaymentMethod.Card(card))
        } else {
            setState { copy(cardFaults = faults, showsCardFaults = true) }
        }
    }

    private fun place(method: PaymentMethod) {
        val state = currentState
        val address = state.book.chosen
        // The second press of an impatient finger pays nothing more.
        if (state.step == Step.Paying || state.cart.isEmpty || address == null) return
        setState { copy(step = Step.Paying, isOffline = false) }
        if (method != PaymentMethod.OnDelivery) {
            events.track(AppEvent.PaymentSubmitted(cents = state.bill.total.cents))
        }
        launchLatest("pay") {
            when (val placed = placeOrder(state.cart, address, method)) {
                is Outcome.Failed -> payingFailed(placed.failure, method)

                is Outcome.Success -> {
                    val bill = placed.value.bill
                    events.track(AppEvent.OrderCompleted(products = bill.count, cents = bill.total.cents))
                    startOver()
                    setEffect(Effect.Ordered(placed.value.id))
                }
            }
        }
    }

    private fun payingFailed(failure: PaymentFailure, method: PaymentMethod) {
        when (failure) {
            PaymentFailure.Declined -> {
                failures.track(CardDeclinedException())
                val card = (method as? PaymentMethod.Card)?.card
                setState { copy(step = Step.Declined, savedCard = null, turnedDown = card) }
                readCards()
            }

            PaymentFailure.Unanswered -> {
                failures.track(PaymentUnansweredException())
                setState { copy(step = Step.Unanswered) }
            }

            PaymentFailure.Offline -> setState { copy(step = Step.Card, isOffline = true) }
        }
    }

    // What it reads

    private fun readCards() {
        launchLatest("cards") {
            val cards = loadSavedCards()
            setState { copy(savedCards = cards) }
        }
    }

    /** The products are for the eye alone: without them the payment goes on. */
    private fun readProducts() {
        val ids = currentState.cart.lines.map { it.id }
        if (ids == currentState.products.map { it.id }) return
        launchLatest("products") {
            val answer = checkCart() as? Outcome.Success ?: return@launchLatest
            setState { copy(products = cart.lines.mapNotNull { answer.value.products[it.id] }) }
        }
    }
}
