package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable

/** Who is signed in, kept on the device. No one can sign in yet: that comes with its page. */
internal class LiveSessionRepository(private val store: DocumentStore) : SessionRepository {
    override val customers: Flow<Customer?> = flow {
        emit(store.read<KeptCustomer>("customer")?.let { Customer(it.id, it.name) })
    }
}

@Serializable
internal data class KeptCustomer(val id: Int, val name: String)
