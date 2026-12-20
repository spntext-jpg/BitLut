package com.openhealth.sync.premium

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal class PremiumNutritionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "bitlut_nutrition_extensions_v6",
        Context.MODE_PRIVATE,
    )

    fun favorites(): Set<String> = synchronized(lock) {
        prefs.getStringSet("favorites", emptySet())
            .orEmpty()
            .toSet()
    }

    fun toggleFavorite(id: String): Set<String> = synchronized(lock) {
        require(id.isNotBlank())

        val next = favorites().toMutableSet()

        if (!next.add(id)) next.remove(id)

        check(
            prefs.edit()
                .putStringSet("favorites", next.toSet())
                .commit(),
        )

        next.toSet()
    }

    fun recent(): List<String> = synchronized(lock) {
        val array = JSONArray(prefs.getString("recent", "[]") ?: "[]")

        List(array.length()) { array.getString(it) }
            .distinct()
            .take(40)
    }

    fun markRecent(id: String): List<String> = synchronized(lock) {
        val next = PremiumNutritionEngine.recent(recent(), id)

        check(
            prefs.edit()
                .putString("recent", JSONArray(next).toString())
                .commit(),
        )

        next
    }

    fun barcode(raw: String): String? = synchronized(lock) {
        val gtin = PremiumNutritionEngine.canonicalGtin(raw)
            ?: return@synchronized null

        prefs.getString("gtin_$gtin", null)
    }

    fun bindBarcode(raw: String, foodId: String) = synchronized(lock) {
        val gtin = requireNotNull(PremiumNutritionEngine.canonicalGtin(raw))
        require(foodId.isNotBlank())

        check(
            prefs.edit()
                .putString("gtin_$gtin", foodId)
                .commit(),
        )
    }

    fun recipes(): List<PremiumFood> = synchronized(lock) {
        val items = JSONArray(
            prefs.getString("recipes", "[]") ?: "[]",
        )

        List(items.length()) { index ->
            val item = items.getJSONObject(index)
            val components = item.getJSONArray("parts")

            val parts = List(components.length()) { component ->
                val part = components.getJSONObject(component)

                PremiumIngredient(
                    part.getString("id"),
                    part.getDouble("g"),
                )
            }

            PremiumFood(
                id = item.getString("id"),
                name = item.getString("name"),
                grams = item.getDouble("g"),
                category = "custom",
                nutrients = PremiumNutrients(
                    item.getDouble("k"),
                    item.getDouble("p"),
                    item.getDouble("f"),
                    item.getDouble("c"),
                ),
                ingredients = parts,
            ).also {
                require(it.nutrients.valid())
                require(it.grams in 0.1..5000.0)
                require(it.ingredients.size in 1..30)
            }
        }
    }

    fun saveRecipe(
        name: String,
        parts: List<Pair<PremiumFood, Double>>,
    ): PremiumFood = synchronized(lock) {
        val recipe = PremiumNutritionEngine.recipe(
            "custom-" + UUID.randomUUID().toString(),
            name,
            parts,
        )

        val previous = recipes()

        require(previous.size < 1000)

        val array = JSONArray()

        (previous + recipe).forEach { item ->
            val components = JSONArray()

            item.ingredients.forEach { part ->
                components.put(
                    JSONObject()
                        .put("id", part.id)
                        .put("g", part.grams),
                )
            }

            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("g", item.grams)
                    .put("k", item.nutrients.kcal)
                    .put("p", item.nutrients.protein)
                    .put("f", item.nutrients.fat)
                    .put("c", item.nutrients.carbs)
                    .put("parts", components),
            )
        }

        val serialized = array.toString()

        require(serialized.toByteArray().size <= 4 * 1024 * 1024)

        check(
            prefs.edit()
                .putString("recipes", serialized)
                .commit(),
        )

        recipe
    }

    companion object {
        private val lock = Any()
    }
}
