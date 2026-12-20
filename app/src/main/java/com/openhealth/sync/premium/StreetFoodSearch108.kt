package com.openhealth.sync.premium

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.openhealth.sync.R
import com.openhealth.sync.config.NutritionJournalPrefs
import com.openhealth.sync.config.FoodEntry
import com.openhealth.sync.config.MealType
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal object StreetSearchRules108 {
    fun normalize(value: String): String =
        value.lowercase(Locale.ROOT)
            .replace('ё', 'е')
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    fun queryTerms(value: String): List<String> =
        normalize(value)
            .split(' ')
            .filter { it.isNotBlank() }
            .map {
                when (it) {
                    "шаверма", "шаварма", "шавуха", "шаурмичка",
                    "shaurma", "shaverma" -> "шаурма"
                    "чизбергер", "чизбербер" -> "чизбургер"
                    "вопер", "вуппер", "уоппер" -> "воппер"
                    "бургеркинг", "burgerking", "бк", "bk" -> "burger king"
                    else -> it
                }
            }

    fun matches(index: String, query: String): Boolean =
        queryTerms(query).all { index.contains(it) }

    fun validAmount(grams: Double, kcal: Double): Boolean =
        grams.isFinite() && kcal.isFinite() &&
            grams > 0.0 && grams <= 5000.0 &&
            kcal > 0.0 && kcal <= 9999.0

    fun scale(value: Double, base: Double, grams: Double): Double =
        if (base > 0.0 && grams.isFinite()) value * grams / base else 0.0
}

private data class StreetDish108(
    val id: String,
    val name: String,
    val index: String,
    val grams: Double,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val branded: Boolean,
    val source: String,
)

private object StreetCatalog108 {
    private val lock = Any()

    @Volatile
    private var cachedRu: List<StreetDish108>? = null

    @Volatile
    private var cachedEn: List<StreetDish108>? = null

    fun load(context: Context, ru: Boolean): List<StreetDish108> {
        val cached = if (ru) cachedRu else cachedEn
        if (cached != null) return cached

        return synchronized(lock) {
            val secondRead = if (ru) cachedRu else cachedEn
            if (secondRead != null) return@synchronized secondRead

            val raw = context.assets.open("premium_meals_v6.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val root = JSONObject(raw)
            val meals = root.getJSONArray("meals")
            val result = ArrayList<StreetDish108>()

            for (index in 0 until meals.length()) {
                val item = meals.getJSONObject(index)
                val id = item.getString("id")

                if (
                    !id.startsWith("v108-") &&
                    !id.startsWith("v61-street-") &&
                    item.optString("category") != "street"
                ) {
                    continue
                }

                val russian = item.getString("ru")
                val english = item.getString("en")
                val name = if (ru) russian else english
                val branded = id.startsWith("v108-bk-")

                val search = StreetSearchRules108.normalize(
                    russian + " " + english + " " +
                        item.optString("search") + " " +
                        item.optString("sourceDescription"),
                )

                result += StreetDish108(
                    id = id,
                    name = name,
                    index = search,
                    grams = item.getDouble("g"),
                    kcal = item.getDouble("k"),
                    protein = item.getDouble("p"),
                    fat = item.getDouble("f"),
                    carbs = item.getDouble("c"),
                    branded = branded,
                    source = item.optString("sourceDescription"),
                )
            }

            check(result.isNotEmpty())
            val snapshot = result.toList()

            if (ru) cachedRu = snapshot else cachedEn = snapshot
            snapshot
        }
    }
}


private suspend fun saveStreetDish108(
    context: Context,
    dish: StreetDish108,
    grams: Double,
    epochDay: Long,
    meal: MealType,
    requestId: Long,
): Boolean = withContext(Dispatchers.IO + NonCancellable) {
    val ratio = grams / dish.grams
    val kcal = dish.kcal * ratio

    if (!StreetSearchRules108.validAmount(grams, kcal)) {
        return@withContext false
    }

    val entry = FoodEntry(
        id = requestId,
        epochDay = epochDay,
        meal = meal,
        name = dish.name.take(100),
        kcal = kcal,
        grams = grams,
        protein = dish.protein * ratio,
        fat = dish.fat * ratio,
        carbs = dish.carbs * ratio,
        foodId = dish.id,
        ingredients = emptyList(),
    )

    val prefs = NutritionJournalPrefs(context)
    @Suppress("UNUSED_VARIABLE")
    val saved: Any? = prefs.saveDashboardEntry(entry, requestId)
    prefs.loadAll().any { it.id == requestId }
}

@Composable
internal fun StreetFoodLauncher108(
    epochDay: Long,
    modifier: Modifier = Modifier,
) {
    var open by rememberSaveable(epochDay) { mutableStateOf(false) }
    var startingFilter by rememberSaveable(epochDay) { mutableStateOf("all") }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                .copy(alpha = 0.78f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = stringResource(R.string.street108_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                text = stringResource(R.string.street108_catalog_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "shawarma" to R.string.street108_shawarma,
                    "bk" to R.string.street108_bk,
                    "burger" to R.string.street108_burgers,
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            startingFilter = key
                            open = true
                        },
                        label = { Text(stringResource(label)) },
                    )
                }
            }

