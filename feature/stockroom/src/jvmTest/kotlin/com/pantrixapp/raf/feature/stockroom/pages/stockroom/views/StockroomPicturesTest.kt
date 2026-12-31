package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The stockroom in every state and in every window, as it was when it was last looked at beside its board. */
class StockroomPicturesTest {
    @Test
    fun `every state in the dark it always has`() = StockroomSample.entries.forEach { sample ->
        keepPicture("stockroom-${sample.name.lowercase()}") { DrawnStockroom(sample) }
    }

    @Test
    fun `every window of the boards`() = BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
        keepPicture("stockroom-${window.fileName}", window) { DrawnStockroom(StockroomSample.Set) }
        keepPicture("stockroom-crash-${window.fileName}", window) { DrawnStockroom(StockroomSample.Crash) }
    }

    @Test
    fun `the other two languages`() = listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
        listOf(StockroomSample.Set, StockroomSample.Crash, StockroomSample.ServerFaults).forEach { sample ->
            keepPicture("stockroom-${sample.name.lowercase()}-${language.tag}", language = language) {
                DrawnStockroom(sample)
            }
        }
    }
}
