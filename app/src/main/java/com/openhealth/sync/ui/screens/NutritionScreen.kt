package com.openhealth.sync

import com.openhealth.sync.premium.StreetFoodLauncher108

import com.openhealth.sync.premium.rememberGlassListEdge108


import com.openhealth.sync.premium.PremiumNutritionLauncher
// BITLUT_HEALTH_RECOVERY_V3

import com.openhealth.sync.ui.DashboardMealSaveState
import com.openhealth.sync.ui.DashboardMealSaveViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openhealth.sync.config.*
import com.openhealth.sync.data.CatalogFood
import com.openhealth.sync.data.FoodCatalog
import com.openhealth.sync.data.MealRecipeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun rememberJournalState(journal: NutritionJournalPrefs): NutritionJournalState {
    val flow = remember(journal) { journal.state() }
    return flow.collectAsStateWithLifecycle(initialValue = NutritionJournalState()).value
}

/** Re-evaluate after resume and at most a minute after midnight/time-zone changes. */
@Composable
internal fun journalToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = LocalDate.now() }
    LaunchedEffect(Unit) {
        while (true) { today = LocalDate.now(); delay(60_000) }
    }
    return today
}

@Composable
internal fun NutritionDashboardCard(palette: BitPalette, day: LocalDate, onAdd: () -> Unit, onOpen: () -> Unit) {
    val context = LocalContext.current
    val journal = remember(context.applicationContext) { NutritionJournalPrefs(context) }
    val state = rememberJournalState(journal)
    val locale = LocalConfiguration.current.locales[0]
    val entries = state.entries.filter { it.epochDay == day.toEpochDay() }
    val totals = NutritionTotals.of(entries)
    val numbers = remember(locale) { NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 } }
    Column(Modifier.fillMaxWidth()) {
    SoftCard(palette) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = if (palette.dark) androidx.compose.ui.graphics.Color(0xFF69DBA4)
                           else androidx.compose.ui.graphics.Color(0xFF08764E),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.bitlut_food_journal),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.text
                )
                IconButton(enabled = !state.storageError, onClick = onAdd) {
                    Icon(
                        Icons.Rounded.Add,
                        stringResource(R.string.nutrition_add_meal),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        if (state.storageError) Text(stringResource(R.string.nutrition_storage_error), color = MaterialTheme.colorScheme.error)
        else {
            Text(stringResource(R.string.nutrition_total_label), color = palette.secondaryText, style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.nutrition_energy_format, numbers.format(totals.kcal)), style = MaterialTheme.typography.headlineLarge, color = palette.text)
            if (totals.entries > 0 && totals.unknownMacros == 0) {
                    Text(
                        stringResource(
                            R.string.nutrition_entry_macros,
                            numbers.format(totals.protein),
                            numbers.format(totals.fat),
                            numbers.format(totals.carbs)
                        ),
                        color = palette.secondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }

                if (state.goalKcal > 0) {
                LinearProgressIndicator(progress = { (totals.kcal / state.goalKcal).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), color = MaterialTheme.colorScheme.primary, trackColor = palette.soft)
                Text(stringResource(R.string.nutrition_goal_balance, numbers.format(state.goalKcal), numbers.format(state.goalKcal - totals.kcal)), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
            }
            entries.takeLast(3).asReversed().forEach { entry ->
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = palette.stroke.copy(alpha = 0.5f))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.name.ifBlank { stringResource(R.string.nutrition_unnamed_entry) }, color = palette.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(mealLabel(entry.meal), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(stringResource(R.string.nutrition_energy_format, numbers.format(entry.kcal)), color = palette.secondaryText)
                }
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(stringResource(R.string.nutrition_add_meal), onClick = onAdd)
            TextButton(onClick = onOpen, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.nutrition_open_log)) }
        }
    }
    }
}

