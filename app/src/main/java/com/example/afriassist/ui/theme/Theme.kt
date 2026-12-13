package com.example.afriassist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkSurface = Color(0xFF192D51)
private val DarkSurfaceVariant = Color(0xFF293F68)
private val DarkOutline = Color(0xFF354C75)

private val RelayLightColorScheme = lightColorScheme(
    primary = RelayPrimaryBlue,
    onPrimary = RelayCardWhite,
    background = RelayCanvas,
    onBackground = RelayNavy,
    surface = RelayCardWhite,
    onSurface = RelayNavy,
    surfaceVariant = RelayTintBlue,
    onSurfaceVariant = RelayTextMuted,
    outline = RelayBorderGray
)

private val RelayDarkColorScheme = darkColorScheme(
    primary = RelayGold,
    onPrimary = RelayNavy,
    background = RelayNavy,
    onBackground = RelayCardWhite,
    surface = DarkSurface,
    onSurface = RelayCardWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = RelayBorderGray,
    outline = DarkOutline
)

@Composable
fun AfriAssistTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) RelayDarkColorScheme else RelayLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
