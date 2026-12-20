package com.openhealth.sync.ui

// BITLUT_HEALTH_RECOVERY_V3

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.openhealth.sync.config.FoodEntry
import com.openhealth.sync.config.NutritionJournalPrefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal sealed interface DashboardMealSaveState {
    data object Idle : DashboardMealSaveState
    data class Writing(val requestId: Long) : DashboardMealSaveState
    data class Saved(val requestId: Long, val epochDay: Long) : DashboardMealSaveState
    data class Failed(val requestId: Long) : DashboardMealSaveState
}

internal class DashboardMealSaveViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val journal = NutritionJournalPrefs(application)
    private val mutableState =
        MutableStateFlow<DashboardMealSaveState>(DashboardMealSaveState.Idle)

    val state = mutableState.asStateFlow()

    fun save(entry: FoodEntry, requestId: Long, epochDay: Long) {
        if (mutableState.value is DashboardMealSaveState.Writing) return
        if (mutableState.value is DashboardMealSaveState.Saved) return

        mutableState.value = DashboardMealSaveState.Writing(requestId)

        viewModelScope.launch {
            try {
                val saved = withContext(Dispatchers.IO) {
                    journal.saveDashboardEntry(
                        entry.copy(id = 0L, epochDay = epochDay),
                        requestId
                    )
                }
                mutableState.value = DashboardMealSaveState.Saved(
                    requestId, saved.epochDay
                )
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                mutableState.value = DashboardMealSaveState.Failed(requestId)
            }
        }
    }

    fun consume(requestId: Long) {
        when (val current = mutableState.value) {
            is DashboardMealSaveState.Saved -> {
                if (current.requestId == requestId) {
                    mutableState.value = DashboardMealSaveState.Idle
                }
            }
            is DashboardMealSaveState.Failed -> {
                if (current.requestId == requestId) {
                    mutableState.value = DashboardMealSaveState.Idle
                }
            }
            else -> Unit
        }
    }
}
