package io.github.warh3ll.workoutpad.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * One filled single-path icon, generated into [AppIcons] by tools/gen_icons.py.
 * [key] is what a saved workout stores. [size] is the SVG's square viewBox: 256 for Phosphor,
 * 24 for UIX and Material Design Icons.
 */
class AppIcon(
    val key: String,
    val label: String,
    keywords: String,
    private val size: Float,
    private val evenOdd: Boolean,
    private val pathData: String,
) {
    /** Words of [label], ranked highest by [IconSearch]. */
    val labelWords: List<String> = IconSearch.words(label)

    /** The icon name and its keywords (synonyms, tags), also searched. */
    val searchWords: List<String> = IconSearch.words(key.substringAfter(':') + " " + keywords)

    internal val nodes by lazy { PathParser().parsePathString(pathData).toNodes() }

    val vector: ImageVector by lazy {
        ImageVector.Builder(
            name = key,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = size,
            viewportHeight = size,
        ).addPath(
            pathData = nodes,
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color.Black),
        ).build()
    }
}
