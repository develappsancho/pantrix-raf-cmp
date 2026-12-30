package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.analytics.NoMeasuring
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** The whole shop in memory, with what the previews and the app's own tests show: no server, no file. */
internal class SampleShop(cart: Cart = Cart().adding(sampleLamp(), 4).cart) {
    private val products = object : ProductRepository {
        override suspend fun products(category: ProductCategory): Outcome<Fetched<List<Product>>, ShopFailure> =
            Outcome.Success(Fetched(sampleShelf.filter { it.category == category }))

        override suspend fun product(id: ProductId): Outcome<Fetched<Product>, ShopFailure> =
            known(id)?.let { Outcome.Success(Fetched(it)) } ?: Outcome.Failed(ShopFailure.NotFound)

        override fun known(id: ProductId): Product? = (listOf(sampleLamp()) + sampleShelf).firstOrNull { it.id == id }
    }

    private val carts = object : CartRepository {
        private val held = MutableStateFlow(cart)
        override val carts: Flow<Cart> = held

        override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
            change(held.value).also { held.value = it.cart }
    }

    private val session = object : SessionRepository {
        override val customers: Flow<Customer?> = flowOf(Customer(1, "Emily Johnson"))
    }

    val watchCart = WatchCart(carts)

    fun discover() = DiscoverViewModel(LoadWeeklyShelf(products), WatchCustomer(session), NoMeasuring)

    fun product(number: Int) =
        ProductViewModel(number, LoadProduct(products), AddToCart(carts), watchCart, NoMeasuring)

    fun reviews(number: Int) = ReviewsViewModel(number, LoadProduct(products))
}
