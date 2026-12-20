package com.openhealth.sync.premium

import android.content.Context
import com.openhealth.sync.config.FoodEntry
import com.openhealth.sync.config.MealType
import com.openhealth.sync.config.NutritionJournalPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

internal class PremiumJournalBridge(context: Context) {
    private val journal = NutritionJournalPrefs(context.applicationContext)

    suspend fun entries(): List<FoodEntry> = withContext(Dispatchers.IO) {
        journal.loadAll().toList()
    }

    fun requestId(): Long {
        val id = UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE
        return id.coerceAtLeast(1L)
    }

    private suspend fun persist(entry: FoodEntry, requestId: Long) {
        journal.saveDashboardEntry(entry = entry, requestId = requestId)

        val saved = entries().any {
            it.id == requestId &&
                it.epochDay == entry.epochDay &&
                it.name == entry.name &&
                kotlin.math.abs(it.kcal - entry.kcal) < 0.01
        }

        check(saved) {
            "Nutrition journal did not confirm the saved entry"
        }
    }

    suspend fun add(
        item: PremiumFood,
        grams: Double,
        day: Long,
        meal: MealType,
        requestId: Long,
    ) = withContext(Dispatchers.IO) {
        val values = item.portion(grams)

        require(values.valid() && values.kcal > 0.0)
        require(requestId > 0L)

        val entry = FoodEntry(
            id = requestId,
            epochDay = day,
            meal = meal,
            name = item.name.take(100),
            kcal = values.kcal,
            grams = grams,
            protein = values.protein,
            fat = values.fat,
            carbs = values.carbs,
            foodId = item.id,
            ingredients = emptyList(),
        )

        persist(entry, requestId)
    }

    suspend fun copy(
        source: FoodEntry,
        targetDay: Long,
        requestId: Long,
    ) = withContext(Dispatchers.IO) {
        require(source.epochDay != targetDay)
        require(requestId > 0L)

        val copy = source.copy(
            id = requestId,
            epochDay = targetDay,
        )

        persist(copy, requestId)
    }
}
