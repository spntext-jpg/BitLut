package com.openhealth.sync.premium

import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

internal data class PremiumNutrients(
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
) {
    fun valid(): Boolean =
        listOf(kcal, protein, fat, carbs).all {
            it.isFinite() && it >= 0.0
        } && kcal <= 9999.0

    operator fun plus(other: PremiumNutrients): PremiumNutrients =
        PremiumNutrients(
            kcal + other.kcal,
            protein + other.protein,
            fat + other.fat,
            carbs + other.carbs,
        )

    fun scale(factor: Double): PremiumNutrients {
        require(factor.isFinite() && factor >= 0.0)
        return PremiumNutrients(
            kcal * factor,
            protein * factor,
            fat * factor,
            carbs * factor,
        )
    }

    companion object {
        val Zero = PremiumNutrients(0.0, 0.0, 0.0, 0.0)
    }
}

internal data class PremiumIngredient(
    val id: String,
    val grams: Double,
)

internal data class PremiumFood(
    val id: String,
    val name: String,
    val grams: Double,
    val nutrients: PremiumNutrients,
    val category: String = "food",
    val originalName: String = name,
    val ingredients: List<PremiumIngredient> = emptyList(),
    val searchAliases: String = "",
    val estimatedYield: Boolean = false,
) {
    fun portion(weight: Double): PremiumNutrients {
        require(grams.isFinite() && grams > 0.0)
        require(weight.isFinite() && weight in 0.1..5000.0)
        return nutrients.scale(weight / grams)
    }
}

internal data class PremiumDay(
    val epochDay: Long,
    val calories: Double,
    val entries: Int,
)

internal data class PremiumReport(
    val start: Long,
    val end: Long,
    val kcal: Double,
    val recordedDays: Int,
    val entries: Int,
    val days: List<PremiumDay>,
) {
    val averageRecordedDay: Double
        get() = if (recordedDays == 0) 0.0 else kcal / recordedDays
}

internal object PremiumNutritionEngine {
    fun validGtin(raw: String): Boolean {
        val value = raw.trim()

        if (value.length !in setOf(8, 12, 13, 14)) return false
        if (!value.all { it in '0'..'9' }) return false
        if (value.all { it == '0' }) return false

        val check = value.last().digitToInt()

        val sum = value.dropLast(1)
            .reversed()
            .mapIndexed { index, digit ->
                digit.digitToInt() * if (index % 2 == 0) 3 else 1
            }
            .sum()

        return (10 - sum % 10) % 10 == check
    }

    fun canonicalGtin(raw: String): String? =
        raw.trim().takeIf(::validGtin)?.padStart(14, '0')

    fun report(
        end: Long,
        length: Int,
        entries: List<Pair<Long, Double>>,
    ): PremiumReport {
        require(length in 1..366)

        val start = Math.subtractExact(end, length.toLong() - 1)

        val grouped = entries.asSequence()
            .filter { it.first in start..end }
            .filter { it.second.isFinite() && it.second in 0.0..9999.0 }
            .groupBy { it.first }

        val days = (0 until length).map { offset ->
            val date = Math.addExact(start, offset.toLong())
            val items = grouped[date].orEmpty()

            PremiumDay(
                epochDay = date,
                calories = items.sumOf { it.second },
                entries = items.size,
            )
        }

        return PremiumReport(
            start = start,
            end = end,
            kcal = days.sumOf { it.calories },
            recordedDays = days.count { it.entries > 0 },
            entries = days.sumOf { it.entries },
            days = days,
        )
    }

    fun month(
        date: LocalDate,
        entries: List<Pair<Long, Double>>,
    ): PremiumReport = report(
        end = date.toEpochDay(),
        length = date.dayOfMonth,
        entries = entries,
    )

    fun recent(
        current: List<String>,
        newId: String,
        limit: Int = 40,
    ): List<String> {
        require(limit in 1..200)
        return (listOf(newId) + current)
            .filter { it.isNotBlank() }
            .distinct()
            .take(limit)
    }

    fun searchKey(text: String): String =
        text.lowercase(Locale.ROOT)
            .replace('ё', 'е')
            .trim()

    fun recipe(
        id: String,
        name: String,
        ingredients: List<Pair<PremiumFood, Double>>,
    ): PremiumFood {
        require(name.trim().length in 1..100)
        require(ingredients.size in 1..30)
        require(ingredients.map { it.first.id }.distinct().size == ingredients.size)

        val grams = ingredients.sumOf { it.second }

        require(grams.isFinite() && grams in 0.1..5000.0)

        val nutrients = ingredients.fold(PremiumNutrients.Zero) { total, item ->
            total + item.first.portion(item.second)
        }

        require(nutrients.valid())
        require(nutrients.kcal > 0.0)

        return PremiumFood(
            id = id,
            name = name.trim(),
            grams = grams,
            nutrients = nutrients,
            category = "custom",
            ingredients = ingredients.map {
                PremiumIngredient(it.first.id, it.second)
            },
        )
    }

    fun chartIndex(position: Float, width: Float, count: Int): Int {
        if (count <= 1 || width <= 0f) return 0
        if (!position.isFinite() || !width.isFinite()) return 0

        return ((position / width).coerceIn(0f, 1f) * (count - 1))
            .roundToInt()
            .coerceIn(0, count - 1)
    }
}
