package com.example.afriassist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RelayColorScheme = lightColorScheme(
    primary = RelayPrimaryBlue,
    onPrimary = RelayCardWhite,
    primaryContainer = RelayTintBlue,
    onPrimaryContainer = RelayNavy,
    background = RelayCanvas,
    onBackground = RelayNavy,
    surface = RelayCardWhite,
    onSurface = RelayNavy,
    outline = RelayBorderGray
)

@Composable
fun AfriAssistTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RelayColorScheme,
        typography = Typography,
        content = content
    )
}
