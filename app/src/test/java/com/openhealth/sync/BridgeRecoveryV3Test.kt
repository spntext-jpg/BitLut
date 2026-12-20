package com.openhealth.sync

// BITLUT_HEALTH_RECOVERY_V3

import com.openhealth.sync.config.FoodEntry
import com.openhealth.sync.config.MealIngredient
import com.openhealth.sync.config.MealType
import com.openhealth.sync.config.NutritionJournalPrefs
import com.openhealth.sync.config.NutritionTotals
import com.openhealth.sync.data.ActivitySessionData
import com.openhealth.sync.data.BridgeDataRules
import com.openhealth.sync.data.FoodCatalog
import com.openhealth.sync.data.MealRecipeCatalog
import com.openhealth.sync.data.WriteSnapshotResult
import java.io.File
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class BridgeRecoveryV3Test {
    @Test
    fun huaweiTimestampUnitsAreNormalized() {
        val now = 1_800_000_000_000L
        val expected = 1_700_000_000_000L

        assertEquals(expected, BridgeDataRules.timestampMillis(1_700_000_000L, now))
        assertEquals(expected, BridgeDataRules.timestampMillis(expected, now))
        assertEquals(expected, BridgeDataRules.timestampMillis(expected * 1000L, now))
        assertEquals(expected, BridgeDataRules.timestampMillis(expected * 1_000_000L, now))
        assertEquals(
            expected,
            BridgeDataRules.timestampMillis(Instant.ofEpochMilli(expected).toString(), now)
        )
    }

    @Test
    fun invalidTimestampsAreRejected() {
        val now = 1_800_000_000_000L
        assertNull(BridgeDataRules.timestampMillis(null, now))
        assertNull(BridgeDataRules.timestampMillis(-1L, now))
        assertNull(BridgeDataRules.timestampMillis(0L, now))
        assertNull(BridgeDataRules.timestampMillis("broken", now))
        assertNull(BridgeDataRules.timestampMillis(Double.NaN, now))
        assertNull(BridgeDataRules.timestampMillis(now + 3_600_000L, now))
    }

    @Test
    fun exactWorkoutDuplicatePreservesRicherRealRecord() {
        val short = ActivitySessionData(
            startTimeMs = 1_700_000_000_000L,
            endTimeMs = 1_700_003_600_000L,
            title = "Walk"
        )
        val full = short.copy(distanceMeters = 4000.0, steps = 5100L)
        assertEquals(
            listOf(full),
            BridgeDataRules.preferRichSessions(listOf(short, full))
        )
        assertEquals(
            listOf(full),
            BridgeDataRules.preferRichSessions(listOf(full, short))
        )
    }

    @Test
    fun stepScopeIsUnambiguous() {
        assertTrue(BridgeDataRules.isDailySteps("bitlut_steps_daily_20261201"))
        assertTrue(BridgeDataRules.isSessionSteps("bitlut_exercise_steps_100_200"))
        assertFalse(BridgeDataRules.isSessionSteps("bitlut_steps_daily_20261201"))
        assertFalse(BridgeDataRules.isSessionSteps(null))
        assertTrue(BridgeDataRules.isSessionDistance("bitlut_exercise_distance_100_200"))
    }

    @Test
    fun missingAndInvalidMetricsAreNeverAccepted() {
        assertFalse(BridgeDataRules.validMetric(null))
        assertFalse(BridgeDataRules.validMetric(Double.NaN))
        assertFalse(BridgeDataRules.validMetric(Double.POSITIVE_INFINITY))
        assertFalse(BridgeDataRules.validMetric(-1.0))
        assertTrue(BridgeDataRules.validMetric(1.0))
        assertFalse(BridgeDataRules.validInterval(10L, 10L))
        assertFalse(BridgeDataRules.validInterval(20L, 10L))
        assertTrue(BridgeDataRules.validInterval(10L, 20L))
    }

    @Test
    fun partialPermissionIsNotFullSuccess() {
        val result = WriteSnapshotResult(
            succeededCategories = setOf("steps"),
            failedCategories = setOf("distance"),
            deniedCategories = setOf("distance")
        )
        assertFalse(result.allSucceeded)
        assertTrue(result.anySucceeded)
        assertFalse(result.allFailed)
        assertEquals(setOf("distance"), result.deniedCategories)
    }

    @Test
    fun popularRecipesAreSearchableInBothLanguages() {
        for (query in listOf(
            "сырники", "сырник", "бутерброды", "яичница",
            "глазунья", "syrniki", "sandwich", "fried eggs",
            "творог", "капучино", "овсянка"
        )) {
            assertTrue(query, MealRecipeCatalog.search(query).isNotEmpty())
        }
    }

    @Test
    fun dashboardRecipeSurvivesJsonRoundTripWithSelectedDate() {
        val foods = FoodCatalog.parse(
            File("src/main/assets/foods_v1.json").readText()
        ).associateBy { it.id }

        val preset = MealRecipeCatalog.presets.first { it.id == "syrniki_sourcream" }

        val ingredients = preset.ingredients.map { (id, grams) ->
            val food = requireNotNull(foods[id])
            MealIngredient.fromFood(food, food.nameRu, grams)
        }

        val total = MealIngredient.total(ingredients)
        val day = 20_500L
        val entry = FoodEntry(
            id = 9_001L,
            epochDay = day,
            meal = MealType.BREAKFAST,
            name = preset.nameRu,
            kcal = total.kcal,
            grams = total.grams,
            protein = total.protein,
            fat = total.fat,
            carbs = total.carbs,
            ingredients = ingredients
        )

        val encoded = NutritionJournalPrefs.encode(listOf(entry))
        val decoded = NutritionJournalPrefs.decode(encoded)

        assertEquals(entry, decoded.single())
        assertEquals(day, decoded.single().epochDay)
        assertEquals(total.kcal, NutritionTotals.of(decoded).kcal, 0.00001)
        assertTrue(decoded.filter { it.epochDay == day + 1 }.isEmpty())
    }

    @Test
    fun explicitJsonNullFoodIdRemainsAbsent() {
        val raw = """[{"id":42,"day":20000,"meal":"lunch","name":"Суп","kcal":210.5,"foodId":null,"ingredients":null}]"""
        val entry = NutritionJournalPrefs.decode(raw).single()
        assertNull(entry.foodId)
        assertTrue(entry.ingredients.isEmpty())
        assertEquals(210.5, entry.kcal, 0.00001)
    }
}
