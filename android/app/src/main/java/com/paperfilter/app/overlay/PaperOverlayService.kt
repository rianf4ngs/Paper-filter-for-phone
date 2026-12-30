package com.paperfilter.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.paperfilter.app.MainActivity
import com.paperfilter.app.R
import com.paperfilter.app.data.PaperSettings
import com.paperfilter.app.data.PaperSettingsRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Foreground service that owns the paper overlay window. It stays alive while
 * the filter is enabled and re-draws the overlay instantly whenever the user
 * moves a slider in the app.
 */
class PaperOverlayService : LifecycleService() {

    private lateinit var windowManager: WindowManager
    private var overlayView: PaperOverlayView? = null
    private val repository by lazy { PaperSettingsRepository(this) }

    override fun onBind(intent: Intent?): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForegroundCompat()
        observeSettings()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_STOP -> {
                hideOverlay()
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    private fun observeSettings() {
        lifecycleScope.launch {
            repository.settings.collectLatest { settings ->
                if (settings.enabled && Settings.canDrawOverlays(this@PaperOverlayService)) {
                    showOverlay(settings)
                } else {
                    hideOverlay()
                    if (!settings.enabled) stopSelf()
                }
            }
        }
    }

    private fun showOverlay(settings: PaperSettings) {
        val view = overlayView ?: PaperOverlayView(this).also { overlayView = it }
        view.apply(settings)
        if (view.parent == null) {
            try {
                windowManager.addView(view, buildLayoutParams())
            } catch (e: Exception) {
                // Overlay permission was revoked, or the window is no longer valid.
                overlayView = null
                return
            }
        }
        updateNotification(true)
    }

    private fun hideOverlay() {
        val view = overlayView ?: return
        try {
            if (view.parent != null) windowManager.removeView(view)
        } catch (_: Exception) {
            // Already detached.
        }
        overlayView = null
    }

    private fun buildLayoutParams(): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                or WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        return params
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun startForegroundCompat() {
        val notification = buildNotification(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } catch (e: Exception) {
                startForeground(NOTIFICATION_ID, notification)
            }
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(active: Boolean) {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(active))
    }

    private fun buildNotification(active: Boolean): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            pendingFlags()
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, PaperOverlayService::class.java).setAction(ACTION_STOP),
            pendingFlags()
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_paper)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(if (active) R.string.notif_on else R.string.notif_off))
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentIntent)
            .addAction(
                R.drawable.ic_stat_paper,
                getString(R.string.action_turn_off),
                stopIntent
            )
            .build()
    }

    private fun pendingFlags(): Int =
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    companion object {
        const val ACTION_START = "com.paperfilter.app.action.START"
        const val ACTION_STOP = "com.paperfilter.app.action.STOP"
        private const val CHANNEL_ID = "paper_filter"
        private const val NOTIFICATION_ID = 1001
    }
}
