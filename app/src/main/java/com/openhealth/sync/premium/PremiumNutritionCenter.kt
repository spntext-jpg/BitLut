package com.openhealth.sync.premium

import com.openhealth.sync.config.FoodEntry
import com.openhealth.sync.config.MealType
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

private enum class PremiumPage {
    Foods,
    Meals,
    StreetFood,
    Everyday,
    Favorites,
    Recent,
    Recipes,
    Copy,
    Barcode,
    Reports,
}

private fun mealName(meal: MealType, ru: Boolean): String {
    val name = meal.name.uppercase(Locale.ROOT)

    return when {
        "BREAKFAST" in name -> if (ru) "Завтрак" else "Breakfast"
        "LUNCH" in name -> if (ru) "Обед" else "Lunch"
        "DINNER" in name -> if (ru) "Ужин" else "Dinner"
        "SNACK" in name -> if (ru) "Перекус" else "Snack"
        else -> meal.name.lowercase(Locale.ROOT)
            .replaceFirstChar { it.uppercase() }
    }
}

private fun pageTitle(page: PremiumPage, ru: Boolean): String =
    when (page) {
        PremiumPage.Foods -> if (ru) "Продукты" else "Foods"
        PremiumPage.Meals -> if (ru) "Блюда" else "Meals"
        PremiumPage.StreetFood -> if (ru) "Стритфуд" else "Street food"
        PremiumPage.Everyday -> if (ru) "Домашняя еда" else "Everyday food"
        PremiumPage.Favorites -> if (ru) "Избранное" else "Favorites"
        PremiumPage.Recent -> if (ru) "Недавние" else "Recent"
        PremiumPage.Recipes -> if (ru) "Мои рецепты" else "My recipes"
        PremiumPage.Copy -> if (ru) "Копирование" else "Copy"
        PremiumPage.Barcode -> if (ru) "Штрихкод" else "Barcode"
        PremiumPage.Reports -> if (ru) "Отчёты" else "Reports"
    }

private fun number(value: Double): String =
    if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.ROOT, "%.1f", value)
    }

@Composable
internal fun PremiumNutritionLauncher(
    modifier: Modifier = Modifier,
) {
    val configuration = LocalConfiguration.current
    val ru = configuration.locales[0].language == "ru"
    val haptic = premiumHaptic()

    var open by rememberSaveable { mutableStateOf(false) }
    var initialPageNameV61 by rememberSaveable {
        mutableStateOf(PremiumPage.Foods.name)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 5.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(
            alpha = premiumSurfaceAlpha(0.67f),
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic()
                    initialPageNameV61 = PremiumPage.Foods.name
                    open = true
                }
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = if (ru) "Центр питания" else "Nutrition center",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                text = if (ru) {
                    "Продукты, домашняя еда, стритфуд, рецепты и отчёты"
                } else {
                    "Foods, everyday meals, street food, recipes and reports"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = if (ru) "Открыть каталог  →" else "Explore catalog  →",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "quick_street_v61") {
                    FilledTonalButton(
                        onClick = {
                            initialPageNameV61 = PremiumPage.StreetFood.name
                            haptic()
                            open = true
                        },
                    ) {
                        Text(if (ru) "Стритфуд" else "Street food")
                    }
                }

                item(key = "quick_home_v61") {
                    OutlinedButton(
                        onClick = {
                            initialPageNameV61 = PremiumPage.Everyday.name
                            haptic()
                            open = true
                        },
                    ) {
                        Text(if (ru) "Домашняя еда" else "Everyday food")
                    }
                }
            }
        }
    }

    if (open) {
        PremiumNutritionCenter(
            initialPageNameV61 = initialPageNameV61,
            onDismiss = { open = false },
        )
    }
}

