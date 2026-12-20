package com.openhealth.sync

// BITLUT_LIQUID_GLASS_V5

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutGuidanceCatalogTest {
    @Test
    fun containsAllGuidanceCategories() {
        val categories = WorkoutGuidanceCatalog.categories

        assertEquals(8, categories.size)
        assertEquals(
            categories.size,
            categories.map { it.id }.distinct().size,
        )

        assertTrue(categories.all { it.tips.size == 3 })
    }

    @Test
    fun containsTwentyFourUniqueTips() {
        val tips = WorkoutGuidanceCatalog.categories.flatMap { it.tips }

        assertEquals(24, tips.size)
        assertEquals(24, tips.map { it.id }.distinct().size)
        assertTrue(tips.all { it.id.isNotBlank() })
    }

    @Test
    fun unknownCategoryFallsBackToFirstCategory() {
        assertEquals(
            WorkoutGuidanceCatalog.categories.first(),
            WorkoutGuidanceCatalog.category("missing"),
        )
    }

    @Test
    fun categoryLookupPreservesStableIds() {
        WorkoutGuidanceCatalog.categories.forEach { category ->
            assertEquals(
                category,
                WorkoutGuidanceCatalog.category(category.id),
            )
        }
    }

    @Test
    fun nextTipWrapsWithoutOverflow() {
        assertEquals(1, WorkoutGuidanceCatalog.nextIndex(0, 3))
        assertEquals(2, WorkoutGuidanceCatalog.nextIndex(1, 3))
        assertEquals(0, WorkoutGuidanceCatalog.nextIndex(2, 3))
        assertEquals(0, WorkoutGuidanceCatalog.nextIndex(Int.MAX_VALUE, 3))
        assertEquals(0, WorkoutGuidanceCatalog.nextIndex(0, 1))
        assertEquals(0, WorkoutGuidanceCatalog.nextIndex(0, 0))
    }

    @Test
    fun restoredIndexIsAlwaysSafe() {
        assertEquals(0, WorkoutGuidanceCatalog.safeIndex(-1, 3))
        assertEquals(0, WorkoutGuidanceCatalog.safeIndex(Int.MIN_VALUE, 3))
        assertEquals(2, WorkoutGuidanceCatalog.safeIndex(Int.MAX_VALUE, 3))
        assertEquals(1, WorkoutGuidanceCatalog.safeIndex(1, 3))
        assertEquals(0, WorkoutGuidanceCatalog.safeIndex(100, 0))
    }
}
