package com.pantrixapp.raf.feature.checkout.pages.checkout

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.domain.TestCard

/** From the address to the bank's answer. One page, whose steps share what was written in them. */
object CheckoutContract {
    /**
     * @property products What is in the cart, in its order, as far as it is known.
     * @property address The address that is written.
     * @property showsAddressFaults Whether what is wrong with it is told: once the person has tried to keep it.
     * @property card The card that is written. It comes with a test card.
     * @property showsCardFaults Whether what is wrong with it is told: once the person has tried to pay with it.
     * @property isCardTyped Whether the person has written in the card's fields, so that there is something to lose.
     * @property turnedDown The written card the bank said no to, as it was then.
     * @property savedCard The saved card that is paid with, or null for the one that is written.
     * @property isOffline Whether the last payment did not leave the device.
     */
    data class State(
        val step: Step = Step.Address,
        val cart: Cart = Cart(),
        val products: List<Product> = emptyList(),
        val book: AddressBook = AddressBook(),
        val address: AddressDraft = AddressDraft(),
        val showsAddressFaults: Boolean = false,
        val card: CardDraft = TestCard.Ready,
        val cardFaults: Set<CardDraft.Fault> = emptySet(),
        val showsCardFaults: Boolean = false,
        val isCardTyped: Boolean = false,
        val turnedDown: CardDraft? = null,
        val savedCards: List<SavedCard> = emptyList(),
        val savedCard: SavedCard? = null,
        val isOffline: Boolean = false,
        val asksToLeave: Boolean = false
    ) : MviState {
        val bill: Bill get() = Bill(cart)

        /** What is wrong with the address, as far as it is told. */
        val toldAddressFaults: Set<AddressDraft.Part> get() = if (showsAddressFaults) address.faults else emptySet()

        /** What is wrong with the card, as far as it is told. */
        val toldCardFaults: Set<CardDraft.Fault> get() = if (showsCardFaults) cardFaults else emptySet()

        /** A saved card the bank has not turned down. */
        val offeredCard: SavedCard? get() = savedCards.firstOrNull { !it.wasDeclined }

        /** Whether going back leads to an earlier step or to a question, and not out of the page. */
        val hasWayBack: Boolean get() = step != Step.Address || isCardTyped
    }

    enum class Step {
        Address,
        NewAddress,
        Card,

        /** The bank is asked. */
        Paying,

        /** The bank said no. */
        Declined,

        /** The bank did not say. */
        Unanswered
    }

    sealed interface Action : MviAction {
        /** The person has come to pay. */
        data object Begin : Action

        data object Back : Action

        data class ChooseAddress(val id: String) : Action

        data object WriteNewAddress : Action

        data class SetAddress(val draft: AddressDraft) : Action

        data object KeepAddress : Action

        data object ToCard : Action

        data class SetCard(val draft: CardDraft) : Action

        data class ChooseCard(val card: SavedCard) : Action

        /** Pays with another card than the saved ones. */
        data object WriteCard : Action

        data object Pay : Action

        data object PayOnDelivery : Action

        data object Stay : Action

        data object Leave : Action

        data object ToOrders : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        /** @property id The number of the order that was placed. */
        data class Ordered(val id: String) : Effect

        /** To what was bought before, to see whether a payment went through. */
        data object Orders : Effect

        /** Back to the cart. */
        data object Cart : Effect
    }
}