@Composable
internal fun DashboardMealEditor(
    palette: BitPalette,
    epochDay: Long,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val journal = remember(appContext) { NutritionJournalPrefs(appContext) }
    val journalState = rememberJournalState(journal)
    val saveModel: DashboardMealSaveViewModel = viewModel()
    val saveState by saveModel.state.collectAsStateWithLifecycle()

    val requestId = rememberSaveable(epochDay) {
        (java.util.UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE)
            .coerceAtLeast(1L)
    }

    val saving = saveState is DashboardMealSaveState.Writing
    val latestDismiss by rememberUpdatedState(onDismiss)
    var retry by remember { mutableIntStateOf(0) }

    val catalog by produceState<Result<List<CatalogFood>>?>(null, retry) {
        value = withContext(Dispatchers.IO) {
            runCatching { FoodCatalog.load(appContext) }
        }
    }

    val saveError = stringResource(R.string.nutrition_save_error)
    val formattedDay = LocalDate.ofEpochDay(epochDay)
        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(LocalConfiguration.current.locales[0]))
    val savedText = stringResource(R.string.bitlut_meal_saved, formattedDay)

    LaunchedEffect(saveState, requestId) {
        when (val result = saveState) {
            is DashboardMealSaveState.Saved -> {
                if (result.requestId == requestId) {
                    saveModel.consume(requestId)
                    android.widget.Toast.makeText(
                        appContext, savedText, android.widget.Toast.LENGTH_SHORT
                    ).show()
                    latestDismiss()
                } else {
                    saveModel.consume(result.requestId)
                }
            }
            is DashboardMealSaveState.Failed -> {
                saveModel.consume(result.requestId)
                if (result.requestId == requestId) {
                    android.widget.Toast.makeText(
                        appContext, saveError, android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
            else -> Unit
        }
    }

    if (journalState.storageError) {
        AlertDialog(
            onDismissRequest = { if (!saving) latestDismiss() },
            text = { Text(stringResource(R.string.nutrition_storage_error)) },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = { latestDismiss() }
                ) { Text(stringResource(R.string.nutrition_cancel)) }
            }
        )
    } else {
        FoodEditor(
            palette = palette,
            foods = catalog?.getOrNull().orEmpty(),
            loading = catalog == null,
            catalogError = catalog?.isFailure == true,
            onRetry = { retry++ },
            initial = null,
            epochDay = epochDay,
            saving = saving,
            onDismiss = { if (!saving) latestDismiss() },
            onSave = { entry ->
                saveModel.save(entry, requestId, epochDay)
            }
        )
    }
}

@Composable
internal fun NutritionSummaryCard(
    palette: BitPalette,
    totals: NutritionTotals,
    goal: Int,
    action: @Composable () -> Unit = {}
) {
    val locale = LocalConfiguration.current.locales[0]
    val numbers = remember(locale) { NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 } }
    SoftCard(palette) {
        Text(stringResource(R.string.nutrition_total_label), color = palette.secondaryText, style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.nutrition_energy_format, numbers.format(totals.kcal)),
            color = palette.text, style = MaterialTheme.typography.headlineLarge
        )
        if (goal > 0) {
            LinearProgressIndicator(
                progress = { (totals.kcal / goal).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                color = palette.heroAccent, trackColor = palette.soft
            )
            Text(stringResource(R.string.nutrition_goal_balance, numbers.format(goal), numbers.format(goal - totals.kcal)), color = palette.secondaryText)
        }
        Spacer(Modifier.height(12.dp))
        val known = totals.entries == 0 || totals.unknownMacros < totals.entries
        // Separate lines remain readable at 200% font size and on narrow phones.
        listOf(R.string.nutrition_protein to totals.protein, R.string.nutrition_fat to totals.fat, R.string.nutrition_carbs to totals.carbs).forEach { (label, amount) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(label), color = palette.secondaryText)
                Text(if (known) stringResource(R.string.nutrition_grams_format, numbers.format(amount)) else stringResource(R.string.no_data_short), color = palette.text)
            }
        }
        if (totals.unknownMacros > 0) Text(stringResource(R.string.nutrition_incomplete_macros, totals.unknownMacros), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
        action()
    }
}

