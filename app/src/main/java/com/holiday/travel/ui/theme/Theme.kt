package com.holiday.travel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Scheme = lightColorScheme(
    primary = HolidayColors.Brand,
    onPrimary = HolidayColors.OnBrand,
    primaryContainer = HolidayColors.Mist,
    onPrimaryContainer = HolidayColors.OnMist,
    secondary = HolidayColors.Deep,
    onSecondary = HolidayColors.OnBrand,
    secondaryContainer = HolidayColors.Mist,
    onSecondaryContainer = HolidayColors.OnMist,
    tertiary = HolidayColors.Promo,
    onTertiary = HolidayColors.OnPromo,
    tertiaryContainer = HolidayColors.PromoSoft,
    onTertiaryContainer = HolidayColors.OnPromoSoft,
    error = HolidayColors.Error,
    onError = HolidayColors.OnBrand,
    errorContainer = HolidayColors.ErrorSoft,
    onErrorContainer = HolidayColors.OnErrorSoft,
    background = HolidayColors.Background,
    onBackground = HolidayColors.Ink,
    surface = HolidayColors.Surface,
    onSurface = HolidayColors.Ink,
    surfaceVariant = HolidayColors.SurfaceLow,
    onSurfaceVariant = HolidayColors.InkMuted,
    surfaceContainerLowest = HolidayColors.Surface,
    surfaceContainerLow = HolidayColors.SurfaceLow,
    surfaceContainer = HolidayColors.Surface,
    surfaceContainerHigh = HolidayColors.Surface,
    outline = HolidayColors.Outline,
    outlineVariant = HolidayColors.OutlineSoft,
)

/** Hanya tema terang: desain Stitch belum punya layar gelap yang disetujui. */
@Composable
fun HolidayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = HolidayType, shapes = HolidayShapes, content = content)
}
