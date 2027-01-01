package com.shadowsystem.workout.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("[ إعدادات النظام والصلاحيات ]", color = SystemCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // نظام التنبيهات الذكي
        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, SystemGreen.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("نظام تنبيهات التمارين (تلقائي):", color = SystemGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("• تنبيه دوري كل ساعة (من 9 ص حتى 9 م) طالما هناك تمارين لم تُنجز اليوم، ويتوقف تلقائياً بمجرد إتمامها.", color = TextPrimary, fontSize = 12.sp)
                Text("• تحذير أول الساعة 10:00 مساءً (قبل منتصف الليل بساعتين).", color = TextPrimary, fontSize = 12.sp)
                Text("• تحذير أخير الساعة 11:15 مساءً (قبل تفعيل منطقة العقاب بـ 45 دقيقة).", color = PenaltyCrimson, fontSize = 12.sp)
            }
        }

        // 1. Accessibility
        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, MonarchPurpleGlow.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. خدمة إمكانية الوصول (Accessibility)", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("لمراقبة فتح تيك توك ويوتيوب وفيسبوك وطردها فوراً وقت العقوبة.", color = TextSecondary, fontSize = 12.sp)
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

        // 2. Overlay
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

        // 3. Notification Listener (Study Mode)
        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.dp, SystemAmber.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("3. صلاحية الوصول للإشعارات (لوضع المذاكرة)", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("تُستخدم عند تشغيل زر [وضع المذاكرة] لكتم جميع الإشعارات باستثناء واتساب.", color = TextSecondary, fontSize = 12.sp)
                Button(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SystemAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تفعيل الوصول للإشعارات", color = ShadowBackground, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // توقيع المطور Kareem Fayez
        Card(
            colors = CardDefaults.cardColors(containerColor = ShadowSurfaceCard),
            border = BorderStroke(1.5.dp, MonarchPurpleGlow),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "صنع بواسطة Kareem Fayez",
                    color = MonarchPurpleGlow,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Shadow System • الإصدار 5.0",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
