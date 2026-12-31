package com.pantrixapp.raf.feature.stockroom.pages.stockroom

import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.MeasuringServer
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.ServerDraft
import com.pantrixapp.raf.domain.ServerDraft.Fault
import com.pantrixapp.raf.domain.ServerRepository
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Effect
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components.guide
import com.pantrixapp.raf.feature.stockroom.stockroomWords
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StockroomViewModelTest {
    private val set = MutableStateFlow<Set<Scenario>?>(emptySet())
    private val who = MutableStateFlow<Customer?>(null)
    private val chosen = MutableStateFlow<Preferences?>(Preferences())
    private var written: MeasuringServer? = null

    private val scenarios = object : ScenarioRepository {
        override val scenarios = set

        override suspend fun set(scenario: Scenario, isOn: Boolean) =
            set.update { if (isOn) it.orEmpty() + scenario else it.orEmpty() - scenario }

        override suspend fun clear() = set.update { emptySet() }
    }
    private val session = mock<SessionRepository>(MockMode.autoUnit) { every { customers } returns who }
    private val server = object : ServerRepository {
        override suspend fun current() = written

        override suspend fun set(server: MeasuringServer?) {
            written = server
        }
    }

    private fun opened() = StockroomViewModel(
        scenarios,
        WatchCustomer(session),
        Session(session),
        mock<PreferencesRepository> { every { preferences } returns chosen },
        server
    ).apply { appear() }

    @Test
    fun `a scenario is set and taken down and is drawn as it is kept`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.Set(Scenario.SlowAnswer, isOn = true))
        viewModel.onAction(Action.Set(Scenario.Crash, isOn = true))
        assertEquals(setOf(Scenario.SlowAnswer, Scenario.Crash), viewModel.state.value.scenarios)
        viewModel.onAction(Action.Set(Scenario.SlowAnswer, isOn = false))
        assertEquals(setOf(Scenario.Crash), viewModel.state.value.scenarios)
        assertEquals(setOf(Scenario.Crash), set.value)
    }

    @Test
    fun `all of them go once the person says so`() = runViewModelTest {
        set.value = setOf(Scenario.Crash)
        val viewModel = opened()
        assertEquals(setOf(Scenario.Crash), viewModel.state.value.scenarios)
        viewModel.onAction(Action.AskToClear)
        assertTrue(viewModel.state.value.asksToClear)
        viewModel.onAction(Action.Keep)
        assertFalse(viewModel.state.value.asksToClear)
        assertEquals(setOf(Scenario.Crash), set.value)
        viewModel.onAction(Action.AskToClear)
        viewModel.onAction(Action.Clear)
        assertFalse(viewModel.state.value.asksToClear)
        assertEquals(emptySet(), viewModel.state.value.scenarios)
        verifySuspend(exactly(0)) { session.renew() }
    }

    @Test
    fun `a scenario is set before the shop is gone to and the stockroom is at its first page again`() =
        runViewModelTest {
            val viewModel = opened()
            val recording = viewModel.record(this)
            viewModel.onAction(Action.Open(Page.One(Scenario.Crash)))
            assertEquals(Page.One(Scenario.Crash), viewModel.state.value.page)
            viewModel.onAction(Action.Play(Scenario.Crash))
            assertEquals(setOf(Scenario.Crash), set.value)
            assertEquals(listOf<Effect>(Effect.Play(Scenario.Crash)), recording.effects)
            assertEquals(Page.Scenarios, viewModel.state.value.page)
        }

    @Test
    fun `it is closed from any page and begins at its first one again`() = runViewModelTest {
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Open(Page.Server))
        viewModel.onAction(Action.Close)
        assertEquals(Page.Scenarios, viewModel.state.value.page)
        viewModel.onAction(Action.CloseApp)
        assertEquals(listOf(Effect.Close, Effect.CloseApp), recording.effects)
    }

    @Test
    fun `who is in the shop gets new keys as a sign-in is shortened and as it is long again`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.Set(Scenario.Crash, isOn = true))
        verifySuspend(exactly(0)) { session.renew() }
        viewModel.onAction(Action.Set(Scenario.ExpiredSignIn, isOn = true))
        viewModel.onAction(Action.Set(Scenario.ExpiredSignIn, isOn = true))
        viewModel.onAction(Action.Play(Scenario.ExpiredSignIn))
        verifySuspend(exactly(1)) { session.renew() }
        viewModel.onAction(Action.Set(Scenario.ExpiredSignIn, isOn = false))
        viewModel.onAction(Action.Play(Scenario.ExpiredSignIn))
        viewModel.onAction(Action.Clear)
        // Down, up and down again.
        verifySuspend(exactly(3)) { session.renew() }
    }

    @Test
    fun `a renewal that takes long does not keep the shop waiting`() = runViewModelTest {
        everySuspend { session.renew() } calls { awaitCancellation() }
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Play(Scenario.ExpiredSignIn))
        assertEquals(listOf<Effect>(Effect.Play(Scenario.ExpiredSignIn)), recording.effects)
    }

    @Test
    fun `the name to look for is the customer's and a guest has none`() = runViewModelTest {
        val viewModel = opened()
        assertNull(viewModel.state.value.customerId)
        who.value = sampleCustomer
        assertEquals("raf-emilys", viewModel.state.value.customerId)
        who.value = null
        assertNull(viewModel.state.value.customerId)
        assertFalse(viewModel.state.value.isMeasured)
        chosen.value = Preferences(allowsMeasuring = true)
        assertTrue(viewModel.state.value.isMeasured)
    }

    @Test
    fun `a server is told what is wrong as it is kept and no longer once it is right`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.Open(Page.Server))
        viewModel.onAction(Action.SetDraft(ServerDraft("http://pantrix.example", "pxu_sample01")))
        assertEquals(emptySet(), viewModel.state.value.faults, "nothing is told while one writes")
        viewModel.onAction(Action.Save)
        assertEquals(setOf(Fault.AddressIsOpen, Fault.KeyIsForCI), viewModel.state.value.faults)
        assertNull(written)
        viewModel.onAction(Action.SetDraft(ServerDraft("https://pantrix.example", "pxu_sample01")))
        assertEquals(setOf(Fault.KeyIsForCI), viewModel.state.value.faults)
        viewModel.onAction(Action.SetDraft(ServerDraft("https://pantrix.example", "px_sample01")))
        viewModel.onAction(Action.Save)
        assertTrue(viewModel.state.value.isSaved)
        assertEquals("pantrix.example", viewModel.state.value.host)
        assertEquals("px_sample01", written?.key)
    }

    @Test
    fun `another look at the server finds what was kept and the demo's is one press away`() = runViewModelTest {
        written = MeasuringServer("https://pantrix.example", "px_sample01")
        val viewModel = opened()
        assertEquals("pantrix.example", viewModel.state.value.host)
        viewModel.onAction(Action.Open(Page.Server))
        assertEquals(ServerDraft("https://pantrix.example", "px_sample01"), viewModel.state.value.draft)
        assertFalse(viewModel.state.value.isSaved)
        viewModel.onAction(Action.ToDemoServer)
        assertNull(written)
        assertNull(viewModel.state.value.host)
        assertEquals(Page.Scenarios, viewModel.state.value.page)
    }

    @Test
    fun `each scenario has its page with three or four steps and one place in the console at least`() =
        Scenario.entries.forEach { scenario ->
            val guide = scenario.guide(stockroomWords.of(AppLanguage.English), "raf-sample")
            assertTrue(guide.steps.size in 3..4, scenario.name)
            assertTrue(guide.events.isNotEmpty() && guide.console.isNotEmpty(), scenario.name)
        }
}
