package com.paperfilter.app.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.paperfilter.app.data.PaperSettingsRepository
import com.paperfilter.app.overlay.OverlayController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Restores the filter and re-arms the schedule after a reboot. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = PaperSettingsRepository(appContext)
                val settings = repository.current()
                if (settings.scheduleEnabled) {
                    AlarmScheduler.schedule(
                        appContext,
                        settings.scheduleStartMinutes,
                        settings.scheduleEndMinutes
                    )
                }
                if (settings.enabled && Settings.canDrawOverlays(appContext)) {
                    OverlayController.start(appContext)
                }
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}
