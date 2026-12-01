package com.pg.oneosui

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class OneOsQuickSettingsTile : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            label = "OneOS UI"
            updateTile()
        }
    }
    override fun onClick() {
        super.onClick()
        val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivityAndCollapse(launch)
    }
}
