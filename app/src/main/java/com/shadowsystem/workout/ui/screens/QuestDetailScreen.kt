package com.shadowsystem.workout.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowsystem.workout.domain.engine.WorkoutQuest
import com.shadowsystem.workout.ui.theme.*

@Composable
fun QuestDetailScreen(
    quest: WorkoutQuest,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShadowBackground)
            .padding(16.dp)
    ) {
        // Header with Back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowForward, contentDescription = "رجوع", tint = SystemCyan)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("[ تفاصيل المهمة ]", color = MonarchPurpleGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(quest.title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Score & Status summary
        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, MonarchPurpleGlow.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("المكافأة: +${quest.rewardScore} EXP", color = SystemGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("الخصم عند التفويت: -${quest.penaltyScore}", color = PenaltyCrimson, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Exercises List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(quest.exercises) { exercise ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
                    border = BorderStroke(1.dp, ShadowCardBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(exercise.name, color = SystemCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("العدات والمجموعات: ${exercise.setsAndReps}", color = SystemAmber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("العضلة المستهدفة: ${exercise.targetMuscle}", color = MonarchPurpleGlow, fontSize = 12.sp)

                        HorizontalDivider(color = ShadowCardBorder)

                        Text("طريقة الأداء الصحيحة:", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(exercise.howToDo, color = TextSecondary, fontSize = 13.sp, lineHeight = 20.sp)

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(exercise.imageGuideUrl))
                                context.startActivity(intent)
                            },
                            border = BorderStroke(1.dp, SystemCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("فتح صورة وتوضيح التمرين على النت", color = SystemCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onToggleComplete,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (quest.isCompleted) SystemGreen else MonarchPurplePrimary
            ),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (quest.isCompleted) "تم إنجاز المهمة ✓ (اضغط للإلغاء)" else "تحديد المهمة كمكتملة (+${quest.rewardScore} EXP)",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
