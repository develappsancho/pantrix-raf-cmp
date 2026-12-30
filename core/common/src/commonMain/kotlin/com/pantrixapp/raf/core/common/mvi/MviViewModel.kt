package com.pantrixapp.raf.core.common.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pantrixapp.raf.domain.Outcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * What stands behind a screen in the MVI way: the screen draws [state], tells what happened through [onAction], and
 * does each of [effects] once. [MviScreen] connects the two.
 *
 * A view model says what its screen begins with in [onStart] and what each action does in [onHandleAction]. The rest is
 * here for it to call: [setState], [setEffect], [load], [observe] and [launchLatest]. What it has started is cancelled
 * as the page is closed.
 *
 * Its constructor starts nothing, so that a test or a preview makes one with nothing going on.
 *
 * @param initialState What the screen is drawn with before anything has happened.
 */
abstract class MviViewModel<State : MviState, Action : MviAction, Effect : MviEffect>(
    initialState: State
) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)
    private val sentEffects = Channel<Effect>(Channel.BUFFERED)
    private var isStarted = false

    /** The work of [launchLatest] by its key. It is read and written on the main thread alone. */
    private val latest = mutableMapOf<Any, Job>()

    val state: StateFlow<State> = mutableState.asStateFlow()

    /**
     * What the screen does once: each effect reaches one reader, in the order it was sent. One that is sent while no
     * screen reads, as while the app is behind another, waits for the next.
     */
    val effects: Flow<Effect> = sentEffects.receiveAsFlow()

    protected val currentState: State get() = mutableState.value

    /** Says that the screen is shown, the first time or again. */
    fun appear() {
        if (isStarted) {
            onReturn()
        } else {
            isStarted = true
            onStart()
        }
    }

    fun onAction(action: Action) = onHandleAction(action)

    /** What the screen begins with: what it loads, and what it follows. It runs once. */
    protected open fun onStart() = Unit

    /** What is done as the person comes back to the screen. */
    protected open fun onReturn() = Unit

    /** What an action does: a new state, an effect, or work that ends in one of them. */
    protected abstract fun onHandleAction(action: Action)

    protected fun setState(reduce: State.() -> State) = mutableState.update(reduce)

    protected fun setEffect(effect: Effect) {
        viewModelScope.launch { sentEffects.send(effect) }
    }

    /**
     * Runs [work] in place of the work started before with the same key, which is cancelled: the latest search, the
     * latest refresh. Work with another key goes on.
     */
    protected fun launchLatest(key: Any, work: suspend CoroutineScope.() -> Unit): Job {
        latest.remove(key)?.cancel()
        // It begins once it is in the map: work that ends at once would otherwise leave before it was put there, and
        // stay.
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val self = coroutineContext[Job]
            try {
                work()
            } finally {
                if (latest[key] === self) latest.remove(key)
            }
        }
        latest[key] = job
        job.start()
        return job
    }

    /**
     * Loads a part of the state: puts [LoadState.Loading] into it, runs [work], and puts what it answered. A load with
     * the same key started before is cancelled, so that a slower answer never takes the place of a newer one.
     *
     * @param key What this load is of: the part of the state it fills.
     * @param into The state with that part in it.
     * @param showsLoading Whether the part goes back to loading. Where it does not, what was loaded before stays on the
     *   screen while the new answer is on its way.
     * @param onLoaded What is done once it is there.
     * @param work What is loaded: a use case's answer.
     */
    protected fun <Value, Failure> load(
        key: Any,
        into: State.(LoadState<Value, Failure>) -> State,
        showsLoading: Boolean = true,
        onLoaded: (Value) -> Unit = {},
        work: suspend () -> Outcome<Value, Failure>
    ): Job {
        // At once, and not as the work begins: a press is seen where it was made.
        if (showsLoading) setState { into(LoadState.Loading) }
        return launchLatest(key) {
            val outcome = work()
            setState { into(outcome.toLoadState()) }
            if (outcome is Outcome.Success) onLoaded(outcome.value)
        }
    }

    /** Follows a flow until it ends, or the page is closed. Following it again takes the place of the first time. */
    protected fun <Value> observe(flow: Flow<Value>, key: Any, onEach: (Value) -> Unit): Job =
        launchLatest("observe" to key) { flow.collect { onEach(it) } }
}
