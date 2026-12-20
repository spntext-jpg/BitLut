package com.openhealth.sync

// BITLUT_HEALTH_RECOVERY_V3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun TodayDateHeader(palette: BitPalette, today: LocalDate, day: LocalDate, status: String?, refreshing: Boolean,
                             onDaySelected: (LocalDate) -> Unit, onEdit: () -> Unit, onSync: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val accent = MaterialTheme.colorScheme.primary
    val selectedDayFill = if (palette.dark) {
        androidx.compose.ui.graphics.Color(0xFFFFA45B)
    } else {
        androidx.compose.ui.graphics.Color(0xFFBB4E00)
    }
    val selectedDayText = if (palette.dark) {
        androidx.compose.ui.graphics.Color(0xFF16171A)
    } else {
        androidx.compose.ui.graphics.Color.White
    }
    val daysBack = (today.toEpochDay() - day.toEpochDay()).coerceAtLeast(0)
    val weekEnd = today.minusDays((daysBack / 7) * 7)
    val scroll = rememberScrollState()
    LaunchedEffect(weekEnd, day, scroll.maxValue) {
        if (scroll.maxValue > 0) {
            val index = (6L - (weekEnd.toEpochDay() - day.toEpochDay()))
                .coerceIn(0L, 6L)
            scroll.animateScrollTo((scroll.maxValue * index / 6L).toInt())
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Text(day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)), color = palette.secondaryText,
            style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(if (day == today) R.string.tab_today else R.string.dashboard_selected_day),
                modifier = Modifier.weight(1f), color = palette.text, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
            FilledTonalIconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, stringResource(R.string.dashboard_edit_layout), tint = accent) }
            FilledTonalIconButton(onClick = onSync, enabled = !refreshing) { Icon(Icons.Rounded.Refresh, stringResource(R.string.sync_now), tint = accent) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onDaySelected(day.minusDays(7)) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, stringResource(R.string.dashboard_previous_week), tint = accent)
            }
            Text(weekEnd.minusDays(6).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)) + " – " +
                weekEnd.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)),
                modifier = Modifier.weight(1f), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            IconButton(onClick = { onDaySelected(day.plusDays(7).coerceAtMost(today)) }, enabled = daysBack >= 7) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, stringResource(R.string.dashboard_next_week), tint = accent)
            }
        }
        BoxWithConstraints(
            Modifier.fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                .background(palette.card)
                .padding(vertical = 8.dp)
        ) {
            val cell = maxOf(48.dp, maxWidth / 7)
            Row(Modifier.horizontalScroll(scroll).selectableGroup()) {
                (6 downTo 0).forEach { offset ->
                    val date = weekEnd.minusDays(offset.toLong())
                    val selected = date == day
                    val fullDate = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
                    Column(Modifier.width(cell).heightIn(min = 60.dp).selectable(selected, role = Role.RadioButton, onClick = { onDaySelected(date) })
                        .semantics { contentDescription = fullDate }, horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Text(date.format(DateTimeFormatter.ofPattern("EEEEE", locale)), color = palette.secondaryText, style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.size(36.dp).clip(CircleShape).background(if (selected) selectedDayFill else androidx.compose.ui.graphics.Color.Transparent)
                            .border(
                            1.dp,
                            if (!selected && date == today) selectedDayFill
                            else androidx.compose.ui.graphics.Color.Transparent,
                            CircleShape
                        ), contentAlignment = Alignment.Center) {
                            Text(date.dayOfMonth.toString(), color = if (selected) selectedDayText else palette.text, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (refreshing || status != null) Text(if (refreshing) stringResource(R.string.sync_status_updating) else status.orEmpty(),
            color = palette.secondaryText, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
    }
}
