package com.pantrixapp.raf.core.navigation

import androidx.navigation3.runtime.NavKey
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import kotlinx.serialization.Serializable

/** The places of the app that are always one press away. */
enum class Place {
    Discover,
    Search,
    Cart,
    Orders,
    Account;

    /** The place's name for a bar's item and for a test. */
    val key: String get() = name.lowercase()

    companion object {
        fun of(key: String): Place? = entries.firstOrNull { it.key == key }
    }
}

/** A page of the app. It is kept as the app is made again, so it holds what its page is asked for by, and no more. */
@Serializable
sealed interface Route : NavKey {
    /** Whether the bar along the bottom of a phone gives its room to the page, which has buttons of its own there. */
    val hidesBottomBar: Boolean get() = false

    /**
     * Whether it does so on a table too, where the bar lies at the very bottom of the lower half and other pages keep
     * it.
     */
    val hidesBarOnTable: Boolean get() = false

    /** The first page of a place. */
    @Serializable
    data class Root(val place: Place) : Route

    /**
     * The products of one category.
     *
     * @property category The shelf, or null for all of them.
     */
    @Serializable
    data class Catalog(val category: ProductCategory?) : Route

    @Serializable
    data class Product(val number: Int) : Route {
        val id: ProductId get() = ProductId(number)
        override val hidesBottomBar: Boolean get() = true
    }

    /** What was written about a product, and its measures. */
    @Serializable
    data class Reviews(val number: Int) : Route {
        val id: ProductId get() = ProductId(number)
        override val hidesBottomBar: Boolean get() = true
    }

    @Serializable
    data object Checkout : Route {
        override val hidesBottomBar: Boolean get() = true
        override val hidesBarOnTable: Boolean get() = true
    }

    /**
     * An order that has just been placed.
     *
     * @property number The order's number: `RF-2612-01`.
     */
    @Serializable
    data class Ordered(val number: String) : Route {
        override val hidesBottomBar: Boolean get() = true
        override val hidesBarOnTable: Boolean get() = true
    }

    @Serializable
    data object SignIn : Route {
        override val hidesBottomBar: Boolean get() = true
    }

    /** The cards the shop knows, where they do not stand beside the account. */
    @Serializable
    data object Cards : Route {
        override val hidesBottomBar: Boolean get() = true
    }

    @Serializable
    data object Stockroom : Route {
        override val hidesBottomBar: Boolean get() = true
    }
}
