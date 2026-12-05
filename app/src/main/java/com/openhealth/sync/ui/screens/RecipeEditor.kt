package com.openhealth.sync

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.openhealth.sync.config.*
import com.openhealth.sync.data.CatalogFood
import com.openhealth.sync.data.FoodCatalog
import com.openhealth.sync.data.MealRecipeCatalog
import java.text.NumberFormat
import java.time.LocalTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RecipeEditor(palette: BitPalette, foods: List<CatalogFood>, loading: Boolean, catalogError: Boolean,
                          onRetry: () -> Unit, initial: FoodEntry?, epochDay: Long, saving: Boolean,
                          onDismiss: () -> Unit, onSave: (FoodEntry) -> Unit, onSingleFood: (() -> Unit)?, presetId: String? = null) {
    val locale = LocalConfiguration.current.locales[0]
    val numbers = remember(locale) { NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 } }
    val existing = initial?.ingredients.orEmpty().ifEmpty {
        if (initial?.foodId != null && initial.grams != null && initial.protein != null && initial.fat != null && initial.carbs != null) {
            listOf(MealIngredient(initial.foodId, initial.name, initial.grams, initial.kcal, initial.protein, initial.fat, initial.carbs))
        } else emptyList()
    }.associateBy { it.foodId }
    val lookup = remember(foods) { foods.associateBy { it.id } }
    val preset = MealRecipeCatalog.presets.firstOrNull { it.id == presetId }
    var name by rememberSaveable { mutableStateOf(preset?.name(locale) ?: initial?.name.orEmpty()) }
    var meal by rememberSaveable { mutableStateOf(initial?.meal ?: when (LocalTime.now().hour) {
        in 5..10 -> MealType.BREAKFAST; in 11..15 -> MealType.LUNCH; in 16..21 -> MealType.DINNER; else -> MealType.SNACK
    }) }
    var draft by rememberSaveable { mutableStateOf(ArrayList(preset?.ingredients?.map { (id, grams) -> "$id|$grams" } ?: initial?.ingredients.orEmpty().map { "${it.foodId}|${it.grams}" }.ifEmpty {
        listOfNotNull(initial?.foodId?.let { id -> initial?.grams?.let { "$id|$it" } })
    })) }
    var query by rememberSaveable { mutableStateOf("") }
    var adding by rememberSaveable { mutableStateOf(draft.isEmpty() || preset == null && initial?.ingredients.isNullOrEmpty()) }
    val rows = draft.map { it.substringBefore('|') to it.substringAfter('|') }
    val ingredients = rows.mapNotNull { (id, amount) ->
        val grams = parsedAmount(amount)?.takeIf { it > 0 && it <= 5000 } ?: return@mapNotNull null
        existing[id]?.rescale(grams) ?: lookup[id]?.let { MealIngredient.fromFood(it, it.name(locale), grams) }
    }
    val total = MealIngredient.total(ingredients)
    val entry = FoodEntry(initial?.id ?: 0, initial?.epochDay ?: epochDay, meal, name.trim(), total.kcal,
        total.grams, total.protein, total.fat, total.carbs, ingredients = ingredients)
    val valid = rows.isNotEmpty() && ingredients.size == rows.size && name.isNotBlank() &&
        runCatching { NutritionJournalPrefs.validate(entry) }.isSuccess
    val presets = remember(query) { MealRecipeCatalog.search(query) }
    val results = remember(foods, query, locale) { FoodCatalog.search(foods, query, locale) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.widthIn(max = 600.dp).fillMaxWidth().fillMaxHeight(0.94f).imePadding(),
            color = palette.card, shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.nutrition_recipe_mode), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss, enabled = !saving) { Icon(Icons.Rounded.Close, stringResource(R.string.nutrition_cancel)) }
                }
                if (onSingleFood != null) TextButton(onClick = onSingleFood, enabled = !saving) { Text(stringResource(R.string.nutrition_catalog)) }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MealType.entries.forEach { slot -> FilterChip(selected = meal == slot, onClick = { meal = slot }, label = { Text(mealLabel(slot)) }, modifier = Modifier.heightIn(min = 48.dp)) }
                        }
                    }
                    item { OutlinedTextField(name, { name = it.take(NutritionJournalPrefs.MAX_NAME_LENGTH) }, label = { Text(stringResource(R.string.nutrition_recipe_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                    items(rows, key = { it.first }) { (id, amount) ->
                        Column(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(existing[id]?.name ?: lookup[id]?.name(locale) ?: id, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                IconButton(onClick = { draft = ArrayList(draft.filterNot { it.substringBefore('|') == id }); if (draft.isEmpty()) adding = true }) {
                                    Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.nutrition_remove_ingredient))
                                }
                            }
                            AmountField(amount, stringResource(R.string.nutrition_weight), { value ->
                                draft = ArrayList(draft.map { if (it.substringBefore('|') == id) "$id|$value" else it })
                            }, parsedAmount(amount)?.let { it > 0 && it <= 5000 } == true)
                            ingredients.firstOrNull { it.foodId == id }?.let { Text(stringResource(R.string.nutrition_energy_format, numbers.format(it.kcal)), color = palette.secondaryText) }
                            HorizontalDivider(Modifier.padding(top = 8.dp), color = palette.stroke.copy(alpha = 0.5f))
                        }
                    }
                    item {
                        SecondaryButton(stringResource(if (adding && rows.isNotEmpty()) R.string.nutrition_hide_ingredients else R.string.nutrition_add_ingredient), palette,
                            enabled = rows.size < 30 || adding, onClick = { adding = !adding; query = "" })
                    }
                    if (adding) {
                        item { OutlinedTextField(query, { query = it.take(100) }, label = { Text(stringResource(R.string.nutrition_search_ingredients)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                        if (loading) item { Text(stringResource(R.string.nutrition_loading_catalog)) }
                        else if (catalogError) item { Text(stringResource(R.string.nutrition_catalog_error)); TextButton(onClick = onRetry) { Text(stringResource(R.string.nutrition_retry)) } }
                        else {
                            if (rows.isEmpty() && presets.isNotEmpty()) {
                                item { Text(stringResource(R.string.nutrition_recipe_presets), style = MaterialTheme.typography.titleMedium) }
                                items(presets, key = { "preset-${it.id}" }) { preset ->
                                    if (preset.ingredients.all { it.first in lookup }) {
                                        ListItem(headlineContent = { Text(preset.name(locale)) }, supportingContent = { Text(stringResource(R.string.nutrition_recipe_example)) },
                                            modifier = Modifier.clickable {
                                                name = preset.name(locale)
                                                draft = ArrayList(preset.ingredients.map { (id, grams) -> "$id|$grams" })
                                                query = ""; adding = false
                                            }.heightIn(min = 56.dp), colors = ListItemDefaults.colors(containerColor = palette.card))
                                    }
                                }
                            }
                            item { Text(stringResource(R.string.nutrition_ingredients), style = MaterialTheme.typography.titleMedium) }
                            val available = results.filterNot { food -> rows.any { it.first == food.id } }
                            if (available.isEmpty()) item { Text(stringResource(R.string.nutrition_no_results)) }
                            items(available, key = { "food-${it.id}" }) { food ->
                                ListItem(headlineContent = { Text(food.name(locale)) }, supportingContent = { Text(stringResource(R.string.nutrition_per_100g, food.kcalPer100g.toInt())) },
                                    modifier = Modifier.clickable(enabled = rows.size < 30) {
                                        draft = ArrayList(draft + "${food.id}|100")
                                        query = ""; adding = false
                                        if (name.isBlank()) name = food.name(locale).take(NutritionJournalPrefs.MAX_NAME_LENGTH)
                                    }.heightIn(min = 56.dp), colors = ListItemDefaults.colors(containerColor = palette.card))
                            }
                        }
                    }
                    item { Text(stringResource(R.string.nutrition_recipe_example), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall) }
                }
                HorizontalDivider()
                Text(stringResource(R.string.nutrition_recipe_total, numbers.format(total.grams), numbers.format(total.kcal)), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
                Text(stringResource(R.string.nutrition_entry_macros, numbers.format(total.protein), numbers.format(total.fat), numbers.format(total.carbs)), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
                if (rows.isNotEmpty() && !valid) Text(stringResource(R.string.nutrition_input_hint), style = MaterialTheme.typography.bodySmall, color = palette.secondaryText)
                PrimaryButton(stringResource(R.string.nutrition_save), enabled = valid && !saving, onClick = { onSave(entry) })
            }
        }
    }
}
