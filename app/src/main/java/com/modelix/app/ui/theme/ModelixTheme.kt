package com.modelix.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ModelixPurple = Color(0xFF7455FF)
val ModelixPurpleDeep = Color(0xFF4323B7)
val ModelixPanel = Color(0xFF15171C)
val ModelixPanelHigh = Color(0xFF1D2027)
val ModelixViewport = Color(0xFF0B0D11)

private val DarkColorScheme = darkColorScheme(
    primary = ModelixPurple,
    secondary = Color(0xFFB7A7FF),
    tertiary = Color(0xFFFFB65C),
    background = Color(0xFF080A0E),
    surface = ModelixPanel,
    surfaceVariant = ModelixPanelHigh,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFF2F0FA),
    onSurface = Color(0xFFF2F0FA),
    onSurfaceVariant = Color(0xFFC8C4D4)
)

@Composable
fun ModelixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
