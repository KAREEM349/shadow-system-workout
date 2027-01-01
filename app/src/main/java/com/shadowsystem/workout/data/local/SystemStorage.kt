package com.shadowsystem.workout.data.local

import android.content.Context
import com.shadowsystem.workout.domain.engine.NutritionQuest
import com.shadowsystem.workout.domain.engine.StatType
import com.shadowsystem.workout.domain.engine.WorkoutProgressionEngine
import com.shadowsystem.workout.domain.engine.WorkoutQuest
import java.time.LocalDate

data class SystemState(
    val totalScore: Int = 0,
    val strScore: Int = 0,
    val htScore: Int = 0,
    val corScore: Int = 0,
    val endScore: Int = 0,
    val streakDays: Int = 0,
    val currentDate: String = LocalDate.now().toString(),
    val completedQuestIds: Set<String> = emptySet(),
    val completedNutritionIds: Set<String> = emptySet(),
    val claimedRewardIds: Set<String> = emptySet(),
    val penaltyEndTimestamp: Long = 0L,
    val lastPenaltyReason: String = "",
    val isStudyModeEnabled: Boolean = false
) {
    val level: Int get() = WorkoutProgressionEngine.calculateLevel(totalScore)
    val isPenaltyActive: Boolean get() = System.currentTimeMillis() < penaltyEndTimestamp
}

class SystemStorage(context: Context) {
    private val prefs = context.getSharedPreferences("shadow_system_prefs_v3", Context.MODE_PRIVATE)

    private fun readIdSet(key: String): Set<String> {
        val raw = prefs.getString(key, "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").filter { it.isNotBlank() }.toSet()
    }

    private fun writeIdSet(editor: android.content.SharedPreferences.Editor, key: String, ids: Set<String>) {
        editor.putString(key, ids.joinToString(","))
    }

    fun loadState(): SystemState {
        return SystemState(
            totalScore = prefs.getInt("total_score", 0),
            strScore = prefs.getInt("str_score", 0),
            htScore = prefs.getInt("ht_score", 0),
            corScore = prefs.getInt("cor_score", 0),
            endScore = prefs.getInt("end_score", 0),
            streakDays = prefs.getInt("streak_days", 0),
            currentDate = prefs.getString("current_date", LocalDate.now().toString()) ?: LocalDate.now().toString(),
            completedQuestIds = readIdSet("completed_quests_csv"),
            completedNutritionIds = readIdSet("completed_nutrition_csv"),
            claimedRewardIds = readIdSet("claimed_rewards_csv"),
            penaltyEndTimestamp = prefs.getLong("penalty_end_timestamp", 0L),
            lastPenaltyReason = prefs.getString("last_penalty_reason", "") ?: "",
            isStudyModeEnabled = prefs.getBoolean("study_mode_enabled", false)
        )
    }

    fun saveState(state: SystemState) {
        val editor = prefs.edit()
            .putInt("total_score", state.totalScore)
            .putInt("str_score", state.strScore)
            .putInt("ht_score", state.htScore)
            .putInt("cor_score", state.corScore)
            .putInt("end_score", state.endScore)
            .putInt("streak_days", state.streakDays)
            .putString("current_date", state.currentDate)
            .putLong("penalty_end_timestamp", state.penaltyEndTimestamp)
            .putString("last_penalty_reason", state.lastPenaltyReason)
            .putBoolean("study_mode_enabled", state.isStudyModeEnabled)

        writeIdSet(editor, "completed_quests_csv", state.completedQuestIds)
        writeIdSet(editor, "completed_nutrition_csv", state.completedNutritionIds)
        writeIdSet(editor, "claimed_rewards_csv", state.claimedRewardIds)
        editor.commit()
    }

    fun checkAndProcessMidnightRollover(): SystemState {
        var state = loadState()
        val todayStr = LocalDate.now().toString()
        if (state.currentDate == todayStr) {
            return state
        }

        val previousDate = runCatching { LocalDate.parse(state.currentDate) }.getOrDefault(LocalDate.now().minusDays(1))
        val previousQuests = WorkoutProgressionEngine.generateDailyQuests(previousDate, state.level)

        val missedQuests = previousQuests.filter { it.id !in state.completedQuestIds }
        val totalPenalty = missedQuests.sumOf { it.penaltyScore }

        val newScore = (state.totalScore - totalPenalty).coerceAtLeast(0)
        val newStreak = if (missedQuests.isEmpty()) state.streakDays + 1 else 0
        var newPenaltyEnd = state.penaltyEndTimestamp
        var penaltyReason = state.lastPenaltyReason

        if (totalPenalty >= 50 || (missedQuests.size == previousQuests.size && previousQuests.isNotEmpty())) {
            newPenaltyEnd = System.currentTimeMillis() + (2 * 60 * 60 * 1000L)
            penaltyReason = "تقصير في تدريبات يوم ${state.currentDate} (خصم -$totalPenalty نقطة)"
        }

        state = state.copy(
            totalScore = newScore,
            streakDays = newStreak,
            currentDate = todayStr,
            completedQuestIds = emptySet(),
            completedNutritionIds = emptySet(),
            penaltyEndTimestamp = newPenaltyEnd,
            lastPenaltyReason = penaltyReason
        )
        saveState(state)
        return state
    }

    fun toggleQuest(quest: WorkoutQuest): SystemState {
        val state = checkAndProcessMidnightRollover()
        val isNowCompleted = quest.id !in state.completedQuestIds
        val updatedSet = if (isNowCompleted) state.completedQuestIds + quest.id else state.completedQuestIds - quest.id
        val delta = if (isNowCompleted) quest.rewardScore else -quest.rewardScore

        val newState = state.copy(
            totalScore = (state.totalScore + delta).coerceAtLeast(0),
            strScore = if (quest.statType == StatType.STR) (state.strScore + delta).coerceAtLeast(0) else state.strScore,
            htScore = if (quest.statType == StatType.HT) (state.htScore + delta).coerceAtLeast(0) else state.htScore,
            corScore = if (quest.statType == StatType.COR) (state.corScore + delta).coerceAtLeast(0) else state.corScore,
            endScore = if (quest.statType == StatType.END) (state.endScore + delta).coerceAtLeast(0) else state.endScore,
            completedQuestIds = updatedSet
        )
        saveState(newState)
        return newState
    }

    fun toggleNutritionQuest(quest: NutritionQuest): SystemState {
        val state = checkAndProcessMidnightRollover()
        val isNowCompleted = quest.id !in state.completedNutritionIds
        val updatedSet = if (isNowCompleted) state.completedNutritionIds + quest.id else state.completedNutritionIds - quest.id
        val delta = if (isNowCompleted) quest.rewardScore else -quest.rewardScore

        val newState = state.copy(
            totalScore = (state.totalScore + delta).coerceAtLeast(0),
            completedNutritionIds = updatedSet
        )
        saveState(newState)
        return newState
    }

    fun toggleClaimReward(rewardId: String): SystemState {
        val state = loadState()
        val updated = if (rewardId in state.claimedRewardIds) {
            state.claimedRewardIds - rewardId
        } else {
            state.claimedRewardIds + rewardId
        }
        val newState = state.copy(claimedRewardIds = updated)
        saveState(newState)
        return newState
    }

    fun setStudyMode(enabled: Boolean): SystemState {
        val state = loadState().copy(isStudyModeEnabled = enabled)
        saveState(state)
        return state
    }
}
