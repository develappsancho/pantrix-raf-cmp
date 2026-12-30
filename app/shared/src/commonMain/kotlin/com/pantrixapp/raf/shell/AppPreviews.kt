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
import com.pantrixapp.raf.domain.ProductId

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
private fun NotWrittenYet(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { SampleApp(Router(Place.Cart)) }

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
    AppPages(router, cart.count, SampleModels(shop))
}

private class SampleModels(private val shop: SampleShop) : PageModels {
    @Composable
    override fun discover() = viewModel { shop.discover().shown() }

    @Composable
    override fun product(id: ProductId) = viewModel { shop.product(id.number).shown() }

    @Composable
    override fun reviews(id: ProductId) = viewModel { shop.reviews(id.number).shown() }
}

internal fun sampleRouter(vararg routes: Route) = Router(pages = mapOf(Place.Discover to routes.toList()))

/** A preview draws one moment: what a page begins with is there in it. */
private fun <Model : MviViewModel<*, *, *>> Model.shown(): Model = apply { appear() }

internal const val LAMP = 47
