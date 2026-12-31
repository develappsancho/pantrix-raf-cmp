package com.pantrixapp.raf.core.navigation

import com.pantrixapp.raf.domain.ProductCategory

/**
 * What a browser's address bar says of a page, after the address of the shop: `#product?id=47`. It is the same in every
 * language, and can be sent to someone else.
 */
val Route.address: String
    get() = when (this) {
        is Route.Root -> "#${place.key}"
        is Route.Catalog -> if (category == null) "#$CATALOG" else "#$CATALOG?$SHELF=${category.name.lowercase()}"
        is Route.Product -> "#$PRODUCT?$ID=$number"
        is Route.Reviews -> "#$REVIEWS?$ID=$number"
        Route.Checkout -> "#$CHECKOUT"
        is Route.Ordered -> "#$ORDERED?$ID=$number"
        is Route.Order -> "#$ORDER?$ID=$number"
        Route.SignIn -> "#$SIGN_IN"
        Route.Cards -> "#$CARDS"
        Route.Stockroom -> "#$STOCKROOM"
    }

/** The page an address names, or null where it names none. */
fun routeAt(address: String): Route? {
    val name = address.substringAfter('#', "").substringBefore('?')
    val asked =
        address.substringAfter('?', "").split('&').associate { it.substringBefore('=') to it.substringAfter('=', "") }
    val number = asked[ID]?.toIntOrNull()
    return when (name) {
        CATALOG -> Route.Catalog(ProductCategory.entries.firstOrNull { it.name.lowercase() == asked[SHELF] })
        PRODUCT -> number?.let(Route::Product)
        REVIEWS -> number?.let(Route::Reviews)
        CHECKOUT -> Route.Checkout
        ORDERED -> asked[ID]?.takeIf { it.isNotEmpty() }?.let(Route::Ordered)
        ORDER -> asked[ID]?.takeIf { it.isNotEmpty() }?.let(Route::Order)
        SIGN_IN -> Route.SignIn
        CARDS -> Route.Cards
        STOCKROOM -> Route.Stockroom
        else -> Place.of(name)?.let(Route::Root)
    }
}

/**
 * The pages that are open where someone begins at an address: the one it names, over those the way back leads to. An
 * address that names none begins where the shop does.
 */
fun pagesAt(address: String): List<Route> {
    val begin = Route.Root(Place.Discover)
    return when (val route = routeAt(address)) {
        null, begin -> listOf(begin)
        is Route.Reviews -> listOf(begin, Route.Product(route.number), route)
        Route.Checkout, is Route.Ordered -> listOf(begin, Route.Root(Place.Cart), route)
        is Route.Order -> listOf(begin, Route.Root(Place.Orders), route)
        Route.Cards -> listOf(begin, Route.Root(Place.Account), route)
        else -> listOf(begin, route)
    }
}

private const val CATALOG = "catalog"
private const val PRODUCT = "product"
private const val REVIEWS = "reviews"
private const val CHECKOUT = "checkout"
private const val ORDERED = "ordered"
private const val ORDER = "order"
private const val SIGN_IN = "signin"
private const val CARDS = "cards"
private const val STOCKROOM = "stockroom"
private const val ID = "id"
private const val SHELF = "shelf"
