package com.pantrixapp.raf.shell

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pantrixapp.raf.core.analytics.Measuring
import com.pantrixapp.raf.core.designsystem.parts.LocalStockroomAlert
import com.pantrixapp.raf.core.designsystem.theme.RafTheme
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.navigation.rememberRouter
import com.pantrixapp.raf.device.Presses
import com.pantrixapp.raf.device.WhatIsMeasured
import com.pantrixapp.raf.device.countsTo24Hours
import com.pantrixapp.raf.device.isDark
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.account.pages.account.AccountContract
import com.pantrixapp.raf.feature.account.pages.account.AccountPage
import com.pantrixapp.raf.feature.account.pages.cards.CardsPage
import com.pantrixapp.raf.feature.account.pages.consent.ConsentEffects
import com.pantrixapp.raf.feature.account.pages.consent.ConsentPage
import com.pantrixapp.raf.feature.account.pages.consent.ConsentViewModel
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
import com.pantrixapp.raf.feature.orders.pages.order.OrderPage
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersPage
import com.pantrixapp.raf.feature.orders.pages.orders.views.OrdersArrangement
import com.pantrixapp.raf.feature.product.pages.product.ProductContract
import com.pantrixapp.raf.feature.product.pages.product.ProductPage
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsPage
import com.pantrixapp.raf.feature.search.pages.search.SearchContract
import com.pantrixapp.raf.feature.search.pages.search.SearchPage
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract
import com.pantrixapp.raf.feature.signin.pages.signin.SignInPage
import com.pantrixui.components.container.scaffold.PantrixScaffold
import com.pantrixui.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.foundation.l10n.PantrixLocale
import com.pantrixui.foundation.theme.PantrixTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * The app, on every platform: its look, its frame, and the pages of the features in it.
 *
 * @param addressBar Where it is opened, and who follows where it goes.
 * @param closing How it closes itself.
 * @param isDeveloped Whether Pantrix UI writes what a running screen shows wrong to the platform's log.
 */
@Composable
fun App(
    addressBar: AddressBar = NoAddressBar,
    closing: Closing = Closing.LeftToPerson,
    isDeveloped: Boolean = false
) {
    // Nothing is drawn until it is known how: a dark app does not open light.
    val set by koinInject<PreferencesRepository>().preferences.collectAsStateWithLifecycle()
    val appearance = set?.appearance ?: return
    // Nor until it is known whether the first page is the question for consent.
    val isAsked = koinInject<WhatIsMeasured>().isAsked.collectAsStateWithLifecycle(initialValue = null).value ?: return
    // The one language the words, the numbers and what the server is asked for are in.
    val languages = koinInject<LanguageRepository>()
    val language by languages.changes.collectAsStateWithLifecycle(languages.spoken)
    RafTheme(
        darkTheme = appearance.isDark ?: isSystemInDarkTheme(),
        locale = remember(language) { PantrixLocale.forLanguageTag(language.tag) },
        countsTo24Hours = countsTo24Hours(),
        analytics = koinInject<Presses>(),
        diagnostics = if (isDeveloped) PantrixDiagnostics.Log else PantrixDiagnostics.Off
    ) {
        val router = rememberRouter(addressBar.begin)
        val state by koinViewModel<AppViewModel>().state.collectAsStateWithLifecycle()
        addressBar.Follow(router)
        // In another language it begins anew, as every page does, and for another customer: a card was written in it.
        val checkout: CheckoutViewModel = koinViewModel(key = "checkout ${language.tag} ${state.customer?.id}")
        val consent: ConsentViewModel = koinViewModel()
        // The first page after the question asks who comes in. Whoever is in already goes into the shop.
        ConsentEffects(consent) { if (state.isGuest) router.open(Route.SignIn) }
        if (isAsked) {
            PantrixScaffold { ConsentPage(consent) }
        } else {
            TellScreens(router, checkout, koinInject<Measuring>())
            AppPages(router, state, checkout, closing = closing)
        }
    }
}

/**
 * The pages in their frame.
 *
 * @param checkout What stands behind the checkout. It is kept here, over every page: the page it has on a phone and the
 *   pane it has beside the cart are one checkout, so what was written stays as a folding phone is opened or a window
 *   made wider. It hears of the bank's answer also while another place is looked at.
 * @param models What stands behind the other pages.
 * @param closing How the app closes itself.
 */
@Composable
internal fun AppPages(
    router: Router,
    state: AppState,
    checkout: CheckoutViewModel,
    models: PageModels = KoinModels,
    closing: Closing = Closing.LeftToPerson
) {
    CheckoutEffects(checkout, router::follow)
    CloseWhatWasAnothers(state, router)
    MovePanes(router, checkout)
    // On every page the way to the stockroom tells that something is set there.
    CompositionLocalProvider(LocalStockroomAlert provides state.scenarios.alert) {
        AppFrame(router, state) { route -> Page(route, router, checkout, models) }
    }
    Stockroom(router, state, models.stockroom(), closing)
}

/**
 * Whoever signs out, or comes in as someone else, leaves the checkout and the orders of the one before: they are no one
 * else's to see. It is not done as the app is made again, before it is known who is in it.
 */
