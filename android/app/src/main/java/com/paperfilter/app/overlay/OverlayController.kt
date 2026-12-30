package com.paperfilter.app.overlay

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/** Small helper so the UI, tile and schedulers all start/stop the overlay the same way. */
object OverlayController {

    fun start(context: Context) {
        val intent = Intent(context, PaperOverlayService::class.java)
            .setAction(PaperOverlayService.ACTION_START)
        try {
            ContextCompat.startForegroundService(context.applicationContext, intent)
        } catch (_: Exception) {
            // Background foreground-service restrictions on newer Android versions.
            // The setting is still persisted; the overlay starts next time the app is opened.
        }
    }

    fun stop(context: Context) {
        try {
            context.applicationContext.stopService(
                Intent(context, PaperOverlayService::class.java)
            )
        } catch (_: Exception) {
        }
    }
}
