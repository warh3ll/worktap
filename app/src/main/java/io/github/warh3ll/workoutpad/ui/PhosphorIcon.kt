package io.github.warh3ll.workoutpad.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** One Phosphor icon (fill weight, 256x256 viewBox) built from its SVG path data. */
class PhosphorIcon(val key: String, val label: String, private val pathData: String) {
    val vector: ImageVector by lazy {
        ImageVector.Builder(
            name = key,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 256f,
            viewportHeight = 256f,
        ).addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.Black),
        ).build()
    }
}
