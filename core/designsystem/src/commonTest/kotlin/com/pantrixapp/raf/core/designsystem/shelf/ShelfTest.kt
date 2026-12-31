package com.pantrixapp.raf.core.designsystem.shelf

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShelfTest {
    @Test
    fun `the bays share the shelf with the wood between them`() {
        val frame = { spot: ShelfSpot ->
            shelfFrame(spot, IntSize(310, 215), listOf(1f, 1f, 1f), listOf(1f, 1f), gap = 5)
        }
        assertEquals(IntRect(0, 0, 100, 105), frame(ShelfSpot(0, 0)))
        assertEquals(IntRect(105, 0, 310, 215), frame(ShelfSpot(1, 0, columns = 2, rows = 2)))
        assertEquals(5, frame(ShelfSpot(0, 1)).top - frame(ShelfSpot(0, 0)).bottom)
    }

    @Test
    fun `a row is as high as its weight says`() {
        val low = shelfFrame(ShelfSpot(0, 1), IntSize(100, 160), listOf(1f), listOf(1f, 0.5f), gap = 10)
        assertEquals(IntRect(0, 110, 100, 160), low)
    }

    @Test
    fun `a product never reaches what is over it nor the bay's sides`() {
        val bay = Size(100f, 200f)
        assertEquals(Size(50f, 100f), StandingSize.Height(0.5f).resolve(aspect = 0.5f, bay, under = 50f))
        assertEquals(Size(75f, 150f), StandingSize.Height(0.95f).resolve(aspect = 0.5f, bay, under = 50f))
        assertEquals(Size(80f, 40f), StandingSize.Width(0.8f).resolve(aspect = 2f, bay, under = 50f))
        assertEquals(Size(92f, 46f), StandingSize.Height(1f).resolve(aspect = 2f, bay, under = 50f))
        assertEquals(Size.Zero, StandingSize.Height(1f).resolve(aspect = 1f, bay, under = 250f))
    }

    @Test
    fun `the empty room round a product is found and its shadow kept at the sides`() {
        // A product from 30 to 60 across and 20 to 79 down, with a shadow that reaches further to the right and down.
        val alphaAt = { x: Int, y: Int ->
            when {
                x in 30..60 && y in 20..79 -> 255
                x in 61..80 && y in 70..85 -> 40
                else -> 0
            }
        }
        assertEquals(IntRect(30, 20, 81, 80), standingRoom(100, 100, alphaAt))
        assertNull(standingRoom(100, 100) { _, _ -> 0 })
    }
}
