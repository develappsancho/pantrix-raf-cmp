package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.NetworkAnswer
import com.pantrixapp.raf.core.network.NetworkFailure
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.CardExpiry
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.domain.TestCard
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/**
 * The bank of a sample shop: an address that says yes, and one that says no.
 *
 * What is sent of a card is a test card's: [CardDraft.faults] lets no other number get here. What is kept of one is its
 * last four digits and its month.
 */
internal class LivePaymentRepository(
    private val server: ShopServer,
    private val store: DocumentStore,
    private val samples: Once<ShopSamples>
) : PaymentRepository {
    private val kept = Kept(
        read = { store.read<List<KeptCard>>(NAME)?.map { it.toCard() } ?: samples.get().cards() },
        write = { cards -> store.write(NAME, cards.map { it.toKept() }) }
    )

    override val cards: Flow<List<SavedCard>> = kept.values

    override suspend fun savedCards(): List<SavedCard> = kept.now()

    override suspend fun keep(card: CardDraft) {
        val saved = card.toSavedCard(BayTone.Sky) ?: return
        kept.change { known -> (known.filter { it.id != saved.id } + saved) to Unit }
    }

    override suspend fun forget(id: String) = kept.change { known -> known.filter { it.id != id } to Unit }

    override suspend fun pay(amount: Money, method: PaymentMethod): Outcome<Unit, PaymentFailure> {
        val status = if (method.isTurnedDown) DECLINED else ACCEPTED
        return when (val answer = server.ask { pay(status, requestOf(amount, method)) }) {
            is NetworkAnswer.Success -> {
                mark(method, wasDeclined = false)
                Outcome.Success(Unit)
            }

            is NetworkAnswer.Failed -> Outcome.Failed(
                when (answer.failure) {
                    NetworkFailure.Status(DECLINED) -> {
                        mark(method, wasDeclined = true)
                        PaymentFailure.Declined
                    }

                    NetworkFailure.Offline -> PaymentFailure.Offline

                    // Anything else came after the request had gone: the bank may have taken the money and may not.
                    else -> PaymentFailure.Unanswered
                }
            )
        }
    }

    private val PaymentMethod.isTurnedDown: Boolean
        get() = this is PaymentMethod.Card && card.number == TestCard.DECLINED

    /** Keeps a card that was turned down among those the shop knows, marked. One that is good loses its mark. */
    private suspend fun mark(method: PaymentMethod, wasDeclined: Boolean) {
        val card = when (method) {
            is PaymentMethod.Card -> method.card.toSavedCard(BayTone.Lilac)
            is PaymentMethod.Saved -> method.card
            PaymentMethod.OnDelivery -> null
        } ?: return
        kept.change { known ->
            val isKnown = known.any { it.id == card.id }
            val next = when {
                isKnown -> known.map { if (it.id == card.id) it.copy(wasDeclined = wasDeclined) else it }
                wasDeclined -> known + card.copy(wasDeclined = true)
                else -> known
            }
            next to Unit
        }
    }

    companion object {
        private const val NAME = "cards"

        /** The statuses the bank's two addresses answer with: a yes, and a no. */
        const val ACCEPTED = 200
        const val DECLINED = 402
    }
}

private fun requestOf(amount: Money, method: PaymentMethod) = PaymentRequest(
    amount = amount.cents,
    currency = "USD",
    card = (method as? PaymentMethod.Card)?.card?.run { CardRequest(number, expiry, cvv = code) },
    savedCard = (method as? PaymentMethod.Saved)?.card?.id
)

/** What is kept of a card that was written, or null where its month is none. */
private fun CardDraft.toSavedCard(tone: BayTone): SavedCard? =
    CardExpiry.of(expiry)?.let { SavedCard(id = lastFour, lastFour, it, tone) }

/** A card as the device keeps it. */
@Serializable
internal data class KeptCard(
    val id: String,
    val lastFour: String,
    val month: Int,
    val year: Int,
    val tone: Tone,
    val wasDeclined: Boolean
)

private fun KeptCard.toCard() = SavedCard(id, lastFour, CardExpiry(month, year), tone.tone, wasDeclined)

private fun SavedCard.toKept() =
    KeptCard(id, lastFour, expiry.month, expiry.year, Tone.entries.first { it.tone == tone }, wasDeclined)
