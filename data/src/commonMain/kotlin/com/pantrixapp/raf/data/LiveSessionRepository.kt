package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.NetworkAnswer
import com.pantrixapp.raf.core.network.NetworkFailure
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * Who is signed in. The customer is kept on the device, and the keys the server gave under its lock.
 *
 * The app knows no password: a sample customer's comes from the server with the account, at the moment it is needed,
 * and is kept nowhere.
 *
 * @param store Where the customer is kept.
 * @param secrets Where the server's keys are, so that no one else reads them.
 * @param life Tells how long a sign-in holds, in minutes. It is renewed after that.
 * @param handOver Goes over to what another customer has on this device, or a guest.
 */
internal class LiveSessionRepository(
    private val server: ShopServer,
    private val store: DocumentStore,
    private val secrets: DocumentStore,
    private val samples: Once<ShopSamples>,
    private val life: suspend () -> Int,
    private val handOver: suspend (Customer?) -> Unit
) : SessionRepository {
    private val kept = Kept(
        read = { Visitor(store.read<KeptCustomer>(CUSTOMER)?.toCustomer()) },
        write = { visitor ->
            val customer = visitor.customer
            if (customer == null) store.remove(CUSTOMER) else store.write(CUSTOMER, customer.toKept())
        }
    )

    /** One comes in or goes out at a time. */
    private val door = Mutex()

    override val customers: Flow<Customer?> = kept.values.map { it.customer }

    suspend fun current(): Customer? = kept.now().customer

    override suspend fun samples(): List<Customer> = samples.get().customers()

    override suspend fun signIn(customer: Customer): Outcome<Unit, ShopFailure> = door.withLock {
        val account = when (val answer = server.ask { account(customer.id) }) {
            is NetworkAnswer.Success -> answer.answer
            is NetworkAnswer.Failed -> return Outcome.Failed(answer.failure.toShopFailure())
        }
        val request = SignInRequest(account.username, account.password, life())
        when (val answer = server.ask { signIn(request) }) {
            is NetworkAnswer.Success -> enter(customer.copy(username = account.username), answer.answer)
            is NetworkAnswer.Failed -> return Outcome.Failed(answer.failure.toShopFailure())
        }
        Outcome.Success(Unit)
    }

    override suspend fun signOut(): Unit = door.withLock { leave() }

    override suspend fun confirm(): Unit = door.withLock {
        val keys = secrets.read<Keys>(KEYS) ?: return
        val answer = server.ask { askWho(keys.access) }
        // Where the server is away, nothing is known against the sign-in.
        if (answer == NetworkAnswer.Failed(NetworkFailure.Status(UNAUTHORIZED))) renew(keys)
    }

    override suspend fun renew(): Unit = door.withLock { secrets.read<Keys>(KEYS)?.let { renew(it) } }

    private suspend fun renew(keys: Keys) {
        when (val answer = server.ask { renew(RenewRequest(keys.refresh, life())) }) {
            is NetworkAnswer.Success -> withContext(NonCancellable) { secrets.write(KEYS, answer.answer.toKeys()) }
            is NetworkAnswer.Failed -> if (answer.failure.isRefusal) leave()
        }
    }

    /** Whether the server said no, and is not only busy or away. */
    private val NetworkFailure.isRefusal: Boolean
        get() = this is NetworkFailure.Status && code in REFUSALS && !toShopFailure().isAway

    /** Whoever was let in is in with all that is theirs, also where the page that asked for it was closed. */
    private suspend fun enter(customer: Customer, keys: KeysAnswer) = withContext(NonCancellable) {
        secrets.write(KEYS, keys.toKeys())
        become(customer)
    }

    private suspend fun leave() = withContext(NonCancellable) {
        secrets.remove(KEYS)
        become(null)
    }

    /** The cart and the orders go first: who hears of the customer finds theirs. */
    private suspend fun become(customer: Customer?) {
        handOver(customer)
        kept.change { Visitor(customer) to Unit }
    }

    private data class Visitor(val customer: Customer?)

    private companion object {
        const val CUSTOMER = "customer"
        const val KEYS = "session"
        const val UNAUTHORIZED = 401
        val REFUSALS = 400..499
    }
}

/** The server's keys as the device keeps them. */
@Serializable
private class Keys(val access: String, val refresh: String)

private fun KeysAnswer.toKeys() = Keys(accessToken, refreshToken)

@Serializable
private data class KeptCustomer(
    val id: Int,
    val name: String,
    val kind: CustomerKind,
    val tone: Tone,
    val username: String?
)

private fun KeptCustomer.toCustomer() = Customer(id, name, kind.kind, tone.tone, username)

private fun Customer.toKept() = KeptCustomer(
    id,
    name,
    CustomerKind.entries.first { it.kind == kind },
    Tone.entries.first { it.tone == tone },
    username
)
