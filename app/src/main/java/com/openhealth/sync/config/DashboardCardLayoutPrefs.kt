package com.openhealth.sync.config

// BITLUT_HEALTH_RECOVERY_V3

import android.content.Context
import android.content.SharedPreferences
import com.openhealth.sync.data.remote.HuaweiConfig

/**
 * The reorderable/hideable workout and record cards on Today, below the pinned
 * date selector, steps summary and nutrition card. Order here is only the fallback DEFAULT_ORDER;
 * the person's actual order/visibility lives in DashboardCardLayoutPrefs.
 *
 * ACTIVITY_RINGS was removed (2026-08): steps synced reliably, but Huawei's
 * per-category scope approval left activeCalories denied on real devices
 * far more often than not (see agents.md / HuaweiAuthFailureReason), and
 * active-minutes only has data on days with a logged workout session rather
 * than ambient activity -- so in practice 2 of the 3 rings usually sat empty
 * regardless of how active the day actually was. A 3-ring visual promising
 * three tracked metrics when only one reliably has data was worse than not
 * showing it at all. Existing users' saved card order/hidden-state strings
 * that still mention "activity_rings" are handled gracefully already --
 * DashboardCardType.fromKey() returns null for unknown keys and
 * allCardsForEditor()/orderedVisibleCards() already drop those via
 * mapNotNull/filter, so no migration was needed for this removal.
 */
enum class DashboardCardType(val key: String) {
    WORKOUT_LATEST("workout_latest"),
    WORKOUT_PREVIOUS("workout_previous"),
    LAST_7_DAYS("last_7_days"),
    PERSONAL_RECORDS("personal_records"),
    STREAK("streak");

    companion object {
        // 2026 GUI pass 2: STREAK dropped from DEFAULT_ORDER (default-off,
        // not a full removal) per product request. The enum entry, its two
        // FinalBitLutShell.kt `when` branches, and the StreakCard composable
        // all stay -- anyone who already has "streak" saved in their own
        // order string (KEY_ORDER) keeps seeing it exactly as before, since
        // fromKey()/orderedVisibleCards() only ever add missing *new* types
        // to the end of an existing saved order, never remove a known one.
        // This only changes what new users (or users who reset their order)
        // see by default.
        val DEFAULT_ORDER: List<DashboardCardType> = listOf(
            WORKOUT_LATEST, WORKOUT_PREVIOUS, PERSONAL_RECORDS, LAST_7_DAYS
        )

        fun fromKey(key: String): DashboardCardType? = values().firstOrNull { it.key == key }
    }
}

/**
 * Persists the person's chosen order and visibility for the reorderable
 * Today-screen cards, edited from the pencil icon on the Today screen.
 * This is the only dashboard-card visibility preference layer.
 *
 * Unknown keys from a saved order (e.g. a card type removed in a future
 * release) are silently dropped. A brand-new card type introduced in a
 * future update that isn't in the saved order yet is appended at the end,
 * so it doesn't get silently hidden from people who already customized
 * their layout before that update.
 */
class DashboardCardLayoutPrefs(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        HuaweiConfig.PREFS_NAME,
        Context.MODE_PRIVATE
    )

    /** Full ordered list (including hidden cards) -- used by the editor screen. */
    fun allCardsForEditor(): List<DashboardCardType> {
        val raw = prefs.getString(KEY_ORDER, null) ?: return (DashboardCardType.DEFAULT_ORDER + DashboardCardType.entries).distinct()
        val saved = raw.split(",").mapNotNull { DashboardCardType.fromKey(it.trim()) }.distinct()
        val missing = DashboardCardType.DEFAULT_ORDER.filter { it !in saved }
        return (saved + missing + DashboardCardType.entries).distinct()
    }

    fun hiddenKeys(): Set<String> {
        val existing = prefs.getStringSet(KEY_HIDDEN, emptySet()).orEmpty().toSet()
        if (prefs.getBoolean(KEY_VISIBILITY_MIGRATED, false)) return existing

        val savedOrder = prefs.getString(KEY_ORDER, null)
            ?.split(",")?.map { it.trim() }.orEmpty()

        val migrated = if (DashboardCardType.STREAK.key !in savedOrder) {
            existing + DashboardCardType.STREAK.key
        } else existing

        prefs.edit()
            .putStringSet(KEY_HIDDEN, migrated)
            .putBoolean(KEY_VISIBILITY_MIGRATED, true)
            .apply()
        return migrated
    }

    /** What the Today screen actually renders: ordered, with hidden cards filtered out. */
    fun orderedVisibleCards(): List<DashboardCardType> {
        val hidden = hiddenKeys()
        return allCardsForEditor().filter { it.key !in hidden }
    }

    fun setOrder(order: List<DashboardCardType>) {
        prefs.edit().putString(KEY_ORDER, order.distinct().joinToString(",") { it.key }).apply()
    }

    fun setHidden(type: DashboardCardType, hidden: Boolean) {
        val current = hiddenKeys().toMutableSet()
        if (hidden) current.add(type.key) else current.remove(type.key)
        prefs.edit().putStringSet(KEY_HIDDEN, current).apply()
    }

    companion object {
        private const val KEY_VISIBILITY_MIGRATED = "dashboard_visibility_migrated_v3"
        private const val KEY_ORDER = "dashboard_card_order"
        private const val KEY_HIDDEN = "dashboard_card_hidden"
    }
}
