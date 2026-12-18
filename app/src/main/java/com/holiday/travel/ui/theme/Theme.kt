package com.holiday.travel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import android.content.SharedPreferences
import androidx.compose.runtime.Composable

// The app uses one device-wide palette, including in non-composable drawing code.
internal class ThemeSettings {
    private val palette = mutableStateOf(HolidayPalette(false))
    val colors get() = palette.value

    fun load(prefs: SharedPreferences) {
        select(prefs.getBoolean("dark_mode", false))
    }

    fun save(prefs: SharedPreferences, dark: Boolean) {
        prefs.edit().putBoolean("dark_mode", dark).apply()
        select(dark)
    }

    private fun select(dark: Boolean) {
        if (colors.dark != dark) palette.value = HolidayPalette(dark)
    }
}

internal val appTheme = ThemeSettings()
val HolidayColors get() = appTheme.colors

private fun scheme(colors: HolidayPalette) = (if (colors.dark) darkColorScheme() else lightColorScheme()).copy(
    primary = colors.Brand,
    onPrimary = colors.OnBrand,
    primaryContainer = colors.Mist,
    onPrimaryContainer = colors.OnMist,
    secondary = colors.DeepFill,
    onSecondary = colors.OnBrand,
    secondaryContainer = colors.Mist,
    onSecondaryContainer = colors.OnMist,
    tertiary = colors.Promo,
    onTertiary = colors.OnPromo,
    tertiaryContainer = colors.PromoSoft,
    onTertiaryContainer = colors.OnPromoSoft,
    error = colors.Error,
    onError = colors.OnError,
    errorContainer = colors.ErrorSoft,
    onErrorContainer = colors.OnErrorSoft,
    background = colors.Background,
    onBackground = colors.Ink,
    surface = colors.Surface,
    onSurface = colors.Ink,
    surfaceVariant = colors.SurfaceLow,
    onSurfaceVariant = colors.InkMuted,
    surfaceContainerLowest = colors.Surface,
    surfaceContainerLow = colors.SurfaceLow,
    surfaceContainer = colors.Surface,
    surfaceContainerHigh = colors.Surface,
    outline = colors.Outline,
    outlineVariant = colors.OutlineSoft,
)

@Composable
fun HolidayTheme(content: @Composable () -> Unit) {
    val colors = HolidayColors
    MaterialTheme(colorScheme = remember(colors) { scheme(colors) }, typography = HolidayType, shapes = HolidayShapes, content = content)
}
