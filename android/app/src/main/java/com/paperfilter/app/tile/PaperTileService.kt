package com.paperfilter.app.tile

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.paperfilter.app.R
import com.paperfilter.app.data.PaperSettingsRepository
import com.paperfilter.app.overlay.OverlayController
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** One-tap toggle from the Quick Settings panel. */
class PaperTileService : TileService() {

    private val repository by lazy { PaperSettingsRepository(this) }

    override fun onStartListening() {
        super.onStartListening()
        render(enabled = currentEnabled())
    }

    override fun onClick() {
        super.onClick()
        val newValue = !currentEnabled()
        runBlocking { repository.setEnabled(newValue) }
        if (newValue) OverlayController.start(this) else OverlayController.stop(this)
        render(newValue)
    }

    private fun currentEnabled(): Boolean =
        runBlocking { repository.settings.first().enabled }

    private fun render(enabled: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(R.string.tile_label)
        }
        tile.updateTile()
    }
}
