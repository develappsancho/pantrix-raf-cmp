package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * The shop's sample addresses, those a person has written, and the chosen one. They never leave the device.
 *
 * The samples are not kept: another language writes them in its own words.
 */
internal class LiveAddressRepository(
    private val samples: Once<ShopSamples>,
    private val store: DocumentStore,
    private val language: () -> AppLanguage
) : AddressRepository {
    private val kept = Kept({ store.read<KeptAddresses>(NAME) ?: KeptAddresses() }, { store.write(NAME, it) })

    override val books: Flow<AddressBook> = kept.values.map(::bookOf).flowOn(Dispatchers.Default)

    override suspend fun choose(id: String): Unit = kept.change { it.copy(chosen = id) to Unit }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun add(draft: AddressDraft) {
        val address = draft.toAddress(Uuid.random().toString())
        kept.change { KeptAddresses(it.added + address.toKept(), chosen = address.id) to Unit }
    }

    private suspend fun bookOf(kept: KeptAddresses): AddressBook {
        val addresses = samples.get().addresses(language()) + kept.added.map { it.toAddress() }
        return AddressBook(addresses, addresses.firstOrNull { it.id == kept.chosen } ?: addresses.firstOrNull())
    }

    private companion object {
        const val NAME = "addresses"
    }
}

@Serializable
internal data class KeptAddresses(val added: List<KeptAddress> = emptyList(), val chosen: String? = null)
