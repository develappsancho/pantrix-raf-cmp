package com.pantrixapp.raf.feature.catalog.pages.catalog.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class CatalogPicturesTest {
    @Test
    fun `every state light and dark`() {
        CatalogSample.entries.forEach { sample ->
            val name = "catalog-${sample.name.lowercase()}"
            keepPicture(name) { DrawnList(sample.state) }
            keepPicture("$name-dark", dark = true) { DrawnList(sample.state) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("catalog-${window.fileName}", window) { DrawnList(sampleAll) }
        }
        keepPicture("catalog-desktop-dark", BoardWindow.Desktop, dark = true) { DrawnList(sampleAll) }
        keepPicture("catalog-loading-fold-open", BoardWindow.FoldOpen) { DrawnList(CatalogSample.Loading.state) }
        listOf(CatalogSample.Filtered, CatalogSample.None, CatalogSample.Failed).forEach { sample ->
            keepPicture("catalog-${sample.name.lowercase()}-desktop", BoardWindow.Desktop) { DrawnList(sample.state) }
        }
    }

    @Test
    fun `the order and the filter from the bottom or from the side`() {
        val windows = listOf(
            BoardWindow.PhoneOnItsSide,
            BoardWindow.DuoClosed,
            BoardWindow.DuoOpen,
            BoardWindow.FoldOpen,
            BoardWindow.TabletUpright
        )
        windows.forEach { window ->
            keepPicture("catalog-filtering-${window.fileName}", window) { DrawnList(CatalogSample.Filtering.state) }
        }
        keepPicture("catalog-filtering-duo-open-dark", BoardWindow.DuoOpen, dark = true) {
            DrawnList(CatalogSample.Filtering.state)
        }
        keepPicture("catalog-ordering-desktop", BoardWindow.Desktop) { DrawnList(CatalogSample.Ordering.state) }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("catalog-${language.tag}", language = language) { DrawnList(CatalogSample.Kitchen.state) }
        }
        keepPicture("catalog-filtering-ar", language = AppLanguage.Arabic) { DrawnList(CatalogSample.Filtering.state) }
        keepPicture("catalog-duo-open-ar", BoardWindow.DuoOpen, language = AppLanguage.Arabic) { DrawnList(sampleAll) }
    }
}
