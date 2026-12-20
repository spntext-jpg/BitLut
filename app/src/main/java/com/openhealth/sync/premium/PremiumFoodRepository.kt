package com.openhealth.sync.premium

import android.content.Context
import org.json.JSONObject
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

internal object PremiumFoodRepository {
    private val cache = ConcurrentHashMap<Boolean, List<PremiumFood>>()

    fun load(context: Context, russian: Boolean): List<PremiumFood> {
        cache[russian]?.let { return it }

        return synchronized(this) {
            cache[russian] ?: parse(context.applicationContext, russian)
                .also { cache[russian] = it }
        }
    }

    private fun parse(context: Context, russian: Boolean): List<PremiumFood> {
        fun asset(name: String): JSONObject =
            context.assets.open(name)
                .bufferedReader(Charsets.UTF_8)
                .use { JSONObject(it.readText()) }

        val rawFoods = asset("premium_usda_v6.json")
        val rawMeals = asset("premium_meals_v6.json")

        require(rawFoods.getInt("schema") == 1)
        require(rawMeals.getInt("schema") == 1)

        val foods = rawFoods.getJSONArray("foods")
        val meals = rawMeals.getJSONArray("meals")
        val aliases = rawMeals.getJSONObject("aliasesRu")

        val output = ArrayList<PremiumFood>(foods.length() + meals.length())

        fun values(item: JSONObject): PremiumNutrients =
            PremiumNutrients(
                item.getDouble("k"),
                item.getDouble("p"),
                item.getDouble("f"),
                item.getDouble("c"),
            ).also { require(it.valid()) }

        for (i in 0 until foods.length()) {
            val item = foods.getJSONObject(i)
            val id = item.getString("id")
            val original = item.getString("n")

            val name = if (russian && aliases.has(id)) {
                aliases.getString(id)
            } else {
                original
            }

            output.add(
                PremiumFood(
                    id = id,
                    name = name,
                    originalName = original,
                    grams = 100.0,
                    nutrients = values(item),
                ),
            )
        }

        val ids = output.mapTo(HashSet()) { it.id }

        for (i in 0 until meals.length()) {
            val item = meals.getJSONObject(i)
            val parts = item.getJSONArray("parts")

            val ingredients = List(parts.length()) { index ->
                val part = parts.getJSONObject(index)

                PremiumIngredient(
                    part.getString("id"),
                    part.getDouble("g"),
                ).also {
                    require(it.id in ids)
                    require(it.grams in 0.1..5000.0)
                }
            }

            val name = item.getString(if (russian) "ru" else "en")

            output.add(
                PremiumFood(
                    id = item.getString("id"),
                    name = name,
                    originalName = item.getString("en"),
                    grams = item.getDouble("g"),
                    nutrients = values(item),
                    category = item.getString("category"),
                    ingredients = ingredients,
                    searchAliases = item.optString("search", ""),
                    estimatedYield = item.optBoolean("estimatedYield", false),
                ),
            )
        }

        require(foods.length() >= 1000)
        require(meals.length() >= 300)
        require(output.map { it.id }.distinct().size == output.size)

        return Collections.unmodifiableList(output)
    }
}
