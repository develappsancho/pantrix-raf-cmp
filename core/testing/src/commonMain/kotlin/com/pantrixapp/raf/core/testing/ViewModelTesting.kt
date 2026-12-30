package com.pantrixapp.raf.core.testing

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/**
 * Runs a view model's test with the test's own dispatcher as the main one. What an action starts has run by the time
 * `onAction` returns, unless it waits for something.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun runViewModelTest(block: suspend TestScope.() -> Unit): TestResult {
    val dispatcher = UnconfinedTestDispatcher()
    Dispatchers.setMain(dispatcher)
    // In a browser the test has not run yet as this returns: the main dispatcher is given back at its own end.
    return runTest(dispatcher) {
        try {
            block()
        } finally {
            // What still waits, such as a word that goes by itself, comes to its end while there is a main dispatcher.
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }
}

/** What a view model did while a test ran: every state it drew, the first one first, and every effect it sent. */
class Recording<State, Effect> internal constructor() {
    private val drawn = mutableListOf<State>()
    private val sent = mutableListOf<Effect>()

    val states: List<State> get() = drawn.toList()
    val effects: List<Effect> get() = sent.toList()

    internal fun draw(state: State) {
        drawn += state
    }

    internal fun send(effect: Effect) {
        sent += effect
    }
}

/** Keeps the states and the effects of a view model for as long as the test runs, as a screen would read them. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <State : MviState, Action : MviAction, Effect : MviEffect> MviViewModel<State, Action, Effect>.record(
    scope: TestScope
): Recording<State, Effect> {
    val recording = Recording<State, Effect>()
    val dispatcher = UnconfinedTestDispatcher(scope.testScheduler)
    scope.backgroundScope.launch(dispatcher) { state.collect(recording::draw) }
    scope.backgroundScope.launch(dispatcher) { effects.collect(recording::send) }
    return recording
}
