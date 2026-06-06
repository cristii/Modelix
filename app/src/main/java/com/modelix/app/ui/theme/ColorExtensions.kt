package com.modelix.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.modelix.app.core.scene.ColorRgba

fun ColorRgba.toComposeColor(): Color {
    return Color(
        red = r.coerceIn(0f, 1f),
        green = g.coerceIn(0f, 1f),
        blue = b.coerceIn(0f, 1f),
        alpha = a.coerceIn(0f, 1f)
    )
}
