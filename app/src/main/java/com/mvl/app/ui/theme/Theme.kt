package com.mvl.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Yellow = Color(0xFFFFCC00)
val DarkYellow = Color(0xFFE6B800)
val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFF5F5F5)
val TextGray = Color(0xFF888888)

private val LightColors = lightColorScheme(
    primary = Yellow,
    onPrimary = Black,
    secondary = Black,
    onSecondary = White,
    background = White,
    surface = White,
    onBackground = Black,
    onSurface = Black
)

@Composable
fun MVLTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
