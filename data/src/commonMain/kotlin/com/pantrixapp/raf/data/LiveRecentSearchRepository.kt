package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.RecentSearchRepository
import com.pantrixapp.raf.domain.SearchWords
import kotlinx.coroutines.flow.Flow

/** The last few things that were looked for. They never leave the device. */
internal class LiveRecentSearchRepository(private val store: DocumentStore) : RecentSearchRepository {
    private val kept = Kept({ store.read<List<String>>(NAME).orEmpty() }, { store.write(NAME, it) })

    override val searches: Flow<List<String>> = kept.values

    override suspend fun add(words: SearchWords): Unit = kept.change { before ->
        (listOf(words.text) + before.filter { SearchWords.of(it) != words }).take(MOST) to Unit
    }

    override suspend fun clear(): Unit = kept.change { emptyList<String>() to Unit }

    private companion object {
        const val NAME = "searches"
        const val MOST = 5
    }
}
