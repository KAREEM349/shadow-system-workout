package com.shadowsystem.workout.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.LinearLayout
import android.widget.TextView

class AppBlockerService : AccessibilityService() {

    private val blockedPackages = setOf(
        "com.zhiliaoapp.musically",   // TikTok (Global)
        "com.ss.android.ugc.trill",   // TikTok (MENA / Egypt)
        "com.google.android.youtube", // YouTube
        "com.facebook.katana"         // Facebook
    )

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return

        if (packageName in blockedPackages && isPenaltyActive()) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            if (Settings.canDrawOverlays(this)) {
                showPenaltyOverlay()
            }
        }
    }

    private fun isPenaltyActive(): Boolean {
        val prefs = getSharedPreferences("shadow_system_prefs", Context.MODE_PRIVATE)
        val penaltyEndTime = prefs.getLong("penalty_end_timestamp", 0L)
        return System.currentTimeMillis() < penaltyEndTime
    }

    private fun getRemainingMinutes(): Long {
        val prefs = getSharedPreferences("shadow_system_prefs", Context.MODE_PRIVATE)
        val remainingMillis = prefs.getLong("penalty_end_timestamp", 0L) - System.currentTimeMillis()
        return (remainingMillis / 60000L).coerceAtLeast(1L)
    }

    private fun showPenaltyOverlay() {
        if (overlayView != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F21A050A"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "[ منطقة العقاب - PENALTY ZONE ]"
            textSize = 22f
            setTextColor(Color.parseColor("#EF4444"))
            gravity = Gravity.CENTER
        }

        val message = TextView(this).apply {
            text = """
                تم حظر هذا التطبيق بسبب التقصير في التدريب اليومي.
                الوقت المتبقي لرفع العقوبة: ${getRemainingMinutes()} دقيقة.
            """.trimIndent()
            textSize = 16f
            setTextColor(Color.parseColor("#F8FAFC"))
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(message)
        layout.postDelayed({ removeOverlay() }, 3000)

        overlayView = layout
        try {
            windowManager?.addView(overlayView, params)
        } catch (_: Exception) {
            overlayView = null
        }
    }

    private fun removeOverlay() {
        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {
            }
            overlayView = null
        }
    }

    override fun onInterrupt() {
        removeOverlay()
    }
}