@Composable
private fun PremiumNutritionCenter(
    initialPageNameV61: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]
    val ru = locale.language == "ru"
    val haptic = premiumHaptic()
    val scope = rememberCoroutineScope()

    val store = remember(context) { PremiumNutritionStore(context) }
    val journal = remember(context) { PremiumJournalBridge(context) }

    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(locale)
    }

    var foods by remember { mutableStateOf<List<PremiumFood>>(emptyList()) }
    var recipes by remember { mutableStateOf<List<PremiumFood>>(emptyList()) }
    var favorites by remember { mutableStateOf<Set<String>>(emptySet()) }
    var recent by remember { mutableStateOf<List<String>>(emptyList()) }
    var entries by remember { mutableStateOf<List<FoodEntry>>(emptyList()) }

    var loading by remember { mutableStateOf(true) }
    var failure by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    var pageName by rememberSaveable(initialPageNameV61) {
        mutableStateOf(initialPageNameV61)
    }

    val page = PremiumPage.entries.firstOrNull {
        it.name == pageName
    } ?: PremiumPage.Foods

    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var grams by rememberSaveable { mutableStateOf("100") }
    var barcode by rememberSaveable { mutableStateOf("") }
    var bindingCode by rememberSaveable { mutableStateOf<String?>(null) }

    var day by rememberSaveable {
        mutableStateOf(LocalDate.now().toEpochDay())
    }

    var sourceDay by rememberSaveable {
        mutableStateOf(LocalDate.now().minusDays(1).toEpochDay())
    }

    var mealIndex by rememberSaveable { mutableStateOf(0) }
    var recipeName by rememberSaveable { mutableStateOf("") }
    var buildingRecipe by rememberSaveable { mutableStateOf(false) }
    var monthReport by rememberSaveable { mutableStateOf(false) }

    var operationId by rememberSaveable {
        mutableStateOf(journal.requestId())
    }

    var copyEntryId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val recipeParts = remember {
        mutableStateListOf<Pair<PremiumFood, Double>>()
    }

    fun message(ruText: String, enText: String) {
        Toast.makeText(
            context,
            if (ru) ruText else enText,
            Toast.LENGTH_LONG,
        ).show()
    }

    suspend fun reload() {
        val extensionData = withContext(Dispatchers.IO) {
            Triple(
                store.favorites(),
                store.recent(),
                store.recipes(),
            )
        }

        favorites = extensionData.first
        recent = extensionData.second
        recipes = extensionData.third
        entries = journal.entries()
    }

    fun operation(action: suspend () -> Unit) {
        if (busy) return

        busy = true

        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                message(
                    "Операция не завершена. Проверьте журнал и повторите попытку.",
                    "Operation not completed. Check your journal and try again.",
                )
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(ru) {
        loading = true
        failure = false

        try {
            foods = withContext(Dispatchers.IO) {
                PremiumFoodRepository.load(context, ru)
            }

            reload()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failure = true
        } finally {
            loading = false
        }
    }

    val all = remember(foods, recipes) {
        foods + recipes
    }

    val byId = remember(all) {
        all.associateBy { it.id }
    }

    val selected = selectedId?.let { byId[it] }

    val visible = remember(
        all,
        page,
        query,
        favorites,
        recent,
        recipes,
        buildingRecipe,
    ) {
        val base = when (page) {
            PremiumPage.Foods -> foods.filter { it.category == "food" }
            PremiumPage.Meals -> foods.filter { it.category != "food" }
            PremiumPage.StreetFood -> foods.filter { it.category == "street" }
            PremiumPage.Everyday -> foods.filter { it.category == "everyday" }
            PremiumPage.Favorites -> all.filter { it.id in favorites }
            PremiumPage.Recent -> recent.mapNotNull { byId[it] }
            PremiumPage.Recipes -> recipes
            else -> emptyList()
        }

        val key = PremiumNutritionEngine.searchKey(query)

        val searchable = if (
            key.isNotBlank() &&
            page == PremiumPage.Foods &&
            !buildingRecipe
        ) {
            foods
        } else {
            base
        }

        if (key.isBlank()) {
            base
        } else {
            searchable.filter {
                PremiumNutritionEngine.searchKey(it.name).contains(key) ||
                    PremiumNutritionEngine.searchKey(it.originalName).contains(key) ||
                    PremiumNutritionEngine.searchKey(it.searchAliases).contains(key) ||
                    it.id.contains(key, ignoreCase = true)
            }
        }
    }

    fun goBack() {
        when {
            busy -> Unit
            selectedId != null -> selectedId = null
            bindingCode != null -> {
                bindingCode = null
                pageName = PremiumPage.Barcode.name
            }
            buildingRecipe -> {
                buildingRecipe = false
                pageName = PremiumPage.Recipes.name
            }
            else -> onDismiss()
        }
    }

    fun select(item: PremiumFood) {
        haptic()
        selectedId = item.id
        grams = number(item.grams)
        operationId = journal.requestId()
    }

    fun resolveBarcode(raw: String) {
        val normalized = PremiumNutritionEngine.canonicalGtin(raw)

        if (normalized == null) {
            message(
                "Проверьте цифры и контрольную сумму штрихкода.",
                "Check the barcode digits and checksum.",
            )
            return
        }

        operation {
            val id = withContext(Dispatchers.IO) {
                store.barcode(normalized)
            }

            val found = id?.let { byId[it] }

            if (found != null) {
                select(found)
            } else {
                bindingCode = normalized
                query = ""
                pageName = PremiumPage.Foods.name

                message(
                    "Выберите продукт для локальной привязки к штрихкоду.",
                    "Choose a food to link to this barcode locally.",
                )
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!busy) goBack()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = false,
        ),
    ) {
        val blurred = PremiumWindowBlur()
        val dark = isSystemInDarkTheme()

        val alpha = if (blurred) {
            if (dark) 0.90f else 0.86f
        } else {
            1f
        }

        PremiumPredictiveFrame(
            enabled = true,
            onBack = { goBack() },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .clipToBounds(),
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = alpha),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                    ),
                    tonalElevation = if (blurred) 0.dp else 3.dp,
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 32.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "v6_header") {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                TextButton(
                                    enabled = !busy,
                                    onClick = { goBack() },
                                ) {
                                    Text(
                                        if (selected != null || buildingRecipe) {
                                            if (ru) "← Назад" else "← Back"
                                        } else {
                                            if (ru) "Закрыть" else "Close"
                                        },
                                    )
                                }

                                Text(
                                    text = if (ru) {
                                        "Центр питания"
                                    } else {
                                        "Nutrition center"
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )

                                if (busy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                    )
                                }
                            }
                        }

                        if (loading || failure) {
                            item(key = "v6_loading") {
                                if (failure) {
                                    Text(
                                        if (ru) {
                                            "Не удалось безопасно загрузить каталог или журнал. Данные не изменены."
                                        } else {
                                            "Unable to safely load the catalog or journal. Existing data was not replaced."
                                        },
                                    )
                                } else {
                                    CircularProgressIndicator()
                                }
                            }
                        } else if (selected != null) {
                            item(key = "v6_selected_${selected.id}") {
                                val weight = grams.replace(',', '.').toDoubleOrNull()

                                val values = weight
                                    ?.takeIf { it.isFinite() && it in 0.1..5000.0 }
                                    ?.let { selected.portion(it) }
                                    ?.takeIf { it.valid() && it.kcal > 0.0 }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        selected.name,
                                        style = MaterialTheme.typography.titleLarge,
                                    )

                                    if (selected.originalName != selected.name) {
                                        Text(
                                            selected.originalName,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }

                                    if (selected.id.startsWith("usda-")) {
                                        Text(
                                            "USDA FoodData Central · ${selected.id}",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }

                                    OutlinedButton(
                                        enabled = !busy,
                                        onClick = {
                                            operation {
                                                favorites = withContext(Dispatchers.IO) {
                                                    store.toggleFavorite(selected.id)
                                                }
                                                haptic()
                                            }
                                        },
                                    ) {
                                        Text(
                                            if (selected.id in favorites) {
                                                if (ru) "Убрать из избранного" else "Remove favorite"
                                            } else {
                                                if (ru) "В избранное" else "Add favorite"
                                            },
                                        )
                                    }

                                    selected.ingredients.forEach { part ->
                                        val ingredient = byId[part.id]

                                        Text(
                                            "${ingredient?.name ?: part.id} · ${number(part.grams)} " +
                                                if (ru) "г" else "g",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }


                                    if (selected.estimatedYield) {
                                        Text(
                                            text = if (ru) {
                                                "Пример рецепта. Масса указана по ингредиентам, а не по измеренному выходу готового блюда. Калорийность порции зависит от рецептуры и количества масла."
                                            } else {
                                                "Example recipe. Weight is based on ingredients, not measured cooked yield. Actual calories depend on preparation and added oil."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    if (selected.ingredients.isNotEmpty()) {
                                        Text(
                                            if (ru) {
                                                "Расчёт по массе ингредиентов. Фактическая пищевая ценность может отличаться."
                                            } else {
                                                "Calculated from ingredient weights. Actual nutrition may vary."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }

                                    OutlinedTextField(
                                        modifier = Modifier.fillMaxWidth(),
                                        value = grams,
                                        onValueChange = { grams = it.take(10) },
                                        label = {
                                            Text(if (ru) "Масса, г" else "Weight, g")
                                        },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                        ),
                                        singleLine = true,
                                    )

                                    if (values != null) {
                                        Text(
                                            "${number(values.kcal)} " +
                                                if (ru) "ккал" else "kcal",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )

                                        Text(
                                            if (ru) {
                                                "Белки ${number(values.protein)} г · Жиры ${number(values.fat)} г · Углеводы ${number(values.carbs)} г"
                                            } else {
                                                "Protein ${number(values.protein)} g · Fat ${number(values.fat)} g · Carbs ${number(values.carbs)} g"
                                            },
                                        )
                                    }

                                    if (bindingCode != null) {
                                        Button(
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !busy,
                                            onClick = {
                                                val code = bindingCode ?: return@Button

                                                operation {
                                                    withContext(Dispatchers.IO) {
                                                        store.bindBarcode(code, selected.id)
                                                    }

                                                    bindingCode = null
                                                    haptic()

                                                    message(
                                                        "Штрихкод сохранён локально.",
                                                        "Barcode saved locally.",
                                                    )
                                                }
                                            },
                                        ) {
                                            Text(
                                                if (ru) "Привязать штрихкод" else "Link barcode",
                                            )
                                        }
                                    } else if (buildingRecipe) {
                                        Button(
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = values != null &&
                                                !busy &&
                                                recipeParts.size < 30 &&
                                                recipeParts.none {
                                                    it.first.id == selected.id
                                                },
                                            onClick = {
                                                val amount = weight ?: return@Button

                                                recipeParts.add(selected to amount)
                                                selectedId = null
                                                query = ""
                                                haptic()
                                            },
                                        ) {
                                            Text(
                                                if (ru) "Добавить ингредиент" else "Add ingredient",
                                            )
                                        }
                                    } else {
                                        PremiumDateControl(
                                            day = day,
                                            onChange = { day = it },
                                            ru = ru,
                                            formatter = dateFormatter,
                                        )

                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            items(MealType.entries.size) { index ->
                                                val item = MealType.entries[index]

                                                FilterChip(
                                                    selected = index == mealIndex,
                                                    onClick = { mealIndex = index },
                                                    label = {
                                                        Text(mealName(item, ru))
                                                    },
                                                )
                                            }
                                        }

                                        Button(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp),
                                            enabled = values != null && !busy,
                                            onClick = {
                                                val amount = weight ?: return@Button
                                                val selectedMeal = MealType.entries[
                                                    mealIndex.coerceIn(0, MealType.entries.lastIndex)
                                                ]

                                                val id = operationId
                                                val target = day

                                                operation {
                                                    journal.add(
                                                        selected,
                                                        amount,
                                                        target,
                                                        selectedMeal,
                                                        id,
                                                    )

                                                    operationId = journal.requestId()
                                                    selectedId = null

                                                    haptic()

                                                    message(
                                                        "Запись сохранена в журнал.",
                                                        "Entry saved to the journal.",
                                                    )

                                                    withContext(Dispatchers.IO) {
                                                        store.markRecent(selected.id)
                                                    }

                                                    reload()
                                                }
                                            },
                                        ) {
                                            Text(
                                                if (ru) "Добавить в журнал" else "Add to journal",
                                            )
                                        }
                                    }
                                }
                            }
                        } else {

                            if (
                                page == PremiumPage.StreetFood ||
                                page == PremiumPage.Everyday
                            ) {
                                item(key = "v61_recipe_info") {
                                    Text(
                                        text = if (ru) {
                                            "Расчётные порции на основе USDA. Выберите блюдо, чтобы посмотреть состав и изменить массу."
                                        } else {
                                            "USDA-based estimated portions. Select a meal to inspect its ingredients and adjust the weight."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            item(key = "v6_navigation") {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(
                                        PremiumPage.entries.toList(),
                                        key = { it.name },
                                    ) { target ->
                                        FilterChip(
                                            selected = page == target,
                                            enabled = !busy,
                                            onClick = {
                                                pageName = target.name
                                                query = ""
                                                bindingCode = null
                                                buildingRecipe = false
                                                haptic()
                                            },
                                            label = {
                                                Text(pageTitle(target, ru))
                                            },
                                        )
                                    }
                                }
                            }

                            if (page == PremiumPage.Barcode) {
                                item(key = "v6_barcode") {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(
                                            if (ru) {
                                                "Сканирование и локальная привязка продукта"
                                            } else {
                                                "Scan and link a food locally"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                        )

                                        Text(
                                            if (ru) {
                                                "Штрихкод не содержит КБЖУ. При первом сканировании выберите соответствующий продукт. Для камеры требуется доступный модуль Google Play Services."
                                            } else {
                                                "Barcodes do not contain nutrition values. Link a matching food on first scan. Camera scanning requires the Google Play Services scanner module."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                        )

                                        Button(
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !busy,
                                            onClick = {
                                                PremiumBarcodeScanner.start(
                                                    context = context,
                                                    onValue = {
                                                        barcode = it
                                                        resolveBarcode(it)
                                                    },
                                                    onUnavailable = {
                                                        message(
                                                            "Сканер недоступен. Введите штрихкод вручную.",
                                                            "Scanner unavailable. Enter the barcode manually.",
                                                        )
                                                    },
                                                    onCancelled = {},
                                                )
                                            },
                                        ) {
                                            Text(if (ru) "Сканировать" else "Scan barcode")
                                        }

                                        OutlinedTextField(
                                            modifier = Modifier.fillMaxWidth(),
                                            value = barcode,
                                            onValueChange = {
                                                barcode = it.filter { c ->
                                                    c in '0'..'9'
                                                }.take(14)
                                            },
                                            label = { Text("EAN / UPC / GTIN") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Number,
                                            ),
                                        )

                                        FilledTonalButton(
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !busy &&
                                                PremiumNutritionEngine.validGtin(barcode),
                                            onClick = { resolveBarcode(barcode) },
                                        ) {
                                            Text(if (ru) "Найти или привязать" else "Find or link")
                                        }
                                    }
                                }
                            } else if (page == PremiumPage.Reports) {
                                item(key = "v6_reports") {
                                    val date = LocalDate.ofEpochDay(day)

                                    val report = remember(entries, day, monthReport) {
                                        val data = entries.map {
                                            it.epochDay to it.kcal
                                        }

                                        if (monthReport) {
                                            PremiumNutritionEngine.month(date, data)
                                        } else {
                                            PremiumNutritionEngine.report(day, 7, data)
                                        }
                                    }

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        PremiumDateControl(
                                            day = day,
                                            onChange = { day = it },
                                            formatter = dateFormatter,
                                            ru = ru,
                                        )

                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            item {
                                                FilterChip(
                                                    selected = !monthReport,
                                                    onClick = { monthReport = false },
                                                    label = {
                                                        Text(if (ru) "7 дней" else "7 days")
                                                    },
                                                )
                                            }

                                            item {
                                                FilterChip(
                                                    selected = monthReport,
                                                    onClick = { monthReport = true },
                                                    label = {
                                                        Text(
                                                            if (ru) {
                                                                "С начала месяца"
                                                            } else {
                                                                "Month to date"
                                                            },
                                                        )
                                                    },
                                                )
                                            }
                                        }

                                        Text(
                                            if (ru) {
                                                "Всего: ${number(report.kcal)} ккал"
                                            } else {
                                                "Total: ${number(report.kcal)} kcal"
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                        )

                                        Text(
                                            if (ru) {
                                                "Дней с записями: ${report.recordedDays}. Записей: ${report.entries}."
                                            } else {
                                                "Days logged: ${report.recordedDays}. Entries: ${report.entries}."
                                            },
                                        )

                                        if (report.recordedDays > 0) {
                                            Text(
                                                if (ru) {
                                                    "Среднее за заполненный день: ${number(report.averageRecordedDay)} ккал"
                                                } else {
                                                    "Average per logged day: ${number(report.averageRecordedDay)} kcal"
                                                },
                                            )
                                        }

                                        PremiumActivityChart(
                                            title = if (ru) {
                                                "Питание по дням"
                                            } else {
                                                "Daily nutrition"
                                            },
                                            values = report.days.map { it.calories },
                                            unit = if (ru) "ккал" else "kcal",
                                            labels = report.days.map { recorded ->
                                                val label = LocalDate.ofEpochDay(recorded.epochDay)
                                                    .format(dateFormatter)

                                                if (recorded.entries == 0) {
                                                    label + if (ru) {
                                                        " · нет записей"
                                                    } else {
                                                        " · no entries"
                                                    }
                                                } else {
                                                    label
                                                }
                                            },
                                        )

                                        Text(
                                            if (ru) {
                                                "Отчёт основан только на записях журнала. Отсутствие записей не означает отсутствие питания."
                                            } else {
                                                "Reports use journal entries only. Missing entries do not indicate zero food intake."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            } else if (page == PremiumPage.Copy) {
                                item(key = "v6_copy_dates") {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            if (ru) "Из какого дня" else "Copy from",
                                            style = MaterialTheme.typography.titleMedium,
                                        )

                                        PremiumDateControl(
                                            day = sourceDay,
                                            onChange = {
                                                sourceDay = it
                                                copyEntryId = null
                                            },
                                            formatter = dateFormatter,
                                            ru = ru,
                                        )

                                        Text(
                                            if (ru) "В какой день" else "Copy to",
                                            style = MaterialTheme.typography.titleMedium,
                                        )

                                        PremiumDateControl(
                                            day = day,
                                            onChange = {
                                                day = it
                                                copyEntryId = null
                                            },
                                            formatter = dateFormatter,
                                            ru = ru,
                                        )
                                    }
                                }

                                val from = entries.filter {
                                    it.epochDay == sourceDay
                                }

                                if (from.isEmpty()) {
                                    item(key = "v6_no_copy") {
                                        Text(
                                            if (ru) {
                                                "За выбранный день нет записей."
                                            } else {
                                                "No entries for the selected day."
                                            },
                                        )
                                    }
                                }

                                items(
                                    from,
                                    key = { "v6_copy_${it.id}" },
                                ) { entry ->
                                    PremiumCard {
                                        Text(
                                            entry.name,
                                            fontWeight = FontWeight.SemiBold,
                                        )

                                        Text(
                                            "${mealName(entry.meal, ru)} · ${number(entry.kcal)} " +
                                                if (ru) "ккал" else "kcal",
                                        )

                                        FilledTonalButton(
                                            enabled = !busy && day != sourceDay,
                                            onClick = {
                                                if (copyEntryId != entry.id) {
                                                    copyEntryId = entry.id
                                                    operationId = journal.requestId()
                                                }

                                                val id = operationId
                                                val target = day

                                                operation {
                                                    journal.copy(entry, target, id)

                                                    copyEntryId = null
                                                    operationId = journal.requestId()

                                                    haptic()

                                                    message(
                                                        "Запись скопирована.",
                                                        "Entry copied.",
                                                    )

                                                    reload()
                                                }
                                            },
                                        ) {
                                            Text(if (ru) "Скопировать" else "Copy")
                                        }
                                    }
                                }
                            } else {
                                if (buildingRecipe || page == PremiumPage.Recipes) {
                                    item(key = "v6_recipe_builder") {
                                        PremiumCard {
                                            Text(
                                                if (ru) {
                                                    "Собственный рецепт"
                                                } else {
                                                    "Custom recipe"
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                            )

                                            OutlinedTextField(
                                                modifier = Modifier.fillMaxWidth(),
                                                value = recipeName,
                                                onValueChange = {
                                                    recipeName = it.take(100)
                                                },
                                                label = {
                                                    Text(if (ru) "Название" else "Name")
                                                },
                                                singleLine = true,
                                            )

                                            recipeParts.toList().forEach { part ->
                                                Text(
                                                    "${part.first.name} · ${number(part.second)} " +
                                                        if (ru) "г" else "g",
                                                )

                                                TextButton(
                                                    enabled = !busy,
                                                    onClick = { recipeParts.remove(part) },
                                                ) {
                                                    Text(if (ru) "Убрать" else "Remove")
                                                }
                                            }

                                            OutlinedButton(
                                                enabled = !busy && recipeParts.size < 30,
                                                onClick = {
                                                    buildingRecipe = true
                                                    pageName = PremiumPage.Foods.name
                                                    query = ""
                                                },
                                            ) {
                                                Text(
                                                    if (ru) {
                                                        "Выбрать ингредиенты"
                                                    } else {
                                                        "Choose ingredients"
                                                    },
                                                )
                                            }

                                            Button(
                                                enabled = !busy &&
                                                    recipeName.isNotBlank() &&
                                                    recipeParts.isNotEmpty(),
                                                onClick = {
                                                    val parts = recipeParts.toList()
                                                    val name = recipeName

                                                    operation {
                                                        withContext(Dispatchers.IO) {
                                                            store.saveRecipe(name, parts)
                                                        }

                                                        buildingRecipe = false
                                                        pageName = PremiumPage.Recipes.name
                                                        recipeName = ""
                                                        recipeParts.clear()

                                                        reload()
                                                        haptic()

                                                        message(
                                                            "Рецепт сохранён.",
                                                            "Recipe saved.",
                                                        )
                                                    }
                                                },
                                            ) {
                                                Text(if (ru) "Сохранить рецепт" else "Save recipe")
                                            }
                                        }
                                    }
                                }

                                if (bindingCode != null) {
                                    item(key = "v6_binding") {
                                        Text(
                                            if (ru) {
                                                "Выберите продукт для штрихкода $bindingCode"
                                            } else {
                                                "Choose a food for barcode $bindingCode"
                                            },
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                item(key = "v6_search") {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedTextField(
                                            modifier = Modifier.fillMaxWidth(),
                                            value = query,
                                            onValueChange = { query = it.take(120) },
                                            singleLine = true,
                                            label = {
                                                Text(if (ru) "Поиск" else "Search")
                                            },
                                        )

                                        Text(
                                            if (ru) {
                                                "Найдено: ${visible.size}"
                                            } else {
                                                "Results: ${visible.size}"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                        )

                                        if (page == PremiumPage.Foods) {
                                            Text(
                                                if (ru) {
                                                    "USDA FoodData Central. Для части продуктов сохранены оригинальные английские названия."
                                                } else {
                                                    "USDA FoodData Central · SR Legacy."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                }

                                items(
                                    visible,
                                    key = { "v6_food_${it.id}" },
                                ) { item ->
                                    PremiumCard(
                                        onClick = {
                                            if (!busy) select(item)
                                        },
                                    ) {
                                        Text(
                                            item.name,
                                            style = MaterialTheme.typography.titleMedium,
                                        )

                                        Text(
                                            "${number(item.nutrients.kcal)} " +
                                                (if (ru) "ккал" else "kcal") +
                                                " · ${number(item.grams)} " +
                                                if (ru) "г" else "g",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )

                                        TextButton(
                                            enabled = !busy,
                                            onClick = {
                                                operation {
                                                    favorites = withContext(Dispatchers.IO) {
                                                        store.toggleFavorite(item.id)
                                                    }
                                                    haptic()
                                                }
                                            },
                                        ) {
                                            Text(
                                                if (item.id in favorites) {
                                                    if (ru) "★ В избранном" else "★ Favorite"
                                                } else {
                                                    if (ru) "☆ В избранное" else "☆ Add favorite"
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumCard(
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = premiumSurfaceAlpha(0.58f, 0.92f),
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ),
    ) {
        val interaction = if (onClick == null) {
            Modifier
        } else {
            Modifier.clickable(onClick = onClick)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(interaction)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun PremiumDateControl(
    day: Long,
    onChange: (Long) -> Unit,
    ru: Boolean,
    formatter: DateTimeFormatter,
) {
    val date = LocalDate.ofEpochDay(day)

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            date.format(formatter),
            style = MaterialTheme.typography.titleMedium,
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                OutlinedButton(
                    onClick = {
                        onChange(date.minusDays(1).toEpochDay())
                    },
                ) {
                    Text(if (ru) "− День" else "− Day")
                }
            }

            item {
                FilledTonalButton(
                    onClick = {
                        onChange(LocalDate.now().toEpochDay())
                    },
                ) {
                    Text(if (ru) "Сегодня" else "Today")
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        onChange(date.plusDays(1).toEpochDay())
                    },
                ) {
                    Text(if (ru) "+ День" else "+ Day")
                }
            }
        }
    }
}
