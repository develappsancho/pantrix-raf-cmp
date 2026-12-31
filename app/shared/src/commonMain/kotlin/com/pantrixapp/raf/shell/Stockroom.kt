package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.designsystem.parts.StockroomAlert
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.feature.cart.pages.cart.views.CartArrangement
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomLayer
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomViewModel
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * The stockroom over the shop, wherever the person is.
 *
 * @param viewModel What stands behind it. It is kept over every page, as the stockroom is.
 * @param closing How the app closes itself.
 */
@Composable
internal fun Stockroom(router: Router, state: AppState, viewModel: StockroomViewModel, closing: Closing) {
    val hasCheckoutPage = !CartArrangement.of(PantrixTheme.window).showsCheckout
    StockroomLayer(
        viewModel,
        isOpen = router.showsStockroom,
        closing = closing.told,
        onClose = router::closeStockroom,
        onPlay = { router.play(it, opensCheckout = hasCheckoutPage && state.cartCount > 0 && state.customer != null) },
        onCloseApp = {
            when (closing) {
                is Closing.Closes -> closing.close()
                is Closing.BeginsAgain -> closing.beginAgain()
                Closing.LeftToPerson -> router.closeStockroom()
            }
        }
    )
}

/**
 * Goes where a scenario happens.
 *
 * @param opensCheckout Whether there is something to pay for by someone who may, and the checkout is a page of its own.
 */
internal fun Router.play(scenario: Scenario, opensCheckout: Boolean) {
    visitShop()
    when (scenario) {
        Scenario.SlowAnswer, Scenario.Freeze -> {
            leave(Place.Discover)
            show(Place.Discover, Route.Catalog(ProductCategory.Kitchen))
        }

        Scenario.ServerError -> search()

        Scenario.ExpiredSignIn -> leave(Place.Account)

        Scenario.Crash -> leave(Place.Orders)

        Scenario.NativeCrash -> {
            leave(Place.Discover)
            show(Place.Discover, Route.Product(PHOTOGRAPHED))
        }

        Scenario.DeclinedCard -> {
            leave(Place.Cart)
            if (opensCheckout) show(Place.Cart, Route.Checkout)
        }
    }
}

/** The product whose photo is looked at: the lamp, the first of the week's shelf. */
private const val PHOTOGRAPHED = 47

/** What is told of what is set, on the way to the stockroom: whether it only takes time, or goes wrong. */
internal val Set<Scenario>.alert: StockroomAlert?
    get() = when {
        isEmpty() -> null
        all { it.isSlowness } -> StockroomAlert.Slow
        else -> StockroomAlert.Wrong
    }
