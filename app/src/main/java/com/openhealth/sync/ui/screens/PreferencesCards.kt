package com.openhealth.sync

// BITLUT_HEALTH_RECOVERY_V3

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openhealth.sync.data.ExportDiagnostic
import com.openhealth.sync.data.ExportProbeStatus
import com.openhealth.sync.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

@Composable
internal fun AppearanceSettingsCard(palette: BitPalette) {
    val context = LocalContext.current
    val mode = rememberThemeMode(context)
    SoftCard(palette) {
        Text(stringResource(R.string.appearance_title), style = MaterialTheme.typography.titleMedium, color = palette.text)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.selectableGroup()) {
        ThemeMode.entries.forEach { option ->
            val label = stringResource(when (option) {
                ThemeMode.SYSTEM -> R.string.appearance_system
                ThemeMode.LIGHT -> R.string.appearance_light
                ThemeMode.DARK -> R.string.appearance_dark
            })
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .selectable(selected = mode == option, role = Role.RadioButton, onClick = { setThemeMode(context, option) }),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                RadioButton(selected = mode == option, onClick = null)
                Text(label, color = palette.text)
            }
        }
        }
    }
}

@Composable
internal fun HealthConnectDiagnosticCard(palette: BitPalette) {
    val context = LocalContext.current
    val manager = remember(context.applicationContext) { (context.applicationContext as SyncApplication).container.googleHealthManager }
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<ExportDiagnostic?>(null) }
    var running by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    SoftCard(palette) {
        Text(stringResource(R.string.export_check_title), style = MaterialTheme.typography.titleMedium, color = palette.text)
        Text(stringResource(R.string.export_check_description), color = palette.secondaryText)
        Spacer(Modifier.height(8.dp))
        SecondaryButton(stringResource(R.string.export_check_action), palette, enabled = !running, onClick = {
            scope.launch {
                running = true; failed = false; result = null
                try { result = withContext(Dispatchers.IO) { manager.exportDiagnostic() } }
                catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                catch (_: Exception) { failed = true; result = null }
                finally { running = false }
            }
        })
        if (running) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
        if (failed) Text(stringResource(R.string.export_check_error), color = MaterialTheme.colorScheme.error)
        result?.let { diagnostic ->
            if (!diagnostic.available) Text(stringResource(R.string.toast_hc_not_installed), color = palette.secondaryText)
            else {
                Text(stringResource(R.string.export_check_origin, diagnostic.origin), color = palette.text)
                if (diagnostic.selectedSource == "GOOGLE_FIT") {
                        Text(
                            stringResource(R.string.bitlut_source_read_only),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    if (diagnostic.missingWritePermissions.isNotEmpty()) {
                        Text(
                            stringResource(
                                R.string.bitlut_missing_writes,
                                diagnostic.missingWritePermissions.joinToString()
                            ),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    val exerciseProbe = diagnostic.probes.firstOrNull {
                        it.type == "ExerciseSession"
                    }

                    if (exerciseProbe?.status == ExportProbeStatus.READ &&
                        exerciseProbe.count > 0 &&
                        exerciseProbe.originMatches == exerciseProbe.count
                    ) {
                        Text(
                            stringResource(R.string.bitlut_local_workouts_present),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.heroAccent,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    if (exerciseProbe?.status == ExportProbeStatus.READ &&
                        exerciseProbe.count == 0
                    ) {
                        Text(
                            stringResource(R.string.bitlut_local_workouts_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.secondaryText,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    diagnostic.probes.forEach { probe ->
                    val title = stringResource(when (probe.type) {
                        "ExerciseSession" -> R.string.export_type_exercise
                        "Steps" -> R.string.export_type_steps
                        "Distance" -> R.string.export_type_distance
                        "ActiveCaloriesBurned" -> R.string.export_type_calories
                        "FloorsClimbed" -> R.string.export_type_floors
                        else -> R.string.export_type_elevation
                    })
                    val summary = when (probe.status) {
                        ExportProbeStatus.READ -> stringResource(if (probe.hasMore) R.string.export_probe_count_more else R.string.export_probe_count, probe.count)
                        ExportProbeStatus.NO_PERMISSION -> stringResource(R.string.export_probe_permission)
                        ExportProbeStatus.UNAVAILABLE -> stringResource(R.string.export_probe_unavailable)
                    }
                    HorizontalDivider(Modifier.padding(vertical = 6.dp), color = palette.stroke.copy(alpha = 0.5f))
                    Text(title, style = MaterialTheme.typography.titleSmall, color = palette.text)
                    Text(summary, color = palette.secondaryText)
                    if (probe.status == ExportProbeStatus.READ && probe.count > 0) {
                            Text(
                                stringResource(
                                    R.string.bitlut_recording_methods,
                                    probe.autoRecorded,
                                    probe.activelyRecorded
                                ),
                                color = palette.secondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        Text(stringResource(R.string.export_probe_metadata, probe.originMatches, probe.stableIds, probe.hasDevice), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
                    }
                }
                diagnostic.newestWorkoutEnd?.let { newest ->
                    Text(stringResource(R.string.export_check_latest, DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(newest))), color = palette.secondaryText)
                }
                if (diagnostic.interrupted) Text(stringResource(R.string.export_probe_interrupted), color = MaterialTheme.colorScheme.error)
                Text(stringResource(R.string.export_check_reader_note), color = palette.secondaryText, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = {
                    context.getSystemService(android.content.ClipboardManager::class.java)?.setPrimaryClip(
                        android.content.ClipData.newPlainText("BitLut export diagnostic", diagnostic.report()))
                }) { Text(stringResource(R.string.export_copy_report)) }
            }
        }
    }
}
