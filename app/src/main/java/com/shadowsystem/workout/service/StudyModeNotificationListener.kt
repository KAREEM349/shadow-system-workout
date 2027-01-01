package com.shadowsystem.workout.service

import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class StudyModeNotificationListener : NotificationListenerService() {

    private val allowedPackages = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "com.shadowsystem.workout",
        "com.android.incallui",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.incallui"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val prefs = getSharedPreferences("shadow_system_prefs_v3", Context.MODE_PRIVATE)
        val isStudyMode = prefs.getBoolean("study_mode_enabled", false)
        if (!isStudyMode) return

        // السماح بإشعارات واتساب والمكالمات والنظام فقط، وكتم باقي التطبيقات
        if (!sbn.isOngoing && sbn.packageName !in allowedPackages) {
            try {
                cancelNotification(sbn.key)
            } catch (_: Exception) {
            }
        }
    }
}
