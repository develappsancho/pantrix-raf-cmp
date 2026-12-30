package com.pantrixapp.raf.core.common.mvi

import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Outcome
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private data class Counted(
    val count: LoadState<Int, String> = LoadState.Loading,
    val followed: Int = 0,
    val returns: Int = 0
) : MviState

private sealed interface Do : MviAction {
    data class Load(val answer: suspend () -> Outcome<Int, String>, val showsLoading: Boolean = true) : Do

    data class Say(val word: String) : Do
}

private data class Said(val word: String) : MviEffect

private class CountingViewModel(private val numbers: MutableStateFlow<Int> = MutableStateFlow(0)) :
    MviViewModel<Counted, Do, Said>(Counted()) {
    val loaded = mutableListOf<Int>()

    override fun onStart() {
        observe(numbers, "numbers") { setState { copy(followed = it) } }
    }

    override fun onReturn() = setState { copy(returns = returns + 1) }

    override fun onHandleAction(action: Do) {
        when (action) {
            is Do.Load -> load("count", { copy(count = it) }, action.showsLoading, { loaded += it }, action.answer)
            is Do.Say -> setEffect(Said(action.word))
        }
    }
}

class MviViewModelTest {
    @Test
    fun `it starts as it is shown once and hears of each return`() = runViewModelTest {
        val numbers = MutableStateFlow(3)
        val viewModel = CountingViewModel(numbers)
        assertEquals(0, viewModel.state.value.followed, "nothing begins before the screen is shown")
        viewModel.appear()
        numbers.value = 5
        viewModel.appear()
        assertEquals(Counted(followed = 5, returns = 1), viewModel.state.value)
    }

    @Test
    fun `a load says it is on its way and then what came of it`() = runViewModelTest {
        val viewModel = CountingViewModel()
        val recording = viewModel.record(this)
        viewModel.onAction(Do.Load({ Outcome.Failed("away") }))
        viewModel.onAction(Do.Load({ Outcome.Success(7) }))
        assertEquals(
            listOf(LoadState.Loading, LoadState.Failed("away"), LoadState.Loading, LoadState.Loaded(7)),
            recording.states.map { it.count }
        )
        assertEquals(listOf(7), viewModel.loaded)
    }

    @Test
    fun `what was loaded stays while it is loaded again where that is asked for`() = runViewModelTest {
        val viewModel = CountingViewModel()
        viewModel.onAction(Do.Load({ Outcome.Success(7) }))
        val later = CompletableDeferred<Outcome<Int, String>>()
        viewModel.onAction(Do.Load({ later.await() }, showsLoading = false))
        assertEquals(7, viewModel.state.value.count.valueOrNull)
        later.complete(Outcome.Success(8))
        assertEquals(8, viewModel.state.value.count.valueOrNull)
    }

    @Test
    fun `a slower answer never takes the place of a newer one`() = runViewModelTest {
        val viewModel = CountingViewModel()
        val slow = CompletableDeferred<Outcome<Int, String>>()
        viewModel.onAction(Do.Load({ slow.await() }))
        assertNull(viewModel.state.value.count.valueOrNull)
        viewModel.onAction(Do.Load({ Outcome.Success(2) }))
        slow.complete(Outcome.Success(1))
        assertEquals(LoadState.Loaded(2), viewModel.state.value.count)
        assertEquals(listOf(2), viewModel.loaded)
    }

    @Test
    fun `an effect that no one reads waits for the first who does`() = runViewModelTest {
        val viewModel = CountingViewModel()
        viewModel.onAction(Do.Say("hello"))
        val recording = viewModel.record(this)
        viewModel.onAction(Do.Say("again"))
        assertEquals(listOf(Said("hello"), Said("again")), recording.effects)
    }
}
