package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ServerDraft
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.AppClosing
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.InTheDark
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.State
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomSheet
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.theme.PantrixTheme

/** Every state the stockroom is drawn in, for its previews and for the pictures its tests keep. */
internal enum class StockroomSample(val label: String, val state: State) {
    Set("Two are set", set),
    Nothing("Nothing is set", set.copy(scenarios = emptySet())),
    Guest("A guest, not measured", State()),
    OwnServer("One's own server", set.copy(host = "pantrix.example")),
    Clearing("Taking them down", set.copy(asksToClear = true)),
    SlowAnswer("Slow answer", of(Scenario.SlowAnswer)),
    ServerError("Server error", of(Scenario.ServerError)),
    ExpiredSignIn("Expired sign-in", of(Scenario.ExpiredSignIn)),
    Crash("Crash", of(Scenario.Crash)),
    NativeCrash("Native crash", of(Scenario.NativeCrash)),
    Freeze("Freeze", of(Scenario.Freeze)),
    DeclinedCard("Declined card", of(Scenario.DeclinedCard)),
    Server("A server", set.copy(page = Page.Server)),
    ServerFaults("A server, not right", wrong),
    ServerSaved("A server, saved", saved)
}

private val set
    get() = State(
        scenarios = setOf(Scenario.SlowAnswer, Scenario.Crash),
        customerId = "raf-emilys",
        isMeasured = true
    )

private fun of(scenario: Scenario) = set.copy(page = Page.One(scenario))

private val wrong: State
    get() {
        val draft = ServerDraft("http://pantrix.example", "pxu_sample01")
        return set.copy(page = Page.Server, draft = draft, faults = draft.faults)
    }

private val saved
    get() = set.copy(
        page = Page.Server,
        host = "pantrix.example",
        draft = ServerDraft("https://pantrix.example", "px_sample01"),
        isSaved = true
    )

internal class StockroomSamples : PreviewParameterProvider<StockroomSample> {
    override val values = StockroomSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = StockroomSample.entries[index].label
}

/** The stockroom as it stands over the shop: dark, over the whole of a narrow window and at the side of a wider one. */
@Composable
internal fun DrawnStockroom(
    sample: StockroomSample,
    closing: AppClosing = AppClosing.Closes,
    onAction: (Action) -> Unit = {}
) {
    val isPage = PantrixTheme.window.isNarrow
    InTheDark {
        StockroomSheet(isOpen = true, isPage, onDismiss = { onAction(Action.Close) }) {
            StockroomScreen(sample.state, onAction, closing, isAtTheSide = !isPage)
        }
    }
}
