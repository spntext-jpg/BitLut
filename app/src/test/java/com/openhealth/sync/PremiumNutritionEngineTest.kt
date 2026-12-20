package com.openhealth.sync.premium

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PremiumNutritionEngineTest {
    private val food = PremiumFood(
        id = "test",
        name = "Test",
        grams = 100.0,
        nutrients = PremiumNutrients(120.0, 10.0, 4.0, 12.0),
    )

    @Test
    fun portionsScaleWithoutRoundingEarly() {
        val values = food.portion(150.0)

        assertEquals(180.0, values.kcal, 0.00001)
        assertEquals(15.0, values.protein, 0.00001)
        assertEquals(6.0, values.fat, 0.00001)
        assertEquals(18.0, values.carbs, 0.00001)
    }

    @Test
    fun negativePortionsAreRejected() {
        assertTrue(runCatching { food.portion(-1.0) }.isFailure)
        assertTrue(runCatching { food.portion(Double.NaN) }.isFailure)
        assertTrue(runCatching { food.portion(5001.0) }.isFailure)
    }

    @Test
    fun validEan13Passes() {
        assertTrue(PremiumNutritionEngine.validGtin("4006381333931"))
    }

    @Test
    fun validUpcPasses() {
        assertTrue(PremiumNutritionEngine.validGtin("036000291452"))
    }

    @Test
    fun validEan8Passes() {
        assertTrue(PremiumNutritionEngine.validGtin("96385074"))
    }

    @Test
    fun invalidBarcodesAreRejected() {
        assertFalse(PremiumNutritionEngine.validGtin("4006381333932"))
        assertFalse(PremiumNutritionEngine.validGtin("00000000"))
        assertFalse(PremiumNutritionEngine.validGtin("123"))
        assertFalse(PremiumNutritionEngine.validGtin("400638133393X"))
    }

    @Test
    fun canonicalBarcodePreservesLeadingZeroes() {
        assertEquals(
            "00036000291452",
            PremiumNutritionEngine.canonicalGtin("036000291452"),
        )

        assertNull(PremiumNutritionEngine.canonicalGtin("bad"))
    }

    @Test
    fun weeklyReportDoesNotTreatMissingDaysAsFoodEntries() {
        val report = PremiumNutritionEngine.report(
            end = 100L,
            length = 7,
            entries = listOf(
                94L to 250.0,
                100L to 750.0,
                100L to 250.0,
                93L to 900.0,
                101L to 500.0,
            ),
        )

        assertEquals(7, report.days.size)
        assertEquals(2, report.recordedDays)
        assertEquals(3, report.entries)
        assertEquals(1250.0, report.kcal, 0.00001)
        assertEquals(625.0, report.averageRecordedDay, 0.00001)
    }

    @Test
    fun emptyReportHasNoArtificialData() {
        val report = PremiumNutritionEngine.report(10L, 7, emptyList())

        assertEquals(0, report.recordedDays)
        assertEquals(0.0, report.kcal, 0.00001)
        assertEquals(0.0, report.averageRecordedDay, 0.00001)
    }

    @Test
    fun leapYearMonthIsCalculatedCorrectly() {
        val date = LocalDate.of(2024, 2, 29)

        val report = PremiumNutritionEngine.month(date, emptyList())

        assertEquals(29, report.days.size)
        assertEquals(
            LocalDate.of(2024, 2, 1).toEpochDay(),
            report.start,
        )
    }

    @Test
    fun recentItemsRemainUniqueAndBounded() {
        val recent = PremiumNutritionEngine.recent(
            listOf("a", "b", "c", "a"),
            "b",
            3,
        )

        assertEquals(listOf("b", "a", "c"), recent)
    }

    @Test
    fun customRecipeAggregatesIngredientWeights() {
        val result = PremiumNutritionEngine.recipe(
            "custom-1",
            "Example",
            listOf(
                food to 100.0,
                food.copy(id = "other") to 50.0,
            ),
        )

        assertEquals(150.0, result.grams, 0.00001)
        assertEquals(180.0, result.nutrients.kcal, 0.00001)
        assertEquals(2, result.ingredients.size)
    }

    @Test
    fun duplicateRecipeIngredientsAreRejected() {
        assertTrue(
            runCatching {
                PremiumNutritionEngine.recipe(
                    "custom-1",
                    "Duplicate",
                    listOf(food to 10.0, food to 20.0),
                )
            }.isFailure,
        )
    }

    @Test
    fun emptyRecipeIsRejected() {
        assertTrue(
            runCatching {
                PremiumNutritionEngine.recipe(
                    "custom-1",
                    "Empty",
                    emptyList(),
                )
            }.isFailure,
        )
    }

    @Test
    fun searchIsCaseInsensitiveAndNormalizesRussianYo() {
        assertEquals(
            "свекла",
            PremiumNutritionEngine.searchKey(" СвЁкла "),
        )
    }

    @Test
    fun chartIndexHandlesInvalidInputAndBounds() {
        assertEquals(0, PremiumNutritionEngine.chartIndex(0f, 0f, 7))
        assertEquals(0, PremiumNutritionEngine.chartIndex(-1f, 100f, 7))
        assertEquals(6, PremiumNutritionEngine.chartIndex(500f, 100f, 7))
        assertEquals(3, PremiumNutritionEngine.chartIndex(50f, 100f, 7))
        assertEquals(0, PremiumNutritionEngine.chartIndex(Float.NaN, 100f, 7))
    }

    @Test
    fun reportRejectsNonFiniteCalories() {
        val report = PremiumNutritionEngine.report(
            end = 1L,
            length = 1,
            entries = listOf(
                1L to Double.NaN,
                1L to Double.POSITIVE_INFINITY,
                1L to -10.0,
                1L to 180.0,
            ),
        )

        assertEquals(1, report.entries)
        assertEquals(180.0, report.kcal, 0.00001)
    }
}
