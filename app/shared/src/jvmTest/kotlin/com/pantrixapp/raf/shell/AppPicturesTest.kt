package com.pantrixapp.raf.shell

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.feature.orders.pages.orders.views.OrdersArrangement
import kotlin.test.Test

/** The whole app with its bars, over a shop in memory, in every window of the boards. */
class AppPicturesTest {
    @Test
    fun `the first page with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-discover-${window.fileName}", window) { SampleApp(Router()) }
        }
        listOf(BoardWindow.Phone, BoardWindow.Desktop, BoardWindow.Web).forEach { window ->
            keepPicture("app-discover-${window.fileName}-dark", window, dark = true) { SampleApp(Router()) }
        }
        listOf(BoardWindow.Phone, BoardWindow.Desktop).forEach { window ->
            keepPicture("app-discover-${window.fileName}-ar", window, language = AppLanguage.Arabic) {
                SampleApp(Router())
            }
        }
    }

    @Test
    fun `a product with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-product-${window.fileName}", window) { SampleApp(sampleRouter(Route.Product(LAMP))) }
        }
    }

    @Test
    fun `the cart and the checkout with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-cart-${window.fileName}", window) {
                SampleApp(Router(Place.Cart), remember { SampleShop(sampleCart) })
            }
            keepPicture("app-checkout-${window.fileName}", window) {
                SampleApp(cartRouter(Route.Checkout), remember { SampleShop(sampleCart) })
            }
        }
    }

    @Test
    fun `the search and a list with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-search-${window.fileName}", window) { SampleApp(Router(Place.Search)) }
            keepPicture("app-catalog-${window.fileName}", window) { SampleApp(sampleRouter(Route.Catalog(null))) }
        }
        listOf(BoardWindow.DuoOpen, BoardWindow.Desktop).forEach { window ->
            keepPicture("app-catalog-${window.fileName}-dark", window, dark = true) {
                SampleApp(sampleRouter(Route.Catalog(null)))
            }
        }
        keepPicture("app-catalog-duo-open-ar", BoardWindow.DuoOpen, language = AppLanguage.Arabic) {
            SampleApp(sampleRouter(Route.Catalog(null)))
        }
    }

    @Test
    fun `the orders and one of them with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-orders-${window.fileName}", window) { SampleApp(Router(Place.Orders)) }
            // Where there is room for both, one of them is in the picture above.
            if (!OrdersArrangement.of(window.window(Density(1f))).showsOrder) {
                keepPicture("app-order-${window.fileName}", window) { SampleApp(ordersRouter()) }
            }
        }
        keepPicture("app-orders-desktop-dark", BoardWindow.Desktop, dark = true) { SampleApp(Router(Place.Orders)) }
        keepPicture("app-orders-desktop-ar", BoardWindow.Desktop, language = AppLanguage.Arabic) {
            SampleApp(Router(Place.Orders))
        }
    }

    @Test
    fun `the sign-in and the account and a guest's cart with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-signin-${window.fileName}", window) {
                SampleApp(sampleRouter(Route.SignIn), remember { SampleShop(customer = null) })
            }
            keepPicture("app-account-${window.fileName}", window) { SampleApp(Router(Place.Account)) }
            keepPicture("app-cart-guest-${window.fileName}", window) {
                SampleApp(Router(Place.Cart), remember { SampleShop(sampleCart, customer = null) })
            }
        }
        keepPicture("app-account-desktop-dark", BoardWindow.Desktop, dark = true) { SampleApp(Router(Place.Account)) }
        keepPicture("app-account-desktop-ar", BoardWindow.Desktop, language = AppLanguage.Arabic) {
            SampleApp(Router(Place.Account))
        }
    }

    @Test
    fun `the stockroom over the shop and the dot on the way to it`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-stockroom-${window.fileName}", window) {
                SampleApp(stockroomRouter(), remember { setShop() })
            }
        }
        listOf(BoardWindow.Phone, BoardWindow.DuoClosed, BoardWindow.DuoOpen, BoardWindow.Desktop).forEach { window ->
            keepPicture("app-set-${window.fileName}", window) { SampleApp(Router(), remember { setShop() }) }
        }
        keepPicture("app-stockroom-desktop-ar", BoardWindow.Desktop, language = AppLanguage.Arabic) {
            SampleApp(stockroomRouter(), remember { setShop() })
        }
    }
}
