package io.github.halilozel1903.timeline.sample

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Small icons drawn on a 24 unit grid, so the sample needs no icon library. They are tinted where they are used. */
object DemoIcons {
    val Receipt = icon("Receipt", "M6 2h12v20l-3-2-3 2-3-2-3 2V2zm3 5v2h6V7H9zm0 4v2h6v-2H9zm0 4v2h4v-2H9z")
    val Card = icon("Card", "M2 5h20v14H2V5zm2 6v6h16v-6H4zm2 2h5v2H6v-2z")
    val Box = icon("Box", "M4 7l8-4 8 4v10l-8 4-8-4V7zm2 1.6V16l5 2.5v-7.4L6 8.6zm7 2.5v7.4l5-2.5V8.6l-5 2.5z")
    val Truck = icon(
        "Truck",
        "M1 5h13v10H1V5zm13 3h4l3 4v3h-7V8zM5.5 20a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5zm12 0a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z",
    )
    val Pin = icon("Pin", "M12 2a7 7 0 0 0-7 7c0 5 7 13 7 13s7-8 7-13a7 7 0 0 0-7-7zm0 9.5a2.5 2.5 0 1 1 0-5 2.5 2.5 0 0 1 0 5z")
    val Home = icon("Home", "M12 3l9 8h-3v9h-4.5v-6h-3v6H6v-9H3l9-8z")
    val Star = icon("Star", "M12 2l3 6.9 7.5.7-5.7 5 1.7 7.4L12 18.1 5.5 22l1.7-7.4-5.7-5 7.5-.7L12 2z")
    val Sparkle = icon("Sparkle", "M12 2l2.2 6.8L21 11l-6.8 2.2L12 20l-2.2-6.8L3 11l6.8-2.2L12 2zm7 13l.9 2.1L22 18l-2.1.9L19 21l-.9-2.1L16 18l2.1-.9L19 15z")
    val Bug = icon("Bug", "M8 8h8v8a4 4 0 0 1-8 0V8zm1-4h6v3H9V4zM3 10h4v2H3v-2zm14 0h4v2h-4v-2zM3 15h4v2H3v-2zm14 0h4v2h-4v-2z")
    val Undo = icon(
        "Undo",
        "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z",
    )
    val Clock = icon("Clock", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm0 2a8 8 0 1 1 0 16 8 8 0 0 1 0-16zm-1 3v6l5 3 1-1.7-4-2.3V7h-2z")
    val Person = icon("Person", "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zm0 2c-4 0-8 2-8 5v1h16v-1c0-3-4-5-8-5z")
    val Upload = icon("Upload", "M11 16V7.8L7.4 11.4 6 10l6-6 6 6-1.4 1.4L13 7.8V16h-2zm-7 2h16v2H4v-2z")
    val Shield = icon("Shield", "M12 2l8 3v6c0 5-3.4 9.4-8 11-4.6-1.6-8-6-8-11V5l8-3zm-1 13.4l5.7-5.7-1.4-1.4-4.3 4.3-2.3-2.3-1.4 1.4 3.7 3.7z")
    val Globe = icon(
        "Globe",
        "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm6.9 9h-3a15 15 0 0 0-1.3-6A8 8 0 0 1 18.9 11zM12 4.1c.9 1.2 1.7 3.6 1.9 6.9h-3.8c.2-3.3 1-5.7 1.9-6.9zM9.4 5a15 15 0 0 0-1.3 6h-3A8 8 0 0 1 9.4 5zM5.1 13h3a15 15 0 0 0 1.3 6A8 8 0 0 1 5.1 13zm6.9 6.9c-.9-1.2-1.7-3.6-1.9-6.9h3.8c-.2 3.3-1 5.7-1.9 6.9zm2.6-.9a15 15 0 0 0 1.3-6h3a8 8 0 0 1-4.3 6z",
    )

    private fun icon(name: String, pathData: String): ImageVector =
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(pathData = addPathNodes(pathData), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black))
            .build()
}
