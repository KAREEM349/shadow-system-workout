package com.shadowsystem.workout.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowsystem.workout.ui.theme.*

@Composable
fun SettingsScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShadowBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("[ إعدادات النظام والصلاحيات ]", color = SystemCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Text(
            "لكي يعمل قفل التطبيقات (تيك توك، يوتيوب، فيسبوك) تلقائياً في منطقة العقاب، يجب تفعيل الصلاحيتين التاليتين:",
            color = TextSecondary,
            fontSize = 13.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, MonarchPurpleGlow.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. خدمة إمكانية الوصول (Accessibility)", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("لمراقبة فتح التطبيقات الثلاثة وطردها فوراً وقت العقوبة.", color = TextSecondary, fontSize = 12.sp)
                Button(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MonarchPurplePrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("فتح إعدادات إمكانية الوصول")
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, SystemCyan.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("2. الظهور فوق التطبيقات الأخرى (Overlay)", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("لإظهار شاشة تحذير [منطقة العقاب] الحمراء عند محاولة فتح تطبيق محظور.", color = TextSecondary, fontSize = 12.sp)
                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SystemCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تفعيل الظهور فوق التطبيقات", color = ShadowBackground, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
