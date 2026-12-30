package com.pantrixapp.raf.feature.product.pages.product.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.feature.product.pages.reviews.views.ReviewsSample
import com.pantrixapp.raf.feature.product.pages.reviews.views.ReviewsScreen
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class ProductPicturesTest {
    private val loaded = ProductSample.Loaded.state
    private val others = listOf(AppLanguage.Turkish, AppLanguage.Arabic)

    @Test
    fun `every state, light and dark`() {
        ProductSample.entries.forEach { sample ->
            val name = "product-${sample.name.lowercase()}"
            keepPicture(name) { ProductScreen(sample.state, onAction = {}) }
            keepPicture("$name-dark", dark = true) { ProductScreen(sample.state, onAction = {}) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("product-${window.fileName}", window) { ProductScreen(loaded, onAction = {}) }
        }
        listOf(BoardWindow.Desktop, BoardWindow.Web).forEach { window ->
            keepPicture("product-${window.fileName}-dark", window, dark = true) { ProductScreen(loaded, onAction = {}) }
        }
    }

    @Test
    fun `the other two languages`() {
        others.forEach { keepPicture("product-${it.tag}", language = it) { ProductScreen(loaded, onAction = {}) } }
        listOf(BoardWindow.PhoneOnItsSide, BoardWindow.Desktop).forEach { window ->
            keepPicture("product-${window.fileName}-ar", window, language = AppLanguage.Arabic) {
                ProductScreen(loaded, onAction = {})
            }
        }
    }

    @Test
    fun `what was put in the cart`() {
        val added = loaded.copy(added = sampleAdded)
        keepPicture("product-added") { ProductScreen(added, onAction = {}) }
        keepPicture("product-added-dark", dark = true) { ProductScreen(added, onAction = {}) }
        keepPicture("product-added-fold-open", BoardWindow.FoldOpen) { ProductScreen(added, onAction = {}) }
        keepPicture("product-added-desktop", BoardWindow.Desktop) { ProductScreen(added, onAction = {}) }
        keepPicture("product-added-none") { ProductScreen(loaded.copy(added = sampleNoneAdded), onAction = {}) }
    }

    @Test
    fun `the photo over the window`() {
        val open = loaded.copy(showsPhoto = true)
        keepPicture("photo") { ProductScreen(open, onAction = {}) }
        keepPicture("photo-dark", dark = true) { ProductScreen(open, onAction = {}) }
        keepPicture("photo-tablet-side", BoardWindow.TabletOnItsSide) { PhotoOnItsGround(sampleLamp()) }
        keepPicture("photo-phone-side", BoardWindow.PhoneOnItsSide) { PhotoOnItsGround(sampleLamp()) }
    }

    @Test
    fun `the reviews and the measures`() {
        ReviewsSample.entries.forEach { sample ->
            val name = "reviews-${sample.name.lowercase()}"
            keepPicture(name) { ReviewsScreen(sample.state, {}, {}) }
            keepPicture("$name-dark", dark = true) { ReviewsScreen(sample.state, {}, {}) }
        }
        val reviews = ReviewsSample.Loaded.state
        val wide = listOf(
            BoardWindow.PhoneOnItsSide,
            BoardWindow.FoldOpen,
            BoardWindow.TabletUpright,
            BoardWindow.Desktop
        )
        wide.forEach { window ->
            keepPicture("reviews-${window.fileName}", window) { ReviewsScreen(reviews, {}, {}) }
        }
        others.forEach { keepPicture("reviews-${it.tag}", language = it) { ReviewsScreen(reviews, {}, {}) } }
    }
}
