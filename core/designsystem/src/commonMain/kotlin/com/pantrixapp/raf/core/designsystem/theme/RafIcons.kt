package com.pantrixapp.raf.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Raf's own icons, drawn on a grid of 24 units. An icon with a direction turns round in a language from the right. */
object RafIcons {
    val Home = lines("Home", "M4 11 12 4l8 7v8a1 1 0 0 1-1 1h-4v-6H9v6H5a1 1 0 0 1-1-1z")
    val Search = lines("Search", "M4.5 11a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0z", "M16 16l4 4")
    val Bag = lines("Bag", "M6 8h12l1 11.5H5z", "M9 10.5V7a3 3 0 0 1 6 0v3.5")
    val Box = lines("Box", "M4.5 8 12 4l7.5 4v8L12 20l-7.5-4z", "M4.5 8 12 12l7.5-4M12 12v8")
    val Person = lines("Person", "M8 8a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", "M4.5 20a7.5 7.5 0 0 1 15 0")

    /** The stockroom. */
    val Sliders = lines(
        "Sliders",
        "M4 8h9M19 8h1M4 16h1M11 16h9",
        "M13.4 8a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z",
        "M5.4 16a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z"
    )

    /** What a list is ordered by. */
    val Sort = lines("Sort", "M5 7h14M7.5 12h9M10 17h4")
    val Back = lines("Back", "M19 12H5M11 6l-6 6 6 6", isMirrored = true)
    val Forward = lines("Forward", "M9 6l6 6-6 6", isMirrored = true)

    /** The way to something that is asked for again. */
    val Arrow = lines("Arrow", "M5 12h14M13 6l6 6-6 6", isMirrored = true)
    val Close = lines("Close", "M6 6l12 12M18 6 6 18")
    val Check = lines("Check", "M5 12.5 10 17l9-10")
    val Plus = lines("Plus", "M12 5v14M5 12h14")
    val Minus = lines("Minus", "M5 12h14")
    val Clock = lines("Clock", "M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z", "M12 8v4l3 2")
    val Truck = lines(
        "Truck",
        "M3 7h11v9H3zM14 10h4l3 3v3h-7z",
        "M5.7 17a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0 -3.6 0z",
        "M15.2 17a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0 -3.6 0z",
        isMirrored = true
    )
    val Shield = lines(
        "Shield",
        "M12 3.5 5 6v5.5c0 4.3 2.9 7.5 7 9 4.1-1.5 7-4.7 7-9V6z",
        "M9 12l2.2 2.2L15.2 10"
    )

    /** No connection. */
    val CloudOff = lines(
        "CloudOff",
        "M4 4l16 16M8.3 8.3A5 5 0 0 0 7.5 18H17M11 6.2A5.5 5.5 0 0 1 17.5 11a3.5 3.5 0 0 1 2.2 5.6"
    )
    val Star = icon("Star") {
        addPath(
            addPathNodes("M12 3.2l2.7 5.6 6.1.8-4.5 4.2 1.1 6.1L12 17l-5.4 2.9 1.1-6.1L3.2 9.6l6.1-.8z"),
            fill = SolidColor(Color.Black)
        )
    }

    val Trash = lines("Trash", "M5 7h14M9.5 7V5h5v2M7 7l1 12h8l1-12")

    val Pin = lines(
        "Pin",
        "M12 20.5s6.5-5.7 6.5-10.5a6.5 6.5 0 0 0-13 0c0 4.8 6.5 10.5 6.5 10.5z",
        "M9.7 10a2.3 2.3 0 1 0 4.6 0a2.3 2.3 0 1 0 -4.6 0z"
    )

    val Briefcase = lines(
        "Briefcase",
        "M6.5 8h11A2.5 2.5 0 0 1 20 10.5v6a2.5 2.5 0 0 1-2.5 2.5h-11A2.5 2.5 0 0 1 4 16.5v-6A2.5 2.5 0 0 1 6.5 8z",
        "M9 8V6.5A1.5 1.5 0 0 1 10.5 5h3A1.5 1.5 0 0 1 15 6.5V8M4 13h16"
    )

    /** A card one pays with. */
    val Card = lines(
        "Card",
        "M5.5 5.5h13A2.5 2.5 0 0 1 21 8v8a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 16V8a2.5 2.5 0 0 1 2.5-2.5z",
        "M3 10h18M7 15h3"
    )

    /** Something that is not looked at. */
    val Hidden = lines(
        "Hidden",
        "M4 4l16 16M9.5 6.4A9 9 0 0 1 12 6c5.5 0 9 6 9 6a16 16 0 0 1-2.6 3.2",
        "M6.4 8.2A15.5 15.5 0 0 0 3 12s3.5 6 9 6a9 9 0 0 0 3.2-.6"
    )

    private fun lines(name: String, vararg paths: String, isMirrored: Boolean = false) = icon(name, isMirrored) {
        paths.forEach { path ->
            addPath(
                addPathNodes(path),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = LINE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
    }

    private fun icon(
        name: String,
        isMirrored: Boolean = false,
        draw: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = GRID.dp,
        defaultHeight = GRID.dp,
        viewportWidth = GRID,
        viewportHeight = GRID,
        autoMirror = isMirrored
    ).apply(draw).build()

    private const val GRID = 24f
    private const val LINE = 1.8f
}

/** The same icon in a heavier line: a place's, while it is the one that is open. */
fun ImageVector.heavier(): ImageVector = ImageVector.Builder(
    name = "Heavier.$name",
    defaultWidth = defaultWidth,
    defaultHeight = defaultHeight,
    viewportWidth = viewportWidth,
    viewportHeight = viewportHeight,
    autoMirror = autoMirror
).apply {
    root.filterIsInstance<VectorPath>().forEach { path ->
        addPath(
            path.pathData,
            fill = path.fill,
            stroke = path.stroke,
            strokeLineWidth = HEAVIER_LINE,
            strokeLineCap = path.strokeLineCap,
            strokeLineJoin = path.strokeLineJoin
        )
    }
}.build()

private const val HEAVIER_LINE = 2.1f
