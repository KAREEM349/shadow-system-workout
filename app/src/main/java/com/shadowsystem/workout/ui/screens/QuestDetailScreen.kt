package com.shadowsystem.workout.ui.screens

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowsystem.workout.domain.engine.WorkoutQuest
import com.shadowsystem.workout.ui.theme.*
import kotlinx.coroutines.delay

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
                Text("المكافأة: +${quest.rewardScore} نقطة", color = SystemGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("الخصم عند التفويت: ${quest.penaltyScore}", color = PenaltyCrimson, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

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

                        // مؤقت العد التنازلي التفاعلي للتمارين التي تطلب وقتاً
                        if (exercise.durationSeconds != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            ExerciseCountdownTimer(
                                durationSeconds = exercise.durationSeconds,
                                totalSets = exercise.totalSets
                            )
                        }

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
                text = if (quest.isCompleted) "تم إنجاز المهمة ✓ (اضغط للإلغاء)" else "تحديد المهمة كمكتملة (+${quest.rewardScore} نقطة)",
                color = if (quest.isCompleted) ShadowBackground else TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun ExerciseCountdownTimer(
    durationSeconds: Int,
    totalSets: Int
) {
    var timeLeft by remember(durationSeconds) { mutableIntStateOf(durationSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var completedSets by remember { mutableIntStateOf(0) }
    var finishedSetBanner by remember { mutableStateOf(false) }

    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    // إبقاء الشاشة مضاءة أثناء عمل المؤقت حتى لا تُغلق أثناء التمرين
    DisposableEffect(isRunning) {
        view.keepScreenOn = isRunning
        onDispose {
            view.keepScreenOn = false
        }
    }

    LaunchedEffect(isRunning, timeLeft) {
        if (isRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
            if (timeLeft == 0) {
                isRunning = false
                completedSets += 1
                finishedSetBanner = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                runCatching {
                    val tone = ToneGenerator(AudioManager.STREAM_ALARM, 90)
                    tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)
                }
            }
        }
    }

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)
    val progress = if (durationSeconds > 0) timeLeft.toFloat() / durationSeconds.toFloat() else 0f

    Card(
        colors = CardDefaults.cardColors(containerColor = ShadowBackground),
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                finishedSetBanner && timeLeft == 0 -> SystemGreen
                isRunning -> MonarchPurpleGlow
                else -> SystemCyan.copy(alpha = 0.6f)
            }
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = MonarchPurpleGlow, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مؤقت التمرين", color = MonarchPurpleGlow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "المجموعات: $completedSets / $totalSets",
                    color = if (completedSets >= totalSets) SystemGreen else SystemAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = formattedTime,
                color = if (timeLeft == 0) SystemGreen else TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = if (timeLeft == 0) SystemGreen else MonarchPurpleGlow,
                trackColor = ShadowCardBorder
            )

            if (finishedSetBanner && timeLeft == 0) {
                Text(
                    text = if (completedSets >= totalSets) {
                        "أحسنت! أنهيت كل المجموعات المطلوبة ✓"
                    } else {
                        "انتهت المجموعة! خذ راحة واضغط [إعادة] للمجموعة التالية."
                    },
                    color = SystemGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (timeLeft == 0) {
                            timeLeft = durationSeconds
                            finishedSetBanner = false
                            isRunning = true
                        } else {
                            isRunning = !isRunning
                            finishedSetBanner = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) SystemAmber else MonarchPurplePrimary
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (isRunning) ShadowBackground else TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            isRunning -> "إيقاف"
                            timeLeft == 0 -> "مجموعة جديدة"
                            timeLeft < durationSeconds -> "استكمال"
                            else -> "ابدأ المؤقت"
                        },
                        color = if (isRunning) ShadowBackground else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        isRunning = false
                        timeLeft = durationSeconds
                        finishedSetBanner = false
                    },
                    border = BorderStroke(1.dp, SystemCyan),
                    modifier = Modifier.weight(0.75f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "إعادة",
                        tint = SystemCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إعادة", color = SystemCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
