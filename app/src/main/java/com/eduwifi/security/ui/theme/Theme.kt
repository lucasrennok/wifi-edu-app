package com.eduwifi.security.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Blue = Color(0xFF2E6AD6)
private val BlueDark = Color(0xFF8AB4FF)
private val Green = Color(0xFF2E9E5B)
private val Amber = Color(0xFFC77F00)
private val Red = Color(0xFFC62828)

val SignalGood = Green
val SignalMedium = Amber
val SignalWeak = Red

private val LightColors = lightColorScheme(
    primary = Blue,
    secondary = Green,
    error = Red
)

private val DarkColors = darkColorScheme(
    primary = BlueDark,
    secondary = Green,
    error = Red
)

@Composable
fun WifiSecEduTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
