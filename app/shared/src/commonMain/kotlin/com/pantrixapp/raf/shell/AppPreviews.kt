package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.BoardWindows
import com.pantrixapp.raf.core.designsystem.preview.PhonePreviews
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.designsystem.preview.WindowPreviews
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.domain.sampleOrders

// The whole app in each of the boards' windows, with its bars, over a shop in memory: these are the app itself, and can
// be pressed in the interactive mode. The states of a screen are in its own previews.

@WindowPreviews
@Composable
private fun Discover(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router()) }

@WindowPreviews
@Composable
private fun DiscoverInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(Router()) }

@WindowPreviews
@Composable
private fun AProduct(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(sampleRouter(Route.Product(LAMP))) }

@WindowPreviews
@Composable
private fun AProductInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(sampleRouter(Route.Product(LAMP))) }

@WindowPreviews
@Composable
private fun Reviews(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(sampleRouter(Route.Product(LAMP), Route.Reviews(LAMP))) }

@WindowPreviews
@Composable
private fun TheCart(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Cart), boughtShop()) }

@WindowPreviews
@Composable
private fun TheCheckout(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(cartRouter(Route.Checkout), boughtShop()) }

@WindowPreviews
@Composable
private fun AnOrder(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(cartRouter(Route.Ordered(sampleOrder.id)), SampleShop(Cart())) }

@WindowPreviews
@Composable
private fun TheCartInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(Router(Place.Cart), boughtShop()) }

@WindowPreviews
@Composable
private fun TheCheckoutInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(cartRouter(Route.Checkout), boughtShop()) }

@WindowPreviews
@Composable
private fun TheSearch(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Search)) }

@WindowPreviews
@Composable
private fun AList(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(sampleRouter(Route.Catalog(null))) }

@WindowPreviews
@Composable
private fun AListInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(sampleRouter(Route.Catalog(null))) }

@WindowPreviews
@Composable
private fun AGuestsCart(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Cart), remember { SampleShop(sampleCart, customer = null) }) }

@WindowPreviews
@Composable
private fun SigningIn(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(sampleRouter(Route.SignIn), remember { SampleShop(customer = null) }) }

@WindowPreviews
@Composable
private fun TheAccount(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Account)) }

@WindowPreviews
@Composable
private fun TheAccountInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(Router(Place.Account)) }

@WindowPreviews
@Composable
private fun TheCards(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Account, mapOf(Place.Account to listOf(Route.Cards)))) }

@WindowPreviews
@Composable
private fun TheOrders(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Orders)) }

@WindowPreviews
@Composable
private fun TheOrdersInTheDark(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window, dark = true) { SampleApp(Router(Place.Orders)) }

@WindowPreviews
@Composable
private fun OneOrder(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(ordersRouter()) }

@WindowPreviews
@Composable
private fun TheStockroom(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(stockroomRouter(), remember { setShop() }) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { SampleApp(Router()) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { SampleApp(Router()) }

@WindowPreviews
@Composable
private fun ArabicOnTheDesktop() =
    RafPreview(BoardWindow.Desktop, language = AppLanguage.Arabic) { SampleApp(Router()) }

/** The app over a [SampleShop]. */
@Composable
internal fun SampleApp(router: Router, shop: SampleShop = remember { SampleShop() }) {
    val cart by shop.watchCart().collectAsState(Cart())
    val customer by shop.watchCustomer().collectAsState(sampleCustomer)
    val scenarios by shop.scenarios.scenarios.collectAsState()
    AppPages(
        router,
        AppState(cart.count, customer, isGuest = customer == null, scenarios = scenarios.orEmpty()),
        viewModel(key = "checkout") { shop.checkout().shown() },
        SampleModels(shop)
    )
}

private class SampleModels(private val shop: SampleShop) : PageModels {
    @Composable
    override fun discover() = viewModel { shop.discover().shown() }

    @Composable
    override fun search() = viewModel { shop.search().shown() }

    @Composable
    override fun catalog(category: ProductCategory?) = viewModel { shop.catalog(category).shown() }

    @Composable
    override fun product(id: ProductId) = viewModel(key = "${id.number}") { shop.product(id.number).shown() }

    @Composable
    override fun reviews(id: ProductId) = viewModel { shop.reviews(id.number).shown() }

    @Composable
    override fun cart() = viewModel { shop.cart().shown() }

    @Composable
    override fun ordered(number: String) = viewModel { shop.ordered(number).shown() }

    @Composable
    override fun orders() = viewModel { shop.orders().shown() }

    @Composable
    override fun order(number: String) = viewModel(key = number) { shop.order(number).shown() }

    @Composable
    override fun signIn() = viewModel { shop.signIn().shown() }

    @Composable
    override fun account() = viewModel { shop.account().shown() }

    @Composable
    override fun cards() = viewModel { shop.cards().shown() }

    @Composable
    override fun stockroom() = viewModel { shop.stockroom().shown() }
}

/** A shop with what the boards have in the cart. */
@Composable
private fun boughtShop() = remember { SampleShop(sampleCart) }

internal fun cartRouter(vararg routes: Route) = Router(Place.Cart, mapOf(Place.Cart to routes.toList()))

internal fun ordersRouter() =
    Router(Place.Orders, mapOf(Place.Orders to listOf(Route.Order(sampleOrders.first().id))))

/** A shop where a slow answer and a crash are set. */
internal fun setShop() = SampleShop(set = setOf(Scenario.SlowAnswer, Scenario.Crash))

internal fun stockroomRouter() = Router().apply { open(Route.Stockroom) }

internal fun sampleRouter(vararg routes: Route) = Router(pages = mapOf(Place.Discover to routes.toList()))

/** A preview draws one moment: what a page begins with is there in it. */
private fun <Model : MviViewModel<*, *, *>> Model.shown(): Model = apply { appear() }

internal const val LAMP = 47
