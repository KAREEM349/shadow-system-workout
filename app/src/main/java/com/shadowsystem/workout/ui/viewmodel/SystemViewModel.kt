package com.shadowsystem.workout.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.shadowsystem.workout.data.local.SystemState
import com.shadowsystem.workout.data.local.SystemStorage
import com.shadowsystem.workout.domain.engine.NutritionEngine
import com.shadowsystem.workout.domain.engine.NutritionQuest
import com.shadowsystem.workout.domain.engine.WorkoutProgressionEngine
import com.shadowsystem.workout.domain.engine.WorkoutQuest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

class SystemViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = SystemStorage(application)

    private val _state = MutableStateFlow(storage.checkAndProcessMidnightRollover())
    val state: StateFlow<SystemState> = _state.asStateFlow()

    fun refreshDateCheck() {
        _state.value = storage.checkAndProcessMidnightRollover()
    }

    fun getTodayQuests(): List<WorkoutQuest> {
        val currentState = _state.value
        val today = LocalDate.now()
        return WorkoutProgressionEngine.generateDailyQuests(today, currentState.level).map { quest ->
            quest.copy(isCompleted = quest.id in currentState.completedQuestIds)
        }
    }

    fun getNutritionQuests(): List<NutritionQuest> {
        val currentState = _state.value
        return NutritionEngine.getDailyNutritionQuests().map { q ->
            q.copy(isCompleted = q.id in currentState.completedNutritionIds)
        }
    }

    fun onToggleQuest(quest: WorkoutQuest) {
        _state.value = storage.toggleQuest(quest)
    }

    fun onToggleNutrition(quest: NutritionQuest) {
        _state.value = storage.toggleNutritionQuest(quest)
    }

    fun onToggleClaimReward(rewardId: String) {
        _state.value = storage.toggleClaimReward(rewardId)
    }
}
