package com.openhealth.sync.data

// BITLUT_HEALTH_RECOVERY_V3

import java.time.Instant
import java.time.OffsetDateTime

internal object BridgeDataRules {
    private const val MIN_TIMESTAMP_MS = 946_684_800_000L
    private const val CLOCK_TOLERANCE_MS = 5L * 60L * 1000L

    fun timestampMillis(
        value: Any?,
        now: Long = System.currentTimeMillis()
    ): Long? {
        val input = when (value) {
            is String -> value.trim()
            is Byte, is Short, is Int, is Long -> value.toString()
            is Double -> {
                if (!value.isFinite() || value % 1.0 != 0.0) return null
                value.toLong().toString()
            }
            is Float -> {
                if (!value.isFinite() || value % 1f != 0f) return null
                value.toLong().toString()
            }
            else -> return null
        }

        val raw = input.toLongOrNull()

        val timestamp = if (raw != null) {
            when {
                raw <= 0L -> return null
                raw < 10_000_000_000L -> raw * 1000L
                raw < 100_000_000_000_000L -> raw
                raw < 100_000_000_000_000_000L -> raw / 1000L
                else -> raw / 1_000_000L
            }
        } else {
            try {
                Instant.parse(input).toEpochMilli()
            } catch (_: Exception) {
                try {
                    OffsetDateTime.parse(input).toInstant().toEpochMilli()
                } catch (_: Exception) {
                    return null
                }
            }
        }

        return timestamp.takeIf {
            it >= MIN_TIMESTAMP_MS && it <= now + CLOCK_TOLERANCE_MS
        }
    }

    fun preferRichSessions(
        sessions: List<ActivitySessionData>
    ): List<ActivitySessionData> {
        val byInterval = linkedMapOf<Pair<Long, Long>, ActivitySessionData>()

        for (session in sessions) {
            if (session.startTimeMs <= 0L || session.endTimeMs <= session.startTimeMs) continue
            val key = session.startTimeMs to session.endTimeMs
            val previous = byInterval[key]
            if (previous == null || score(session) > score(previous)) {
                byInterval[key] = session
            }
        }

        return byInterval.values.sortedBy { it.startTimeMs }
    }

    private fun score(session: ActivitySessionData): Int {
        var score = 0
        if (session.exerciseType !=
            androidx.health.connect.client.records.ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT
        ) score += 16
        if (session.distanceMeters?.let { it.isFinite() && it > 0 } == true) score += 8
        if ((session.steps ?: 0L) > 0L) score += 8
        if (session.activeCaloriesKcal?.let { it.isFinite() && it > 0 } == true) score += 4
        if (session.totalCaloriesKcal?.let { it.isFinite() && it > 0 } == true) score += 2
        if (session.elevationMeters?.let { it.isFinite() && it > 0 } == true) score += 1
        return score
    }

    fun isSessionSteps(id: String?): Boolean =
        id?.startsWith("bitlut_exercise_steps_") == true

    fun isDailySteps(id: String?): Boolean =
        id?.startsWith("bitlut_steps_daily_") == true

    fun isSessionDistance(id: String?): Boolean =
        id?.startsWith("bitlut_exercise_distance_") == true

    fun validInterval(start: Long, end: Long): Boolean =
        start > 0L && end > start

    fun validMetric(value: Double?): Boolean =
        value != null && value.isFinite() && value > 0.0
}
