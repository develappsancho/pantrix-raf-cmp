package com.pantrixapp.raf.feature.discover.pages.discover.views

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverArrangement.Book
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverArrangement.Narrow
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverArrangement.Short
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverArrangement.Spread
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverArrangement.Tabletop
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverArrangement.Upright
import com.pantrixapp.raf.feature.discover.pages.discover.views.components.WeeklyShelfLayout
import com.pantrixui.foundation.adaptive.PantrixWindow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DiscoverArrangementTest {
    @Test
    fun `the page is laid out by its window`() {
        val expected = mapOf(
            BoardWindow.Phone to Narrow(isLow = false),
            BoardWindow.PhoneOnItsSide to Short,
            BoardWindow.DuoClosed to Narrow(isLow = true),
            BoardWindow.DuoOpen to Spread(WeeklyShelfLayout.Wide),
            BoardWindow.DuoUpright to Upright,
            BoardWindow.DuoAsABook to Book,
            BoardWindow.DuoOnATable to Tabletop,
            BoardWindow.FoldClosed to Narrow(isLow = true),
            BoardWindow.FoldOpen to Spread(WeeklyShelfLayout.Wide),
            BoardWindow.FoldUpright to Upright,
            BoardWindow.FoldAsABook to Book,
            BoardWindow.FoldOnATable to Tabletop,
            BoardWindow.TabletUpright to Upright,
            BoardWindow.TabletOnItsSide to Spread(WeeklyShelfLayout.Wide),
            BoardWindow.Desktop to Spread(WeeklyShelfLayout.Widest),
            BoardWindow.Web to Spread(WeeklyShelfLayout.Widest)
        )
        assertEquals(expected, BoardWindow.entries.associateWith { DiscoverArrangement.of(it.window(Density(1f))) })
        assertEquals(
            Upright,
            DiscoverArrangement.of(PantrixWindow(DpSize(900.dp, 1280.dp))),
            "a large tablet held upright is taller than it is wide"
        )
    }

    @Test
    fun `no two bays of a shelf stand in one place and none is left open`() {
        WeeklyShelfLayout.All.forEach { layout ->
            val taken = layout.places.flatMap { (_, _, spot) ->
                (0 until spot.columns).flatMap { column ->
                    (0 until spot.rows).map { row -> spot.column + column to spot.row + row }
                }
            }
            assertEquals(taken.distinct(), taken, "two bays stand in one place")
            assertEquals(layout.columns * layout.rowWeights.size, taken.size)
            assertEquals(layout.places.size, layout.places.distinctBy { it.pick }.size)
            assertTrue(layout.places.all { it.pick in LoadWeeklyShelf.Picks.indices })
        }
    }
}
