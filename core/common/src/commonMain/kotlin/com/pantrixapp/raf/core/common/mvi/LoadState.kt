package com.pantrixapp.raf.core.common.mvi

import com.pantrixapp.raf.domain.Outcome

/**
 * Where something a screen waits for stands: on its way, here, or not to be had. A part of a screen's state that is
 * loaded is one, and starts as [Loading].
 */
sealed interface LoadState<out Value, out Failure> {
    data object Loading : LoadState<Nothing, Nothing>

    data class Loaded<out Value>(val value: Value) : LoadState<Value, Nothing>

    /** Not to be had. The screen tells the person why in its own words. */
    data class Failed<out Failure>(val failure: Failure) : LoadState<Nothing, Failure>
}

val <Value> LoadState<Value, *>.valueOrNull: Value?
    get() = (this as? LoadState.Loaded)?.value

/** What a use case ended in, as a screen waits for it. */
fun <Value, Failure> Outcome<Value, Failure>.toLoadState(): LoadState<Value, Failure> = when (this) {
    is Outcome.Success -> LoadState.Loaded(value)
    is Outcome.Failed -> LoadState.Failed(failure)
}
