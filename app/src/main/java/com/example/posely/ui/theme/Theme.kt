package com.example.posely.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = TealDeep,
    onPrimary = Color.White,
    primaryContainer = TealSoft,
    onPrimaryContainer = TealDeep,
    secondary = BlueDeep,
    onSecondary = Color.White,
    secondaryContainer = BlueSoft,
    onSecondaryContainer = BlueDeep,
    background = CanvasLight,
    onBackground = Ink,
    surface = SurfaceLight,
    onSurface = Ink,
    surfaceVariant = TealSoft,
    onSurfaceVariant = InkMuted,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
)

private val DarkColors = darkColorScheme(
    primary = TealMid,
    onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF0B4A44),
    onPrimaryContainer = TealSoft,
    secondary = BlueMid,
    onSecondary = Color(0xFF00174A),
    secondaryContainer = Color(0xFF16305F),
    onSecondaryContainer = BlueSoft,
    background = CanvasDark,
    onBackground = InkOnDark,
    surface = SurfaceDark,
    onSurface = InkOnDark,
    surfaceVariant = OutlineDark,
    onSurfaceVariant = InkMutedOnDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
)

@Composable
fun PoselyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
