package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.AwaitedRepository
import com.pantrixapp.raf.domain.ProductId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The products someone waits for. They never leave the device. */
internal class LiveAwaitedRepository(private val store: DocumentStore) : AwaitedRepository {
    private val kept = Kept({ store.read<Set<Int>>(NAME).orEmpty() }, { store.write(NAME, it) })

    override val products: Flow<Set<ProductId>> = kept.values.map { numbers -> numbers.map(::ProductId).toSet() }

    override suspend fun add(id: ProductId): Unit = kept.change { it + id.number to Unit }

    override suspend fun remove(id: ProductId): Unit = kept.change { it - id.number to Unit }

    private companion object {
        const val NAME = "awaited"
    }
}
