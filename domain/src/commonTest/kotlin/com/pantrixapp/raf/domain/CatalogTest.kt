package com.pantrixapp.raf.domain

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun List<Product>.numbers() = map { it.id.number }

class ProductOrderTest {
    private val products = listOf(
        sampleProduct(1, "Çatal", cents = 399, rating = 3.11, rank = 2),
        sampleProduct(2, "Bardak", cents = 499, rating = 4.02, rank = 0),
        sampleProduct(3, "Kaşık", cents = 499, rating = 4.03, rank = 1)
    )

    @Test
    fun `two that are equal stand as the shop has them`() {
        val expected = mapOf(
            ProductOrder.Popular to listOf(2, 3, 1),
            ProductOrder.Cheapest to listOf(1, 2, 3),
            ProductOrder.Dearest to listOf(2, 3, 1),
            // 4.02 and 4.03 are both written 4.0.
            ProductOrder.BestRated to listOf(2, 3, 1),
            ProductOrder.Name to listOf(2, 1, 3)
        )
        assertEquals(expected, ProductOrder.entries.associateWith { products.orderedBy(it).numbers() })
    }

    @Test
    fun `the prices to choose from are whole dollars that hold every product`() {
        val shelf = listOf(sampleProduct(cents = 399), sampleProduct(cents = 8999))
        assertEquals(4..90, shelf.priceSteps)
        assertTrue(ProductFilter(most = Money.ofDollars(90)).lets(shelf[1]))
        assertNull(listOf(sampleProduct()).priceSteps, "there is nothing to choose between")
        assertNull(emptyList<Product>().priceSteps)
    }

    @Test
    fun `each part of a filter leaves out what it says`() {
        val mug = sampleProduct(cents = 2000, rating = 3.96, stock = 0)
        assertTrue(ProductFilter().isEmpty)
        assertTrue(ProductFilter().lets(mug))
        assertTrue(ProductFilter(most = Money.ofDollars(20)).lets(mug))
        assertFalse(ProductFilter(most = Money.ofDollars(19)).lets(mug))
        assertTrue(ProductFilter(leastRating = 4).lets(mug), "4.0 is written of it")
        assertFalse(ProductFilter(leastRating = 5).lets(mug))
        assertFalse(ProductFilter(isInStockOnly = true).lets(mug))
    }
}

class AsInADictionaryTest {
    private fun ordered(vararg names: String) = names.toList().shuffled(Random(7)).sortedWith(AsInADictionary)

    @Test
    fun `a Turkish letter has a place of its own`() {
        val names = arrayOf("Buz kalıbı", "Cezve", "Czar", "Çatal", "Hırka", "Irmak", "İnce süzgeç", "Kaşık", "Kat")
        assertEquals(names.toList(), ordered(*names))
        assertEquals(listOf("oz", "öd", "uz", "üç"), ordered("üç", "uz", "öd", "oz"))
    }

    @Test
    fun `a shorter name comes first and a capital changes nothing`() {
        assertEquals(listOf("Pan", "pan rack", "Pantry"), ordered("Pantry", "pan rack", "Pan"))
        assertEquals(0, AsInADictionary.compare("POT", "pot"))
        assertEquals(listOf("أباجورة", "إطار", "ثلاجة", "خلاط"), ordered("خلاط", "ثلاجة", "إطار", "أباجورة"))
    }
}

class SearchWordsTest {
    private fun words(typed: String) = assertNotNull(SearchWords.of(typed), typed)

    private fun isFound(typed: String, name: String) = words(typed).name(sampleProduct(name = name))

    @Test
    fun `there is nothing to look for in empty room`() =
        listOf("", "  ", "!?", "—").forEach { assertNull(SearchWords.of(it), it) }

