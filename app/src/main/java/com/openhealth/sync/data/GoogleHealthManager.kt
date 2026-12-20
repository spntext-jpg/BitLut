package com.openhealth.sync.data

// BITLUT_HEALTH_RECOVERY_V3

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.RemoteException
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ElevationGainedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Length
import com.openhealth.sync.config.DataSourcePrefs
import com.openhealth.sync.config.HealthDataSource
import com.openhealth.sync.config.HealthPermissionPolicy
import com.openhealth.sync.util.AppLogger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.reflect.KClass

private const val TAG = "GoogleHealthManager"
private const val WRITE_BATCH_SIZE = 100

internal class HealthConnectTransportException(operation: String, cause: Exception) :
    Exception("Health Connect transport failure during $operation: ${cause.message}", cause)
private const val DASHBOARD_HISTORY_DAYS = 30
private const val WORKOUT_DISTANCE_QUERY_PADDING_SECONDS = 2L * 60L * 60L
private const val MAX_WORKOUT_DISTANCE_SOURCE_RECORD_MS = 3L * 60L * 60L * 1000L
private const val MIN_RECOVERED_WORKOUT_DISTANCE_METERS = 25.0
private const val READ_PAGE_SIZE = 1000
/** Share of the shorter session two different origins must overlap to count as one workout. */
private const val CROSS_ORIGIN_DUPLICATE_OVERLAP = 0.8
/** Sprint 2026-07-08: single quick retry delay for a transient permission-
 *  check failure -- see [GoogleHealthManager.grantedPermissionsOrEmpty]. */
private const val TRANSIENT_PERMISSION_RETRY_DELAY_MS = 400L
/** Sprint 2026-07-10: how long a permission-check result is trusted before
 *  a fresh one is required -- see [GoogleHealthManager.grantedPermissionsOrEmpty]. */
private const val PERMISSION_CACHE_TTL_MS = 30_000L
private val SYNTHETIC_WORKOUT_TITLE = Regex("^sporthealth\\d+$", RegexOption.IGNORE_CASE)

private val HC_PACKAGES = listOf(
    "com.google.android.apps.healthdata",
    "com.google.android.health.connect"
)

enum class HealthConnectStatus {
    AVAILABLE,
    NOT_INSTALLED,
    NEEDS_UPDATE,
    NOT_SUPPORTED
}

data class StepData(
    val startTimeMs: Long,
    val endTimeMs: Long,
    val count: Long,
    val sourceId: String? = null
)
data class DistanceData(val startTimeMs: Long, val endTimeMs: Long, val meters: Double)
data class FloorsData(val startTimeMs: Long, val endTimeMs: Long, val floors: Double)
data class ElevationData(val startTimeMs: Long, val endTimeMs: Long, val meters: Double)
data class ActiveCaloriesData(val startTimeMs: Long, val endTimeMs: Long, val kilocalories: Double)

data class ActivitySessionData(
    val startTimeMs: Long,
    val endTimeMs: Long,
    val title: String = "Huawei activity",
    val exerciseType: Int = ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT,
    val distanceMeters: Double? = null,
    val activeCaloriesKcal: Double? = null,
    val totalCaloriesKcal: Double? = null,
    val elevationMeters: Double? = null,
    val steps: Long? = null
)

/** One row of the CSV export (sprint 2026-07-14): a single calendar day's
 *  activity totals, read the same raw-records-and-sum way as "today" on the
 *  dashboard (see the comment on readDashboardSnapshot for why -- aggregate()
 *  is not used here either, for the same staleness reason). */
data class DailyTotal(
    val date: LocalDate,
    val steps: Long,
    val distanceMeters: Double,
    val caloriesKcal: Double
)

/**
 * One calendar day's activity totals used by the dashboard insights cards.
 * The same activity-only records BitLut already reads are regrouped locally;
 * no new Huawei or Health Connect permission is required.
 */
data class DailyActivitySummary(
    val date: LocalDate,
    val steps: Long = 0L,
    val distanceMeters: Double = 0.0,
    val caloriesKcal: Double = 0.0,
    val elevationMeters: Double = 0.0,
    val floors: Double = 0.0,
    val workoutMinutes: Long = 0L,
    val workoutCount: Int = 0,
    val longestWorkoutMinutes: Long = 0L
)

data class GoogleDashboardSnapshot(
    val stepsToday: Long,
    val distanceMeters: Double,
    val caloriesKcal: Double,
    val workoutMinutesToday: Long,
    val activeHoursToday: Int,
    val recentWorkouts: List<ActivitySessionData>,
    val dailyActivity: List<DailyActivitySummary> = emptyList()
)

