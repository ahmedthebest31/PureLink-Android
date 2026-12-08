package com.ahmedsamy.purelink.utils

import android.content.Context
import android.media.RingtoneManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.ahmedsamy.purelink.data.SettingsRepository

object FeedbackUtils {

    fun performHapticFeedback(context: Context) {
        val repo = SettingsRepository(context)
        if (repo.isVibrateEnabled()) {
            val vibrator = ContextCompat.getSystemService(context, Vibrator::class.java)
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createOneShot(20, 40))
            }
        }
        if (repo.isSoundEnabled()) {
            playConfirmationSound(context)
        }
    }

    /**
     * One short confirmation tone, taken from the user's own notification sound so it matches the
     * rest of the phone. Off by default; nothing plays unless the switch is on.
     */
    private fun playConfirmationSound(context: Context) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: return
            RingtoneManager.getRingtone(context.applicationContext, uri)?.play()
        } catch (_: Exception) {
            // A missing or broken system tone must never interrupt the action that asked for it.
        }
    }

    fun showToast(context: Context, message: String) {
        val repo = SettingsRepository(context)
        if (repo.isToastEnabled()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
