package com.holiday.travel.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.holiday.travel.R

// jakarta.ttf adalah font variabel; satu berkas melayani semua ketebalan.
@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: Int) = Font(
    R.font.jakarta, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

val Jakarta = FontFamily(jakarta(400), jakarta(500), jakarta(600), jakarta(700), jakarta(800))
val Mono = FontFamily.Monospace

private fun style(size: Int, line: Int, weight: Int, tracking: Double = 0.0, family: FontFamily = Jakarta) =
    TextStyle(fontFamily = family, fontSize = size.sp, lineHeight = line.sp,
        fontWeight = FontWeight(weight), letterSpacing = tracking.sp)

val HolidayType = Typography(
    displaySmall = style(30, 36, 800, -0.4),
    headlineLarge = style(28, 34, 700, -0.3),
    headlineMedium = style(22, 28, 700, -0.2),
    titleLarge = style(18, 24, 700, -0.1),
    titleMedium = style(16, 22, 600),
    bodyLarge = style(16, 24, 400),
    bodyMedium = style(14, 20, 400),
    bodySmall = style(12, 18, 400, 0.1),
    labelLarge = style(15, 20, 600),
    labelMedium = style(13, 18, 600, 0.1),
    labelSmall = style(11, 16, 600, 0.2),
)

val MonoLarge = style(22, 28, 600, family = Mono)
val MonoSmall = style(13, 18, 500, family = Mono)
