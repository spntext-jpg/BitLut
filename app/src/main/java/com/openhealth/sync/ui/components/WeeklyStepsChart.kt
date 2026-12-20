package com.openhealth.sync

// BITLUT_HEALTH_RECOVERY_V3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.openhealth.sync.data.DailyActivitySummary
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun WeeklyStepsChart(
    palette: BitPalette,
    history: List<DailyActivitySummary>,
    today: LocalDate
) {
    val locale = LocalConfiguration.current.locales[0]
    val days = remember(history, today) {
        val lookup = history.associateBy { it.date }
        (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            date to lookup[date]?.steps
        }
    }

    if (days.none { (it.second ?: 0L) > 0L }) return

    val largest = days.maxOf { it.second ?: 0L }.coerceAtLeast(1L)
    val number = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val weekday = remember(locale) { DateTimeFormatter.ofPattern("EEEEE", locale) }
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }

    val active = if (palette.dark) Color(0xFFFFA45B) else Color(0xFFCD5800)
    val inactive = if (palette.dark) Color(0xFF80512D) else Color(0xFFFFC293)
    val noData = stringResource(R.string.no_data_short)
    val stepsLabel = stringResource(R.string.dashboard_rings_steps)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        days.forEach { (date, steps) ->
            val fraction = ((steps ?: 0L).toDouble() / largest.toDouble())
                .toFloat().coerceIn(0f, 1f)
            val spoken = "${date.format(dateFormatter)}: $stepsLabel " +
                (steps?.let { number.format(it) } ?: noData)

            Column(
                modifier = Modifier.weight(1f)
                    .clearAndSetSemantics { contentDescription = spoken },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.widthIn(max = 30.dp)
                        .fillMaxWidth()
                        .height(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.soft),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (fraction > 0f) {
                        Box(
                            Modifier.fillMaxWidth()
                                .fillMaxHeight(fraction)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (date == today) active else inactive)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    date.format(weekday),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (date == today) active else palette.secondaryText,
                    maxLines = 1
                )
            }
        }
    }
}
