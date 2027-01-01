package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pantrixapp.raf.core.analytics.ScreenNames
import com.pantrixapp.raf.core.analytics.ScreenTracking
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.feature.cart.pages.cart.views.CartArrangement
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutViewModel
import com.pantrixui.foundation.theme.PantrixTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Tells which page is shown, each time it is another one. */
@Composable
internal fun TellScreens(router: Router, checkout: CheckoutViewModel, screens: ScreenTracking) {
    val hasBegun by remember(checkout) { checkout.state.map { it.hasWayBack }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(initialValue = false)
    val name = router.screenName(paysBesideCart = hasBegun && CartArrangement.of(PantrixTheme.window).showsCheckout)
    LaunchedEffect(name) { screens.shown(name) }
}

/**
 * What the shown page is called in Pantrix Console. The five places have a name each: their pages are of one type, and
 * would all be called by it. In a wide window it is the page that lists, and not what stands beside it.
 *
 * @param paysBesideCart Whether the person has begun to pay in the checkout that stands beside the cart. It is the
 *   checkout then, of which nothing is told: the page says so where a card is written.
 */
internal fun Router.screenName(paysBesideCart: Boolean = false): String = when {
    showsStockroom -> ScreenNames.STOCKROOM
    paysBesideCart && page == Route.Root(Place.Cart) -> ScreenNames.CHECKOUT
    else -> page.screenName
}

private val Route.screenName: String
    get() = when (this) {
        is Route.Root -> place.screenName
        is Route.Catalog -> ScreenNames.CATALOG
        is Route.Product -> ScreenNames.PRODUCT
        is Route.Reviews -> ScreenNames.REVIEWS
        Route.Checkout -> ScreenNames.CHECKOUT
        is Route.Ordered -> ScreenNames.ORDERED
        is Route.Order -> ScreenNames.ORDER
        Route.SignIn -> ScreenNames.SIGN_IN
        Route.Cards -> ScreenNames.CARDS
        Route.Stockroom -> ScreenNames.STOCKROOM
    }

private val Place.screenName: String
    get() = when (this) {
        Place.Discover -> ScreenNames.DISCOVER
        Place.Search -> ScreenNames.SEARCH
        Place.Cart -> ScreenNames.CART
        Place.Orders -> ScreenNames.ORDERS
        Place.Account -> ScreenNames.ACCOUNT
    }
