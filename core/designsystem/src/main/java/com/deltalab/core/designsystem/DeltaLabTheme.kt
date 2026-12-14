package com.deltalab.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private data class DeltaPalette(
    val graphite: Color,
    val panel: Color,
    val raisedPanel: Color,
    val lime: Color,
    val militaryGreen: Color,
    val primaryText: Color,
    val mutedText: Color,
    val borderGreen: Color,
)

private val DarkPalette = DeltaPalette(
    graphite = Color(0xFF0B0D0B),
    panel = Color(0xFF151915),
    raisedPanel = Color(0xFF1D231D),
    lime = Color(0xFFB8F238),
    militaryGreen = Color(0xFF687A38),
    primaryText = Color(0xFFE7EBE4),
    mutedText = Color(0xFFA0A89D),
    borderGreen = Color(0xFF303A2B),
)

private val LightPalette = DeltaPalette(
    graphite = Color(0xFFF2F4EE),
    panel = Color(0xFFFFFFFF),
    raisedPanel = Color(0xFFE5E9DF),
    lime = Color(0xFF435B1E),
    militaryGreen = Color(0xFF687A38),
    primaryText = Color(0xFF171A17),
    mutedText = Color(0xFF4F5948),
    borderGreen = Color(0xFFC5CCBC),
)

private val LocalDeltaPalette = staticCompositionLocalOf { DarkPalette }

val Graphite: Color
    @Composable get() = LocalDeltaPalette.current.graphite
val Panel: Color
    @Composable get() = LocalDeltaPalette.current.panel
val RaisedPanel: Color
    @Composable get() = LocalDeltaPalette.current.raisedPanel
val DeltaLime: Color
    @Composable get() = LocalDeltaPalette.current.lime
val MilitaryGreen: Color
    @Composable get() = LocalDeltaPalette.current.militaryGreen
val PrimaryText: Color
    @Composable get() = LocalDeltaPalette.current.primaryText
val MutedText: Color
    @Composable get() = LocalDeltaPalette.current.mutedText
val BorderGreen: Color
    @Composable get() = LocalDeltaPalette.current.borderGreen

@Composable
fun DeltaLabTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.lime,
            onPrimary = palette.graphite,
            secondary = palette.militaryGreen,
            onSecondary = palette.primaryText,
            background = palette.graphite,
            onBackground = palette.primaryText,
            surface = palette.panel,
            onSurface = palette.primaryText,
            surfaceVariant = palette.raisedPanel,
            onSurfaceVariant = palette.mutedText,
            outline = palette.borderGreen,
        )
    } else {
        lightColorScheme(
            primary = palette.lime,
            onPrimary = Color.White,
            secondary = palette.militaryGreen,
            onSecondary = Color.White,
            background = palette.graphite,
            onBackground = palette.primaryText,
            surface = palette.panel,
            onSurface = palette.primaryText,
            surfaceVariant = palette.raisedPanel,
            onSurfaceVariant = palette.mutedText,
            outline = palette.borderGreen,
        )
    }

    CompositionLocalProvider(LocalDeltaPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
