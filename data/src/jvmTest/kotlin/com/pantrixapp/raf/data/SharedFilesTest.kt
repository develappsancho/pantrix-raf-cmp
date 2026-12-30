package com.pantrixapp.raf.data

import com.pantrixapp.raf.data.generated.resources.Res
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.ProductId
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The files Raf's three projects share, and DummyJSON's own answers of 2026-12-30, as the app reads them. */
class SharedFilesTest {
    private suspend fun texts() = ProductTexts.of(Res.readBytes("files/shared/products.json").decodeToString())

    private inline fun <reified Answer> dummyJson(name: String): Answer {
        val text = assertNotNull(javaClass.getResource("/dummyjson/$name.json")).readText()
        return Json { ignoreUnknownKeys = true }.decodeFromString(text)
    }

    @Test
    fun `every product is written in each language`() = runTest {
        val texts = texts()
        assertEquals(35, texts.ids.size)
        texts.ids.map { assertNotNull(texts[it]) }.forEach { entry ->
            AppLanguage.entries.forEach { language ->
                listOfNotNull(entry.name, entry.shortName, entry.summary).forEach { words ->
                    val text = words[language.tag].orEmpty()
                    assertTrue(text.isNotBlank(), "${entry.id} lacks words in ${language.tag}")
                }
            }
            assertTrue(entry.aspect > 0)
        }
    }

    @Test
    fun `a phrase of the server's is known in the languages it does not write`() = runTest {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            assertNotEquals("Excellent quality!", texts().review("Excellent quality!", language))
        }
    }

    @Test
    fun `the week's picks are all sold in the shop`() = runTest {
        assertTrue(texts().ids.containsAll(LoadWeeklyShelf.Picks))
    }

    @Test
    fun `the sample addresses are written in each language and the sample card is good`() = runTest {
        val samples = ShopSamples.of(Res.readBytes("files/shared/shop.json").decodeToString())
        val written = AppLanguage.entries.map { samples.addresses(it) }
        written.forEach { addresses -> assertEquals(listOf("home", "work"), addresses.map { it.id }) }
        assertEquals(6, written.flatten().map { it.line }.toSet().size)
        assertEquals(listOf("1200"), samples.cards().map { it.lastFour })
    }

    @Test
    fun `DummyJSON's own answers are read`() = runTest {
        val lamp = assertNotNull(dummyJson<ProductAnswer>("product-47").toProduct(texts(), AppLanguage.English))
        assertEquals("Table lamp", lamp.name)
        assertEquals(Money(4999), lamp.price)
        assertEquals(listOf(5, 3, 5), lamp.reviews.map { it.rating })
        assertTrue(lamp.photo.large.startsWith("https://cdn.dummyjson.com/"))
        val home = dummyJson<ProductPageAnswer>("category-page").products
        assertEquals(
            listOf(43, 44, 45, 46, 47),
            home.mapNotNull { it.toProduct(texts(), AppLanguage.Turkish)?.id?.number }
        )
        assertEquals(ProductId(47), lamp.id)
    }
}
