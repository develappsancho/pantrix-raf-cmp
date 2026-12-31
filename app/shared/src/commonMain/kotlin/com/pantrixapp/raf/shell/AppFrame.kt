package com.pantrixapp.raf.shell

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.pantrixapp.raf.core.designsystem.parts.HeavyCounts
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixui.components.container.scaffold.PantrixScaffold
import com.pantrixui.components.container.scaffold.ScaffoldNavigationPlacement
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * The app's frame: the places of the shop, their bar where the window has room for it, and the pages opened in each.
 *
 * @param state What it tells of the shop: how much is in the cart, and who is in.
 * @param page Draws the page of a route.
 */
@Composable
internal fun AppFrame(
    router: Router,
    state: AppState,
    modifier: Modifier = Modifier,
    page: @Composable (Route) -> Unit
) {
    PantrixScaffold(
        navigation = { placement, insets ->
            HeavyCounts {
                when (placement) {
                    ScaffoldNavigationPlacement.Bottom -> {
                        val isOnTable = PantrixTheme.window.posture.isTabletop
                        val isHidden = router.page.run { if (isOnTable) hidesBarOnTable else hidesBottomBar }
                        if (!isHidden) AppBar(router, state.cartCount, insets)
                    }

                    ScaffoldNavigationPlacement.Start -> AppSide(router, state, insets)

                    ScaffoldNavigationPlacement.VerticalBar -> AppColumn(router, state.cartCount)
                }
            }
        },
        modifier = modifier
    ) {
        // The pages read the bars' room themselves: a picture goes behind the status bar, and a list scrolls under
        // them.
        Pages(router, page)
    }
}

@Composable
private fun Pages(router: Router, page: @Composable (Route) -> Unit) {
    // Each place keeps its pages while another one is looked at.
    val entries = Place.entries.associateWith { place -> key(place) { rememberPages(router, place, page) } }
    // As the router's trail has them.
    val under = if (router.place == Place.Discover) emptyList() else entries.getValue(Place.Discover)
    val quick = PantrixTheme.motion.normal
    val slow = PantrixTheme.motion.slow
    NavDisplay(
        entries = under + entries.getValue(router.place),
        transitionSpec = { comeOver(slow, quick) },
        popTransitionSpec = { goFromOver(slow, quick) },
        predictivePopTransitionSpec = { goFromOver(slow, quick) },
        onBack = router::back
    )
}

/** A place's pages, each with a view model and a state of its own for as long as it is open. */
@Composable
private fun rememberPages(router: Router, place: Place, page: @Composable (Route) -> Unit): List<NavEntry<Route>> {
    val routes = router[place]
    // In another language a page begins anew: what it had loaded is written in the one before. So it does as the person
    // comes from the stockroom, to see what happens as it opens.
    val language = PantrixTheme.locale.languageTag
    val entries = remember(routes, language, router.visit) {
        routes.mapIndexed { index, route ->
            NavEntry(key = route, contentKey = "$language/${router.visit}/$place/$index/$route") { page(it) }
        }
    }
    return rememberDecoratedNavEntries(
        entries = entries,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        )
    )
}

/**
 * The next page comes in from its side by an eighth of the width, as the one before it fades.
 *
 * The one before stays where it is. Compose leaves a page off its place that was sliding out as its window changed size
 * and it was called back: a folding phone that is opened while a page comes in does just that.
 */
private fun AnimatedContentTransitionScope<*>.comeOver(slow: Int, quick: Int): ContentTransform {
    val comes = slideIntoContainer(SlideDirection.Start, tween(slow)) { it / SHARE } + fadeIn(tween(quick))
    return comes togetherWith fadeOut(tween(quick))
}

/** The same the other way: the page on top goes to where it came from. */
private fun AnimatedContentTransitionScope<*>.goFromOver(slow: Int, quick: Int): ContentTransform {
    val goes = slideOutOfContainer(SlideDirection.End, tween(slow)) { it / SHARE } + fadeOut(tween(quick))
    return fadeIn(tween(quick)) togetherWith goes
}

private const val SHARE = 8
