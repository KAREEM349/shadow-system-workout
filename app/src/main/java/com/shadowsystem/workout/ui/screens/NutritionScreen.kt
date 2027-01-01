package com.shadowsystem.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.shadowsystem.workout.data.local.SystemState
import com.shadowsystem.workout.domain.engine.NutritionEngine
import com.shadowsystem.workout.domain.engine.NutritionQuest
import com.shadowsystem.workout.ui.components.SystemCheckBox
import com.shadowsystem.workout.ui.theme.*

@Composable
fun NutritionScreen(
    state: SystemState,
    nutritionQuests: List<NutritionQuest>,
    onToggleNutrition: (NutritionQuest) -> Unit,
    onToggleClaimReward: (String) -> Unit
) {
    val rewards = NutritionEngine.getAvailableRewards()
    var openedMeal by remember { mutableStateOf<NutritionQuest?>(null) }

    // نافذة صغيرة (صفحة مصغرة) عند الضغط على أي وجبة لعرض الأكل الموفر والبدائل
    openedMeal?.let { meal ->
        MealAlternativesDialog(
            meal = meal,
            onDismiss = { openedMeal = null }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShadowBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Text("[ نظام التغذية الموفر والنمو ]", color = SystemGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "كل مهام الأكل هنا اختيارية (تزودلك نقاط بونص فقط ولا تخصم منك شيئاً لو لم تتوفر). اضغط على أي وجبة لعرض الأكل الموفر والبدائل.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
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
                        MacroPill("السعرات المستهدفة", "${NutritionEngine.TARGET_CALORIES} كالوري", SystemCyan, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        MacroPill("البروتين اليومي", "${NutritionEngine.TARGET_PROTEIN_G} جم", SystemGreen, Modifier.weight(1f))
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
            Text("[ وجبات اليوم الموفرة | بونص اختياري ]", color = MonarchPurpleGlow, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        items(nutritionQuests, key = { it.id }) { quest ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (quest.isCompleted) Color(0xFF0E241B) else ShadowSurfaceCard
                ),
                border = BorderStroke(1.5.dp, if (quest.isCompleted) SystemGreen else ShadowCardBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openedMeal = quest }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SystemCheckBox(
                        checked = quest.isCompleted,
                        accentColor = SystemCyan,
                        onToggle = { onToggleNutrition(quest) }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "اختياري • بونص +${quest.rewardScore}",
                                color = SystemGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("بدون خصم", color = TextSecondary, fontSize = 11.sp)
                        }
                        Text(quest.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(quest.macrosSummary, color = SystemAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(quest.shortSummary, color = TextSecondary, fontSize = 12.sp)
                        Text("اضغط لعرض الأكل الموفر والبدائل ◀", color = SystemCyan, fontSize = 11.sp)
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
private fun MealAlternativesDialog(
    meal: NutritionQuest,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.5.dp, SystemGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(meal.title, color = SystemGreen, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(meal.macrosSummary, color = SystemAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                HorizontalDivider(color = ShadowCardBorder)

                Text("1. الأكل الموفر (نفس الفائدة بأقل تكلفة):", color = SystemCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                meal.budgetOptions.forEach { item ->
                    Text("• $item", color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text("2. البدائل المتاحة (لو متوفرة في البيت):", color = MonarchPurpleGlow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                meal.alternatives.forEach { alt ->
                    Text("• $alt", color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E241B)),
                    border = BorderStroke(1.dp, SystemGreen.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = meal.comboNote,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MonarchPurplePrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إغلاق", color = TextPrimary, fontWeight = FontWeight.Bold)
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
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