@Composable
private fun CloseWhatWasAnothers(state: AppState, router: Router) {
    var last by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(state.customer?.id, state.isGuest) {
        val now = state.customer?.id ?: if (state.isGuest) GUEST else return@LaunchedEffect
        if (last != null && last != now) router.close { it.isCustomers }
        // A guest is asked first who the order is for, also where a browser was given the checkout's address.
        if (state.isGuest) router.close { it == Route.Checkout }
        last = now
    }
}

/** No customer's number. */
private const val GUEST = 0

/** The page of a route. This is the one place that knows every feature. */
@Composable
private fun Page(route: Route, router: Router, checkout: CheckoutViewModel, models: PageModels) {
    when (route) {
        is Route.Root -> RootPage(route.place, router, checkout, models)

        is Route.Product -> ProductPage(models.product(route.id), onOpen = router::follow)

        is Route.Reviews -> ReviewsPage(models.reviews(route.id), onBack = router::back)

        is Route.Catalog -> ListPage(route, router, models)

        Route.Checkout -> CheckoutPage(checkout)

        is Route.Ordered -> {
            val isBeside = OrdersArrangement.of(PantrixTheme.window).showsOrder
            OrderedPage(
                models.ordered(route.number),
                onFollow = {
                    router.leave(Place.Orders)
                    router.lookAt(Route.Order(route.number), isBeside)
                },
                onShop = { router.leave(Place.Discover) },
                onNotHere = { router.close { it == route } }
            )
        }

        is Route.Order -> OrderPage(models.order(route.number), onBack = router::back)

        Route.SignIn -> SignInPage(models.signIn(), onOpen = router::follow)

        Route.Cards -> CardsPage(models.cards(), onBack = router::back)

        // It stands over the pages, and is none of them.
        Route.Stockroom -> Unit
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

        Place.Account -> AccountPage(models.account(), onOpen = router::follow) {
            CardsPage(models.cards(), isBesideAccount = true)
        }

        Place.Orders -> TheOrders(router, models)
    }
}

/** A list, with the product that was looked at last beside it where there is room for both. */
@Composable
private fun ListPage(route: Route.Catalog, router: Router, models: PageModels) {
    val isBeside = CatalogArrangement.of(PantrixTheme.window).showsProduct
    CatalogPage(
        models.catalog(route.category),
        chosen = (router.lookedAt[route] as? Route.Product)?.id,
        onOpen = { effect ->
            when (effect) {
                CatalogContract.Effect.Back -> router.back()
                is CatalogContract.Effect.Product -> router.lookAt(Route.Product(effect.id.number), isBeside)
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

/** The orders, with the one that was looked at last beside them where there is room for both. */
@Composable
private fun TheOrders(router: Router, models: PageModels) {
    val isBeside = OrdersArrangement.of(PantrixTheme.window).showsOrder
    OrdersPage(
        models.orders(),
        chosen = (router.lookedAt[Route.Root(Place.Orders)] as? Route.Order)?.number,
        onOpen = { effect ->
            when (effect) {
                is OrdersContract.Effect.One -> router.lookAt(Route.Order(effect.id), isBeside)
                OrdersContract.Effect.Shop -> router.select(Place.Discover)
                OrdersContract.Effect.Stockroom -> router.open(Route.Stockroom)
            }
        }
    ) { id -> OrderPage(models.order(id), isBesideOrders = true) }
}

/**
 * Takes the checkout, the product of a list and one of the orders from their pages to their places beside the cart, the
 * list and the orders, as the window gets room for both, and back to pages of their own where the person was looking at
 * them.
 */
@Composable
private fun MovePanes(router: Router, checkout: CheckoutViewModel) {
    val window = PantrixTheme.window
    AsItChanges(CartArrangement.of(window).showsCheckout) { router.moveCheckout(it, checkout) }
    AsItChanges(CatalogArrangement.of(window).showsProduct) { isBeside ->
        router.moveLooked(isBeside) { it is Route.Catalog }
    }
    AsItChanges(OrdersArrangement.of(window).showsOrder) { isBeside ->
        router.moveLooked(isBeside) { it == Route.Root(Place.Orders) }
    }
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
        close { it == Route.Checkout }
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
    CartContract.Effect.SignIn -> open(Route.SignIn)
    CartContract.Effect.Shop -> select(Place.Discover)
    CartContract.Effect.Stockroom -> open(Route.Stockroom)
}

/** Goes where the page to sign in on asks to go: back to what asked for it, or into the shop. */
internal fun Router.follow(effect: SignInContract.Effect) = when (effect) {
    SignInContract.Effect.Back, SignInContract.Effect.Entered -> back()
    SignInContract.Effect.Shop -> leave(Place.Discover)
}

/** Goes where the account asks to go. */
internal fun Router.follow(effect: AccountContract.Effect) = when (effect) {
    AccountContract.Effect.SignIn -> open(Route.SignIn)
    AccountContract.Effect.Cards -> open(Route.Cards)
    AccountContract.Effect.Stockroom -> open(Route.Stockroom)
}

/** Goes where the checkout asks to go. The person may be at another place by then: an order waits at the cart's. */
internal fun Router.follow(effect: CheckoutContract.Effect) = when (effect) {
    is CheckoutContract.Effect.Ordered -> show(Place.Cart, Route.Ordered(effect.id))
    CheckoutContract.Effect.Orders -> leave(Place.Orders)
    CheckoutContract.Effect.Cart -> close { it == Route.Checkout }
}
