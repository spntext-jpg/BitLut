package com.openhealth.sync.config

import com.openhealth.sync.data.CatalogFood
import org.json.JSONObject

/** Exact nutrient snapshot for one edible ingredient; never reconstruct a logged meal from a recipe name. */
data class MealIngredient(
    val foodId: String, val name: String, val grams: Double,
    val kcal: Double, val protein: Double, val fat: Double, val carbs: Double
) {
    internal fun validate() {
        require(foodId.isNotBlank() && name.isNotBlank())
        require(grams.isFinite() && grams > 0.0 && grams <= 5000.0)
        require(listOf(kcal, protein, fat, carbs).all { it.isFinite() && it >= 0.0 })
        require(kcal <= 10 * grams && protein + fat + carbs <= 1.05 * grams)
    }

    fun rescale(weight: Double): MealIngredient {
        require(weight.isFinite() && weight > 0.0 && weight <= 5000.0)
        if (grams == weight) return this
        val factor = weight / grams
        return copy(grams = weight, kcal = kcal * factor, protein = protein * factor, fat = fat * factor, carbs = carbs * factor)
    }

    internal fun encode() = JSONObject().put("foodId", foodId).put("name", name).put("grams", grams)
        .put("kcal", kcal).put("protein", protein).put("fat", fat).put("carbs", carbs)

    companion object {
        fun fromFood(food: CatalogFood, name: String, grams: Double): MealIngredient {
            val portion = food.portion(grams)
            return MealIngredient(food.id, name, grams, portion.kcal, portion.protein, portion.fat, portion.carbs)
        }
        internal fun decode(json: JSONObject) = MealIngredient(json.getString("foodId"), json.getString("name"),
            json.getDouble("grams"), json.getDouble("kcal"), json.getDouble("protein"), json.getDouble("fat"), json.getDouble("carbs")).also { it.validate() }
        fun total(ingredients: List<MealIngredient>) = MealIngredient("total", "total", ingredients.sumOf { it.grams },
            ingredients.sumOf { it.kcal }, ingredients.sumOf { it.protein }, ingredients.sumOf { it.fat }, ingredients.sumOf { it.carbs })
    }
}
