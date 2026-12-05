package com.openhealth.sync.data

import java.util.Locale

/** Example portions, not independent laboratory measurements. All nutrients come from FoodCatalog. */
internal data class RecipePreset(val id: String, val nameEn: String, val nameRu: String, val ingredients: List<Pair<String, Double>>) {
    fun name(locale: Locale) = if (locale.language == "ru") nameRu else nameEn
}

internal object MealRecipeCatalog {
    val presets = listOf(
        RecipePreset("oatmeal_banana", "Oatmeal with banana", "Овсянка с бананом", listOf("usda-173905" to 200.0, "usda-173944" to 100.0)),
        RecipePreset("oatmeal_milk", "Oatmeal with milk", "Овсянка с молоком", listOf("usda-173905" to 180.0, "usda-172217" to 100.0)),
        RecipePreset("yogurt_berries", "Yogurt with berries", "Йогурт с ягодами", listOf("usda-171304" to 150.0, "usda-167762" to 75.0, "usda-171711" to 50.0)),
        RecipePreset("cottage_apple", "Cottage cheese with apple", "Творог с яблоком", listOf("usda-172179" to 150.0, "usda-171688" to 100.0)),
        RecipePreset("egg_toast", "Egg and toast", "Яйцо с тостом", listOf("usda-173424" to 100.0, "usda-172688" to 40.0)),
        RecipePreset("avocado_toast", "Avocado toast", "Тост с авокадо", listOf("usda-172688" to 60.0, "usda-171705" to 70.0)),
        RecipePreset("omelet_tomato", "Omelet with tomato", "Омлет с помидорами", listOf("usda-172185" to 120.0, "usda-170457" to 80.0)),
        RecipePreset("rice_chicken", "Rice with chicken", "Рис с курицей", listOf("usda-169757" to 150.0, "usda-171477" to 120.0)),
        RecipePreset("buckwheat_chicken", "Buckwheat with chicken", "Гречка с курицей", listOf("usda-170686" to 150.0, "usda-171477" to 120.0)),
        RecipePreset("buckwheat_beef", "Buckwheat with beef", "Гречка с говядиной", listOf("usda-170686" to 150.0, "usda-171794" to 100.0)),
        RecipePreset("pasta_beef", "Pasta with beef", "Макароны с говядиной", listOf("usda-169737" to 180.0, "usda-171794" to 100.0, "usda-170457" to 80.0)),
        RecipePreset("potato_salmon", "Potatoes with salmon", "Картофель с лососем", listOf("usda-170440" to 180.0, "usda-175168" to 120.0)),
        RecipePreset("potato_cod", "Potatoes with cod", "Картофель с треской", listOf("usda-170440" to 180.0, "usda-171956" to 120.0)),
        RecipePreset("rice_beans", "Rice and beans", "Рис с фасолью", listOf("usda-169757" to 150.0, "usda-173735" to 120.0)),
        RecipePreset("chicken_salad", "Chicken and vegetable salad", "Салат с курицей", listOf("usda-171477" to 100.0, "usda-169247" to 60.0, "usda-170457" to 100.0, "usda-168409" to 100.0, "usda-171413" to 10.0)),
        RecipePreset("greek_salad", "Greek-style salad", "Греческий салат", listOf("usda-170457" to 100.0, "usda-168409" to 100.0, "usda-173420" to 50.0, "usda-171413" to 10.0, "usda-170000" to 20.0)),
        RecipePreset("tuna_sandwich", "Tuna sandwich", "Сэндвич с тунцом", listOf("usda-172688" to 80.0, "usda-173709" to 80.0, "usda-170457" to 50.0)),
        RecipePreset("ham_cheese", "Ham and cheese sandwich", "Сэндвич с ветчиной и сыром", listOf("usda-174924" to 80.0, "usda-173864" to 50.0, "usda-173414" to 30.0)),
        RecipePreset("fruit_salad", "Fruit salad", "Фруктовый салат", listOf("usda-171688" to 100.0, "usda-173944" to 100.0, "usda-169097" to 100.0)),
        RecipePreset("lentil_bowl", "Lentils and vegetables", "Чечевица с овощами", listOf("usda-172421" to 150.0, "usda-169967" to 100.0, "usda-170393" to 70.0, "usda-171413" to 10.0)),
        RecipePreset("tofu_rice", "Rice with tofu", "Рис с тофу", listOf("usda-169757" to 150.0, "usda-172475" to 120.0, "usda-169967" to 80.0)),
        RecipePreset("hummus_pita", "Pita with hummus", "Пита с хумусом", listOf("usda-174915" to 60.0, "usda-174289" to 80.0, "usda-168409" to 50.0)),
        RecipePreset("chicken_wrap", "Chicken wrap", "Ролл с курицей", listOf("usda-167535" to 60.0, "usda-171477" to 100.0, "usda-169247" to 40.0, "usda-170457" to 60.0)),
        RecipePreset("banana_milk", "Banana milk smoothie", "Молочный коктейль с бананом", listOf("usda-172217" to 250.0, "usda-173944" to 120.0))
    )
    fun search(query: String) = presets.filter { preset ->
        val text = normalizeFoodSearch("${preset.nameEn} ${preset.nameRu}")
        normalizeFoodSearch(query).split(Regex("\\s+")).filter { it.isNotBlank() }.all { it in text }
    }
}
