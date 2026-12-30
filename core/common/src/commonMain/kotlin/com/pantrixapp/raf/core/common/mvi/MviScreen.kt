package com.pantrixapp.raf.core.common.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Connects a screen to its view model: draws [content] with the state, sends what the person does back, and hands each
 * effect to [onEffect] while the screen is shown. What [content] draws holds no state of the shop's, so that a test or
 * a preview draws it with a state of its own.
 *
 * @param viewModel What stands behind the screen.
 * @param onEffect What is done with something the screen asks for once: opening a page. Null where [MviEffects] hears
 *   of it, for a screen that asks for something while it is not shown.
 * @param content The screen, drawn from its state, with the function its actions go to.
 */
@Composable
fun <State : MviState, Action : MviAction, Effect : MviEffect> MviScreen(
    viewModel: MviViewModel<State, Action, Effect>,
    onEffect: ((Effect) -> Unit)? = {},
    content: @Composable (state: State, onAction: (Action) -> Unit) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.appear() }
    }
    if (onEffect != null) MviEffects(viewModel, onEffect)
    content(state, viewModel::onAction)
}

/**
 * Hands each effect of a view model to [onEffect] for as long as this is in the composition and the app is in front,
 * whether its screen is or not. An effect reaches one reader alone.
 */
@Composable
fun <Effect : MviEffect> MviEffects(viewModel: MviViewModel<*, *, Effect>, onEffect: (Effect) -> Unit) {
    val handleEffect by rememberUpdatedState(onEffect)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // At once, so that an effect that was taken is handled before the screen can stop.
            withContext(Dispatchers.Main.immediate) { viewModel.effects.collect { handleEffect(it) } }
        }
    }
}
