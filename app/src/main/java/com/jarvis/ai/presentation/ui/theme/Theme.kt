package com.jarvis.ai.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JarvisDarkColorScheme = darkColorScheme(
    primary = JarvisBlue,
    onPrimary = JarvisDark,
    secondary = JarvisCyan,
    onSecondary = JarvisDark,
    tertiary = JarvisGold,
    background = JarvisDark,
    onBackground = JarvisTextPrimary,
    surface = JarvisDarkSurface,
    onSurface = JarvisTextPrimary,
    surfaceVariant = JarvisCardBg,
    onSurfaceVariant = JarvisTextSecondary,
    error = JarvisRed,
    outline = JarvisBlue.copy(alpha = 0.3f)
)

@Composable
fun JarvisAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JarvisDarkColorScheme,
        typography = JarvisTypography,
        content = content
    )
}
