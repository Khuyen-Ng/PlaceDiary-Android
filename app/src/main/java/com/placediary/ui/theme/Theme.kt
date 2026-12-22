package com.placediary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private fun lightColors() = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = TextOnPrimary,
    primaryContainer = BrandPrimarySoft,
    onPrimaryContainer = BrandPrimaryDark,
    secondary = BrandGroup,
    secondaryContainer = BrandGroupSoft,
    background = BgCanvas,
    onBackground = TextPrimary,
    surface = BgSurface,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = BorderDefault,
    error = StatusDanger,
    errorContainer = StatusDangerSoft,
)

@Composable
fun PlaceDiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColors(),
        typography = AppTypography,
        content = content,
    )
}
