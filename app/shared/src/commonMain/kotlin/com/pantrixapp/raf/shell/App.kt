package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pantrixapp.raf.core.designsystem.parts.title
import com.pantrixapp.raf.core.designsystem.theme.RafTheme
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.navigation.rememberRouter
import com.pantrixapp.raf.device.deviceLanguageTag
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract
import com.pantrixapp.raf.feature.cart.pages.cart.CartPage
import com.pantrixapp.raf.feature.cart.pages.cart.views.CartArrangement
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutEffects
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutPage
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutViewModel
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedPage
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverPage
import com.pantrixapp.raf.feature.product.pages.product.ProductContract
import com.pantrixapp.raf.feature.product.pages.product.ProductPage
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsPage
import com.pantrixui.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.foundation.l10n.PantrixLocale
import com.pantrixui.foundation.theme.PantrixTheme
import org.koin.compose.viewmodel.koinViewModel

/**
 * The app, on every platform: its look, its frame, and the pages of the features in it.
 *
 * @param addressBar Where it is opened, and who follows where it goes.
 * @param isDeveloped Whether Pantrix UI writes what a running screen shows wrong to the platform's log.
 */
@Composable
fun App(addressBar: AddressBar = NoAddressBar, isDeveloped: Boolean = false) {
    // The one language the words, the numbers and what the server is asked for are in.
    val tag = deviceLanguageTag()
    RafTheme(
        locale = remember(tag) { PantrixLocale.forLanguageTag(tag) },
        diagnostics = if (isDeveloped) PantrixDiagnostics.Log else PantrixDiagnostics.Off
    ) {
        val router = rememberRouter(addressBar.begin)
        val cartCount by koinViewModel<AppViewModel>().cartCount.collectAsStateWithLifecycle()
        addressBar.Follow(router)
        // In another language it begins anew, as every page does.
        AppPages(router, cartCount, checkout = koinViewModel(key = "checkout $tag"))
    }
}

/**
 * The pages in their frame.
 *
 * @param checkout What stands behind the checkout. It is kept here, over every page: the page it has on a phone and the
 *   pane it has beside the cart are one checkout, so what was written stays as a folding phone is opened or a window
 *   made wider. It hears of the bank's answer also while another place is looked at.
 * @param models What stands behind the other pages.
 */
@Composable
internal fun AppPages(
    router: Router,
    cartCount: Int,
    checkout: CheckoutViewModel,
    models: PageModels = KoinModels
) {
    CheckoutEffects(checkout, router::follow)
    MoveCheckout(router, checkout)
    AppFrame(router, cartCount) { route -> Page(route, router, checkout, models) }
}

/** The page of a route. This is the one place that knows every feature. */
@Composable
private fun Page(route: Route, router: Router, checkout: CheckoutViewModel, models: PageModels) {
    when (route) {
        is Route.Root -> RootPage(route.place, router, checkout, models)

        is Route.Product -> ProductPage(models.product(route.id), onOpen = router::follow)

        is Route.Reviews -> ReviewsPage(models.reviews(route.id), onBack = router::back)

        is Route.Catalog -> UnwrittenPage(route.category?.title() ?: appWords.current.allShelves, router::back)

        Route.Checkout -> CheckoutPage(checkout)

        is Route.Ordered -> OrderedPage(
            models.ordered(route.number),
            onFollow = { router.leave(Place.Orders) },
            onShop = { router.leave(Place.Discover) },
            onNotHere = { router.close(Place.Cart, route) }
        )

        Route.SignIn -> UnwrittenPage(appWords.current.signIn, router::back)

        Route.Stockroom -> UnwrittenPage(appWords.current.stockroom, router::back)
    }
}

@Composable
private fun RootPage(place: Place, router: Router, checkout: CheckoutViewModel, models: PageModels) {
    when (place) {
        Place.Discover -> DiscoverPage(models.discover(), onOpen = router::follow)

        Place.Cart -> CartPage(models.cart(), onOpen = router::follow) {
            CheckoutPage(checkout, isBesideCart = true)
        }

        Place.Search, Place.Orders, Place.Account ->
            UnwrittenPage(place.title(), onBack = { router.select(Place.Discover) })
    }
}

/**
 * Takes the checkout from its page to its place beside the cart as the window gets room for both, and back to a page of
 * its own where the person was in the middle of it.
 *
 * It does so before the pages are drawn, and not in an effect after them: a folding phone that was opened would show
 * the page first, in a window it has no place in.
 */
@Composable
private fun MoveCheckout(router: Router, checkout: CheckoutViewModel) {
    val isBeside = CartArrangement.of(PantrixTheme.window).showsCheckout
    var wasBeside by rememberSaveable { mutableStateOf(false) }
    if (isBeside == wasBeside) return
    router.moveCheckout(isBeside, checkout)
    wasBeside = isBeside
}

/** Where the person is in the checkout is asked as the window changes, and not followed. */
private fun Router.moveCheckout(isBeside: Boolean, checkout: CheckoutViewModel) {
    if (isBeside) {
        close(Place.Cart, Route.Checkout)
    } else if (checkout.state.value.hasWayBack && this[Place.Cart].size == 1) {
        show(Place.Cart, Route.Checkout)
    }
}

/** Goes where the first page asks to go. */
internal fun Router.follow(effect: DiscoverContract.Effect) = when (effect) {
    is DiscoverContract.Effect.Product -> open(Route.Product(effect.id.number))
    is DiscoverContract.Effect.Catalog -> open(Route.Catalog(effect.category))
    DiscoverContract.Effect.Search -> select(Place.Search)
    DiscoverContract.Effect.SignIn -> open(Route.SignIn)
    DiscoverContract.Effect.Stockroom -> open(Route.Stockroom)
}

/** Goes where a product's page asks to go. */
internal fun Router.follow(effect: ProductContract.Effect) = when (effect) {
    ProductContract.Effect.Back -> back()
    ProductContract.Effect.Shop -> leave(Place.Discover)
    ProductContract.Effect.Cart -> select(Place.Cart)
    ProductContract.Effect.Search -> select(Place.Search)
    is ProductContract.Effect.Reviews -> open(Route.Reviews(effect.id.number))
    ProductContract.Effect.Catalog -> open(Route.Catalog(ProductCategory.Kitchen))
}

/** Goes where the cart asks to go. */
internal fun Router.follow(effect: CartContract.Effect) = when (effect) {
    CartContract.Effect.Checkout -> open(Route.Checkout)
    CartContract.Effect.Shop -> select(Place.Discover)
    CartContract.Effect.Stockroom -> open(Route.Stockroom)
}

/** Goes where the checkout asks to go. The person may be at another place by then: an order waits at the cart's. */
internal fun Router.follow(effect: CheckoutContract.Effect) = when (effect) {
    is CheckoutContract.Effect.Ordered -> show(Place.Cart, Route.Ordered(effect.id))
    CheckoutContract.Effect.Orders -> leave(Place.Orders)
    CheckoutContract.Effect.Cart -> close(Place.Cart, Route.Checkout)
}
