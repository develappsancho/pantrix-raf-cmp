package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.pantrixui.components.container.surface.PantrixSurface
import com.pantrixui.components.elements.spinner.PantrixSpinner
import com.pantrixui.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * A page that is asked for again as it is pulled down from its top. Pantrix UI has no such part, so Raf builds it.
 *
 * @param isRefreshing Whether the page is on its way: the wheel turns until it is not.
 * @param onRefresh Called as a pull that was long enough is let go.
 * @param top How far under the top edge the wheel comes to rest.
 * @param content What scrolls: only what a scrolling part leaves of a pull comes here.
 */
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    top: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val reach = with(LocalDensity.current) { Reach.toPx() }
    val refresh by rememberUpdatedState(onRefresh)
    val pull = remember(reach) { Pull(reach) { refresh() } }
    val shown = remember { Animatable(0f) }
    LaunchedEffect(isRefreshing, pull.distance) {
        val rest = if (isRefreshing) reach else pull.distance
        if (pull.distance > 0f) shown.snapTo(rest) else shown.animateTo(rest)
    }
    // A mouse's wheel is no finger: it would pull, and never let go. Such a page is asked for again by the browser or
    // by coming back to it.
    val pulls = if (PantrixTheme.platform.isTouch) Modifier.nestedScroll(pull) else Modifier
    Box(modifier.clipToBounds().then(pulls)) {
        content()
        if (shown.value > 0f) {
            PantrixSurface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = top)
                    .offset { IntOffset(0, (shown.value - Wheel.toPx()).roundToInt()) }
                    .size(Wheel),
                shape = PantrixTheme.shapes.full,
                border = PantrixTheme.colors.border
            ) {
                PantrixSpinner(Modifier.align(Alignment.Center))
            }
        }
    }
}

/** How far the page is pulled, and what is left of it for the page's own scrolling. */
private class Pull(private val reach: Float, private val onRefresh: () -> Unit) : NestedScrollConnection {
    var distance by mutableFloatStateOf(0f)
        private set

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        // A finger that goes back up takes the pull back first.
        if (source != NestedScrollSource.UserInput || available.y >= 0f || distance == 0f) return Offset.Zero
        val taken = maxOf(available.y, -distance)
        distance += taken
        return Offset(0f, taken)
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
        distance = minOf(distance + available.y * WEIGHT, reach * FARTHEST)
        return Offset(0f, available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (distance >= reach) onRefresh()
        distance = 0f
        return Velocity.Zero
    }

    private companion object {
        /** A pull is heavier than a scroll. */
        const val WEIGHT = 0.5f
        const val FARTHEST = 1.5f
    }
}

private val Reach = 72.dp
private val Wheel = 40.dp
