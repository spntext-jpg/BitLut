package com.openhealth.sync.premium

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.text.NumberFormat

@Composable
internal fun PremiumActivityChart(
    values: List<Double>,
    title: String,
    unit: String,
    modifier: Modifier = Modifier,
    labels: List<String> = emptyList(),
) {
    if (values.isEmpty()) return

    val safe = values.map { value ->
        if (value.isFinite() && value > 0.0) value else 0.0
    }

    val maximum = safe.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

    val locale = LocalConfiguration.current.locales[0]
    val russian = locale.language == "ru"
    val haptic = premiumHaptic()

    var selected by remember(safe.size) {
        mutableIntStateOf(safe.lastIndex)
    }

    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealed = true
    }

    val animated = safe.mapIndexed { index, value ->
        key(index) {
            val height by animateFloatAsState(
                targetValue = if (revealed) {
                    (value / maximum).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                },
                animationSpec = tween(durationMillis = 460),
                label = "BitLutActivityBar",
            )
            height
        }
    }

    val color = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val grid = MaterialTheme.colorScheme.outlineVariant

    val formatted = remember(locale, safe[selected]) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 1
        }.format(safe[selected])
    }

    val label = labels.getOrNull(selected)
        ?: if (russian) "День ${selected + 1}" else "Day ${selected + 1}"

    val description = "$title. $label: $formatted $unit"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            text = "$label · $formatted $unit",
            color = color,
            style = MaterialTheme.typography.titleSmall,
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .padding(vertical = 8.dp)
                .semantics {
                    contentDescription = description
                }
                .pointerInput(safe.size) {
                    detectTapGestures { position ->
                        if (size.width <= 0) return@detectTapGestures

                        val next = (
                            position.x / size.width * safe.size
                        ).toInt().coerceIn(0, safe.lastIndex)

                        if (next != selected) {
                            selected = next
                            haptic()
                        }
                    }
                },
        ) {
            val slot = size.width / safe.size
            val barWidth = (slot * 0.62f).coerceAtLeast(1f)
            val radius = minOf(barWidth / 2f, 9.dp.toPx())

            for (i in 0..3) {
                val y = size.height * i / 3f

                drawLine(
                    color = grid.copy(alpha = 0.42f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            animated.forEachIndexed { index, fraction ->
                val height = (size.height * fraction).coerceIn(
                    0f,
                    size.height,
                )

                if (height > 0f) {
                    val active = index == selected

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (active) secondary else color.copy(alpha = 0.82f),
                                color.copy(alpha = if (active) 0.96f else 0.46f),
                            ),
                        ),
                        topLeft = Offset(
                            x = slot * index + (slot - barWidth) / 2f,
                            y = size.height - height,
                        ),
                        size = Size(barWidth, height),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(
                enabled = selected > 0,
                onClick = {
                    selected--
                    haptic()
                },
            ) {
                Text(if (russian) "Назад" else "Previous")
            }

            TextButton(
                enabled = selected < safe.lastIndex,
                onClick = {
                    selected++
                    haptic()
                },
            ) {
                Text(if (russian) "Далее" else "Next")
            }
        }
    }
}
