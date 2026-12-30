package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pantrixapp.raf.core.designsystem.parts.title
import com.pantrixapp.raf.core.designsystem.theme.RafTheme
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.navigation.rememberRouter
import com.pantrixapp.raf.device.deviceLanguageTag
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverPage
import com.pantrixapp.raf.feature.product.pages.product.ProductContract
import com.pantrixapp.raf.feature.product.pages.product.ProductPage
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsPage
import com.pantrixui.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.foundation.l10n.PantrixLocale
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
        AppPages(router, cartCount)
    }
}

/**
 * The pages in their frame.
 *
 * @param models What stands behind them.
 */
@Composable
internal fun AppPages(router: Router, cartCount: Int, models: PageModels = KoinModels) =
    AppFrame(router, cartCount) { route -> Page(route, router, models) }

/** The page of a route. This is the one place that knows every feature. */
@Composable
private fun Page(route: Route, router: Router, models: PageModels) {
    when (route) {
        is Route.Root -> RootPage(route.place, router, models)
        is Route.Product -> ProductPage(models.product(route.id), onOpen = router::follow)
        is Route.Reviews -> ReviewsPage(models.reviews(route.id), onBack = router::back)
        is Route.Catalog -> UnwrittenPage(route.category?.title() ?: appWords.current.allShelves, router::back)
        Route.SignIn -> UnwrittenPage(appWords.current.signIn, router::back)
        Route.Stockroom -> UnwrittenPage(appWords.current.stockroom, router::back)
    }
}

@Composable
private fun RootPage(place: Place, router: Router, models: PageModels) {
    when (place) {
        Place.Discover -> DiscoverPage(models.discover(), onOpen = router::follow)

        Place.Search, Place.Cart, Place.Orders, Place.Account ->
            UnwrittenPage(place.title(), onBack = { router.select(Place.Discover) })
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
