package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.navigation.pagesAt

/** Where the app is opened, and who follows where it goes: a browser's address bar. */
interface AddressBar {
    /** The trail the app begins with. */
    val begin: List<Route>

    /** Keeps the address and the page that is shown the same for as long as this is in the composition. */
    @Composable
    fun Follow(router: Router)
}

/** Stands where there is no address bar: the app begins where the shop does. */
object NoAddressBar : AddressBar {
    override val begin: List<Route> = pagesAt("")

    @Composable
    override fun Follow(router: Router) = Unit
}
