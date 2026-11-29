package com.play4u.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AmoledBlack = Color(0xFF000000)
val SurfaceDark = Color(0xFF0E0E14)
val CardDark = Color(0xFF161620)
val Play4uPurple = Color(0xFF8957F5)
val Play4uPurpleLight = Color(0xFFB69AFF)
val TextMuted = Color(0xFF8E8EA0)

private val Play4uDarkScheme = darkColorScheme(
    primary = Play4uPurple,
    onPrimary = Color.White,
    background = AmoledBlack,
    onBackground = Color.White,
    surface = SurfaceDark,
    onSurface = Color.White,
    secondary = Play4uPurpleLight
)

@Composable
fun Play4uTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Play4uDarkScheme,
        typography = Typography(),
        content = content
    )
}