    @Test
    fun `a word is found however it is typed`() {
        listOf(
            "tava" to "Tava",
            "TAVA" to "Tava",
            "sikacagi" to "Narenciye sıkacağı",
            "SIKACAĞI" to "Narenciye sıkacağı",
            "ince" to "İnce süzgeç",
            "tahtası kesme" to "Kesme tahtası",
            "ta" to "Kesme tahtası",
            "أصيص" to "أصيص بحامل",
            "اصيص" to "أصيص بحامل",
            "عائلة" to "إطار شجرة العائلة",
            "العائله" to "إطار شجرة العائلة",
            "pan!" to "Pan"
        ).forEach { (typed, name) -> assertTrue(isFound(typed, name), "$typed is not found in $name") }
    }

    @Test
    fun `and not in the middle of another or where one of them is missing`() {
        listOf("ta" to "Sefertası", "ava" to "Tava", "tava mavi" to "Tava", "tavalar" to "Tava")
            .forEach { (typed, name) -> assertFalse(isFound(typed, name), "$typed is found in $name") }
    }

    @Test
    fun `the place of what was typed is marked in the name`() {
        fun marked(typed: String, name: String) = words(typed).placesIn(name).map(name::substring)
        assertEquals(listOf("ta"), marked("TA", "Kesme tahtası"))
        assertEquals(listOf("K", "t"), marked("k t", "Kesme tahtası"))
        assertEquals(listOf("Tava"), marked("ta tava", "Tava"))
        assertEquals(listOf("عائ"), marked("عائ", "إطار شجرة العائلة"))
        // A letter and a mark that is written by itself are marked together.
        assertEquals(listOf("cu\u0308"), marked("cü", "cu\u0308ce"))
    }

    @Test
    fun `the same words are the same search`() {
        assertEquals(words(" Saksı "), words("saksi"))
        assertEquals(words(" Saksı ").hashCode(), words("saksi").hashCode())
        assertNotEquals(words("saksı"), words("saks"))
        assertEquals("Saksı", words(" Saksı ").text)
    }

    @Test
    fun `a name that begins with the words is offered first`() {
        val shelf = listOf(
            sampleProduct(53, "Kesme tahtası", rank = 0),
            sampleProduct(68, "Tava", rank = 1),
            sampleProduct(47, "Abajur", rank = 2)
        )
        assertEquals(listOf(68, 53), shelf.suggestedFor(words("ta")).numbers())
    }
}

class LoadCatalogTest {
    private val products = mock<ProductRepository> {
        ProductCategory.entries.forEach { category ->
            everySuspend { products(category, any()) } returns
                Outcome.Success(Fetched(sampleCatalog.filter { it.category == category }, Offline))
        }
    }

    @Test
    fun `every shelf comes in one order`() = runTest {
        val all = assertIs<Outcome.Success<Fetched<List<Product>>>>(
            LoadCatalog(products)(category = null, ProductOrder.Cheapest)
        ).value
        assertEquals(sampleCatalog.size, all.value.size)
        assertEquals(Money(599) to 47, all.value.first().price to all.value.last().id.number)
        assertEquals(Offline, all.source)
        verifySuspend(exactly(1)) { products.products(ProductCategory.Home, ProductOrder.Cheapest) }
        val home = LoadCatalog(products)(ProductCategory.Home)
        assertEquals(listOf(47), assertIs<Outcome.Success<Fetched<List<Product>>>>(home).value.value.numbers())
    }

    @Test
    fun `a product whose name it is comes before one that is only told of so`() = runTest {
        val wok = sampleProduct(52, "Carbon steel wok", rank = 0)
        val pan = sampleProduct(68, "Pan", rank = 9)
        everySuspend { products.search(any()) } returns Outcome.Success(Fetched(listOf(wok, pan)))
        val found = SearchProducts(products)(assertNotNull(SearchWords.of("pan")))
        assertEquals(Outcome.Success(Fetched(listOf(pan, wok))), found)
    }

    private companion object {
        val Offline = Origin.Device(ShopFailure.Offline)
    }
}
