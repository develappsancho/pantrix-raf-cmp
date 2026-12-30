package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.NetworkFailure
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductFacts
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductPhoto
import com.pantrixapp.raf.domain.Returns
import com.pantrixapp.raf.domain.Review
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.Warranty

/** The product in a language, or null where it is none of the shop's. */
internal fun ProductAnswer.toProduct(texts: ProductTexts, language: AppLanguage): Product? {
    val entry = texts[ProductId(id)] ?: return null
    val category = ProductCategory.entries.firstOrNull { it.key == category } ?: return null
    val image = images.firstOrNull() ?: return null
    val name = entry.name.inLanguage(language)
    return Product(
        id = ProductId(id),
        name = name,
        shortName = entry.shortName?.inLanguage(language) ?: name,
        summary = entry.summary.inLanguage(language),
        category = category,
        price = Money(price),
        rating = rating,
        stock = stock,
        photo = ProductPhoto(large = image, aspect = entry.aspect),
        tone = entry.tone.tone,
        rank = texts.rankOf(ProductId(id)),
        reviews = reviews.map { Review(it.reviewerName, it.rating, texts.review(it.comment, language), it.date) },
        facts = ProductFacts(
            width = dimensions?.width,
            height = dimensions?.height,
            depth = dimensions?.depth,
            weight = weight,
            warranty = warrantyInformation?.let(::warrantyOf),
            returns = returnPolicy?.let(::returnsOf)
        )
    )
}

/** Reads `3 months warranty`, `5 year warranty`, `Lifetime warranty` and `No warranty`. */
internal fun warrantyOf(words: String): Warranty? {
    val (first, unit) = words.lowercase().split(" ").let { it.first() to it.getOrElse(1) { "" } }
    val count = first.toIntOrNull()
    return when {
        first == "no" -> Warranty.None
        first == "lifetime" -> Warranty.Lifetime
        count == null -> null
        unit.startsWith("week") -> Warranty.Weeks(count)
        unit.startsWith("month") -> Warranty.Months(count)
        unit.startsWith("year") -> Warranty.Years(count)
        else -> null
    }
}

/** Reads `90 days return policy` and `No return policy`. */
internal fun returnsOf(words: String): Returns? {
    val first = words.lowercase().substringBefore(" ")
    return if (first == "no") Returns.None else first.toIntOrNull()?.let(Returns::Days)
}

/** Whether the server said nothing about what it was asked, so that the last it did say still stands. */
internal val ShopFailure.isAway: Boolean get() = this == ShopFailure.Offline || this == ShopFailure.Unavailable

/** What the shop says of a request that brought nothing. */
internal fun NetworkFailure.toShopFailure(): ShopFailure = when (this) {
    NetworkFailure.Offline, NetworkFailure.Dropped -> ShopFailure.Offline

    NetworkFailure.Unreachable -> ShopFailure.Unavailable

    NetworkFailure.Unreadable -> ShopFailure.Server

    is NetworkFailure.Status -> when (code) {
        404 -> ShopFailure.NotFound
        408, 429, in 502..504 -> ShopFailure.Unavailable
        else -> ShopFailure.Server
    }
}
