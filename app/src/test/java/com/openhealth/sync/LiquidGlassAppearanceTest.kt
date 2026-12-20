package com.openhealth.sync.premium

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidGlassAppearanceTest {
    @Test
    fun lightApplicationThemeUsesLightNavigation() {
        assertFalse(
            LiquidGlassAppearanceV62.isDark(0.95f),
        )
    }

    @Test
    fun darkApplicationThemeUsesDarkNavigation() {
        assertTrue(
            LiquidGlassAppearanceV62.isDark(0.025f),
        )
    }

    @Test
    fun switchingApplicationThemeChangesClassification() {
        val dark = LiquidGlassAppearanceV62.isDark(0.04f)
        val light = LiquidGlassAppearanceV62.isDark(0.92f)

        assertTrue(dark)
        assertFalse(light)
    }

    @Test
    fun themeThresholdHasDeterministicBoundary() {
        assertFalse(
            LiquidGlassAppearanceV62.isDark(
                LiquidGlassAppearanceV62.DarkThreshold,
            ),
        )

        assertTrue(
            LiquidGlassAppearanceV62.isDark(
                LiquidGlassAppearanceV62.DarkThreshold - 0.01f,
            ),
        )
    }

    @Test
    fun standardGlassRetainsMoreThanHalfTransparency() {
        for (dark in listOf(false, true)) {
            assertTrue(
                LiquidGlassAppearanceV62.topAlpha(
                    dark = dark,
                    reduced = false,
                ) < 0.5f,
            )

            assertTrue(
                LiquidGlassAppearanceV62.bottomAlpha(
                    dark = dark,
                    reduced = false,
                ) < 0.5f,
            )
        }
    }

    @Test
    fun fallbackNeverBecomesOpaque() {
        for (dark in listOf(false, true)) {
            assertTrue(
                LiquidGlassAppearanceV62.topAlpha(
                    dark = dark,
                    reduced = true,
                ) in 0.1f..0.75f,
            )

            assertTrue(
                LiquidGlassAppearanceV62.bottomAlpha(
                    dark = dark,
                    reduced = true,
                ) in 0.1f..0.75f,
            )
        }
    }

    @Test
    fun fallbackIncreasesContrastWithoutOpaqueFoundation() {
        for (dark in listOf(false, true)) {
            val regular = LiquidGlassAppearanceV62.bottomAlpha(
                dark = dark,
                reduced = false,
            )

            val reduced = LiquidGlassAppearanceV62.bottomAlpha(
                dark = dark,
                reduced = true,
            )

            assertTrue(reduced > regular)
            assertTrue(reduced < 1f)
        }
    }

    @Test
    fun gradientHasIncreasingOpacityTowardBottom() {
        for (dark in listOf(false, true)) {
            for (reduced in listOf(false, true)) {
                val top = LiquidGlassAppearanceV62.topAlpha(
                    dark = dark,
                    reduced = reduced,
                )

                val bottom = LiquidGlassAppearanceV62.bottomAlpha(
                    dark = dark,
                    reduced = reduced,
                )

                assertTrue(top < bottom)
                assertTrue(top > 0f)
                assertTrue(bottom < 1f)
            }
        }
    }

    @Test
    fun lightModeUsesExpectedGlassAlpha() {
        assertEquals(
            0.30f,
            LiquidGlassAppearanceV62.topAlpha(
                dark = false,
                reduced = false,
            ),
            0.0001f,
        )
    }

    @Test
    fun invalidLuminanceDoesNotForceDarkTheme() {
        assertFalse(
            LiquidGlassAppearanceV62.isDark(Float.NaN),
        )
    }
}
