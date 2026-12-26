package com.voiceguard.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeuralCyan,
    onPrimary = Color.Black,
    secondary = SafeEmerald,
    onSecondary = Color.Black,
    tertiary = NeuralPurple,
    background = CyberDarkBackground,
    onBackground = TextPrimary,
    surface = CyberDarkSurface,
    onSurface = TextPrimary,
    error = ThreatCrimson,
    onError = Color.White
)

@Composable
fun VoiceGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
