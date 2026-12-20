package com.openhealth.sync

// BITLUT_LIQUID_GLASS_V5

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun WorkoutGuidanceCard(
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val categories = WorkoutGuidanceCatalog.categories

    var categoryId by rememberSaveable {
        mutableStateOf(categories.first().id)
    }

    var selectedTip by rememberSaveable {
        mutableIntStateOf(0)
    }

    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    val category = WorkoutGuidanceCatalog.category(categoryId)
    val index = WorkoutGuidanceCatalog.safeIndex(
        selectedTip,
        category.tips.size,
    )

    val tip = category.tips[index]
    val cardShape = BitLutLiquidTokens.guidanceShape

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .bitLutNeoGlass(
                hero = true,
                surfaceShape = cardShape,
            ),
        shape = cardShape,
        color = scheme.surfaceContainerLow.copy(alpha = 0.94f),
        contentColor = scheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .bitLutWorkoutLight()
                .padding(vertical = 18.dp)
                .animateContentSize(
                    animationSpec = tween(
                        durationMillis = 210,
                        easing = FastOutSlowInEasing,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.liquid_workout_guidance),
                    modifier = Modifier.semantics { heading() },
                    style = typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )

                Text(
                    text = stringResource(
                        R.string.liquid_workout_guidance_subtitle,
                    ),
                    style = typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                categories.forEach { item ->
                    FilterChip(
                        selected = item.id == category.id,
                        onClick = {
                            if (item.id != category.id) {
                                categoryId = item.id
                                selectedTip = 0
                                expanded = false
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(item.title),
                                style = typography.labelLarge,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = BitLutLiquidTokens.guidanceInsetShape,
                    )
                }
            }

            Box(
                modifier = Modifier.padding(horizontal = 14.dp),
            ) {
                WorkoutGuidanceTipPanel(
                    tip = tip,
                    position = index + 1,
                    total = category.tips.size,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(150)) +
                    expandVertically(tween(210)),
                exit = fadeOut(tween(120)) +
                    shrinkVertically(tween(180)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    category.tips.forEachIndexed { itemIndex, item ->
                        if (itemIndex != index) {
                            WorkoutGuidanceTipPanel(
                                tip = item,
                                position = itemIndex + 1,
                                total = category.tips.size,
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.liquid_workout_guidance_safety,
                        ),
                        modifier = Modifier.padding(
                            horizontal = 4.dp,
                            vertical = 4.dp,
                        ),
                        style = typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!expanded) {
                    FilledTonalButton(
                        onClick = {
                            selectedTip = WorkoutGuidanceCatalog.nextIndex(
                                index,
                                category.tips.size,
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.liquid_workout_guidance_next,
                            ),
                        )
                    }
                }

                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (expanded) {
                                R.string.liquid_workout_guidance_less
                            } else {
                                R.string.liquid_workout_guidance_more
                            },
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutGuidanceTipPanel(
    tip: WorkoutGuidanceTip,
    position: Int,
    total: Int,
) {
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = BitLutLiquidTokens.guidanceInsetShape,
        color = scheme.primaryContainer.copy(alpha = 0.32f),
        contentColor = scheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(
                    R.string.liquid_workout_guidance_counter,
                    position,
                    total,
                ),
                style = typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(tip.title),
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )

            Text(
                text = stringResource(tip.body),
                style = typography.bodyMedium,
                color = scheme.onSurface,
            )
        }
    }
}
