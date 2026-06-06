package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CustomDarkColorScheme = darkColorScheme(
    primary = CosmicPrimary,
    onPrimary = CosmosDarkBg,
    secondary = CosmicSecondary,
    onSecondary = CosmosDarkBg,
    tertiary = CosmicTertiary,
    onTertiary = CosmosDarkBg,
    background = CosmosDarkBg,
    onBackground = CosmicTextPrimary,
    surface = CosmicCardBg,
    onSurface = CosmicTextPrimary,
    error = CosmicError,
    onError = CosmosDarkBg
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CustomDarkColorScheme,
        typography = Typography,
        content = content
    )
}
