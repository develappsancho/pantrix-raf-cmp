package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pantrixapp.raf.core.analytics.ScreenNames
import com.pantrixapp.raf.core.analytics.ScreenTracking
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router

/** Tells which page is shown, each time it is another one. */
@Composable
internal fun TellScreens(router: Router, screens: ScreenTracking) {
    val name = router.screenName
    LaunchedEffect(name) { screens.shown(name) }
}

/**
 * What the shown page is called in Pantrix Console. The five places have a name each: their pages are of one type, and
 * would all be called by it. In a wide window it is the page that lists, and not what stands beside it.
 */
internal val Router.screenName: String
    get() = if (showsStockroom) ScreenNames.STOCKROOM else page.screenName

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
