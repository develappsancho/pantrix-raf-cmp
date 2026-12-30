package com.pantrixapp.raf.feature.discover.pages.discover.views.components

import com.pantrixapp.raf.core.designsystem.shelf.ShelfSpot
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize.Height
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize.Width
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.BayTone.Butter
import com.pantrixapp.raf.domain.BayTone.Coral
import com.pantrixapp.raf.domain.BayTone.Lilac
import com.pantrixapp.raf.domain.BayTone.Sage
import com.pantrixapp.raf.domain.BayTone.Sky

/**
 * How the week's products stand in one form of the shelf. The products come in the week's order, the first ones in
 * every form; a place is told by its number in that order.
 */
internal data class WeeklyShelfLayout(val columns: Int, val rowWeights: List<Float>, val places: List<Place>) {
    /**
     * @property pick The product's number in the week's order.
     * @property isNarrow Whether the product's short name is written.
     */
    data class Place(
        val pick: Int,
        val tone: BayTone,
        val spot: ShelfSpot,
        val size: StandingSize,
        val isNarrow: Boolean = false
    )

    /** The week's order by name, so that a layout below can be read. */
    private object Pick {
        const val LAMP = 0
        const val POT = 1
        const val MUG = 2
        const val PAN = 3
        const val GRATER = 4
        const val SQUEEZER = 5
        const val SPICES = 6
        const val PLANT = 7
        const val WOK = 8
        const val LUNCH_BOX = 9
        const val PEELER = 10
    }