@Composable
internal fun NutritionScreen(palette: BitPalette, initialEpochDay: Long? = null) {
    // BITLUT_GLASS_LIST_EDGE_108
    val glassListEdge108 = rememberGlassListEdge108()

    val context = LocalContext.current
    val journal = remember(context.applicationContext) { NutritionJournalPrefs(context) }
    val state = rememberJournalState(journal)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val locale = LocalConfiguration.current.locales[0]
    val today = journalToday()
    var dayOffset by rememberSaveable(initialEpochDay) { mutableIntStateOf(initialEpochDay?.let { (it - today.toEpochDay()).coerceAtMost(0).toInt() } ?: 0) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var goalOpen by rememberSaveable { mutableStateOf(false) }

    androidx.activity.compose.BackHandler(
        enabled = dayOffset != 0 && !editorOpen && !goalOpen
    ) {
        dayOffset = 0
    }
    var catalogRetry by remember { mutableIntStateOf(0) }
    val catalog by produceState<Result<List<CatalogFood>>?>(null, catalogRetry) {
        value = withContext(Dispatchers.IO) { runCatching { FoodCatalog.load(context) } }
    }
    val day = today.plusDays(dayOffset.toLong())
    val entries = state.entries.filter { it.epochDay == day.toEpochDay() }
    val saveError = stringResource(R.string.nutrition_save_error)
    val deleted = stringResource(R.string.nutrition_deleted)
    val undo = stringResource(R.string.nutrition_undo)
    Scaffold(containerColor = palette.systemBackground, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(
            modifier = (Modifier.bitLutViewport().bitLutLiquidBackdrop().bitLutPageArrival().fillMaxSize().padding(padding)).then(glassListEdge108.modifier),
            contentPadding = glassListEdge108.padding(PaddingValues(20.dp)), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // BITLUT_STREET_LAUNCHER_108
            item(key = "bitlut_street_food_catalog_108") {
                // BITLUT_NUTRITION_DATE_RECOVERY_110
                StreetFoodLauncher108(epochDay = day.toEpochDay())
            }

            item(key = "bitlut_premium_nutrition_v6") {
                PremiumNutritionLauncher()
            }

            item { MinimalHeader(palette, stringResource(R.string.tab_nutrition)) }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { dayOffset-- }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, stringResource(R.string.nutrition_prev_day)) }
                    Text(
                        when (dayOffset) { 0 -> stringResource(R.string.nutrition_day_today); -1 -> stringResource(R.string.nutrition_day_yesterday); else -> day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)) },
                        modifier = Modifier.weight(1f), color = palette.text, style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = { dayOffset++ }, enabled = dayOffset < 0) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, stringResource(R.string.nutrition_next_day)) }
                }
            }
            if (state.storageError) item { Text(stringResource(R.string.nutrition_storage_error), color = MaterialTheme.colorScheme.error) }
            else {
                item {
                    NutritionSummaryCard(palette, NutritionTotals.of(entries), state.goalKcal) {
                        TextButton(onClick = { goalOpen = true }) { Text(stringResource(R.string.nutrition_set_goal)) }
                    }
                }
                item { PrimaryButton(stringResource(R.string.nutrition_add_meal), onClick = { editingId = null; editorOpen = true }) }
                if (entries.isEmpty()) item {
                    SoftCard(palette) {
                        Text(stringResource(R.string.nutrition_empty_title), style = MaterialTheme.typography.titleMedium, color = palette.text)
                        Text(stringResource(R.string.nutrition_empty_body), color = palette.secondaryText)
                    }
                }
                MealType.entries.forEach { meal ->
                    val meals = entries.filter { it.meal == meal }
                    if (meals.isNotEmpty()) {
                        item(key = "meal-${meal.key}") { Text(mealLabel(meal), style = MaterialTheme.typography.titleMedium, color = palette.text) }
                        items(meals, key = { it.id }) { entry ->
                            SoftCard(palette) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f).clickable { editingId = entry.id; editorOpen = true }.padding(vertical = 12.dp)) {
                                        Text(entry.name.ifBlank { stringResource(R.string.nutrition_unnamed_entry) }, color = palette.text, style = MaterialTheme.typography.titleMedium)
                                        val value = NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 }
                                        Text(
                                            stringResource(R.string.nutrition_energy_format, value.format(entry.kcal)) + (entry.grams?.let { " · " + stringResource(R.string.nutrition_grams_format, value.format(it)) } ?: ""),
                                            color = palette.secondaryText
                                        )
                                        if (entry.hasMacros) Text(
                                            stringResource(R.string.nutrition_entry_macros, value.format(entry.protein), value.format(entry.fat), value.format(entry.carbs)),
                                            color = palette.secondaryText, style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(stringResource(R.string.nutrition_tap_edit), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = {
                                        scope.launch {
                                            try {
                                                withContext(Dispatchers.IO) { journal.remove(entry.id) }
                                                if (snackbar.showSnackbar(deleted, undo) == SnackbarResult.ActionPerformed) withContext(Dispatchers.IO) { journal.upsert(entry) }
                                            } catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                                            catch (_: Exception) { snackbar.showSnackbar(saveError) }
                                        }
                                    }) { Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.nutrition_delete_entry), tint = palette.secondaryText) }
                                }
                            }
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.nutrition_reference_note), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall) }
            item { Text(stringResource(R.string.nutrition_privacy_note), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall) }
        }
    }
    if (goalOpen) GoalDialog(state.goalKcal, onDismiss = { goalOpen = false }) { goal ->
        scope.launch {
            try { withContext(Dispatchers.IO) { journal.setGoal(goal) }; goalOpen = false }
            catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
            catch (_: Exception) { snackbar.showSnackbar(saveError) }
        }
    }
    if (editorOpen && !state.storageError &&
        (editingId == null || state.entries.any { it.id == editingId })
    ) FoodEditor(
        palette = palette, foods = catalog?.getOrNull().orEmpty(), loading = catalog == null,
        catalogError = catalog?.isFailure == true, onRetry = { catalogRetry++ },
        initial = state.entries.firstOrNull { it.id == editingId }, epochDay = day.toEpochDay(), saving = saving,
        onDismiss = { if (!saving) editorOpen = false }, onSave = { entry ->
            if (!saving) {
                saving = true
                scope.launch {
                    try { withContext(Dispatchers.IO) { journal.upsert(entry) }; editorOpen = false }
                    catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                    catch (_: Exception) { snackbar.showSnackbar(saveError) }
                    finally { saving = false }
                }
            }
        }
    )
}

