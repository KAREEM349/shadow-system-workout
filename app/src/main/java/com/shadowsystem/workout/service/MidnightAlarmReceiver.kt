package com.shadowsystem.workout.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shadowsystem.workout.data.local.SystemStorage
import java.util.Calendar

class MidnightAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val storage = SystemStorage(context)
        val newState = storage.checkAndProcessMidnightRollover()

        if (newState.isPenaltyActive) {
            NotificationHelper.showSystemNotification(
                context = context,
                title = "[منطقة العقاب - PENALTY ZONE]",
                message = "تم خصم السكور وتفعيل حظر تيك توك ويوتيوب وفيسبوك لمدة ساعتين!",
                id = 200
            )
        } else {
            NotificationHelper.showSystemNotification(
                context = context,
                title = "[النظام]: يوم تدريبي جديد",
                message = "تم تحديث مهام التمرين والتغذية لليوم الجديد تلقائياً.",
                id = 201
            )
        }

        scheduleNextMidnight(context)
    }

    companion object {
        fun scheduleNextMidnight(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, MidnightAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val midnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 5)
                set(Calendar.MILLISECOND, 0)
            }

            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    midnight.timeInMillis,
                    pendingIntent
                )
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    midnight.timeInMillis,
                    pendingIntent
                )
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MidnightAlarmReceiver.scheduleNextMidnight(context)
            WorkoutReminderReceiver.scheduleAllReminders(context)
        }
    }
}