    companion object {
        /** A phone held upright: six bays. */
        val Compact = WeeklyShelfLayout(
            columns = 6,
            rowWeights = listOf(1f, 1f, 0.82f),
            places = listOf(
                Place(Pick.LAMP, Butter, ShelfSpot(0, 0, columns = 3, rows = 2), Height(0.794f)),
                Place(Pick.POT, Sky, ShelfSpot(3, 0, columns = 3), Height(0.64f)),
                Place(Pick.MUG, Coral, ShelfSpot(3, 1, columns = 3), Height(0.575f)),
                Place(Pick.PAN, Sage, ShelfSpot(0, 2, columns = 2), Width(0.85f), isNarrow = true),
                Place(Pick.GRATER, Lilac, ShelfSpot(2, 2, columns = 2), Height(0.54f), isNarrow = true),
                Place(Pick.SQUEEZER, Sage, ShelfSpot(4, 2, columns = 2), Width(0.775f), isNarrow = true)
            )
        )

        /** A phone on its side, and the upper half of one on a table: one row. */
        val Row = WeeklyShelfLayout(
            columns = 6,
            rowWeights = listOf(1f),
            places = listOf(
                Place(Pick.LAMP, Butter, ShelfSpot(0, 0), Height(0.664f)),
                Place(Pick.POT, Sky, ShelfSpot(1, 0), Width(0.81f)),
                Place(Pick.MUG, Coral, ShelfSpot(2, 0), Width(0.8f)),
                Place(Pick.PLANT, Lilac, ShelfSpot(3, 0), Height(0.64f), isNarrow = true),
                Place(Pick.PAN, Sage, ShelfSpot(4, 0), Width(0.85f)),
                Place(Pick.GRATER, Butter, ShelfSpot(5, 0), Height(0.43f))
            )
        )

        /** A window that is taller than it is wide: four rows. */
        val Tall = WeeklyShelfLayout(
            columns = 6,
            rowWeights = listOf(1f, 1f, 0.8f, 0.8f),
            places = listOf(
                Place(Pick.LAMP, Butter, ShelfSpot(0, 0, columns = 3, rows = 2), Height(0.81f)),
                Place(Pick.POT, Sky, ShelfSpot(3, 0, columns = 3), Height(0.62f)),
                Place(Pick.MUG, Coral, ShelfSpot(3, 1, columns = 3), Height(0.55f)),
                Place(Pick.PAN, Sage, ShelfSpot(0, 2, columns = 2), Width(0.72f)),
                Place(Pick.GRATER, Lilac, ShelfSpot(2, 2, columns = 2), Height(0.66f)),
                Place(Pick.SQUEEZER, Sage, ShelfSpot(4, 2, columns = 2), Width(0.66f), isNarrow = true),
                Place(Pick.LUNCH_BOX, Coral, ShelfSpot(0, 3, columns = 2), Height(0.68f)),
                Place(Pick.WOK, Butter, ShelfSpot(2, 3, columns = 4), Width(0.585f))
            )
        )

        /** A tablet on its side, a folding phone opened flat: two rows of five. */
        val Wide = WeeklyShelfLayout(
            columns = 5,
            rowWeights = listOf(1f, 1f),
            places = listOf(
                Place(Pick.LAMP, Butter, ShelfSpot(0, 0, rows = 2), Height(0.547f)),
                Place(Pick.POT, Sky, ShelfSpot(1, 0), Height(0.405f)),
                Place(Pick.MUG, Coral, ShelfSpot(2, 0), Height(0.354f)),
                Place(Pick.SPICES, Lilac, ShelfSpot(3, 0), Height(0.42f)),
                Place(Pick.PLANT, Sage, ShelfSpot(4, 0, rows = 2), Height(0.547f)),
                Place(Pick.PAN, Sage, ShelfSpot(1, 1), Width(0.665f)),
                Place(Pick.GRATER, Lilac, ShelfSpot(2, 1), Height(0.44f)),
                Place(Pick.SQUEEZER, Butter, ShelfSpot(3, 1), Width(0.625f), isNarrow = true)
            )
        )

        /** A window as wide as a desktop's: two rows of seven. */
        val Widest = WeeklyShelfLayout(
            columns = 7,
            rowWeights = listOf(1f, 1f),
            places = listOf(
                Place(Pick.LAMP, Butter, ShelfSpot(0, 0, rows = 2), Height(0.444f)),
                Place(Pick.POT, Sky, ShelfSpot(1, 0), Height(0.4f)),
                Place(Pick.MUG, Coral, ShelfSpot(2, 0), Height(0.346f)),
                Place(Pick.WOK, Sage, ShelfSpot(3, 0, columns = 2), Width(0.74f)),
                Place(Pick.SPICES, Lilac, ShelfSpot(5, 0), Height(0.45f)),
                Place(Pick.PLANT, Sky, ShelfSpot(6, 0, rows = 2), Height(0.444f)),
                Place(Pick.PAN, Sage, ShelfSpot(1, 1), Width(0.92f)),
                Place(Pick.GRATER, Lilac, ShelfSpot(2, 1), Height(0.467f)),
                Place(Pick.SQUEEZER, Butter, ShelfSpot(3, 1), Width(0.92f), isNarrow = true),
                Place(Pick.PEELER, Coral, ShelfSpot(4, 1), Height(0.467f)),
                Place(Pick.LUNCH_BOX, Butter, ShelfSpot(5, 1), Height(0.48f))
            )
        )

        /** The half at the start of a phone held like a book. */
        val BookStart = WeeklyShelfLayout(
            columns = 2,
            rowWeights = listOf(1f, 1f),
            places = listOf(
                Place(Pick.LAMP, Butter, ShelfSpot(0, 0, rows = 2), Height(0.525f)),
                Place(Pick.POT, Sky, ShelfSpot(1, 0), Width(0.735f)),
                Place(Pick.MUG, Coral, ShelfSpot(1, 1), Width(0.735f))
            )
        )

        /** Its other half. */
        val BookEnd = WeeklyShelfLayout(
            columns = 3,
            rowWeights = listOf(1f, 1f),
            places = listOf(
                Place(Pick.PAN, Sage, ShelfSpot(0, 0), Width(0.82f)),
                Place(Pick.GRATER, Lilac, ShelfSpot(1, 0), Height(0.51f)),
                Place(Pick.PLANT, Sky, ShelfSpot(2, 0, rows = 2), Height(0.55f)),
                Place(Pick.WOK, Butter, ShelfSpot(0, 1, columns = 2), Width(0.67f))
            )
        )

        /** Every form, for a test to read. */
        val All = listOf(Compact, Row, Tall, Wide, Widest, BookStart, BookEnd)
    }
}