@Composable
internal fun mealLabel(meal: MealType): String = stringResource(when (meal) {
    MealType.BREAKFAST -> R.string.nutrition_meal_breakfast; MealType.LUNCH -> R.string.nutrition_meal_lunch
    MealType.DINNER -> R.string.nutrition_meal_dinner; MealType.SNACK -> R.string.nutrition_meal_snack
})

internal fun parsedAmount(value: String): Double? = value.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }

@Composable
internal fun AmountField(value: String, label: String, onChange: (String) -> Unit, valid: Boolean = true) {
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.take(12)) }, label = { Text(label) },
        singleLine = true, isError = !valid, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoodEditor(
    palette: BitPalette, foods: List<CatalogFood>, loading: Boolean, catalogError: Boolean, onRetry: () -> Unit,
    initial: FoodEntry?, epochDay: Long, saving: Boolean, onDismiss: () -> Unit, onSave: (FoodEntry) -> Unit
) {
    var presetId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllPresets by rememberSaveable { mutableStateOf(false) }
    var recipeMode by rememberSaveable { mutableStateOf(initial?.ingredients?.isNotEmpty() == true) }
    val locale = LocalConfiguration.current.locales[0]
    var selectedId by rememberSaveable { mutableStateOf(initial?.foodId) }
    var custom by rememberSaveable { mutableStateOf(initial != null && initial.foodId == null) }
    var query by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var grams by rememberSaveable { mutableStateOf(initial?.grams?.toString() ?: if (initial != null) "" else "100") }
    var kcal by rememberSaveable { mutableStateOf(initial?.kcal?.toString().orEmpty()) }
    var protein by rememberSaveable { mutableStateOf(initial?.protein?.toString().orEmpty()) }
    var fat by rememberSaveable { mutableStateOf(initial?.fat?.toString().orEmpty()) }
    var carbs by rememberSaveable { mutableStateOf(initial?.carbs?.toString().orEmpty()) }
    var meal by rememberSaveable { mutableStateOf(initial?.meal ?: when (LocalTime.now().hour) { in 5..10 -> MealType.BREAKFAST; in 11..15 -> MealType.LUNCH; in 16..21 -> MealType.DINNER; else -> MealType.SNACK }) }
    val selected = foods.firstOrNull { it.id == selectedId }
    val weight = parsedAmount(grams)?.takeIf { it > 0 && it <= 5000 }
    val portion = if (!custom && selected != null && weight != null) selected.portion(weight) else null
    val energy = if (custom) parsedAmount(kcal) else portion?.kcal
    val p = if (custom) parsedAmount(protein) else portion?.protein
    val f = if (custom) parsedAmount(fat) else portion?.fat
    val c = if (custom) parsedAmount(carbs) else portion?.carbs
    val manualMacrosValid = listOf(protein, fat, carbs).all { it.isBlank() || parsedAmount(it)?.let { n -> n <= 5000 } == true }
    val valid = energy != null && energy <= NutritionJournalPrefs.MAX_KCAL &&
        (if (custom) manualMacrosValid && name.isNotBlank() && (grams.isBlank() || weight != null) else portion != null) &&
        (weight == null || listOfNotNull(p, f, c).sum() <= weight + 0.5)
    if (recipeMode) {
        val recipeSeed = if (initial?.ingredients?.isNotEmpty() == true) initial else selected?.let { food ->
            portion?.let { value -> FoodEntry(0, epochDay, meal, food.name(locale), value.kcal, weight,
                value.protein, value.fat, value.carbs, food.id) }
        } ?: initial
        val seed = recipeSeed?.copy(id = initial?.id ?: 0, epochDay = initial?.epochDay ?: epochDay)
        RecipeEditor(palette, foods, loading, catalogError, onRetry, seed, epochDay, saving, onDismiss, onSave,
            onSingleFood = if (initial?.ingredients?.isNotEmpty() == true) null else { { presetId = null; recipeMode = false } }, presetId = presetId)
        return
    }
    val results = remember(foods, query, locale) { FoodCatalog.search(foods, query, locale) }
    val editorDate = remember(epochDay, locale) {
        LocalDate.ofEpochDay(epochDay).format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        )
    }
    Dialog(
        onDismissRequest = {
            if (!saving) {
                when {
                    !custom && selectedId != null && initial == null -> selectedId = null
                    !custom && query.isNotBlank() -> query = ""
                    else -> onDismiss()
                }
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = !saving,
            dismissOnBackPress = !saving
        )
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().fillMaxHeight(0.94f).imePadding(),
            color = palette.card, shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(if (initial == null) R.string.nutrition_add_meal else R.string.nutrition_edit_food), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, stringResource(R.string.nutrition_cancel)) }
                }
                Text(
                    text = editorDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.secondaryText,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                if (saving) LinearProgressIndicator(Modifier.fillMaxWidth())
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(modifier = Modifier.heightIn(min = 48.dp), selected = !custom, onClick = { custom = false }, label = { Text(stringResource(R.string.nutrition_catalog)) })
                            FilterChip(modifier = Modifier.heightIn(min = 48.dp), selected = custom, onClick = { custom = true }, label = { Text(stringResource(R.string.nutrition_custom)) })
                            FilterChip(modifier = Modifier.heightIn(min = 48.dp), selected = false, onClick = { presetId = null; recipeMode = true }, label = { Text(stringResource(R.string.nutrition_recipe_mode)) })
                        }
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MealType.entries.forEach { slot -> FilterChip(selected = slot == meal, onClick = { meal = slot }, label = { Text(mealLabel(slot)) }, modifier = Modifier.heightIn(min = 48.dp)) }
                        }
                    }
                    if (custom) {
                        item { Text(stringResource(R.string.nutrition_custom_hint), style = MaterialTheme.typography.bodySmall) }
                        item { OutlinedTextField(value = name, onValueChange = { name = it.take(NutritionJournalPrefs.MAX_NAME_LENGTH) }, label = { Text(stringResource(R.string.nutrition_field_name)) }, modifier = Modifier.fillMaxWidth()) }
                        item { AmountField(kcal, stringResource(R.string.nutrition_field_kcal), { kcal = it }, kcal.isBlank() || energy != null) }
                        item { AmountField(grams, stringResource(R.string.nutrition_weight_optional), { grams = it }, grams.isBlank() || weight != null) }
                        item { AmountField(protein, stringResource(R.string.nutrition_protein), { protein = it }, protein.isBlank() || p != null) }
                        item { AmountField(fat, stringResource(R.string.nutrition_fat), { fat = it }, fat.isBlank() || f != null) }
                        item { AmountField(carbs, stringResource(R.string.nutrition_carbs), { carbs = it }, carbs.isBlank() || c != null) }
                    } else if (selected != null) {
                        item {
                            Text(selected.name(locale), style = MaterialTheme.typography.titleMedium)
                            Text(selected.sourceDescription, style = MaterialTheme.typography.bodySmall, color = palette.secondaryText)
                            TextButton(onClick = { selectedId = null }) { Text(stringResource(R.string.nutrition_change_food)) }
                            TextButton(onClick = { presetId = null; recipeMode = true }, enabled = portion != null) { Text(stringResource(R.string.nutrition_add_ingredient)) }
                        }
                        item { AmountField(grams, stringResource(R.string.nutrition_weight), { grams = it }, weight != null) }
                        if (portion != null) item { NutritionSummaryCard(palette, NutritionTotals(portion.kcal, portion.protein, portion.fat, portion.carbs, 0, 1), 0) }
                    } else {
                        item { OutlinedTextField(value = query, onValueChange = { query = it.take(100) }, label = { Text(stringResource(R.string.nutrition_search)) }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                        if (loading) item { CircularProgressIndicator() }
                        else if (catalogError) item { Text(stringResource(R.string.nutrition_catalog_error)); TextButton(onClick = onRetry) { Text(stringResource(R.string.nutrition_retry)) } }
                        else {
                            val matchingPresets = MealRecipeCatalog.search(query)
                            if (matchingPresets.isNotEmpty()) {
                                item { Text(stringResource(R.string.nutrition_recipe_presets), style = MaterialTheme.typography.titleMedium) }
                                items(if (query.isBlank() && !showAllPresets) matchingPresets.take(6) else matchingPresets, key = { "preset-${it.id}" }) { preset ->
                                    ListItem(headlineContent = { Text(preset.name(locale)) }, supportingContent = { Text(stringResource(R.string.nutrition_recipe_example)) },
                                        modifier = Modifier.clickable { presetId = preset.id; recipeMode = true }.heightIn(min = 56.dp), colors = ListItemDefaults.colors(containerColor = palette.card))
                                }
                            }
                            if (query.isBlank() && matchingPresets.size > 6) {
                            item(key = "expand-recipe-catalog") {
                                TextButton(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    onClick = { showAllPresets = !showAllPresets }
                                ) {
                                    Text(
                                        if (showAllPresets) stringResource(R.string.bitlut_less_recipes)
                                        else stringResource(R.string.bitlut_all_recipes, matchingPresets.size)
                                    )
                                }
                            }
                        }
                        if (results.isEmpty() && matchingPresets.isEmpty()) item { Text(stringResource(R.string.nutrition_no_results)) }
                        }
                        items(results, key = { it.id }) { food ->
                            ListItem(
                                headlineContent = { Text(food.name(locale)) },
                                supportingContent = { Text(stringResource(R.string.nutrition_per_100g, food.kcalPer100g.toInt())) },
                                modifier = Modifier.clickable { selectedId = food.id; grams = "100" }.heightIn(min = 64.dp),
                                colors = ListItemDefaults.colors(containerColor = palette.card)
                            )
                        }
                    }
                }
                PrimaryButton(stringResource(R.string.nutrition_save), enabled = valid && !saving, onClick = {
                    onSave(FoodEntry(
                        id = initial?.id ?: 0, epochDay = initial?.epochDay ?: epochDay, meal = meal,
                        name = if (custom) name.trim() else requireNotNull(selected).name(locale),
                        kcal = requireNotNull(energy), grams = if (custom && grams.isBlank()) null else weight,
                        protein = p, fat = f, carbs = c, foodId = if (custom) null else selectedId
                    ))
                })
                if (!valid && (selected != null || custom)) Text(stringResource(R.string.nutrition_input_hint), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun GoalDialog(current: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var text by rememberSaveable { mutableStateOf(if (current > 0) current.toString() else "") }
    val value = if (text.isBlank()) 0 else text.toIntOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.nutrition_set_goal)) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.nutrition_goal_hint))
            AmountField(text, stringResource(R.string.nutrition_field_kcal), { text = it })
        } },
        confirmButton = { TextButton(enabled = value != null && value in 0..NutritionJournalPrefs.MAX_KCAL, onClick = { value?.let(onSave) }) { Text(stringResource(R.string.nutrition_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.nutrition_cancel)) } }
    )
}
