package com.pantrixapp.raf.feature.search.pages.search.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class SearchSample(val label: String, val state: State) {
    Idle("Nothing typed", idle),
    FirstTime("Nothing looked for yet", idle.copy(recents = emptyList(), shelves = LoadState.Loading)),
    Typing("Typing", idle.copy(query = "p")),
    TypingNone("Typing what no product is called", idle.copy(query = "bicy")),
    Looking("Looking", asking("pan", LoadState.Loading)),
    Slow("It takes long", asking("pan", LoadState.Loading).copy(isSlow = true)),
    Found("Found", asking("pan", LoadState.Loaded(Fetched(found)))),
    Older(
        "Found in what the device kept",
        asking("pan", LoadState.Loaded(Fetched(found, Origin.Device(ShopFailure.Offline))))
    ),
    None("Nothing found", asking("bicycle", LoadState.Loaded(Fetched(emptyList())))),
    Failed("Failed", asking("pan", LoadState.Failed(ShopFailure.Server)))
}

private val idle
    get() = State(recents = listOf("pan", "table lamp", "plant pot"), shelves = LoadState.Loaded(sampleCatalog))

/** The pan first, whose name it is, and the wok that is only told of so. */
private val found get() = listOf(68, 52).map { id -> sampleCatalog.first { it.id.number == id } }

/** Something was asked for, and this is what came of it. */
private fun asking(query: String, found: LoadState<Fetched<List<Product>>, ShopFailure>) =
    idle.copy(query = query, asked = SearchWords.of(query), found = found)

internal class SearchSamples : PreviewParameterProvider<SearchSample> {
    override val values = SearchSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = SearchSample.entries[index].label
}
