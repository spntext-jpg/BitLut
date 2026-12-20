package com.openhealth.sync

// BITLUT_LIQUID_GLASS_V5

internal data class WorkoutGuidanceTip(
    val id: String,
    val title: Int,
    val body: Int,
)

internal data class WorkoutGuidanceCategory(
    val id: String,
    val title: Int,
    val tips: List<WorkoutGuidanceTip>,
)

/**
 * General, offline educational content.
 * No user measurements are inferred from the selected category.
 */
internal object WorkoutGuidanceCatalog {
    val categories: List<WorkoutGuidanceCategory> = listOf(
        WorkoutGuidanceCategory(
            id = "start",
            title = R.string.liquid_guidance_category_start,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "warm_up",
                    title = R.string.liquid_guidance_warm_up_title,
                    body = R.string.liquid_guidance_warm_up_body,
                ),
                WorkoutGuidanceTip(
                    id = "consistency",
                    title = R.string.liquid_guidance_consistency_title,
                    body = R.string.liquid_guidance_consistency_body,
                ),
                WorkoutGuidanceTip(
                    id = "progression",
                    title = R.string.liquid_guidance_progression_title,
                    body = R.string.liquid_guidance_progression_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "walking",
            title = R.string.liquid_guidance_category_walking,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "walk_pace",
                    title = R.string.liquid_guidance_walk_pace_title,
                    body = R.string.liquid_guidance_walk_pace_body,
                ),
                WorkoutGuidanceTip(
                    id = "walk_breaks",
                    title = R.string.liquid_guidance_walk_breaks_title,
                    body = R.string.liquid_guidance_walk_breaks_body,
                ),
                WorkoutGuidanceTip(
                    id = "walk_posture",
                    title = R.string.liquid_guidance_walk_posture_title,
                    body = R.string.liquid_guidance_walk_posture_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "running",
            title = R.string.liquid_guidance_category_running,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "run_easy",
                    title = R.string.liquid_guidance_run_easy_title,
                    body = R.string.liquid_guidance_run_easy_body,
                ),
                WorkoutGuidanceTip(
                    id = "run_load",
                    title = R.string.liquid_guidance_run_load_title,
                    body = R.string.liquid_guidance_run_load_body,
                ),
                WorkoutGuidanceTip(
                    id = "run_environment",
                    title = R.string.liquid_guidance_run_environment_title,
                    body = R.string.liquid_guidance_run_environment_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "cycling",
            title = R.string.liquid_guidance_category_cycling,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "bike_gears",
                    title = R.string.liquid_guidance_bike_gears_title,
                    body = R.string.liquid_guidance_bike_gears_body,
                ),
                WorkoutGuidanceTip(
                    id = "bike_fit",
                    title = R.string.liquid_guidance_bike_fit_title,
                    body = R.string.liquid_guidance_bike_fit_body,
                ),
                WorkoutGuidanceTip(
                    id = "bike_safety",
                    title = R.string.liquid_guidance_bike_safety_title,
                    body = R.string.liquid_guidance_bike_safety_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "strength",
            title = R.string.liquid_guidance_category_strength,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "strength_form",
                    title = R.string.liquid_guidance_strength_form_title,
                    body = R.string.liquid_guidance_strength_form_body,
                ),
                WorkoutGuidanceTip(
                    id = "strength_rest",
                    title = R.string.liquid_guidance_strength_rest_title,
                    body = R.string.liquid_guidance_strength_rest_body,
                ),
                WorkoutGuidanceTip(
                    id = "strength_balance",
                    title = R.string.liquid_guidance_strength_balance_title,
                    body = R.string.liquid_guidance_strength_balance_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "recovery",
            title = R.string.liquid_guidance_category_recovery,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "recover_easy",
                    title = R.string.liquid_guidance_recover_easy_title,
                    body = R.string.liquid_guidance_recover_easy_body,
                ),
                WorkoutGuidanceTip(
                    id = "recover_cooldown",
                    title = R.string.liquid_guidance_recover_cooldown_title,
                    body = R.string.liquid_guidance_recover_cooldown_body,
                ),
                WorkoutGuidanceTip(
                    id = "recover_sleep",
                    title = R.string.liquid_guidance_recover_sleep_title,
                    body = R.string.liquid_guidance_recover_sleep_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "nutrition",
            title = R.string.liquid_guidance_category_nutrition,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "fuel_water",
                    title = R.string.liquid_guidance_fuel_water_title,
                    body = R.string.liquid_guidance_fuel_water_body,
                ),
                WorkoutGuidanceTip(
                    id = "fuel_meal",
                    title = R.string.liquid_guidance_fuel_meal_title,
                    body = R.string.liquid_guidance_fuel_meal_body,
                ),
                WorkoutGuidanceTip(
                    id = "fuel_after",
                    title = R.string.liquid_guidance_fuel_after_title,
                    body = R.string.liquid_guidance_fuel_after_body,
                ),
            ),
        ),
        WorkoutGuidanceCategory(
            id = "mobility",
            title = R.string.liquid_guidance_category_mobility,
            tips = listOf(
                WorkoutGuidanceTip(
                    id = "mobility_range",
                    title = R.string.liquid_guidance_mobility_range_title,
                    body = R.string.liquid_guidance_mobility_range_body,
                ),
                WorkoutGuidanceTip(
                    id = "mobility_dynamic",
                    title = R.string.liquid_guidance_mobility_dynamic_title,
                    body = R.string.liquid_guidance_mobility_dynamic_body,
                ),
                WorkoutGuidanceTip(
                    id = "mobility_balance",
                    title = R.string.liquid_guidance_mobility_balance_title,
                    body = R.string.liquid_guidance_mobility_balance_body,
                ),
            ),
        ),
    )

    fun category(id: String): WorkoutGuidanceCategory =
        categories.firstOrNull { it.id == id }
            ?: categories.first()

    fun safeIndex(index: Int, count: Int): Int =
        if (count <= 0) 0 else index.coerceIn(0, count - 1)

    fun nextIndex(index: Int, count: Int): Int {
        if (count <= 1) return 0
        val current = safeIndex(index, count)
        return if (current == count - 1) 0 else current + 1
    }
}
