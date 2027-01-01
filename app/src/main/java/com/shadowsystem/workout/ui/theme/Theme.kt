package com.shadowsystem.workout.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ShadowSystemColorScheme = darkColorScheme(
    primary = MonarchPurplePrimary,
    secondary = MonarchPurpleGlow,
    tertiary = SystemCyan,
    background = ShadowBackground,
    surface = ShadowSurfaceCard,
    error = PenaltyCrimson,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onError = TextPrimary
)

@Composable
fun ShadowSystemTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShadowSystemColorScheme,
        content = content
    )
}
