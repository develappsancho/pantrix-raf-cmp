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
    val Lock = lines(
        "Lock",
        "M7.5 11h9A2.5 2.5 0 0 1 19 13.5v4a2.5 2.5 0 0 1-2.5 2.5h-9A2.5 2.5 0 0 1 5 17.5v-4A2.5 2.5 0 0 1 7.5 11z",
        "M8 11V8a4 4 0 0 1 8 0v3"
    )

    /** Signing out. */
    val Leave = lines(
        "Leave",
        "M14 5H6.5A1.5 1.5 0 0 0 5 6.5v11A1.5 1.5 0 0 0 6.5 19H14M10 12h10M16.5 8.5 20 12l-3.5 3.5",
        isMirrored = true
    )

    val Globe = lines(
        "Globe",
        "M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
        "M4 12h16M12 4c2.5 2.3 3.5 5 3.5 8s-1 5.7-3.5 8c-2.5-2.3-3.5-5-3.5-8s1-5.7 3.5-8z"
    )

    val Moon = lines("Moon", "M19.5 14.5A8 8 0 0 1 9.5 4.5a8 8 0 1 0 10 10z")

    /** Something that is looked at. */
    val Eye = lines(
        "Eye",
        "M3 12s3.5-6 9-6 9 6 9 6-3.5 6-9 6-9-6-9-6z",
        "M9.5 12a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0z"
    )

    /** How long things take. */
    val Gauge = lines(
        "Gauge",
        "M4.5 17a8.5 8.5 0 1 1 15 0M12 14l4-4",
        "M10.8 14.5a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z"
    )

    /** The way through the app. */
    val Path = lines(
        "Path",
        "M4 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z",
        "M16 6a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z",
        "M8 18h4a2 2 0 0 0 2-2V8a2 2 0 0 1 2-2"
    )

    val Bug = lines(
        "Bug",
        "M12 8a4 4 0 0 1 4 4v3a4 4 0 0 1-8 0v-3a4 4 0 0 1 4-4z",
        "M9.5 8a2.5 2.5 0 0 1 5 0M4 13h4M16 13h4M5 7.5 8 10M19 7.5 16 10M5 19l3-2.5M19 19l-3-2.5"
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

    val Copy = lines(
        "Copy",
        "M11.5 9h6A2.5 2.5 0 0 1 20 11.5v6a2.5 2.5 0 0 1-2.5 2.5h-6A2.5 2.5 0 0 1 9 17.5v-6A2.5 2.5 0 0 1 11.5 9z",
        "M15 9V6.5A2.5 2.5 0 0 0 12.5 4h-6A2.5 2.5 0 0 0 4 6.5v6A2.5 2.5 0 0 0 6.5 15H9"
    )

    val Swap = lines("Swap", "M7 4v15M7 4 4 7M7 4l3 3M17 20V5M17 20l-3-3M17 20l3-3")

    val Android = filled(
        "Android",
        "M18.4395 5.5586c-.675 1.1664-1.352 2.3318-2.0274" +
            " 3.498-.0366-.0155-.0742-.0286-.1113-.043-1.8249-.6957-3.484-.8-4.42-.787-1.8551.0185-3.3544" +
            ".4643-4.2597.8203-.084.0332-.1667.0682-.2493.1036L5.3965 5.5547a.5951.5951 0 0" +
            " 0-.8164-.2149.596.596 0 0 0-.2148.8125l1.9765 3.4219c-.9237.5434-1.7385 1.2349-2.4087" +
            " 2.0399C2.6905 13.1268 2.055 15.149 2" +
            " 17.1777h20c-.0586-2.0292-.6957-4.0525-1.9356-5.5664-.6724-.8016-1.4891-1.4901-2.4141-2.0293" +
            "l1.9766-3.4219a.5959.5959 0 0 0-.2149-.8125.5974.5974 0 0 0-.8164.2149zM6.8223" +
            " 13.0078a.8205.8205 0 0 1 .8203.8203.8205.8205 0 0 1-.8203.8203.8205.8205 0 0" +
            " 1-.8203-.8203.8205.8205 0 0 1 .8203-.8203zm10.3554 0a.8205.8205 0 0 1 .8203.8203.8205.8205" +
            " 0 0 1-.8203.8203.8205.8205 0 0 1-.8203-.8203.8205.8205 0 0 1 .8203-.8203z"
    )

    val Apple = filled(
        "Apple",
        "M12.152 6.896c-.948 0-2.415-1.078-3.96-1.04-2.04.027-3.91 1.183-4.961 3.014-2.117" +
            " 3.675-.546 9.103 1.519 12.09 1.013 1.454 2.208 3.09 3.792 3.039 1.52-.065 2.09-.987" +
            " 3.935-.987 1.831 0 2.35.987 3.96.948 1.637-.026 2.676-1.48 3.676-2.948 1.156-1.688" +
            " 1.636-3.325 1.662-3.415-.039-.013-3.182-1.221-3.22-4.857-.026-3.04 2.48-4.494" +
            " 2.597-4.559-1.429-2.09-3.623-2.324-4.39-2.376-2-.156-3.675 1.09-4.61 1.09zM15.53" +
            " 3.83c.843-1.012 1.4-2.427 1.245-3.83-1.207.052-2.662.805-3.532 1.818-.78.896-1.454" +
            " 2.338-1.273 3.714 1.338.104 2.715-.688 3.559-1.701"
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

    private fun filled(name: String, path: String) = icon(name) {
        addPath(addPathNodes(path), fill = SolidColor(Color.Black))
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
