package com.ahmedsamy.purelink

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.content.Context
import androidx.core.content.edit
import com.ahmedsamy.purelink.utils.FeedbackUtils

class PureLinkTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()

        // 1. قراءة الحالة الحالية
        val prefs = getSharedPreferences("PureLinkPrefs", Context.MODE_PRIVATE)
        val isActive = prefs.getBoolean("monitoring_active", true)

        // 2. عكس الحالة (لو شغال اطفيه، والعكس)
        val newState = !isActive
        prefs.edit { putBoolean("monitoring_active", newState) }

        // 3. تحديث شكل الزرار فوراً
        updateTileState()

        // 4. رسالة للمستخدم
        val stateMsgId = if (newState) R.string.toast_monitor_on else R.string.toast_monitor_paused
        FeedbackUtils.showToast(this, getString(stateMsgId))
        FeedbackUtils.performHapticFeedback(this)
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val prefs = getSharedPreferences("PureLinkPrefs", Context.MODE_PRIVATE)
        val isActive = prefs.getBoolean("monitoring_active", true)

        // التأكد إن خدمة النظام نفسها شغالة
        if (isAccessibilityServiceEnabled()) {
            if (isActive) {
                tile.state = Tile.STATE_ACTIVE
                tile.label = getString(R.string.tile_active)
            } else {
                tile.state = Tile.STATE_INACTIVE
                tile.label = getString(R.string.tile_paused)
            }
        } else {
            // لو الخدمة الرئيسية مقفولة من الإعدادات، نبه المستخدم
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = getString(R.string.tile_disabled)
        }
        tile.icon = tileIcon()
        tile.updateTile()
    }

    /**
     * Quick Settings panels usually tint tile icons themselves, but a few skins do not, so the
     * glyph also gets an explicit black or white tint from the current system theme.
     */
    private fun tileIcon(): Icon {
        val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        return Icon.createWithResource(this, R.drawable.ic_tile_purelink).apply {
            setTint(if (night) Color.WHITE else Color.BLACK)
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val prefString = android.provider.Settings.Secure.getString(
            contentResolver,
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        val serviceId = "$packageName/$packageName.ClipboardService"
        return prefString != null && prefString.contains(serviceId)
    }
}
