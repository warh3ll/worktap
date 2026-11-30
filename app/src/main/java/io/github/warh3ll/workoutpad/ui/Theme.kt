package io.github.warh3ll.workoutpad.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.warh3ll.workoutpad.data.Heat

object AppColors {
    val Background = Color(0xFF0B0D10)
    val Surface = Color(0xFF14171C)
    val SurfaceHigh = Color(0xFF1C2026)
    val Outline = Color(0xFF2B2F36)
    val Text = Color(0xFFE6E8EB)
    val TextDim = Color(0xFFA0A6AF)
    val Blue = Color(0xFF2F8BFF)
    val Danger = Color(0xFFFF6B6B)
}

/** Text and icon colour for something drawn on an opaque [argb] background. */
fun contentColorOn(argb: Int): Color = if (Heat.isLight(argb)) AppColors.Background else Color.White

private val Scheme = darkColorScheme(
    primary = AppColors.Blue,
    onPrimary = Color.White,
    background = AppColors.Background,
    onBackground = AppColors.Text,
    surface = AppColors.Surface,
    onSurface = AppColors.Text,
    surfaceVariant = AppColors.SurfaceHigh,
    onSurfaceVariant = AppColors.TextDim,
    outline = AppColors.Outline,
    error = AppColors.Danger,
)

/** Always dark: the whole idea is tiles fading to black. */
@Composable
fun WorkoutPadTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
