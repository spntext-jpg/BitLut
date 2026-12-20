package com.openhealth.sync.premium

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompactGlassV7Test {
    @Test
    fun compactHeightPreservesTouchTarget() {
        assertEquals(52, CompactGlassMetrics108.Height)
        assertTrue(
            CompactGlassMetrics108.Height >= CompactGlassMetrics108.TouchTarget,
        )
        assertTrue(CompactGlassMetrics108.TouchTarget >= 48)
    }

    @Test
    fun lightGlassIsActuallyTranslucent() {
        assertTrue(CompactGlassMetrics108.LightTopAlpha in 0.01f..0.2f)
        assertTrue(CompactGlassMetrics108.LightBottomAlpha in 0.01f..0.25f)
    }

    @Test
    fun darkGlassIsActuallyTranslucent() {
        assertTrue(CompactGlassMetrics108.DarkTopAlpha in 0.01f..0.2f)
        assertTrue(CompactGlassMetrics108.DarkBottomAlpha in 0.01f..0.25f)
    }

    @Test
    fun appSurfaceControlsTheme() {
        assertTrue(CompactGlassMetrics108.dark(0.03f))
        assertFalse(CompactGlassMetrics108.dark(0.93f))
        assertFalse(CompactGlassMetrics108.dark(0.42f))
    }

    @Test
    fun marginsKeepFourTargetsOnSmallPhones() {
        for (width in listOf(320, 360, 411, 480, 600)) {
            val available = width - 2 * CompactGlassMetrics108.margin(width) - 6
            assertTrue(available >= 4 * CompactGlassMetrics108.TouchTarget)
        }
    }

    @Test
    fun measuredNavigationOverlapProtectsFinalCard() {
        assertEquals(
            72,
            CompactGlassMetrics108.overlap(800, 738, 10, 180),
        )
    }

    @Test
    fun noDoublePaddingAboveNavigation() {
        assertEquals(
            0,
            CompactGlassMetrics108.overlap(700, 738, 10, 180),
        )
    }

    @Test
    fun missingNavigationDoesNotReserveSpace() {
        assertEquals(
            0,
            CompactGlassMetrics108.overlap(800, Int.MIN_VALUE, 10, 180),
        )
    }

    @Test
    fun invalidCoordinatesAreBounded() {
        assertEquals(
            180,
            CompactGlassMetrics108.overlap(10000, -1000, 10, 180),
        )
        assertEquals(
            0,
            CompactGlassMetrics108.overlap(0, 500, 10, 180),
        )
    }

    @Test
    fun tabSemanticMapping() {
        assertEquals(0, CompactGlassMetrics108.section("SUMMARY", 3))
        assertEquals(1, CompactGlassMetrics108.section("WORKOUTS", 0))
        assertEquals(2, CompactGlassMetrics108.section("NUTRITION", 1))
        assertEquals(3, CompactGlassMetrics108.section("SETTINGS", 2))
    }

    @Test
    fun shawarmaSynonyms() {
        val index = StreetSearchRules108.normalize(
            "Шаурма с курицей Shawarma",
        )
        assertTrue(StreetSearchRules108.matches(index, "шаурма"))
        assertTrue(StreetSearchRules108.matches(index, "шаверма"))
        assertTrue(StreetSearchRules108.matches(index, "шавуха"))
        assertTrue(StreetSearchRules108.matches(index, "shaurma"))
    }

    @Test
    fun burgerKingAliases() {
        val index = StreetSearchRules108.normalize(
            "Бургер Кинг Воппер Burger King Whopper",
        )
        assertTrue(StreetSearchRules108.matches(index, "Бургер Кинг"))
        assertTrue(StreetSearchRules108.matches(index, "бургеркинг"))
        assertTrue(StreetSearchRules108.matches(index, "БК"))
        assertTrue(StreetSearchRules108.matches(index, "вопер"))
        assertTrue(StreetSearchRules108.matches(index, "Whopper"))
    }

    @Test
    fun cheeseburgerTypo() {
        val index = StreetSearchRules108.normalize("Чизбургер")
        assertTrue(StreetSearchRules108.matches(index, "чизбергер"))
    }

    @Test
    fun multiWordQueryRequiresAllWords() {
        val index = StreetSearchRules108.normalize("Шаурма с курицей")
        assertTrue(StreetSearchRules108.matches(index, "курицей шаурма"))
        assertFalse(StreetSearchRules108.matches(index, "шаурма говядина"))
    }

    @Test
    fun caseAndYoNormalization() {
        assertEquals(
            "денер кебаб",
            StreetSearchRules108.normalize("  ДЁНЕР-КЕБАБ "),
        )
    }

    @Test
    fun correctMassScaling() {
        assertEquals(
            625.0,
            StreetSearchRules108.scale(250.0, 100.0, 250.0),
            0.00001,
        )
    }

    @Test
    fun zeroMassIsRejected() {
        assertFalse(StreetSearchRules108.validAmount(0.0, 200.0))
        assertFalse(StreetSearchRules108.validAmount(100.0, 0.0))
    }

    @Test
    fun invalidValuesAreRejected() {
        assertFalse(StreetSearchRules108.validAmount(Double.NaN, 200.0))
        assertFalse(StreetSearchRules108.validAmount(200.0, Double.NaN))
        assertFalse(
            StreetSearchRules108.validAmount(Double.POSITIVE_INFINITY, 200.0),
        )
    }

    @Test
    fun journalBoundsArePreserved() {
        assertTrue(StreetSearchRules108.validAmount(5000.0, 9999.0))
        assertFalse(StreetSearchRules108.validAmount(5000.1, 9999.0))
        assertFalse(StreetSearchRules108.validAmount(5000.0, 10000.0))
    }

    @Test
    fun validRestaurantWeight() {
        assertTrue(StreetSearchRules108.validAmount(100.0, 250.0))
        assertTrue(StreetSearchRules108.validAmount(245.0, 612.5))
    }
}
