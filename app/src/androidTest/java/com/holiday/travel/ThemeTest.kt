package com.holiday.travel

import android.content.Context
import androidx.compose.ui.graphics.luminance
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.holiday.travel.ui.theme.HolidayPalette
import com.holiday.travel.ui.theme.ThemeSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeTest {
    @Test
    fun lightByDefaultAndBothSelectionsSurviveReload() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("theme_test", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        try {
            val settings = ThemeSettings()
            settings.load(prefs)
            assertFalse(settings.colors.dark)
            settings.save(prefs, true)
            assertTrue(settings.colors.dark)
            val restored = ThemeSettings()
            restored.load(prefs)
            assertTrue(restored.colors.dark)
            restored.save(prefs, false)
            settings.load(prefs)
            assertFalse(settings.colors.dark)
        } finally {
            prefs.edit().clear().apply()
        }
    }

    @Test
    fun darkTextAndBackgroundPairsHaveSufficientContrast() {
        with(HolidayPalette(true)) {
            val pairs = listOf(
                Ink to Background, Ink to Surface, InkMuted to SurfaceLow,
                BrandText to Surface, OnBrand to Brand, OnMist to Mist,
                OnPromo to Promo, OnPromoSoft to PromoSoft, OnSandSoft to SandSoft,
                OnError to Error, OnErrorSoft to ErrorSoft
            )
            for ((text, background) in pairs) {
                val a = text.luminance()
                val b = background.luminance()
                val ratio = (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
                assertTrue("$text on $background has contrast $ratio", ratio >= 4.5f)
            }
        }
    }
}
