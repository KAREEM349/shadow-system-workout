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
import com.shadowsystem.workout.domain.engine.StatType
import com.shadowsystem.workout.domain.engine.WorkoutProgressionEngine
import com.shadowsystem.workout.domain.engine.WorkoutQuest
import com.shadowsystem.workout.ui.theme.*
import java.time.LocalDate

@Composable
fun StatusScreen(
    state: SystemState,
    quests: List<WorkoutQuest>,
    onToggleQuest: (WorkoutQuest) -> Unit,
    onOpenQuestDetail: (WorkoutQuest) -> Unit
) {
    val rank = WorkoutProgressionEngine.getRank(state.level)
    val expInLevel = WorkoutProgressionEngine.expInCurrentLevel(state.totalScore)
    val completedCount = quests.count { it.isCompleted }
    val dayTitle = WorkoutProgressionEngine.getArabicDayName(LocalDate.now().dayOfWeek)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShadowBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
                border = BorderStroke(1.dp, SystemCyan.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "SYSTEM MODE // $dayTitle",
                        color = SystemCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "التاريخ: ${state.currentDate} • التحديث التلقائي الساعة 12:00 منتصف الليل",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
                border = BorderStroke(1.5.dp, MonarchPurpleGlow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("الصياد", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(rank.title, color = SystemAmber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("LVL", color = TextSecondary, fontSize = 12.sp)
                            Text("${state.level}", color = MonarchPurpleGlow, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("EXP / Score: ${state.totalScore}", color = SystemCyan, fontSize = 12.sp)
                        Text("$expInLevel / 300", color = TextSecondary, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { expInLevel / 300f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = MonarchPurpleGlow,
                        trackColor = ShadowCardBorder
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("STR", "القوة العضلية", state.strScore, PenaltyCrimson, Modifier.weight(1f))
                StatCard("HT", "الطول والقامة", state.htScore, SystemGreen, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("COR", "البطن والثبات", state.corScore, SystemAmber, Modifier.weight(1f))
                StatCard("END", "اللياقة والتحمل", state.endScore, SystemCyan, Modifier.weight(1f))
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PenaltyDarkBg),
                border = BorderStroke(1.dp, PenaltyCrimson.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "اضغط على أي مهمة لفتح الشرح المفصل ورابط صورة التمرين. تفويت التمارين يفعّل حظر تيك توك ويوتيوب وفيسبوك ساعتين.",
                    color = PenaltyCrimson,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("[ المهام اليومية | DAILY QUESTS ]", color = MonarchPurpleGlow, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("$completedCount / ${quests.size}", color = TextSecondary, fontSize = 13.sp)
            }
        }

        items(quests, key = { it.id }) { quest ->
            QuestCard(
                quest = quest,
                onToggle = { onToggleQuest(quest) },
                onOpenDetail = { onOpenQuestDetail(quest) }
            )
        }
    }
}

@Composable
private fun StatCard(code: String, label: String, score: Int, accent: Color, modifier: Modifier) {
    val statLevel = (score / 150) + 1
    Card(
        colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(code, color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("LVL $statLevel", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(label, color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (score % 150) / 150f },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = accent,
                trackColor = ShadowCardBorder
            )
        }
    }
}

@Composable
private fun QuestCard(
    quest: WorkoutQuest,
    onToggle: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val accent = when (quest.statType) {
        StatType.STR -> PenaltyCrimson
        StatType.HT -> SystemGreen
        StatType.COR -> SystemAmber
        StatType.END -> SystemCyan
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (quest.isCompleted) Color(0xFF0E1F18) else ShadowSurfaceCard
        ),
        border = BorderStroke(1.dp, if (quest.isCompleted) SystemGreen else accent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = quest.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = SystemGreen, uncheckedColor = accent)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("[${quest.statType.name}] إجباري", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("+${quest.rewardScore} EXP  |  -${quest.penaltyScore}", color = SystemAmber, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(quest.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(quest.description, color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("اضغط لعرض الشرح وصورة التمرين ◀", color = SystemCyan, fontSize = 11.sp)
            }
        }
    }
}
