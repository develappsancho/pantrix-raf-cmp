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
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogPage
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.CatalogArrangement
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
import com.pantrixapp.raf.feature.search.pages.search.SearchContract
import com.pantrixapp.raf.feature.search.pages.search.SearchPage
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
    MovePanes(router, checkout)
    AppFrame(router, cartCount) { route -> Page(route, router, checkout, models) }
}

/** The page of a route. This is the one place that knows every feature. */
@Composable
private fun Page(route: Route, router: Router, checkout: CheckoutViewModel, models: PageModels) {
    when (route) {
        is Route.Root -> RootPage(route.place, router, checkout, models)

        is Route.Product -> ProductPage(models.product(route.id), onOpen = router::follow)

        is Route.Reviews -> ReviewsPage(models.reviews(route.id), onBack = router::back)

        is Route.Catalog -> ListPage(route, router, models)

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

        Place.Search -> SearchPage(
            models.search(),
            isAskedToType = router.isAskedToType,
            onAnswered = { router.isAskedToType = false },
            onOpen = router::follow
        )

        Place.Orders, Place.Account ->
            UnwrittenPage(place.title(), onBack = { router.select(Place.Discover) })
    }
}

/** A list, with the product that was looked at last beside it where there is room for both. */
@Composable
private fun ListPage(route: Route.Catalog, router: Router, models: PageModels) {
    val isBeside = CatalogArrangement.of(PantrixTheme.window).showsProduct
    CatalogPage(
        models.catalog(route.category),
        chosen = router.lookedAt[route],
        onOpen = { effect ->
            when (effect) {
                CatalogContract.Effect.Back -> router.back()
                is CatalogContract.Effect.Product -> router.lookAt(effect.id, route, isBeside)
                CatalogContract.Effect.Search -> router.search()
                CatalogContract.Effect.Stockroom -> router.open(Route.Stockroom)
            }
        }
    ) { id ->
        ProductPage(models.product(id), isBesideList = true) { effect ->
            // Whoever goes on shopping is at the list already.
            if (effect != ProductContract.Effect.Shop) router.follow(effect)
        }
    }
}

/**
 * Takes the checkout and the product of a list from their pages to their places beside the cart and the list, as the
 * window gets room for both, and back to pages of their own where the person was looking at them.
 */
@Composable
private fun MovePanes(router: Router, checkout: CheckoutViewModel) {
    val window = PantrixTheme.window
    AsItChanges(CartArrangement.of(window).showsCheckout) { router.moveCheckout(it, checkout) }
    AsItChanges(CatalogArrangement.of(window).showsProduct, router::moveProducts)
}

/**
 * Does something as the window gets room for two things, and as it has it no more.
 *
 * It is done before the pages are drawn, and not in an effect after them: a folding phone that was opened would show
 * the page first, in a window it has no place in.
 */
@Composable
private fun AsItChanges(isBeside: Boolean, move: (Boolean) -> Unit) {
    var wasBeside by rememberSaveable { mutableStateOf(false) }
    if (isBeside == wasBeside) return
    move(isBeside)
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
    DiscoverContract.Effect.Search -> search()
    DiscoverContract.Effect.SignIn -> open(Route.SignIn)
    DiscoverContract.Effect.Stockroom -> open(Route.Stockroom)
}

/** Goes where the search asks to go. */
internal fun Router.follow(effect: SearchContract.Effect) = when (effect) {
    SearchContract.Effect.Back -> back()
    is SearchContract.Effect.Product -> open(Route.Product(effect.id.number))
    is SearchContract.Effect.Catalog -> open(Route.Catalog(effect.category))
}

/** Goes where a product's page asks to go. */
internal fun Router.follow(effect: ProductContract.Effect) = when (effect) {
    ProductContract.Effect.Back -> back()
    ProductContract.Effect.Shop -> leave(Place.Discover)
    ProductContract.Effect.Cart -> select(Place.Cart)
    ProductContract.Effect.Search -> search()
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