class GoogleHealthManager(
    private val context: Context,
    private val dataSourcePrefs: DataSourcePrefs = DataSourcePrefs(context),
    private val workoutFilterPrefs: com.openhealth.sync.config.WorkoutFilterPrefs = com.openhealth.sync.config.WorkoutFilterPrefs(context)
) : HealthConnectManager {

    private val metricVersionPrefs = context.getSharedPreferences("bitlut_metric_versions_v2", Context.MODE_PRIVATE)

    private fun metricVersion(type: String, start: Long, end: Long, value: String): Long {
        val key = "$type:$start:$end"
        val stored = metricVersionPrefs.getString(key, null)
        val next = com.openhealth.sync.util.StableRecordVersion.resolve(stored, value, System.currentTimeMillis())
        if (next != stored) metricVersionPrefs.edit().putString(key, next).apply()
        return next.substringBefore('|').toLong()
    }

    // BITLUT_WORKOUT_INTEROP_V1
    // ExerciseSessionRecord intentionally does not carry distance/calorie/step
    // summary fields. Keep Huawei's authoritative ActivityRecord summary as a
    // small local sidecar keyed by the session interval so BitLut's dashboard
    // does not lose exact workout totals after reading the session back from
    // Health Connect. This cache is used only when Huawei/BitLut is the selected
    // source; Google Fit sessions continue to resolve from Health Connect.
    private val workoutSummaryPrefs = context.getSharedPreferences(
        "bitlut_workout_summary_v1",
        Context.MODE_PRIVATE
    )

    // Daily Huawei totals use one stable clientRecordId per calendar date.
    // Persist the source value -> monotonically increasing Health Connect
    // version mapping so an unchanged historical day stays a true no-op for
    // downstream Changes consumers instead of becoming a fresh upsertion on
    // every 30-minute sync.
    private val dailyStepVersionPrefs = context.getSharedPreferences(
        "bitlut_daily_step_version_v1",
        Context.MODE_PRIVATE
    )

    private fun selectedDataOrigins(): Set<DataOrigin> = setOf(
        DataOrigin(dataSourcePrefs.selectedOriginPackage(context.packageName))
    )

    /**
     * Origins allowed to own workout sessions. Same as [selectedDataOrigins] for
     * Huawei/BitLut; for Google it also includes the Google Health app. Used for
     * session reads and per-session aggregates only -- daily totals keep the
     * single selected origin so two apps are never summed twice.
     */
    private fun selectedWorkoutDataOrigins(): Set<DataOrigin> =
        dataSourcePrefs.selectedWorkoutOriginPackages(context.packageName)
            .map { DataOrigin(it) }
            .toSet()

    /**
     * Fit and Google Health can each record or mirror the same workout. Records
     * arrive newest-first; a record is dropped when a record from a *different*
     * origin that was already kept overlaps at least
     * [CROSS_ORIGIN_DUPLICATE_OVERLAP] of the shorter session. Same-origin
     * sessions are never touched, so single-origin (Huawei/BitLut) reads are
     * unchanged.
     */
    private fun dropCrossOriginDuplicateSessions(records: List<ExerciseSessionRecord>): List<ExerciseSessionRecord> {
        if (records.size < 2) return records
        if (records.map { it.metadata.dataOrigin.packageName }.distinct().size < 2) return records

        val kept = ArrayList<ExerciseSessionRecord>(records.size)
        for (candidate in records) {
            val candidateOrigin = candidate.metadata.dataOrigin.packageName
            val candidateStart = candidate.startTime.toEpochMilli()
            val candidateEnd = candidate.endTime.toEpochMilli()
            val duplicate = kept.any { other ->
                if (other.metadata.dataOrigin.packageName == candidateOrigin) return@any false
                val otherStart = other.startTime.toEpochMilli()
                val otherEnd = other.endTime.toEpochMilli()
                val overlap = minOf(candidateEnd, otherEnd) - maxOf(candidateStart, otherStart)
                val shorter = minOf(candidateEnd - candidateStart, otherEnd - otherStart)
                shorter > 0L && overlap.toDouble() / shorter.toDouble() >= CROSS_ORIGIN_DUPLICATE_OVERLAP
            }
            if (!duplicate) kept += candidate
        }
        return kept
    }

    private val workoutOriginDiagnosticLogged = AtomicBoolean(false)

    /**
     * Evidence for the next session if the Google source still shows no workouts:
     * logs, once per process, which data origins actually own exercise sessions
     * in Health Connect. Uses the already-granted ExerciseSession read permission
     * (no new permission or category) and a single bounded read.
     */
    private suspend fun logWorkoutOriginDiagnosticOnce(client: HealthConnectClient) {
        if (isHuaweiBridgeSourceSelected()) return
        if (!workoutOriginDiagnosticLogged.compareAndSet(false, true)) return
        try {
            val start = LocalDate.now().minusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant()
            val origins = client.readRecords(
                ReadRecordsRequest(
                    recordType = ExerciseSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, Instant.now()),
                    ascendingOrder = false,
                    pageSize = 100
                )
            ).records.groupingBy { it.metadata.dataOrigin.packageName }.eachCount()
            AppLogger.i(
                TAG,
                "Google source found no workouts for ${selectedWorkoutDataOrigins().map { it.packageName }}; " +
                    "exercise-session origins present in Health Connect (30d): $origins"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.w(TAG, "Workout origin diagnostic failed: ${e.message}")
        }
    }

    private fun isHuaweiBridgeSourceSelected(): Boolean =
        dataSourcePrefs.selectedOriginPackage(context.packageName) == context.packageName

    /**
     * Self-healing replacement for the previous `by lazy { ... }` client cache.
     *
     * The previous implementation cached a `null` result forever the moment
     * `HealthConnectClient.getOrCreate()` failed once -- a single transient
     * failure (Health Connect provider not yet warmed up right after device
     * boot, OEM process death, etc.) would permanently disable Google Health
     * for the rest of the app process's lifetime, with no way to recover
     * short of force-stopping the app. That is the opposite of self-healing.
     *
     * This cache instead retries client creation on every access where the
     * cached value is null, so a later attempt (e.g. the next periodic sync,
     * 30 minutes later) gets a fresh chance once the underlying dependency
     * has recovered. A successful client is still cached and reused (no
     * repeated work on the hot path); only the failure case retries.
     *
     * [clientLock] serializes concurrent creation attempts (manual sync and
     * periodic sync can race) so we don't call `getOrCreate()` twice
     * concurrently from two coroutines.
     */
    private val cachedClient = AtomicReference<HealthConnectClient?>(null)
    private val clientLock = Mutex()

    /**
     * Sprint (2026-07-10): coalesce concurrent permission checks. Multiple
     * near-simultaneous callers (dashboard load, the resume-triggered
     * auto-sync preflight, a manual sync button's own preflight, and
     * SyncWorker's independent preflight inside the job it enqueues) used to
     * each hit the Health Connect provider separately. Under that load, a
     * transient IPC hiccup became more likely to happen twice in a row
     * (exhausting the previous single-retry safety net) -- exactly what
     * flashed "Connect Health Connect" over data that was actually fine, and
     * it got more frequent, not less, once sync-on-resume made these bursts
     * happen on every return to the app and every manual sync tap. A short
     * cache behind a mutex means a whole burst of calls within the TTL
     * shares one real result instead of each hitting the provider.
     */
    private val permissionCheckMutex = Mutex()
    private val snapshotWriteMutex = Mutex()
    private val cachedPermissions = AtomicReference<Pair<Set<String>, Long>?>(null)

    val healthConnectClient: HealthConnectClient?
        get() = cachedClient.get()

    /** Suspend-safe accessor that retries creation if the cache is currently empty. */
    private suspend fun resolveClient(): HealthConnectClient? {
        cachedClient.get()?.let { return it }

        return clientLock.withLock {
            // Re-check after acquiring the lock: another coroutine may have
            // already resolved the client while we were waiting.
            cachedClient.get()?.let { return@withLock it }

            if (HealthConnectSdkAvailability.read(context) != HealthConnectSdkAvailability.AVAILABLE) {
                AppLogger.w(TAG, "Health Connect SDK is not available")
                return@withLock null
            }

            try {
                val client = HealthConnectClient.getOrCreate(context)
                cachedClient.set(client)
                AppLogger.i(TAG, "HealthConnectClient created OK")
                client
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e(TAG, "getOrCreate failed; will retry on next access: ${e.message}", e)
                null
            }
        }
    }

    override fun invalidateClientCache() {
        val hadClient = cachedClient.getAndSet(null) != null
        cachedPermissions.set(null)
        if (hadClient) {
            AppLogger.w(TAG, "Health Connect client cache invalidated; will recreate on next access")
        }
    }

    override val permissions: Set<String>
        get() {
            val client = healthConnectClient ?: runCatching {
                HealthConnectClient.getOrCreate(context)
            }.getOrNull()
            val available = client != null && runCatching {
                HealthConnectSdkAvailability.supportsBackgroundRead(client)
            }.getOrDefault(false)
            return HealthPermissionPolicy.requestPermissions + if (available) setOf(
                androidx.health.connect.client.permission.HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND
            ) else emptySet()
        }

    override suspend fun canReadInBackground(): Boolean =
        androidx.health.connect.client.permission.HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND in grantedPermissionsOrEmpty()

    override suspend fun exportDiagnostic(): ExportDiagnostic {
        val client = resolveClient() ?: return ExportDiagnostic(available = false)
        // Fresh permission snapshot for explicit diagnostics, not the normal cached view.
        val granted = client.permissionController.getGrantedPermissions()
        cachedPermissions.set(granted to android.os.SystemClock.elapsedRealtime())
        val end = Instant.now()
        val start = end.minusSeconds(7 * 86400L)
        val origin = context.packageName
        val probes = mutableListOf<ExportRecordProbe>()
        var interrupted = false
        var newestWorkout: Long? = null
        suspend fun <T : Record> checkType(label: String, type: KClass<T>) {
            val permission = androidx.health.connect.client.permission.HealthPermission.getReadPermission(type)
            if (permission !in granted) {
                probes += ExportRecordProbe(label, ExportProbeStatus.NO_PERMISSION)
                return
            }
            if (interrupted) {
                probes += ExportRecordProbe(label, ExportProbeStatus.UNAVAILABLE)
                return
            }
            try {
                val response = client.readRecords(ReadRecordsRequest(
                    recordType = type, timeRangeFilter = TimeRangeFilter.between(start, end),
                    dataOriginFilter = setOf(DataOrigin(origin)), ascendingOrder = false, pageSize = 100
                ))
                val metadata = response.records.map { it.metadata }
                if (type == ExerciseSessionRecord::class) newestWorkout = response.records.filterIsInstance<ExerciseSessionRecord>().maxOfOrNull { it.endTime.toEpochMilli() }
                probes += ExportRecordProbe(label, ExportProbeStatus.READ, metadata.size,
                    !response.pageToken.isNullOrEmpty(),
                    metadata.count { !it.clientRecordId.isNullOrBlank() && it.clientRecordVersion > 0 },
                    metadata.count { it.recordingMethod == Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED },
                    metadata.count { it.recordingMethod == Metadata.RECORDING_METHOD_ACTIVELY_RECORDED },
                    metadata.count { it.device != null }, metadata.count { it.dataOrigin.packageName == origin })
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                probes += ExportRecordProbe(label, ExportProbeStatus.UNAVAILABLE)
                // Never storm a provider after quota/binder failure or a stale permission result.
                interrupted = true
                invalidateClientCache()
                AppLogger.w(TAG, "Export diagnostic interrupted: ${error.javaClass.simpleName}")
            }
        }
        checkType("ExerciseSession", ExerciseSessionRecord::class)
        checkType("Steps", StepsRecord::class)
        checkType("Distance", DistanceRecord::class)
        checkType("ActiveCaloriesBurned", ActiveCaloriesBurnedRecord::class)
        checkType("FloorsClimbed", FloorsClimbedRecord::class)
        checkType("ElevationGained", ElevationGainedRecord::class)
        val backgroundRead = if (interrupted) false else try {
            androidx.health.connect.client.permission.HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND in granted
        }
        catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { false }
        return ExportDiagnostic(true, origin, start.toEpochMilli(), end.toEpochMilli(), probes,
            installedSignerFingerprints(), backgroundRead, newestWorkout, interrupted,
            missingWritePermissions = (HealthPermissionPolicy.importWritePermissions - granted)
                .map { it.substringAfterLast('.') }.sorted(),
            selectedSource = dataSourcePrefs.selected().name
        )
    }

    /** APK identity, not a health-record signature or proof of sensor authenticity. */
    @Suppress("DEPRECATION")
    private fun installedSignerFingerprints(): List<String> = try {
        val manager = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            manager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners.orEmpty()
        } else {
            manager.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures.orEmpty()
        }
        signatures.map { signature ->
            java.security.MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
                .joinToString(":") { byte -> "%02X".format(Locale.ROOT, byte.toInt() and 0xff) }
        }.sorted()
    } catch (_: Exception) { emptyList() }

    override fun requiredPermissions(): Set<String> = HealthPermissionPolicy.syncPermissions

    override fun getStatus(): HealthConnectStatus {
        val sdkStatus = HealthConnectSdkAvailability.read(context)
        val installedPackage = findInstalledHcPackage()

        AppLogger.i(
            TAG,
            "getSdkStatus()=$sdkStatus installedPackage=${installedPackage ?: "none"} API=${Build.VERSION.SDK_INT} device=${Build.MODEL}"
        )

        return when (sdkStatus) {
            HealthConnectSdkAvailability.AVAILABLE -> HealthConnectStatus.AVAILABLE
            HealthConnectSdkAvailability.UPDATE_REQUIRED -> HealthConnectStatus.NEEDS_UPDATE
            HealthConnectSdkAvailability.UNAVAILABLE ->
                if (installedPackage != null) HealthConnectStatus.NEEDS_UPDATE else HealthConnectStatus.NOT_INSTALLED
        }
    }

    fun findInstalledHcPackage(): String? {
        for (packageName in HC_PACKAGES) {
            try {
                context.packageManager.getPackageInfo(packageName, 0)
                AppLogger.d(TAG, "Found Health Connect package: $packageName")
                return packageName
            } catch (_: PackageManager.NameNotFoundException) {
                AppLogger.d(TAG, "Health Connect package not found: $packageName")
            }
        }
        return null
    }

    /**
     * Sprint 2026-08-27: opens Health Connect's own settings screen, from
     * which the user can reach "Manage data > Data sources and priority".
     * This is distinct from BitLut's runtime read/write permission grant.
     * Health Connect lets the user order Activity data sources; aggregate
     * reads de-duplicate overlapping Activity data using that priority. A
     * downstream app that relies on aggregate totals can therefore prefer
     * another source even while BitLut's raw records are present. This screen
     * is the supported place to inspect that user-controlled priority.
     *
     * `ACTION_HEALTH_CONNECT_SETTINGS` (declared as
     * `androidx.health.ACTION_HEALTH_CONNECT_SETTINGS` in the manifest's
     * `<queries>` block already, for this exact purpose) opens Health
     * Connect's general settings screen; Health Connect does not currently
     * expose a stable, documented deep link straight into the data-sources
     * sub-screen, so this is the closest available entry point. The caller
     * (MainActivity) is responsible for wrapping startActivity in a
     * try/catch, matching the existing pattern for the Huawei authorization
     * intent below.
     */
    fun healthConnectSettingsIntent(): android.content.Intent =
        android.content.Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)

    private suspend fun grantedPermissionsOrEmpty(): Set<String> {
        val stalePermissions = cachedPermissions.get()?.first
        cachedPermissions.get()?.let { (granted, atMs) ->
            if (android.os.SystemClock.elapsedRealtime() - atMs in 0L until PERMISSION_CACHE_TTL_MS) return granted
        }
        return permissionCheckMutex.withLock {
            // Re-check after acquiring the lock: another caller may have just
            // refreshed this while we were waiting our turn -- most calls in
            // a burst will hit this and never touch the provider at all.
            cachedPermissions.get()?.let { (granted, atMs) ->
                if (android.os.SystemClock.elapsedRealtime() - atMs in 0L until PERMISSION_CACHE_TTL_MS) return@withLock granted
            }

            val client = resolveClient() ?: return@withLock emptySet()
            var cachePermissionSnapshot = true
            val granted = try {
                client.permissionController.getGrantedPermissions()
            } catch (e: CancellationException) {
                throw e
            } catch (e: SecurityException) {
                // A SecurityException here can mean the cached client reference is
                // stale (e.g. Health Connect was reinstalled/updated under us).
                // Invalidate so the next call gets a fresh client instead of
                // repeating the same failure forever.
                AppLogger.e(TAG, "Permission snapshot denied; invalidating client cache: ${e.message}", e)
                invalidateClientCache()
                cachePermissionSnapshot = false
                emptySet()
            } catch (e: Exception) {
                // Sprint 2026-07-08: a single transient IPC hiccup here must not
                // be conflated with "permissions really are missing". One quick
                // retry absorbs the common transient case; only a second
                // consecutive failure is treated as a real denial.
                AppLogger.w(TAG, "Permission snapshot failed once, retrying: ${e.message}")
                try {
                    delay(TRANSIENT_PERMISSION_RETRY_DELAY_MS)
                    client.permissionController.getGrantedPermissions()
                } catch (e2: CancellationException) {
                    throw e2
                } catch (e2: SecurityException) {
                    AppLogger.e(TAG, "Permission snapshot retry denied; invalidating client cache: ${e2.message}", e2)
                    invalidateClientCache()
                    cachePermissionSnapshot = false
                    emptySet()
                } catch (e2: Exception) {
                    if (stalePermissions != null) {
                        AppLogger.w(
                            TAG,
                            "Permission snapshot temporarily unavailable; preserving last-known permissions instead of treating a rate limit as denial: ${e2.message}"
                        )
                        cachePermissionSnapshot = false
                        stalePermissions
                    } else {
                        AppLogger.e(TAG, "Permission snapshot failed with no last-known state: ${e2.message}", e2)
                        throw e2
                    }
                }
            }
            if (cachePermissionSnapshot) {
                cachedPermissions.set(granted to android.os.SystemClock.elapsedRealtime())
            }
            granted
        }
    }

    private fun currentSyncPermissions(): Set<String> = when (dataSourcePrefs.selected()) {
        HealthDataSource.HUAWEI_HEALTH -> HealthPermissionPolicy.importWritePermissions
        HealthDataSource.GOOGLE_FIT -> HealthPermissionPolicy.dashboardReadPermissions
    }

    private suspend fun missingPermissions(required: Set<String>, label: String): Set<String> {
        return try {
            required - grantedPermissionsOrEmpty()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "$label permission check failed: ${e.message}", e)
            required
        }
    }

    private suspend fun hasPermissions(required: Set<String>, label: String): Boolean {
        return try {
            val granted = grantedPermissionsOrEmpty()
            AppLogger.d(TAG, "Granted Health Connect permissions for $label: $granted")
            granted.containsAll(required)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "$label permission check failed: ${e.message}", e)
            false
        }
    }

    override suspend fun missingRequiredPermissions(): Set<String> =
        missingPermissions(requiredPermissions(), "full connection")

    override suspend fun hasAllPermissions(): Boolean =
        hasPermissions(requiredPermissions(), "full connection")

    override suspend fun missingSyncPermissions(): Set<String> {
        val required = currentSyncPermissions()
        val missing = missingPermissions(required, "selected-source sync")
        if (!isHuaweiBridgeSourceSelected()) return missing

        // A missing optional category must not prevent other authorized writes.
        return if (missing.size == required.size) missing else emptySet()
    }

    override suspend fun hasSyncPermissions(): Boolean =
        missingSyncPermissions().isEmpty()

    override suspend fun hasDashboardReadPermissions(): Boolean =
        hasPermissions(HealthPermissionPolicy.dashboardReadPermissions, "dashboard read")

    /**
     * Writes every category in [snapshot] independently and reports which
     * categories succeeded vs failed, instead of collapsing the whole write
     * into a single Boolean. This lets the caller (SyncWorker) advance the
     * sync cursor for categories that wrote successfully even if one
     * category -- e.g. floors, which several Huawei device/firmware
     * combinations don't expose at all -- keeps failing. Without this, a
     * single permanently-failing category would block the cursor for every
     * other category forever, retry after retry.
     */
    override suspend fun writeSnapshot(snapshot: HuaweiHealthSnapshot): WriteSnapshotResult =
        snapshotWriteMutex.withLock {
            writeAuthorizedSnapshot(snapshot)
        }

    private suspend fun writeAuthorizedSnapshot(
        snapshot: HuaweiHealthSnapshot
    ): WriteSnapshotResult {
        val client = resolveClient()
            ?: throw HealthConnectTransportException(
                "resolve writer",
                java.io.IOException("Health Connect unavailable")
            )

        val granted = try {
            client.permissionController.getGrantedPermissions().also {
                cachedPermissions.set(it to android.os.SystemClock.elapsedRealtime())
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (denied: SecurityException) {
            invalidateClientCache()
            throw denied
        } catch (error: Exception) {
            invalidateClientCache()
            throw HealthConnectTransportException("write preflight", error)
        }

        fun allowed(type: KClass<out Record>): Boolean =
            androidx.health.connect.client.permission.HealthPermission
                .getWritePermission(type) in granted

        val succeeded = linkedSetOf<String>()
        val failed = linkedSetOf<String>()
        val denied = linkedSetOf<String>()

        suspend fun writeCategory(
            name: String,
            hasRecords: Boolean,
            permitted: Boolean,
            write: suspend () -> Boolean
        ) {
            if (!hasRecords) return

            if (!permitted) {
                denied += name
                AppLogger.w(TAG, "Write permission missing: $name")
                return
            }

            try {
                if (write()) succeeded += name else failed += name
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (transport: HealthConnectTransportException) {
                throw transport
            } catch (security: SecurityException) {
                invalidateClientCache()
                throw security
            } catch (error: IllegalArgumentException) {
                failed += name
                AppLogger.w(TAG, "Invalid source data in category: $name")
            }
        }

        val canSteps = allowed(StepsRecord::class)
        val canDistance = allowed(DistanceRecord::class)
        val canCalories = allowed(ActiveCaloriesBurnedRecord::class)
        val sessions = workoutFilterPrefs.apply(snapshot.activities)

        writeCategory(
            "steps", snapshot.steps.isNotEmpty(), canSteps
        ) {
            writeStepsBatch(snapshot.steps)
        }

        writeCategory(
            "distance", snapshot.distances.isNotEmpty(), canDistance
        ) {
            writeDistanceBatch(snapshot.distances)
        }

        writeCategory(
            "floors", snapshot.floors.isNotEmpty(), allowed(FloorsClimbedRecord::class)
        ) {
            writeFloorsBatch(snapshot.floors)
        }

        writeCategory(
            "elevation", snapshot.elevations.isNotEmpty(), allowed(ElevationGainedRecord::class)
        ) {
            writeElevationBatch(snapshot.elevations)
        }

        writeCategory(
            "activeCalories", snapshot.activeCalories.isNotEmpty(), canCalories
        ) {
            writeActiveCaloriesBatch(snapshot.activeCalories)
        }

        writeCategory(
            "activitySessions", sessions.isNotEmpty(), allowed(ExerciseSessionRecord::class)
        ) {
            writeActivitySessionsBatch(
                records = sessions,
                canWriteSteps = canSteps,
                canWriteDistance = canDistance,
                canWriteActiveCalories = canCalories
            )
        }

        if (!canSteps && sessions.any {
                (it.steps ?: 0L) > 0L &&
                    SessionSubMetric.STEPS in sessionSubMetricsFor(it.exerciseType)
            }) denied += "steps"

        if (!canDistance && sessions.any {
                BridgeDataRules.validMetric(it.distanceMeters) &&
                    SessionSubMetric.DISTANCE in sessionSubMetricsFor(it.exerciseType)
            }) denied += "distance"

        if (!canCalories && sessions.any {
                BridgeDataRules.validMetric(it.activeCaloriesKcal)
            }) denied += "activeCalories"

        AppLogger.i(
            TAG,
            "Health Connect write results: successful=${succeeded.joinToString()}, " +
                "failed=${failed.joinToString()}, denied=${denied.joinToString()}"
        )

        return WriteSnapshotResult(
            succeededCategories = succeeded,
            failedCategories = failed + denied,
            deniedCategories = denied
        )
    }

    private fun dailyStepRecordVersion(record: StepData): Long {
        val sourceId = requireNotNull(record.sourceId) { "daily step version requires sourceId" }
        val safeSourceId = sourceId
            .replace(Regex("[^A-Za-z0-9_-]"), "_")
            .take(64)
        val key = "record_version:$safeSourceId"
        // endTimeMs for today's running daily total naturally advances on
        // every sync even when Huawei's authoritative count did not change.
        // Excluding it keeps an unchanged count invisible to downstream
        // Changes consumers. startTimeMs remains part of the fingerprint so a
        // timezone/day-boundary correction still produces a real update.
        val fingerprint = "${record.startTimeMs}|${record.count}"
        val stored = dailyStepVersionPrefs.getString(key, null)
        val separator = stored?.indexOf('|') ?: -1
        val previousVersion = if (separator > 0) stored?.substring(0, separator)?.toLongOrNull() else null
        val previousFingerprint = if (separator > 0) stored?.substring(separator + 1) else null

        if (previousVersion != null && previousFingerprint == fingerprint) {
            return previousVersion
        }

        val version = maxOf(System.currentTimeMillis(), (previousVersion ?: 0L) + 1L)
        dailyStepVersionPrefs.edit().putString(key, "$version|$fingerprint").apply()
        return version
    }

    suspend fun writeStepsBatch(records: List<StepData>): Boolean {
        val validSourceRecords = records
            .filter {
                it.count in 1L..1_000_000L &&
                    BridgeDataRules.validInterval(it.startTimeMs, it.endTimeMs)
            }
            .distinctBy {
                if (it.sourceId != null) "daily:${it.sourceId}"
                else "raw:${it.startTimeMs}:${it.endTimeMs}"
            }
        val valid = validSourceRecords.map {
            val start = Instant.ofEpochMilli(it.startTimeMs)
            val end = Instant.ofEpochMilli(it.endTimeMs)
            val version = if (it.sourceId != null) dailyStepRecordVersion(it) else
                metricVersion("steps", it.startTimeMs, it.endTimeMs, it.count.toString())
            StepsRecord(
                count = it.count,
                startTime = start,
                endTime = end,
                startZoneOffset = offset(start),
                endZoneOffset = offset(end),
                metadata = if (it.sourceId != null) {
                    bitlutDailyStepMetadata(it.sourceId, version)
                } else {
                    bitlutMetadata("steps", start.toEpochMilli(), end.toEpochMilli(), version = version)
                }
            )
        }

        if (valid.isEmpty()) {
            AppLogger.i(TAG, "No steps records to write")
            return true
        }

        // Do not range-delete BitLut Steps before this upsert. Once workout-
        // scoped StepsRecord values were added on 2026-08-30, the old 7-day
        // reconciliation deleted those valid workout records every 30 minutes
        // and writeActivitySessionsBatch recreated them immediately afterward.
        // That generated a deletion + upsertion stream for downstream Changes
        // consumers even when Huawei data was unchanged. Stable client IDs and
        // versions are sufficient for authoritative daily totals now.
        val success = replaceRecords("steps", valid, StepsRecord::class)
        if (success && validSourceRecords.all { it.sourceId != null }) {
            AppLogger.i(
                TAG,
                "Upserted Huawei daily steps without range delete: days=${valid.size} today=${valid.last().count}"
            )
        }
        return success
    }

    /**
     * Shared filter -> map -> replaceRecords shape used by the four simple
     * continuous-metric writers below (distance/floors/elevation/active
     * calories). Each of those record types differs only in which field
     * counts as "present" (a positive value) and how to construct its own
     * Health Connect record; both are supplied by the caller so this stays
     * a plain helper rather than a new abstraction layer (2026-09 DRY pass
     * -- the four call sites were previously hand-duplicated).
     */
    private suspend fun <T> writeContinuousMetricBatch(
        label: String,
        records: List<T>,
        recordType: KClass<out Record>,
        hasValue: (T) -> Boolean,
        startTimeMs: (T) -> Long,
        endTimeMs: (T) -> Long,
        toRecord: (T, Instant, Instant) -> Record
    ): Boolean {
        val valid = records
            .filter { hasValue(it) && BridgeDataRules.validInterval(startTimeMs(it), endTimeMs(it)) }
            .distinctBy { startTimeMs(it) to endTimeMs(it) }
            .map {
                val start = Instant.ofEpochMilli(startTimeMs(it))
                val end = Instant.ofEpochMilli(endTimeMs(it))
                toRecord(it, start, end)
            }

        return replaceRecords(label, valid, recordType)
    }

    private suspend fun writeDistanceBatch(records: List<DistanceData>): Boolean =
        writeContinuousMetricBatch(
            label = "distance",
            records = records,
            recordType = DistanceRecord::class,
            hasValue = { it.meters.isFinite() && it.meters > 0.0 },
            startTimeMs = { it.startTimeMs },
            endTimeMs = { it.endTimeMs },
            toRecord = { data, start, end ->
                DistanceRecord(
                    distance = Length.meters(data.meters),
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    metadata = bitlutMetadata(
                        "distance", start.toEpochMilli(), end.toEpochMilli(),
                        version = metricVersion("distance", data.startTimeMs, data.endTimeMs, data.meters.toString())
                    )
                )
            }
        )

    private suspend fun writeFloorsBatch(records: List<FloorsData>): Boolean =
        writeContinuousMetricBatch(
            label = "floors",
            records = records,
            recordType = FloorsClimbedRecord::class,
            hasValue = { it.floors.isFinite() && it.floors > 0.0 },
            startTimeMs = { it.startTimeMs },
            endTimeMs = { it.endTimeMs },
            toRecord = { data, start, end ->
                FloorsClimbedRecord(
                    floors = data.floors,
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    metadata = bitlutMetadata(
                        "floors", start.toEpochMilli(), end.toEpochMilli(),
                        version = metricVersion("floors", data.startTimeMs, data.endTimeMs, data.floors.toString())
                    )
                )
            }
        )

    private suspend fun writeElevationBatch(records: List<ElevationData>): Boolean =
        writeContinuousMetricBatch(
            label = "elevation",
            records = records,
            recordType = ElevationGainedRecord::class,
            hasValue = { it.meters.isFinite() && it.meters > 0.0 },
            startTimeMs = { it.startTimeMs },
            endTimeMs = { it.endTimeMs },
            toRecord = { data, start, end ->
                ElevationGainedRecord(
                    elevation = Length.meters(data.meters),
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    metadata = bitlutMetadata(
                        "elevation", start.toEpochMilli(), end.toEpochMilli(),
                        version = metricVersion("elevation", data.startTimeMs, data.endTimeMs, data.meters.toString())
                    )
                )
            }
        )

    private suspend fun writeActiveCaloriesBatch(records: List<ActiveCaloriesData>): Boolean =
        writeContinuousMetricBatch(
            label = "activeCalories",
            records = records,
            recordType = ActiveCaloriesBurnedRecord::class,
            hasValue = { it.kilocalories.isFinite() && it.kilocalories > 0.0 },
            startTimeMs = { it.startTimeMs },
            endTimeMs = { it.endTimeMs },
            toRecord = { data, start, end ->
                ActiveCaloriesBurnedRecord(
                    energy = Energy.kilocalories(data.kilocalories),
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    metadata = bitlutMetadata(
                        "active_calories", start.toEpochMilli(), end.toEpochMilli(),
                        version = metricVersion("active_calories", data.startTimeMs, data.endTimeMs, data.kilocalories.toString())
                    )
                )
            }
        )

    private data class StoredWorkoutSummary(
        val distanceMeters: Double?,
        val totalCaloriesKcal: Double?,
        val elevationMeters: Double?,
        val steps: Long?
    )

    private fun workoutSummaryKey(startTimeMs: Long, endTimeMs: Long): String =
        "$startTimeMs:$endTimeMs"

    private fun persistWorkoutSummary(session: ActivitySessionData) {
        if (session.distanceMeters == null &&
            session.totalCaloriesKcal == null &&
            session.elevationMeters == null &&
            session.steps == null
        ) return

        val encoded = listOf(
            session.distanceMeters?.toString() ?: "x",
            session.totalCaloriesKcal?.toString() ?: "x",
            session.elevationMeters?.toString() ?: "x",
            session.steps?.toString() ?: "x"
        ).joinToString("|")

        workoutSummaryPrefs.edit()
            .putString(workoutSummaryKey(session.startTimeMs, session.endTimeMs), encoded)
            .apply()
    }

    private fun storedWorkoutSummary(startTimeMs: Long, endTimeMs: Long): StoredWorkoutSummary? {
        val raw = workoutSummaryPrefs.getString(workoutSummaryKey(startTimeMs, endTimeMs), null)
            ?: return null
        val parts = raw.split('|')
        if (parts.size != 4) return null
        return StoredWorkoutSummary(
            distanceMeters = parts[0].takeUnless { it == "x" }?.toDoubleOrNull(),
            totalCaloriesKcal = parts[1].takeUnless { it == "x" }?.toDoubleOrNull(),
            elevationMeters = parts[2].takeUnless { it == "x" }?.toDoubleOrNull(),
            steps = parts[3].takeUnless { it == "x" }?.toLongOrNull()
        )
    }

    private fun workoutFingerprint(session: ActivitySessionData): String {
        val source = listOf(
            session.exerciseType.toString(),
            session.title.trim(),
            session.distanceMeters?.toString() ?: "x",
            session.steps?.toString() ?: "x",
            // Active calories are still a real, optional record in the
            // workout bundle if Huawei starts providing them. Total calories
            // and elevation are dashboard-only since 2026-09-10, so they must
            // not churn Health Connect clientRecordVersion when the records
            // actually written to Health Connect are unchanged.
            session.activeCaloriesKcal?.toString() ?: "x"
        ).joinToString("|")
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(source.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    private fun workoutVersionKey(startTimeMs: Long, endTimeMs: Long): String =
        "record_version:$startTimeMs:$endTimeMs"

    /**
     * Keeps clientRecordVersion stable while the source workout is unchanged.
     * A new version is generated only when Huawei changes the workout summary.
     * This avoids making downstream readers re-process every old workout on
     * every background sync while still allowing real corrections to upsert.
     */
    private fun workoutRecordVersion(session: ActivitySessionData): Long {
        val key = workoutVersionKey(session.startTimeMs, session.endTimeMs)
        val fingerprint = "v3:" + workoutFingerprint(session)
        val stored = workoutSummaryPrefs.getString(key, null)
        val separator = stored?.indexOf('|') ?: -1
        val previousVersion = if (separator > 0) stored?.substring(0, separator)?.toLongOrNull() else null
        val previousFingerprint = if (separator > 0) stored?.substring(separator + 1) else null

        if (previousVersion != null && previousFingerprint == fingerprint) {
            return previousVersion
        }

        val version = maxOf(System.currentTimeMillis(), (previousVersion ?: 0L) + 1L)
        workoutSummaryPrefs.edit().putString(key, "$version|$fingerprint").apply()
        return version
    }

    /**
     * Which of session.distanceMeters/steps/elevationMeters plausibly
     * belong to a given exercise type, so writeActivitySessionsBatch never
     * fabricates a metric a workout genuinely can't have (e.g. distance for
     * a strength-training or yoga session). Mirrors the exact per-type
     * grouping already established by workoutMetricDisplays() in
     * FinalBitLutShell.kt -- that function is the single source of truth
     * for which metrics make sense per exercise type; this just reuses the
     * same groupings for what gets written instead of only what gets shown.
     */
    // BITLUT_SESSION_SUB_METRICS_2026_08_30
    private enum class SessionSubMetric { DISTANCE, STEPS }

    private fun sessionSubMetricsFor(exerciseType: Int): Set<SessionSubMetric> = when (exerciseType) {
        ExerciseSessionRecord.EXERCISE_TYPE_WALKING,
        ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
        ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL ->
            setOf(SessionSubMetric.DISTANCE, SessionSubMetric.STEPS)

        ExerciseSessionRecord.EXERCISE_TYPE_HIKING ->
            setOf(SessionSubMetric.DISTANCE, SessionSubMetric.STEPS)

        ExerciseSessionRecord.EXERCISE_TYPE_BIKING ->
            setOf(SessionSubMetric.DISTANCE)

        ExerciseSessionRecord.EXERCISE_TYPE_BIKING_STATIONARY ->
            setOf(SessionSubMetric.DISTANCE)

        ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER,
        ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL ->
            setOf(SessionSubMetric.DISTANCE)

        ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
        ExerciseSessionRecord.EXERCISE_TYPE_WEIGHTLIFTING,
        ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING,
        ExerciseSessionRecord.EXERCISE_TYPE_YOGA,
        ExerciseSessionRecord.EXERCISE_TYPE_PILATES ->
            emptySet()

        else ->
            setOf(SessionSubMetric.DISTANCE, SessionSubMetric.STEPS)
    }


    /**
     * Health Connect's current workout guidance explicitly rejects overlapping
     * sessions from the same app. Huawei can occasionally return an explicit
     * workout together with a lower-information auto-detected session that
     * overlaps it. Keep the richer source session instead of clipping times
     * (which would fabricate source data) or letting one malformed overlap
     * poison the activitySessions category and retry cursor indefinitely.
     */
    private fun workoutInteropScore(session: ActivitySessionData): Int {
        var score = 0
        if (session.exerciseType != ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT) score += 8
        if (session.title.isNotBlank() && !SYNTHETIC_WORKOUT_TITLE.matches(session.title)) score += 4
        if ((session.distanceMeters ?: 0.0) > 0.0) score += 2
        if ((session.steps ?: 0L) > 0L) score += 2
        if ((session.totalCaloriesKcal ?: 0.0) > 0.0) score += 2
        if ((session.activeCaloriesKcal ?: 0.0) > 0.0) score += 1
        if ((session.elevationMeters ?: 0.0) > 0.0) score += 1
        return score
    }

    private fun preferWorkoutSession(
        current: ActivitySessionData,
        candidate: ActivitySessionData
    ): ActivitySessionData {
        val currentScore = workoutInteropScore(current)
        val candidateScore = workoutInteropScore(candidate)
        if (candidateScore != currentScore) return if (candidateScore > currentScore) candidate else current

        val currentDuration = current.endTimeMs - current.startTimeMs
        val candidateDuration = candidate.endTimeMs - candidate.startTimeMs
        if (candidateDuration != currentDuration) return if (candidateDuration > currentDuration) candidate else current

        // Stable final tie-break: earlier source session wins.
        return if (candidate.startTimeMs < current.startTimeMs) candidate else current
    }

    private fun normalizeWorkoutSessionsForHealthConnect(
        records: List<ActivitySessionData>
    ): List<ActivitySessionData> {
        val exactDeduplicated = records
            .asSequence()
            .filter { BridgeDataRules.validInterval(it.startTimeMs, it.endTimeMs) }
            .groupBy { Pair(it.startTimeMs, it.endTimeMs) }
            .values
            .map { duplicates -> duplicates.reduce(::preferWorkoutSession) }
            .sortedBy { it.startTimeMs }

        if (exactDeduplicated.size < 2) return exactDeduplicated

        val normalized = mutableListOf<ActivitySessionData>()
        for (session in exactDeduplicated) {
            val previous = normalized.lastOrNull()
            if (previous == null || session.startTimeMs >= previous.endTimeMs) {
                normalized += session
                continue
            }

            val preferred = preferWorkoutSession(previous, session)
            val dropped = if (preferred === previous) session else previous
            if (preferred !== previous) normalized[normalized.lastIndex] = preferred

            AppLogger.w(
                TAG,
                "Dropped overlapping workout before Health Connect write: " +
                    "kept=${preferred.startTimeMs}..${preferred.endTimeMs}/type=${preferred.exerciseType} " +
                    "dropped=${dropped.startTimeMs}..${dropped.endTimeMs}/type=${dropped.exerciseType}"
            )
        }
        return normalized
    }

    private suspend fun writeActivitySessionsBatch(
        records: List<ActivitySessionData>,
        canWriteSteps: Boolean,
        canWriteDistance: Boolean,
        canWriteActiveCalories: Boolean
    ): Boolean {
        // BITLUT_WORKOUT_HARDENING_V4
        val validSessions = normalizeWorkoutSessionsForHealthConnect(records)

        if (validSessions.isEmpty()) {
            AppLogger.i(TAG, "No activitySessions records to write")
            return true
        }

        val client = resolveClient() ?: run {
            AppLogger.e(TAG, "write activitySessions: no Health Connect client")
            return false
        }

        var allSucceeded = true
        var written = 0
        val pending = mutableListOf<Record>()
        var pendingSessions = 0

        suspend fun flush() {
            if (pending.isEmpty()) return
            try {
                // Never split a session from its sub-metrics. One transaction can
                // hold multiple complete bundles, reducing binder calls and quota use.
                client.insertRecords(pending.toList())
                written += pendingSessions
            } catch (e: CancellationException) {
                throw e
            } catch (e: SecurityException) {
                invalidateClientCache()
                throw e
            } catch (e: Exception) {
                if (com.openhealth.sync.util.ProviderFailurePolicy.shouldDefer(e)) {
                    invalidateClientCache()
                    throw HealthConnectTransportException("workout batch", e)
                }
                // Only invalid-data failures get a bounded per-session fallback.
                // Group by the real interval; no bundle or identity is synthesized.
                if (e !is IllegalArgumentException) throw HealthConnectTransportException("workout batch", e)
                for (bundle in pending.groupBy { record ->
                    when (record) {
                        is ExerciseSessionRecord -> record.startTime to record.endTime
                        is DistanceRecord -> record.startTime to record.endTime
                        is StepsRecord -> record.startTime to record.endTime
                        is ActiveCaloriesBurnedRecord -> record.startTime to record.endTime
                        else -> error("Unexpected workout record")
                    }
                }.values) {
                    try {
                        client.insertRecords(bundle)
                        written += 1
                    } catch (cancel: CancellationException) {
                        throw cancel
                    } catch (denied: SecurityException) {
                        invalidateClientCache()
                        throw denied
                    } catch (failure: Exception) {
                        if (com.openhealth.sync.util.ProviderFailurePolicy.shouldDefer(failure)) {
                            invalidateClientCache()
                            throw HealthConnectTransportException("workout fallback", failure)
                        }
                        if (failure !is IllegalArgumentException) throw HealthConnectTransportException("workout fallback", failure)
                        allSucceeded = false
                        AppLogger.e(TAG, "Rejected workout bundle: ${failure.javaClass.simpleName}")
                    }
                }
            }
            pending.clear()
            pendingSessions = 0
        }

        for (session in validSessions) {
            persistWorkoutSummary(session)
            val version = workoutRecordVersion(session)
            val start = Instant.ofEpochMilli(session.startTimeMs)
            val end = Instant.ofEpochMilli(session.endTimeMs)

            val exercise = ExerciseSessionRecord(
                startTime = start,
                endTime = end,
                startZoneOffset = offset(start),
                endZoneOffset = offset(end),
                exerciseType = session.exerciseType,
                title = session.title,
                metadata = bitlutWorkoutMetadata(
                    "exercise",
                    start.toEpochMilli(),
                    end.toEpochMilli(),
                    version = version
                )
            )

            // Health Connect models workout summaries as records sharing the
            // exercise interval.
            //
            // 2026-09-10: this bundle previously also included a
            // TotalCaloriesBurnedRecord (a real Huawei value when available,
            // else WorkoutCalorieEstimator's MET-formula fallback) and, for
            // hiking/biking, an ElevationGainedRecord. Both removed -- per
            // Paulo's explicit request -- to shrink the per-workout Health
            // Connect payload after a corporate wellness-app reader started
            // failing to sync ("binder died" / rate-limit errors after
            // roughly two minutes) starting in the same window this bundle
            // was introduced. This is a targeted volume reduction, not a
            // confirmed fix: no corporate-app-side timestamped log has yet
            // confirmed the correlation (see sync.md section 4.7 and
            // docs/BACKLOG.md's open investigation item). Neither removal
            // affects BitLut's own dashboard: hiking/biking elevation and
            // workout calories are displayed there from the live Huawei
            // snapshot each sync (FinalBitLutShell.kt's workoutMetricDisplays()
            // and WorkoutCalorieEstimator), never read back from what was
            // previously written to Health Connect.
            val bundle = mutableListOf<Record>(exercise)

            // 2026-08-30: session.distanceMeters/steps were computed
            // correctly (from Huawei's own ActivityRecord summary, see
            // readActivityRecordSummary()'s per-record fallback) but never
            // actually written to Health Connect as records scoped to this
            // exercise session's own time window -- only used for BitLut's
            // own dashboard display. Per Health Connect's own documented
            // pattern (a session's distance/steps are read back by querying
            // those record types over the *same time range* as the exercise
            // session -- there is no explicit foreign-key link), any
            // third-party reader -- Google Fit, Health Connect's own UI, or
            // another app -- had nothing trustworthy to find for this
            // workout's own metrics: the only DistanceRecord/StepsRecord in
            // Health Connect for that time span was the coarse background
            // aggregate written by writeDistanceBatch/writeStepsBatch,
            // whose sample windows are already documented (see
            // readDistance()'s doc comment) as not lining up cleanly with
            // an exact workout interval. Writing these session-scoped
            // records in the same insertRecords bundle as the exercise
            // itself fixes that for every workout, from every import
            // source (live sync and archive import both produce the same
            // ActivitySessionData through this one write path).
            //
            // Only include a metric a given exercise type can plausibly
            // have and that this bundle still writes -- sessionSubMetricsFor()
            // previously mirrored workoutMetricDisplays() (BitLut's own
            // dashboard metric selection) exactly, but no longer does after
            // 2026-09-10's elevation removal: workoutMetricDisplays() still
            // shows elevation for hiking/biking cards, sourced from the live
            // Huawei snapshot each sync, independent of what this bundle
            // writes to Health Connect. sessionSubMetricsFor() now only
            // decides what's written for third-party readers, not what
            // BitLut itself displays. Strength/yoga/HIIT/pilates still never
            // get a fabricated distance or step count they couldn't have
            // produced on this device, which would itself be untrustworthy
            // data.
            val allowedSubMetrics = sessionSubMetricsFor(session.exerciseType)
            val sessionDistanceMeters = session.distanceMeters?.takeIf { it.isFinite() && it > 0.0 }
            if (canWriteDistance && SessionSubMetric.DISTANCE in allowedSubMetrics && sessionDistanceMeters != null) {
                bundle += DistanceRecord(
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    distance = Length.meters(sessionDistanceMeters),
                    metadata = bitlutWorkoutMetadata(
                        "exercise_distance",
                        start.toEpochMilli(),
                        end.toEpochMilli(),
                        version = version
                    )
                )
            }
            val sessionSteps = session.steps?.takeIf { it in 1L..1_000_000L }
            if (canWriteSteps && SessionSubMetric.STEPS in allowedSubMetrics && sessionSteps != null) {
                bundle += StepsRecord(
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    count = sessionSteps,
                    metadata = bitlutWorkoutMetadata(
                        "exercise_steps",
                        start.toEpochMilli(),
                        end.toEpochMilli(),
                        version = version
                    )
                )
            }
            val sessionActiveCaloriesKcal = session.activeCaloriesKcal?.takeIf { it.isFinite() && it > 0.0 }
            if (canWriteActiveCalories && sessionActiveCaloriesKcal != null) {
                bundle += ActiveCaloriesBurnedRecord(
                    startTime = start,
                    endTime = end,
                    startZoneOffset = offset(start),
                    endZoneOffset = offset(end),
                    energy = Energy.kilocalories(sessionActiveCaloriesKcal),
                    metadata = bitlutWorkoutMetadata(
                        "exercise_active_calories",
                        start.toEpochMilli(),
                        end.toEpochMilli(),
                        version = version
                    )
                )
            }

            if (pending.size + bundle.size > WRITE_BATCH_SIZE) flush()
            pending += bundle
            pendingSessions += 1
        }

        flush()
        AppLogger.i(TAG, "Workout bundles written: $written/${validSessions.size}")
        return allSucceeded
    }

    private suspend fun replaceRecords(
        label: String,
        records: List<Record>,
        recordType: KClass<out Record>
    ): Boolean {
        val client = resolveClient() ?: run {
            AppLogger.e(TAG, "write $label: no Health Connect client")
            return false
        }

        if (records.isEmpty()) {
            AppLogger.i(TAG, "No $label records to write")
            return true
        }

        return try {
            records.chunked(WRITE_BATCH_SIZE).forEach { chunk ->
                // insertRecords is an upsert when clientRecordId is stable and
                // clientRecordVersion is newer. Deleting an ID before its first
                // insert is what produced Health Connect's "invalid UID" error.
                client.insertRecords(chunk)
            }
            AppLogger.i(TAG, "Upserted ${records.size} $label records")
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: RemoteException) {
            AppLogger.e(TAG, "Health Connect binder failed while writing $label: ${e.message}", e)
            invalidateClientCache()
            throw HealthConnectTransportException("write $label", e)
        } catch (e: SecurityException) {
            AppLogger.e(TAG, "write $label denied by Health Connect permission policy: ${e.message}", e)
            // A SecurityException here can also indicate a stale client reference
            // (e.g. Health Connect was reinstalled/updated under us). Invalidate
            // so the next sync attempt gets a fresh client rather than repeating
            // the same failure on every retry until the process restarts.
            invalidateClientCache()
            throw e
        } catch (e: Exception) {
            if (com.openhealth.sync.util.ProviderFailurePolicy.shouldDefer(e)) {
                invalidateClientCache()
                throw HealthConnectTransportException("write $label", e)
            }
            AppLogger.e(TAG, "write $label failed: ${e.message}", e)
            false
        }
    }

    override suspend fun readDashboardSnapshot(): GoogleDashboardSnapshot? {
        val client = resolveClient() ?: return null
        return try {
            AppLogger.i(
                TAG,
                "Reading dashboard source=${dataSourcePrefs.selected()} origins=${selectedDataOrigins()}"
            )

            // Read one compact activity window and regroup it locally by day.
            // This keeps all insight cards consistent with the raw records that
            // were just written, avoiding Health Connect aggregate-cache lag.
            val recentWorkouts = readRecentWorkouts(200, propagateFailure = true)
            if (recentWorkouts.isEmpty()) logWorkoutOriginDiagnosticOnce(client)
            val activityWindow = readDailyActivitySummaries(
                client = client,
                daysBack = DASHBOARD_HISTORY_DAYS,
                workouts = recentWorkouts
            )
            val displayedWorkouts = if (isHuaweiBridgeSourceSelected()) {
                activityWindow.workouts.take(2)
            } else enrichDisplayedWorkoutMetrics(
                client = client,
                workouts = activityWindow.workouts.take(2)
            )
            val today = LocalDate.now()
            val todayActivity = activityWindow.dailyActivity.firstOrNull { it.date == today }

            GoogleDashboardSnapshot(
                stepsToday = todayActivity?.steps ?: 0L,
                distanceMeters = todayActivity?.distanceMeters ?: 0.0,
                caloriesKcal = todayActivity?.caloriesKcal ?: 0.0,
                workoutMinutesToday = todayActivity?.workoutMinutes ?: 0L,
                activeHoursToday = 0,
                recentWorkouts = displayedWorkouts + activityWindow.workouts.drop(2),
                dailyActivity = activityWindow.dailyActivity
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            AppLogger.e(TAG, "readDashboardSnapshot denied; invalidating client cache: ${e.message}", e)
            invalidateClientCache()
            null
        } catch (e: Exception) {
            AppLogger.e(TAG, "readDashboardSnapshot failed; preserving previous UI snapshot: ${e.message}", e)
            null
        }
    }

    /**
     * Enriches only the workout cards that are actually displayed.
     *
     * Raw activity records are still used for the 30-day dashboard ledger, but
     * they are not a reliable primary source for per-session metrics: a bounded
     * newest-first page can legitimately omit records from an older workout.
     * Health Connect's aggregate API is designed for this exact case and
     * computes totals inside the exercise interval without paging raw records.
     *
     * The dashboard shows two workouts, so this adds at most two provider calls
     * per dashboard snapshot and keeps the quota-storm fix intact.
     */
    private suspend fun enrichDisplayedWorkoutMetrics(
        client: HealthConnectClient,
        workouts: List<ActivitySessionData>
    ): List<ActivitySessionData> = workouts.take(2).map { workout ->
        if (workout.endTimeMs <= workout.startTimeMs) return@map workout

        val start = Instant.ofEpochMilli(workout.startTimeMs)
        val end = Instant.ofEpochMilli(workout.endTimeMs)

        try {
            val aggregate = client.aggregate(
                AggregateRequest(
                    metrics = setOf(
                        StepsRecord.COUNT_TOTAL,
                        DistanceRecord.DISTANCE_TOTAL,
                        ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL,
                        TotalCaloriesBurnedRecord.ENERGY_TOTAL,
                        ElevationGainedRecord.ELEVATION_GAINED_TOTAL
                    ),
                    timeRangeFilter = TimeRangeFilter.between(start, end),
                    dataOriginFilter = selectedWorkoutDataOrigins()
                )
            )

            val aggregateDistanceMeters = aggregate[DistanceRecord.DISTANCE_TOTAL]
                ?.inMeters
                ?.takeIf { it > 0.0 }
            val activeCaloriesKcal = aggregate[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]
                ?.inKilocalories
                ?.takeIf { it > 0.0 }
            val aggregateTotalCaloriesKcal = aggregate[TotalCaloriesBurnedRecord.ENERGY_TOTAL]
                ?.inKilocalories
                ?.takeIf { it > 0.0 }
            // For Huawei/BitLut, only the local ActivityRecord summary is
            // treated as real dashboard calorie data. The Health Connect
            // TotalCalories record may be the MET interoperability fallback.
            val totalCaloriesKcal = workout.totalCaloriesKcal
                ?: aggregateTotalCaloriesKcal.takeUnless { isHuaweiBridgeSourceSelected() }
            val elevationMeters = aggregate[ElevationGainedRecord.ELEVATION_GAINED_TOTAL]
                ?.inMeters
                ?.takeIf { it > 0.0 }
            val steps = aggregate[StepsRecord.COUNT_TOTAL]
                ?.takeIf { it > 0L }

            val recoveredDistanceMeters = if (
                aggregateDistanceMeters == null && workout.distanceMeters == null
            ) {
                recoverWorkoutDistanceFromRawRecords(client, workout)
            } else {
                null
            }
            // Sprint 2026-08-28: workout.distanceMeters (now populated by
            // HuaweiHealthManager directly from Huawei's own per-activity
            // sample data, scoped exactly to this session -- see the doc
            // comment on readActivitySessions there) is trusted FIRST, ahead
            // of the Health Connect aggregate. Previously the aggregate won
            // whenever it returned any non-null value, even a wrong one: a
            // real 28 km bike ride showed as 0.7 km on the dashboard because
            // a coarse, wide-window DistanceRecord partially overlapped the
            // session and the aggregate briefly returned a small non-null
            // total for that narrow overlap, before session-level data was
            // ever provided as a competing, more trustworthy source. The
            // aggregate and raw-overlap paths remain as fallbacks for
            // sessions Huawei didn't report per-activity distance for (e.g.
            // recorded by a different app, or an older/incomplete Huawei
            // record), where they're still better than nothing.
            val distanceMeters = workout.distanceMeters ?: aggregateDistanceMeters ?: recoveredDistanceMeters

            AppLogger.i(
                TAG,
                "Workout metrics resolved: type=${workout.exerciseType} " +
                    "start=${workout.startTimeMs} end=${workout.endTimeMs} " +
                    "distanceMeters=${distanceMeters ?: 0.0} " +
                    "distanceSource=${when {
                        workout.distanceMeters != null -> "session"
                        aggregateDistanceMeters != null -> "aggregate"
                        recoveredDistanceMeters != null -> "raw_overlap"
                        else -> "missing"
                    }} " +
                    "activeCaloriesKcal=${activeCaloriesKcal ?: 0.0} " +
                    "totalCaloriesKcal=${totalCaloriesKcal ?: 0.0} " +
                    "elevationMeters=${elevationMeters ?: 0.0} steps=${steps ?: 0L}"
            )

            workout.copy(
                distanceMeters = distanceMeters,
                activeCaloriesKcal = workout.activeCaloriesKcal ?: activeCaloriesKcal,
                totalCaloriesKcal = totalCaloriesKcal,
                elevationMeters = workout.elevationMeters ?: elevationMeters,
                steps = workout.steps ?: steps
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.w(
                TAG,
                "Workout metric aggregation failed for ${workout.startTimeMs}..${workout.endTimeMs}: ${e.message}"
            )
            workout
        }
    }

    /**
     * Conservative recovery for source distance intervals that cross an
     * exercise-session boundary. The provider query is widened only for the
     * two displayed workout cards, but attribution is still calculated against
     * the exact workout interval. Coarse records longer than three hours are
     * ignored so daily totals cannot be smeared into a workout.
     */
    private suspend fun recoverWorkoutDistanceFromRawRecords(
        client: HealthConnectClient,
        workout: ActivitySessionData
    ): Double? {
        val sessionStartMs = workout.startTimeMs
        val sessionEndMs = workout.endTimeMs
        if (sessionEndMs <= sessionStartMs) return null

        val queryStart = Instant.ofEpochMilli(sessionStartMs)
            .minusSeconds(WORKOUT_DISTANCE_QUERY_PADDING_SECONDS)
        val queryEnd = Instant.ofEpochMilli(sessionEndMs)
            .plusSeconds(WORKOUT_DISTANCE_QUERY_PADDING_SECONDS)

        val records = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = DistanceRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(queryStart, queryEnd),
                    dataOriginFilter = selectedDataOrigins()
                )
            ).records
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.w(
                TAG,
                "Workout distance fallback failed for ${workout.startTimeMs}..${workout.endTimeMs}: ${e.message}"
            )
            return null
        }

        var recoveredMeters = 0.0
        var matchedRecords = 0

        records.forEach { record ->
            val recordStartMs = record.startTime.toEpochMilli()
            val recordEndMs = record.endTime.toEpochMilli()
            val recordDurationMs = recordEndMs - recordStartMs
            if (
                recordDurationMs <= 0L ||
                recordDurationMs > MAX_WORKOUT_DISTANCE_SOURCE_RECORD_MS
            ) {
                return@forEach
            }

            val overlapStartMs = maxOf(recordStartMs, sessionStartMs)
            val overlapEndMs = minOf(recordEndMs, sessionEndMs)
            if (overlapEndMs <= overlapStartMs) return@forEach

            val overlapFraction =
                (overlapEndMs - overlapStartMs).toDouble() / recordDurationMs.toDouble()
            val attributedMeters = record.distance.inMeters * overlapFraction
            if (attributedMeters > 0.0) {
                recoveredMeters += attributedMeters
                matchedRecords += 1
            }
        }

        val result = recoveredMeters.takeIf {
            it >= MIN_RECOVERED_WORKOUT_DISTANCE_METERS
        }

        AppLogger.i(
            TAG,
            "Workout distance fallback: start=$sessionStartMs end=$sessionEndMs " +
                "records=${records.size} matched=$matchedRecords recoveredMeters=${result ?: 0.0}"
        )

        return result
    }

    /**
     * Dashboard reads must stay quota-bounded. A previous sprint drained every
     * Health Connect page for five 30-day streams; a single UI refresh could
     * therefore expand into many provider calls, and overlapping refresh
     * triggers quickly exhausted Health Connect's request quota.
     *
     * For the dashboard we only need the newest records, especially for the
     * two latest workout cards. Read exactly one newest-first page per stream.
     * CSV export remains a separate explicit-user action and is intentionally
     * outside this hot path.
     */
    private suspend fun <T : Record> readBoundedRecentRecords(
        client: HealthConnectClient,
        recordType: KClass<T>,
        timeRangeFilter: TimeRangeFilter,
        dataOriginFilter: Set<DataOrigin>,
        pageSize: Int = READ_PAGE_SIZE
    ): List<T> = client.readRecords(
        ReadRecordsRequest(
            recordType = recordType,
            timeRangeFilter = timeRangeFilter,
            dataOriginFilter = dataOriginFilter,
            ascendingOrder = false,
            pageSize = pageSize.coerceIn(1, READ_PAGE_SIZE)
        )
    ).records

    private data class SessionMetricAccumulator(
        var steps: Double = 0.0,
        var distanceMeters: Double = 0.0,
        var activeCaloriesKcal: Double = 0.0,
        var elevationMeters: Double = 0.0
    )

    private data class DashboardActivityWindow(
        val dailyActivity: List<DailyActivitySummary>,
        val workouts: List<ActivitySessionData>
    )

    /**
     * Reads each already-approved activity stream once for the dashboard window,
     * groups it by day, and attributes overlapping records to the two workout
     * cards that are actually displayed. This avoids one Health Connect query
     * per workout and does not request any new health category.
     */
    private suspend fun readDailyActivitySummaries(
        client: HealthConnectClient,
        daysBack: Int,
        workouts: List<ActivitySessionData>
    ): DashboardActivityWindow {
        val safeDays = daysBack.coerceIn(14, 60)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val firstDay = today.minusDays((safeDays - 1).toLong())
        val dates = (0 until safeDays).map { firstDay.plusDays(it.toLong()) }
        val start = firstDay.atStartOfDay(zone).toInstant()
        val end = Instant.now()
        val range = TimeRangeFilter.between(start, end)
        val origins = selectedDataOrigins()

        val stepsByDay = dates.associateWith { 0L }.toMutableMap()
        val authoritativeSteps = mutableMapOf<LocalDate, Long>()
        val workoutStepsByDay = mutableMapOf<LocalDate, Long>()
        val rawStepDays = mutableSetOf<LocalDate>()
        val bridgeSource = isHuaweiBridgeSourceSelected()
        val distanceByDay = dates.associateWith { 0.0 }.toMutableMap()
        val caloriesByDay = dates.associateWith { 0.0 }.toMutableMap()
        val elevationByDay = dates.associateWith { 0.0 }.toMutableMap()
        val floorsByDay = dates.associateWith { 0.0 }.toMutableMap()
        val workoutMinutesByDay = dates.associateWith { 0L }.toMutableMap()
        val workoutCountByDay = dates.associateWith { 0 }.toMutableMap()
        val longestWorkoutByDay = dates.associateWith { 0L }.toMutableMap()

        val displayedWorkouts = workouts.take(2)
        val sessionMetrics = displayedWorkouts.associate {
            Pair(it.startTimeMs, it.endTimeMs) to SessionMetricAccumulator()
        }.toMutableMap()

        fun dateOf(epochMs: Long): LocalDate =
            Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()

        fun overlapFraction(recordStartMs: Long, recordEndMs: Long, session: ActivitySessionData): Double {
            if (recordEndMs <= recordStartMs || session.endTimeMs <= session.startTimeMs) return 0.0
            val overlapStart = maxOf(recordStartMs, session.startTimeMs)
            val overlapEnd = minOf(recordEndMs, session.endTimeMs)
            if (overlapEnd <= overlapStart) return 0.0
            return (overlapEnd - overlapStart).toDouble() / (recordEndMs - recordStartMs).toDouble()
        }

        readBoundedRecentRecords(
            client = client,
            recordType = StepsRecord::class,
            timeRangeFilter = range,
            dataOriginFilter = origins
        ).forEach { record ->
            val date = record.startTime.atZone(zone).toLocalDate()
            // Huawei daily summation already includes its workout steps.
            // Retain workout records for session readers without adding them twice here.
            val sessionScoped = isHuaweiBridgeSourceSelected() &&
                BridgeDataRules.isSessionSteps(record.metadata.clientRecordId)
            if (date in stepsByDay) {
                when {
                    bridgeSource && BridgeDataRules.isDailySteps(record.metadata.clientRecordId) -> {
                        authoritativeSteps[date] = maxOf(authoritativeSteps[date] ?: 0L, record.count)
                    }
                    sessionScoped -> {
                        workoutStepsByDay[date] = (workoutStepsByDay[date] ?: 0L) + record.count
                    }
                    else -> {
                        rawStepDays += date
                        stepsByDay[date] = (stepsByDay[date] ?: 0L) + record.count
                    }
                }
            }
            val startMs = record.startTime.toEpochMilli()
            val endMs = record.endTime.toEpochMilli()
            displayedWorkouts.forEach { session ->
                val fraction = overlapFraction(startMs, endMs, session)
                if (fraction > 0.0) {
                    sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.steps =
                        (sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.steps ?: 0.0) + record.count.toDouble() * fraction
                }
            }
        }

        readBoundedRecentRecords(
            client = client,
            recordType = DistanceRecord::class,
            timeRangeFilter = range,
            dataOriginFilter = origins
        ).forEach { record ->
            val date = record.startTime.atZone(zone).toLocalDate()
            if (date in distanceByDay) distanceByDay[date] = (distanceByDay[date] ?: 0.0) + record.distance.inMeters
            val startMs = record.startTime.toEpochMilli()
            val endMs = record.endTime.toEpochMilli()
            displayedWorkouts.forEach { session ->
                val fraction = overlapFraction(startMs, endMs, session)
                if (fraction > 0.0) {
                    sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.distanceMeters =
                        (sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.distanceMeters ?: 0.0) + record.distance.inMeters * fraction
                }
            }
        }

        readBoundedRecentRecords(
            client = client,
            recordType = ActiveCaloriesBurnedRecord::class,
            timeRangeFilter = range,
            dataOriginFilter = origins
        ).forEach { record ->
            val date = record.startTime.atZone(zone).toLocalDate()
            if (date in caloriesByDay) caloriesByDay[date] = (caloriesByDay[date] ?: 0.0) + record.energy.inKilocalories
            val startMs = record.startTime.toEpochMilli()
            val endMs = record.endTime.toEpochMilli()
            displayedWorkouts.forEach { session ->
                val fraction = overlapFraction(startMs, endMs, session)
                if (fraction > 0.0) {
                    sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.activeCaloriesKcal =
                        (sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.activeCaloriesKcal ?: 0.0) + record.energy.inKilocalories * fraction
                }
            }
        }

        readBoundedRecentRecords(
            client = client,
            recordType = ElevationGainedRecord::class,
            timeRangeFilter = range,
            dataOriginFilter = origins
        ).forEach { record ->
            val date = record.startTime.atZone(zone).toLocalDate()
            if (date in elevationByDay) elevationByDay[date] = (elevationByDay[date] ?: 0.0) + record.elevation.inMeters
            val startMs = record.startTime.toEpochMilli()
            val endMs = record.endTime.toEpochMilli()
            displayedWorkouts.forEach { session ->
                val fraction = overlapFraction(startMs, endMs, session)
                if (fraction > 0.0) {
                    sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.elevationMeters =
                        (sessionMetrics[Pair(session.startTimeMs, session.endTimeMs)]?.elevationMeters ?: 0.0) + record.elevation.inMeters * fraction
                }
            }
        }

        readBoundedRecentRecords(
            client = client,
            recordType = FloorsClimbedRecord::class,
            timeRangeFilter = range,
            dataOriginFilter = origins
        ).forEach { record ->
            val date = record.startTime.atZone(zone).toLocalDate()
            if (date in floorsByDay) floorsByDay[date] = (floorsByDay[date] ?: 0.0) + record.floors
        }

        val rangeStartMs = start.toEpochMilli()
        workouts.asSequence()
            .filter { it.startTimeMs >= rangeStartMs && it.endTimeMs > it.startTimeMs }
            .distinctBy { Pair(it.startTimeMs, it.endTimeMs) }
            .forEach { workout ->
                val date = dateOf(workout.startTimeMs)
                if (date !in workoutMinutesByDay) return@forEach
                val duration = ((workout.endTimeMs - workout.startTimeMs) / 60_000L).coerceAtLeast(1L)
                workoutMinutesByDay[date] = (workoutMinutesByDay[date] ?: 0L) + duration
                workoutCountByDay[date] = (workoutCountByDay[date] ?: 0) + 1
                longestWorkoutByDay[date] = maxOf(longestWorkoutByDay[date] ?: 0L, duration)
            }

        val dailyActivity = dates.map { date ->
            DailyActivitySummary(
                date = date,
                steps = authoritativeSteps[date]
                    ?: if (date in rawStepDays) (stepsByDay[date] ?: 0L)
                    else (workoutStepsByDay[date] ?: 0L),
                distanceMeters = distanceByDay[date] ?: 0.0,
                caloriesKcal = caloriesByDay[date] ?: 0.0,
                elevationMeters = elevationByDay[date] ?: 0.0,
                floors = floorsByDay[date] ?: 0.0,
                workoutMinutes = workoutMinutesByDay[date] ?: 0L,
                workoutCount = workoutCountByDay[date] ?: 0,
                longestWorkoutMinutes = longestWorkoutByDay[date] ?: 0L
            )
        }

        val enrichedWorkouts = workouts.map { workout ->
            if (bridgeSource) return@map workout
            val metrics = sessionMetrics[Pair(workout.startTimeMs, workout.endTimeMs)]
            if (metrics == null) {
                workout
            } else {
                workout.copy(
                    distanceMeters = workout.distanceMeters ?: metrics.distanceMeters.takeIf { it > 0.0 },
                    activeCaloriesKcal = workout.activeCaloriesKcal ?: metrics.activeCaloriesKcal.takeIf { it > 0.0 },
                    elevationMeters = workout.elevationMeters ?: metrics.elevationMeters.takeIf { it > 0.0 },
                    steps = workout.steps ?: metrics.steps.toLong().takeIf { it > 0L }
                )
            }
        }

        return DashboardActivityWindow(dailyActivity = dailyActivity, workouts = enrichedWorkouts)
    }

    suspend fun readStepsToday(): Long {
        val client = resolveClient() ?: return 0L
        return try {
            val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            val end = Instant.now()
            client.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end),
                    dataOriginFilter = selectedDataOrigins()
                )
            ).records.sumOf { it.count }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "readStepsToday failed: ${e.message}", e)
            0L
        }
    }

    suspend fun readDistanceToday(): Double {
        val client = resolveClient() ?: return 0.0
        return try {
            val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            client.readRecords(
                ReadRecordsRequest(
                    recordType = DistanceRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, Instant.now()),
                    dataOriginFilter = selectedDataOrigins()
                )
            ).records.sumOf { it.distance.inMeters }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "readDistanceToday failed: ${e.message}", e)
            0.0
        }
    }

    suspend fun readCaloriesToday(): Double {
        val client = resolveClient() ?: return 0.0
        return try {
            val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            client.readRecords(
                ReadRecordsRequest(
                    recordType = ActiveCaloriesBurnedRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, Instant.now()),
                    dataOriginFilter = selectedDataOrigins()
                )
            ).records.sumOf { it.energy.inKilocalories }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "readCaloriesToday failed: ${e.message}", e)
            0.0
        }
    }

    suspend fun readRecentWorkouts(
        limit: Int = 5,
        propagateFailure: Boolean = false
    ): List<ActivitySessionData> {
        val client = resolveClient() ?: return emptyList()
        return try {
            val start = LocalDate.now().minusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant()
            val end = Instant.now()
            readBoundedRecentRecords(
                client = client,
                recordType = ExerciseSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(start, end),
                dataOriginFilter = selectedWorkoutDataOrigins(),
                pageSize = limit.coerceIn(1, 200)
            )
                .let { dropCrossOriginDuplicateSessions(it) }
                .take(limit)
                .map { record ->
                    val startTimeMs = record.startTime.toEpochMilli()
                    val endTimeMs = record.endTime.toEpochMilli()
                    val stored = if (isHuaweiBridgeSourceSelected()) {
                        storedWorkoutSummary(startTimeMs, endTimeMs)
                    } else {
                        null
                    }
                    ActivitySessionData(
                        startTimeMs = startTimeMs,
                        endTimeMs = endTimeMs,
                        title = workoutDisplayName(record.title, record.exerciseType),
                        exerciseType = record.exerciseType,
                        distanceMeters = stored?.distanceMeters,
                        totalCaloriesKcal = stored?.totalCaloriesKcal,
                        elevationMeters = stored?.elevationMeters,
                        steps = stored?.steps
                    )
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (propagateFailure) throw e
            AppLogger.w(TAG, "readRecentWorkouts failed: ${e.javaClass.simpleName}")
            emptyList()
        }
    }

    /**
     * Feeds the CSV export (sprint 2026-07-14). One row per calendar day,
     * oldest first, for the last [daysBack] days including today. Reads
     * plain per-day records and sums in-app -- exactly the readDashboardSnapshot
     * pattern, not aggregate() -- so an export taken right after a sync
     * shows the same numbers as the dashboard, not a stale cached total.
     *
     * Sequential (not parallel) by design: this only runs on an explicit,
     * infrequent user tap, so the ~3x daysBack Health Connect calls it makes
     * are not a rate-limit concern the way a call inside load() would be
     * (see agents.md Gotcha 4) -- correctness and simplicity here matter
     * more than shaving a second off a manual export.
     */
    suspend fun readDailyTotals(daysBack: Int = 30): List<DailyTotal> {
        val client = resolveClient() ?: return emptyList()
        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()
        val out = ArrayList<DailyTotal>(daysBack)

        for (offset in (daysBack - 1) downTo 0) {
            val day = today.minusDays(offset.toLong())
            val dayStart = day.atStartOfDay(zone).toInstant()
            val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant()
            val range = TimeRangeFilter.between(dayStart, dayEnd)

            try {
                val steps = client.readRecords(
                    ReadRecordsRequest(
                        recordType = StepsRecord::class,
                        timeRangeFilter = range,
                        dataOriginFilter = selectedDataOrigins()
                    )
                ).records.sumOf { it.count }
                val distance = client.readRecords(
                    ReadRecordsRequest(
                        recordType = DistanceRecord::class,
                        timeRangeFilter = range,
                        dataOriginFilter = selectedDataOrigins()
                    )
                ).records.sumOf { it.distance.inMeters }
                val calories = client.readRecords(
                    ReadRecordsRequest(
                        recordType = ActiveCaloriesBurnedRecord::class,
                        timeRangeFilter = range,
                        dataOriginFilter = selectedDataOrigins()
                    )
                ).records.sumOf { it.energy.inKilocalories }
                out.add(DailyTotal(day, steps, distance, calories))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e(TAG, "readDailyTotals failed for $day: ${e.message}", e)
                out.add(DailyTotal(day, 0L, 0.0, 0.0))
            }
        }

        return out
    }

    suspend fun readWorkoutMinutesToday(): Long {
        val client = resolveClient() ?: return 0L
        return try {
            val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            client.readRecords(
                ReadRecordsRequest(
                    recordType = ExerciseSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, Instant.now()),
                    dataOriginFilter = selectedDataOrigins()
                )
            ).records.sumOf {
                java.time.Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0L)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "readWorkoutMinutesToday failed: ${e.message}", e)
            0L
        }
    }

    suspend fun readActiveHoursToday(): Int {
        val client = resolveClient() ?: return 0
        return try {
            val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            client.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, Instant.now()),
                    dataOriginFilter = selectedDataOrigins()
                )
            ).records
                .filter { it.count > 0 }
                .map { it.startTime.atZone(ZoneId.systemDefault()).hour }
                .toSet()
                .size
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "readActiveHoursToday failed: ${e.message}", e)
            0
        }
    }

    private fun workoutDisplayName(rawTitle: String?, exerciseType: Int): String {
        val cleaned = rawTitle?.trim()
        if (cleaned.isNullOrBlank() || SYNTHETIC_WORKOUT_TITLE.matches(cleaned)) {
            return exerciseTypeName(exerciseType)
        }

        return localizeWorkoutName(
            cleaned.replace('_', ' ').replace('.', ' ')
        )
    }

    private fun exerciseTypeName(type: Int): String {
        val raw = when (type) {
            ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "walking"
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> "running"
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> "cycling"
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> "open water swimming"
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL -> "pool swimming"
            ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> "strength training"
            ExerciseSessionRecord.EXERCISE_TYPE_YOGA -> "yoga"
            ExerciseSessionRecord.EXERCISE_TYPE_TENNIS -> "tennis"
            ExerciseSessionRecord.EXERCISE_TYPE_BASKETBALL -> "basketball"
            ExerciseSessionRecord.EXERCISE_TYPE_FOOTBALL_AMERICAN -> "american football"
            ExerciseSessionRecord.EXERCISE_TYPE_FOOTBALL_AUSTRALIAN -> "australian football"
            ExerciseSessionRecord.EXERCISE_TYPE_SOCCER -> "football"
            ExerciseSessionRecord.EXERCISE_TYPE_GOLF -> "golf"
            ExerciseSessionRecord.EXERCISE_TYPE_HIKING -> "hiking"
            ExerciseSessionRecord.EXERCISE_TYPE_ROWING -> "rowing"
            ExerciseSessionRecord.EXERCISE_TYPE_SKATING -> "skating"
            ExerciseSessionRecord.EXERCISE_TYPE_SKIING -> "skiing"
            ExerciseSessionRecord.EXERCISE_TYPE_SNOWBOARDING -> "snowboarding"
            ExerciseSessionRecord.EXERCISE_TYPE_VOLLEYBALL -> "volleyball"
            ExerciseSessionRecord.EXERCISE_TYPE_BADMINTON -> "badminton"
            ExerciseSessionRecord.EXERCISE_TYPE_BASEBALL -> "baseball"
            ExerciseSessionRecord.EXERCISE_TYPE_BOXING -> "boxing"
            ExerciseSessionRecord.EXERCISE_TYPE_DANCING -> "dancing"
            ExerciseSessionRecord.EXERCISE_TYPE_ELLIPTICAL -> "elliptical"
            ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING -> "hiit"
            ExerciseSessionRecord.EXERCISE_TYPE_PILATES -> "pilates"
            ExerciseSessionRecord.EXERCISE_TYPE_TABLE_TENNIS -> "table tennis"
            ExerciseSessionRecord.EXERCISE_TYPE_WEIGHTLIFTING -> "weightlifting"
            ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT -> "workout"
            else -> "workout"
        }
        return localizeWorkoutName(raw)
    }

    private fun localizeWorkoutName(name: String): String {
        val normalized = name.trim().lowercase(Locale.ROOT)
        val ru = Locale.getDefault().language == "ru"

        if (!ru) {
            return normalized.replaceFirstChar { it.titlecase(Locale.ROOT) }
        }

        return when (normalized) {
            "walking", "walk" -> "Ходьба"
            "indoor walking" -> "Ходьба в помещении"
            "running", "run" -> "Бег"
            "indoor running", "running machine", "treadmill running" -> "Беговая дорожка"
            "trail running" -> "Трейлраннинг"
            "marathon" -> "Марафон"
            "cycling", "biking", "bike" -> "Велосипед"
            "indoor cycling", "spinning" -> "Велотренировка"
            "open water swimming" -> "Плавание в открытой воде"
            "pool swimming", "swimming", "swim" -> "Плавание"
            "strength training" -> "Силовая тренировка"
            "weightlifting" -> "Тяжёлая атлетика"
            "yoga" -> "Йога"
            "tennis" -> "Теннис"
            "table tennis" -> "Настольный теннис"
            "basketball" -> "Баскетбол"
            "football", "soccer" -> "Футбол"
            "american football" -> "Американский футбол"
            "australian football" -> "Австралийский футбол"
            "golf" -> "Гольф"
            "hiking" -> "Поход"
            "rowing" -> "Гребля"
            "rowing machine" -> "Гребной тренажёр"
            "jumping rope" -> "Скакалка"
            "rock climbing", "mountain climbing" -> "Скалолазание"
            "crossfit" -> "Кроссфит"
            "functional training" -> "Функциональная тренировка"
            "physical training" -> "Физическая тренировка"
            "core training" -> "Тренировка корпуса"
            "skating", "ice skating", "roller skating" -> "Катание на коньках"
            "skiing" -> "Лыжи"
            "snowboarding" -> "Сноуборд"
            "volleyball" -> "Волейбол"
            "badminton" -> "Бадминтон"
            "baseball" -> "Бейсбол"
            "boxing" -> "Бокс"
            "dancing" -> "Танцы"
            "elliptical" -> "Эллиптический тренажёр"
            "hiit" -> "Интервальная тренировка"
            "pilates" -> "Пилатес"
            "workout", "other workout", "huawei activity", "activity" -> "Тренировка"
            else -> name.replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }
    }

    private fun generateRecordId(
        type: String,
        startTimeMs: Long,
        endTimeMs: Long,
        discriminator: String = ""
    ): String {
        val suffix = discriminator
            .replace(Regex("[^A-Za-z0-9_-]"), "_")
            .take(64)
            .let { if (it.isBlank()) "" else "_$it" }

        return "bitlut_${type}_${startTimeMs}_${endTimeMs}${suffix}"
    }

    /**
     * Passive Huawei streams (daily steps, distance, floors, elevation, etc.)
     * are relayed as automatically recorded. Exercise ActivityRecords are a
     * separate case: Huawei documents them as data produced after the user
     * starts a workout, so session records and their associated workout
     * calories use [bitlutWorkoutMetadata] / ACTIVELY_RECORDED below. This
     * preserves the source recording semantics required by Health Connect
     * instead of describing how BitLut itself happened to relay the record.
     *
     * Sprint 2026-08-27: `manufacturer = "Huawei"` added (model deliberately
     * left unset). Per Health Connect's own metadata guidance, supplying
     * manufacturer/model -- not just `type` -- "helps with attribution in
     * reader applications, so users can understand which device or
     * application recorded their data," and is one of the plausible,
     * previously-unaddressed reasons a stricter third-party reader might
     * decline a record whose device info is empty beyond TYPE_UNKNOWN.
     * "Huawei" is used rather than a specific model because that much is
     * genuinely true regardless of which Huawei phone or wearable actually
     * recorded the data -- BitLut relays whatever Huawei Health already
     * attributed the activity to, and has no reliable per-record model
     * signal of its own to report. Guessing a specific model would not be
     * true in the same way, so `model` is deliberately left unset;
     * `Device.TYPE_UNKNOWN` remains correct for the same reason.
     */
    private val bitlutRecordingDevice = Device(type = Device.TYPE_UNKNOWN, manufacturer = "Huawei")

    private fun bitlutDailyStepMetadata(sourceId: String, version: Long): Metadata {
        val safeSourceId = sourceId
            .replace(Regex("[^A-Za-z0-9_-]"), "_")
            .take(64)
        return Metadata.autoRecorded(
            clientRecordId = "bitlut_steps_daily_$safeSourceId",
            clientRecordVersion = version,
            device = bitlutRecordingDevice
        )
    }

    private fun bitlutMetadata(
        type: String,
        startTimeMs: Long,
        endTimeMs: Long,
        discriminator: String = "",
        version: Long = 1L
    ): Metadata = Metadata.autoRecorded(
        clientRecordId = generateRecordId(type, startTimeMs, endTimeMs, discriminator),
        clientRecordVersion = version,
        device = bitlutRecordingDevice
    )

    private fun bitlutWorkoutMetadata(
        type: String,
        startTimeMs: Long,
        endTimeMs: Long,
        discriminator: String = "",
        version: Long = 1L
    ): Metadata = Metadata.activelyRecorded(
        clientRecordId = generateRecordId(type, startTimeMs, endTimeMs, discriminator),
        clientRecordVersion = version,
        device = bitlutRecordingDevice
    )

    private fun offset(instant: Instant): ZoneOffset = ZoneId.systemDefault().rules.getOffset(instant)
}
