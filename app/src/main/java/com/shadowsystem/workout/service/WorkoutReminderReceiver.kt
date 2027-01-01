package com.shadowsystem.workout.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shadowsystem.workout.data.local.SystemStorage
import com.shadowsystem.workout.domain.engine.WorkoutProgressionEngine
import java.time.LocalDate
import java.util.Calendar

class WorkoutReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_HOURLY
        val storage = SystemStorage(context)
        val state = storage.checkAndProcessMidnightRollover()
        val todayQuests = WorkoutProgressionEngine.generateDailyQuests(LocalDate.now(), state.level)
        val remainingCount = todayQuests.count { it.id !in state.completedQuestIds }

        when (type) {
            TYPE_HOURLY -> {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                // إرسال تنبيه كل ساعة من 9 صباحاً حتى 9 مساءً فقط إذا كان هناك تمارين غير مكتملة
                if (remainingCount > 0 && hour in 9..21) {
                    NotificationHelper.showSystemNotification(
                        context = context,
                        title = "[تنبيه النظام]: باقي $remainingCount تمارين اليوم",
                        message = "لا تزال لديك مهام تدريبية لم تُنجز بعد. ابدأ الآن للحفاظ على مستواك وسلسلة الالتزام!",
                        id = 301
                    )
                }
                scheduleNextHourlyReminder(context)
            }

            TYPE_WARNING_1 -> {
                if (remainingCount > 0) {
                    NotificationHelper.showSystemNotification(
                        context = context,
                        title = "[تحذير النظام]: تبقّى ساعتان على الساعة 12!",
                        message = "لديك $remainingCount تمارين غير مكتملة! أنجزها قبل منتصف الليل لتجنب خصم السكور وحظر تيك توك ويوتيوب وفيسبوك.",
                        id = 302
                    )
                }
                scheduleDailyWarning(context, 22, 0, REQ_WARNING_1, TYPE_WARNING_1)
            }

            TYPE_WARNING_2 -> {
                if (remainingCount > 0) {
                    NotificationHelper.showSystemNotification(
                        context = context,
                        title = "[تحذير أخير - منطقة العقاب]: متبقي 45 دقيقة فقط!",
                        message = "باقي $remainingCount تمارين! النظام سيفعّل الحظر لمدة ساعتين تلقائياً عند الساعة 12:00 منتصف الليل.",
                        id = 303
                    )
                }
                scheduleDailyWarning(context, 23, 15, REQ_WARNING_2, TYPE_WARNING_2)
            }
        }
    }

    companion object {
        private const val EXTRA_TYPE = "reminder_type"
        private const val TYPE_HOURLY = "hourly"
        private const val TYPE_WARNING_1 = "warning_1"
        private const val TYPE_WARNING_2 = "warning_2"

        private const val REQ_HOURLY = 2001
        private const val REQ_WARNING_1 = 2002
        private const val REQ_WARNING_2 = 2003

        fun scheduleAllReminders(context: Context) {
            scheduleNextHourlyReminder(context)
            scheduleDailyWarning(context, 22, 0, REQ_WARNING_1, TYPE_WARNING_1)  // 10:00 PM
            scheduleDailyWarning(context, 23, 15, REQ_WARNING_2, TYPE_WARNING_2) // 11:15 PM
        }

        private fun scheduleNextHourlyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, WorkoutReminderReceiver::class.java).apply {
                putExtra(EXTRA_TYPE, TYPE_HOURLY)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQ_HOURLY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val nextTrigger = System.currentTimeMillis() + (60 * 60 * 1000L) // بعد ساعة
            scheduleSafe(alarmManager, nextTrigger, pendingIntent)
        }

        private fun scheduleDailyWarning(
            context: Context,
            hour: Int,
            minute: Int,
            requestCode: Int,
            type: String
        ) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, WorkoutReminderReceiver::class.java).apply {
                putExtra(EXTRA_TYPE, type)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            scheduleSafe(alarmManager, cal.timeInMillis, pendingIntent)
        }

        private fun scheduleSafe(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }
}
