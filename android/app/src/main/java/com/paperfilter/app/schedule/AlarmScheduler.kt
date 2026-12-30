package com.paperfilter.app.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/** One-shot alarms that flip the filter on/off at the user's chosen times. */
object AlarmScheduler {

    const val ACTION_START = "com.paperfilter.app.action.START_FILTER"
    const val ACTION_STOP = "com.paperfilter.app.action.STOP_FILTER"

    fun schedule(context: Context, startMinutes: Int, endMinutes: Int) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        manager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, nextTrigger(startMinutes), pending(context, ACTION_START)
        )
        manager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, nextTrigger(endMinutes), pending(context, ACTION_STOP)
        )
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        manager.cancel(pending(context, ACTION_START))
        manager.cancel(pending(context, ACTION_STOP))
    }

    private fun pending(context: Context, action: String): PendingIntent {
        val intent = Intent(context, ScheduleReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun nextTrigger(minutesOfDay: Int): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, (minutesOfDay / 60).coerceIn(0, 23))
            set(Calendar.MINUTE, (minutesOfDay % 60).coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }
}