            Button(
                onClick = {
                    startingFilter = "all"
                    open = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.street108_open))
            }
        }
    }

    if (open) {
        StreetFoodDialog108(
            epochDay = epochDay,
            startingFilter = startingFilter,
            onClose = { open = false },
        )
    }
}

@Composable
private fun StreetFoodDialog108(
    epochDay: Long,
    startingFilter: String,
    onClose: () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val configuration = LocalConfiguration.current
    val ru = configuration.locales[0].language == "ru"

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(startingFilter) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var catalogError by remember { mutableStateOf(false) }

    val rows by produceState<List<StreetDish108>?>(
        initialValue = null,
        key1 = ru,
        key2 = context,
    ) {
        catalogError = false
        try {
            value = withContext(Dispatchers.IO) {
                StreetCatalog108.load(context, ru)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            catalogError = true
        }
    }

    val selected = rows?.firstOrNull { it.id == selectedId }

    val filtered = remember(rows, query, filter) {
        val terms = StreetSearchRules108.queryTerms(query)

        rows.orEmpty()
            .asSequence()
            .filter { item ->
                when (filter) {
                    "shawarma" -> item.id.startsWith("v108-shawarma-") ||
                        item.name.contains("шаурма", ignoreCase = true) ||
                        item.name.contains("shawarma", ignoreCase = true)
                    "burger" -> item.id.startsWith("v108-burger-") ||
                        item.branded && (
                            item.index.contains("whopper") ||
                                item.index.contains("cheeseburger") ||
                                item.index.contains("hamburger")
                            )
                    "bk" -> item.branded
                    else -> true
                }
            }
            .filter { item -> terms.all { term -> item.index.contains(term) } }
            .toList()
    }

    val goBack: () -> Unit = {
        if (!saving) {
            if (selectedId != null) {
                selectedId = null
            } else {
                onClose()
            }
        }
    }

    Dialog(
        onDismissRequest = goBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        BackHandler(enabled = true) { goBack() }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .imePadding()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.street108_title),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )

                    TextButton(
                        enabled = !saving,
                        onClick = goBack,
                    ) {
                        Text(
                            stringResource(
                                if (selectedId == null) {
                                    R.string.street108_close
                                } else {
                                    R.string.street108_back
                                },
                            ),
                        )
                    }
                }

                if (saved) {
                    Text(
                        text = stringResource(R.string.street108_saved),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }

                when {
                    catalogError -> {
                        Text(stringResource(R.string.street108_failed))
                    }

                    rows == null -> {
                        Text(stringResource(R.string.street108_loading))
                    }

                    selected != null -> {
                        StreetDishEditor108(
                            dish = selected,
                            epochDay = epochDay,
                            saving = saving,
                            onSaving = { saving = it },
                            onSaved = {
                                selectedId = null
                                saved = true
                            },
                        )
                    }

                    else -> {
                        OutlinedTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                if (it.isNotBlank()) filter = "all"
                            },
                            label = {
                                Text(stringResource(R.string.street108_search))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                "all" to R.string.street108_everything,
                                "shawarma" to R.string.street108_shawarma,
                                "bk" to R.string.street108_bk,
                                "burger" to R.string.street108_burgers,
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = filter == key,
                                    onClick = {
                                        filter = key
                                        query = ""
                                    },
                                    label = { Text(stringResource(label)) },
                                )
                            }
                        }

                        if (filtered.isEmpty()) {
                            Text(
                                stringResource(R.string.street108_empty),
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            items(
                                items = filtered,
                                key = { it.id },
                            ) { item ->
                                Card(
                                    onClick = {
                                        saved = false
                                        selectedId = item.id
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium,
                                        )

                                        Text(
                                            text = "${item.kcal.toInt()} " +
                                                stringResource(R.string.street108_kcal) +
                                                " · ${item.grams.toInt()} " +
                                                stringResource(R.string.street108_g),
                                            color = MaterialTheme.colorScheme.primary,
                                        )

                                        Text(
                                            text = stringResource(
                                                if (item.branded) {
                                                    R.string.street108_brand_note
                                                } else {
                                                    R.string.street108_recipe
                                                },
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            item {
                                Spacer(Modifier.height(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreetDishEditor108(
    dish: StreetDish108,
    epochDay: Long,
    saving: Boolean,
    onSaving: (Boolean) -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    var amount by rememberSaveable(dish.id, epochDay) {
        mutableStateOf(dish.grams.toInt().toString())
    }

    var selectedMeal by rememberSaveable(dish.id, epochDay) {
        mutableStateOf(MealType.LUNCH.name)
    }

    val requestId = rememberSaveable(dish.id, epochDay) {
        (UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE)
            .coerceAtLeast(1L)
    }

    var failed by rememberSaveable(dish.id, epochDay) {
        mutableStateOf(false)
    }

    val grams = amount.replace(',', '.').toDoubleOrNull() ?: 0.0
    val ratio = if (dish.grams > 0.0) grams / dish.grams else 0.0
    val kcal = dish.kcal * ratio
    val valid = StreetSearchRules108.validAmount(grams, kcal)

    val categories = listOf(
        MealType.BREAKFAST to R.string.street108_breakfast,
        MealType.LUNCH to R.string.street108_lunch,
        MealType.DINNER to R.string.street108_dinner,
        MealType.SNACK to R.string.street108_snack,
    )

    fun formatted(value: Double): String =
        String.format(Locale.getDefault(), "%.1f", value)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = dish.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            text = stringResource(
                if (dish.branded) {
                    R.string.street108_brand_note
                } else {
                    R.string.street108_recipe_note
                },
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (dish.branded && dish.source.isNotBlank()) {
            Text(
                text = dish.source,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { input ->
                if (
                    input.length <= 8 &&
                    input.matches(Regex("\\d{0,4}([.,]\\d{0,2})?"))
                ) {
                    amount = input
                    failed = false
                }
            },
            enabled = !saving,
            label = { Text(stringResource(R.string.street108_grams)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categories.forEach { (meal, label) ->
                FilterChip(
                    selected = selectedMeal == meal.name,
                    enabled = !saving,
                    onClick = { selectedMeal = meal.name },
                    label = { Text(stringResource(label)) },
                )
            }
        }

        if (valid) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${formatted(kcal)} " +
                            stringResource(R.string.street108_kcal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    listOf(
                        R.string.street108_protein to dish.protein,
                        R.string.street108_fat to dish.fat,
                        R.string.street108_carbs to dish.carbs,
                    ).forEach { (label, value) ->
                        Text(
                            text = stringResource(label) + ": " +
                                formatted(value * ratio) + " " +
                                stringResource(R.string.street108_g),
                        )
                    }
                }
            }
        } else if (amount.isNotEmpty()) {
            Text(
                stringResource(R.string.street108_amount_error),
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (failed) {
            Text(
                stringResource(R.string.street108_save_error),
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            enabled = valid && !saving && !failed,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (!saving && valid) {
                    onSaving(true)
                    failed = false

                    val meal = MealType.valueOf(selectedMeal)

                    scope.launch {
                        try {
                            val confirmed = saveStreetDish108(
                                context = context,
                                dish = dish,
                                grams = grams,
                                epochDay = epochDay,
                                meal = meal,
                                requestId = requestId,
                            )

                            if (confirmed) {
                                onSaved()
                            } else {
                                failed = true
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            failed = true
                        } finally {
                            onSaving(false)
                        }
                    }
                }
            },
        ) {
            Text(stringResource(R.string.street108_add))
        }
    }
}
