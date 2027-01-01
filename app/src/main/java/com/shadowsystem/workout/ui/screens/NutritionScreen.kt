package com.shadowsystem.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowsystem.workout.data.local.SystemState
import com.shadowsystem.workout.domain.engine.NutritionEngine
import com.shadowsystem.workout.domain.engine.NutritionQuest
import com.shadowsystem.workout.ui.theme.*

@Composable
fun NutritionScreen(
    state: SystemState,
    nutritionQuests: List<NutritionQuest>,
    onToggleNutrition: (NutritionQuest) -> Unit,
    onToggleClaimReward: (String) -> Unit
) {
    val rewards = NutritionEngine.getAvailableRewards()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShadowBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Text("[ نظام التغذية والنمو ]", color = SystemGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "أهدافك اليومية لدعم بناء العضل والطول (مناسبة للتمرين المنزلي اليومي):",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        // Daily Macros Overview Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
                border = BorderStroke(1.5.dp, SystemGreen.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MacroPill("السعرات", "${NutritionEngine.TARGET_CALORIES} kcal", SystemCyan, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        MacroPill("البروتين", "${NutritionEngine.TARGET_PROTEIN_G} جم", SystemGreen, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MacroPill("الحد الأقصى للسكر", "${NutritionEngine.MAX_ADDED_SUGAR_G} جم", PenaltyCrimson, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        MacroPill("الماء اليومي", "${NutritionEngine.TARGET_WATER_LITERS} لتر", SystemAmber, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Text("[ مهام الأكل اليومية بالأمثلة ]", color = MonarchPurpleGlow, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        items(nutritionQuests, key = { it.id }) { quest ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (quest.isCompleted) Color(0xFF0E1F18) else ShadowSurfaceCard
                ),
                border = BorderStroke(1.dp, if (quest.isCompleted) SystemGreen else ShadowCardBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleNutrition(quest) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = quest.isCompleted,
                        onCheckedChange = { onToggleNutrition(quest) },
                        colors = CheckboxDefaults.colors(checkedColor = SystemGreen, uncheckedColor = SystemCyan)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(quest.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("+${quest.rewardScore} EXP", color = SystemAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(quest.macrosSummary, color = SystemCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(quest.exampleMeals, color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }

        // Food Rewards Section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("[ مكافآت الأكل والسكر - REWARDS ]", color = SystemAmber, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "سلسلة التزامك الحالية: ${state.streakDays} يوم | مستواك: LVL ${state.level}",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        items(rewards, key = { it.id }) { reward ->
            val unlocked = state.streakDays >= reward.requiredStreak && state.level >= reward.requiredLevel
            val claimed = reward.id in state.claimedRewardIds

            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
                border = BorderStroke(
                    1.dp,
                    when {
                        claimed -> SystemGreen
                        unlocked -> SystemAmber
                        else -> ShadowCardBorder
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(reward.title, color = if (unlocked) SystemAmber else TextSecondary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = if (unlocked) "مفتوحة ✓" else "مغلقة 🔒",
                            color = if (unlocked) SystemGreen else PenaltyCrimson,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(reward.description, color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(
                        "الشرط: التزام ${reward.requiredStreak} أيام متتالية + المستوى ${reward.requiredLevel}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    if (unlocked) {
                        Button(
                            onClick = { onToggleClaimReward(reward.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (claimed) ShadowCardBorder else SystemAmber
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (claimed) "تم استخدام المكافأة (اضغط لإعادة التفعيل)" else "صرف المكافأة اليوم!",
                                color = if (claimed) TextSecondary else ShadowBackground,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroPill(label: String, value: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(ShadowBackground, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Text(value, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
