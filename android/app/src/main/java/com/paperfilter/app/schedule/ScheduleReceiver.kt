package com.paperfilter.app.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.paperfilter.app.data.PaperSettingsRepository
import com.paperfilter.app.overlay.OverlayController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Fires when a scheduled start/end time is reached. */
class ScheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = PaperSettingsRepository(appContext)
                when (intent.action) {
                    AlarmScheduler.ACTION_START -> {
                        if (repository.current().scheduleEnabled) {
                            repository.setEnabled(true)
                            OverlayController.start(appContext)
                        }
                    }

                    AlarmScheduler.ACTION_STOP -> {
                        repository.setEnabled(false)
                        OverlayController.stop(appContext)
                    }
                }

                // Re-arm the next occurrence.
                val settings = repository.current()
                if (settings.scheduleEnabled) {
                    AlarmScheduler.schedule(
                        appContext,
                        settings.scheduleStartMinutes,
                        settings.scheduleEndMinutes
                    )
                }
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}
