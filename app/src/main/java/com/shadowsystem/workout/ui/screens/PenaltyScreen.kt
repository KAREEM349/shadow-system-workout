package com.shadowsystem.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowsystem.workout.data.local.SystemState
import com.shadowsystem.workout.ui.theme.*

@Composable
fun PenaltyScreen(state: SystemState) {
    val remainingMins = if (state.isPenaltyActive) {
        ((state.penaltyEndTimestamp - System.currentTimeMillis()) / 60000L).coerceAtLeast(1L)
    } else 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShadowBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("[ منطقة العقاب والالتزام ]", color = PenaltyCrimson, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Card(
            colors = CardDefaults.cardColors(containerColor = if (state.isPenaltyActive) PenaltyDarkBg else ShadowSurfaceCard),
            border = BorderStroke(1.5.dp, if (state.isPenaltyActive) PenaltyCrimson else SystemGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (state.isPenaltyActive) "الحالة: وضع العقاب مُفعّل!" else "الحالة: آمن (لا توجد عقوبة نشطة)",
                    color = if (state.isPenaltyActive) PenaltyCrimson else SystemGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (state.isPenaltyActive) {
                    Text("الوقت المتبقي لفك الحظر: $remainingMins دقيقة", color = TextPrimary, fontSize = 14.sp)
                    if (state.lastPenaltyReason.isNotBlank()) {
                        Text("السبب: ${state.lastPenaltyReason}", color = TextSecondary, fontSize = 12.sp)
                    }
                } else {
                    Text("سلسلة الالتزام الحالية (Streak): ${state.streakDays} يوم", color = TextPrimary, fontSize = 14.sp)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, ShadowCardBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("التطبيقات المستهدفة بالحظر (ساعتان):", color = MonarchPurpleGlow, fontWeight = FontWeight.Bold)
                Text("1. تيك توك (TikTok)", color = TextPrimary, fontSize = 14.sp)
                Text("2. يوتيوب (YouTube)", color = TextPrimary, fontSize = 14.sp)
                Text("3. فيسبوك (Facebook)", color = TextPrimary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "يُفعّل الحظر تلقائياً الساعة 12:00 منتصف الليل إذا تم خصم 50 نقطة أو أكثر بسبب تفويت التمارين (مهام الأكل اختيارية ولا تسبب عقوبة).",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
