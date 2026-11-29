package com.pajonline.buywiseai.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar
import java.util.TimeZone

/**
 * Schedules and dispatches the Daily Shopping Knowledge Hub article notification
 * at exactly 8:00 PM IST (Indian Standard Time / Asia/Kolkata timezone).
 */
class DailyKnowledgeNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        Log.i(TAG, "Daily 8:00 PM IST Knowledge Hub Notification Fired")

        try {
            val encodedTitle = java.net.URLEncoder.encode("Shopping Knowledge Hub", "UTF-8")
            val encodedUrl = java.net.URLEncoder.encode("https://buywiseai.pajonline.co.in/knowledge", "UTF-8")
            val targetRoute = "web_viewer/$encodedTitle/$encodedUrl"

            BuyWiseNotificationManager.showNotification(
                context = context,
                title = "📚 Today's Shopping Guide (8 PM Daily)",
                message = "New verified shopping guide: Spot fake discounts, verify live coupons & grab lowest prices!",
                type = "PRICE_ALERT_KNOWLEDGE",
                targetRoute = targetRoute,
                notificationId = 8888
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to display 8 PM daily notification: ${e.message}")
        }

        // Reschedule automatically for tomorrow 8:00 PM IST
        scheduleDaily8pmNotification(context)
    }

    companion object {
        private const val TAG = "DailyKnowledgeReceiver"
        private const val REQUEST_CODE = 80020

        fun scheduleDaily8pmNotification(context: Context) {
            try {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(context, DailyKnowledgeNotificationReceiver::class.java)
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                // Calculate next 8:00 PM (20:00) IST
                val istZone = TimeZone.getTimeZone("Asia/Kolkata")
                val calendar = Calendar.getInstance(istZone).apply {
                    set(Calendar.HOUR_OF_DAY, 20)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                // If 8:00 PM IST has already passed today, advance to tomorrow 8:00 PM
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendar.timeInMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendar.timeInMillis,
                            pendingIntent
                        )
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
                Log.i(TAG, "Daily 8:00 PM IST knowledge notification scheduled for: ${calendar.time}")
            } catch (e: Exception) {
                Log.w(TAG, "Error scheduling daily 8 PM notification: ${e.message}")
            }
        }
    }
}
