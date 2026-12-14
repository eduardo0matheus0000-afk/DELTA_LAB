package com.deltalab.app.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Lime = Color(0xFFC5F467)
private val MilitaryGreen = Color(0xFF788B51)
private val Ink = Color(0xFF0B0D0B)
private val Graphite = Color(0xFF171A17)
private val Card = Color(0xFF202420)
private val Text = Color(0xFFE7EAE3)
private val Muted = Color(0xFF9BA396)

private val DeltaDarkColors = darkColorScheme(
    primary = Lime,
    onPrimary = Ink,
    secondary = MilitaryGreen,
    background = Ink,
    onBackground = Text,
    surface = Graphite,
    onSurface = Text,
    surfaceVariant = Card,
    onSurfaceVariant = Muted,
    outline = Color(0xFF3B4338)
)

private val DeltaLightColors = lightColorScheme(
    primary = Color(0xFF435B1E),
    onPrimary = Color.White,
    secondary = MilitaryGreen,
    background = Color(0xFFF2F4EE),
    onBackground = Color(0xFF171A17),
    surface = Color.White,
    onSurface = Color(0xFF171A17),
    surfaceVariant = Color(0xFFE5E9DF),
    onSurfaceVariant = Color(0xFF4F5948),
    outline = Color(0xFF78816F)
)

@Composable
fun DeltaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DeltaDarkColors else DeltaLightColors,
        content = content
    )
}
