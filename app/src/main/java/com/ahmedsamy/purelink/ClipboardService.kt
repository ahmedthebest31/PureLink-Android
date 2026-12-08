@file:Suppress("DEPRECATION")

package com.ahmedsamy.purelink

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ClipboardManager.OnPrimaryClipChangedListener
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.edit
import com.ahmedsamy.purelink.data.HistoryRepository
import com.ahmedsamy.purelink.utils.FeedbackUtils
import com.ahmedsamy.purelink.utils.SmartCommands
import com.ahmedsamy.purelink.utils.UrlCleaner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@SuppressLint("AccessibilityPolicy")
class ClipboardService : AccessibilityService() {

    companion object {
        private const val TAG = "PureLinkService"
    }

    private lateinit var clipboard: ClipboardManager
    private lateinit var historyRepository: HistoryRepository
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val handler = Handler(Looper.getMainLooper())

    // Flag to prevent re-entry when we modify the clipboard ourselves
    @Volatile private var isProcessing = false

    private val clipListener = OnPrimaryClipChangedListener {
        Log.d(TAG, "Clipboard changed! isProcessing=$isProcessing")
        try {
            checkAndClean()
        } catch (e: Exception) {
            Log.e(TAG, "Error in checkAndClean", e)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Service connected!")
        try {
            clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            historyRepository = HistoryRepository(this)
            clipboard.addPrimaryClipChangedListener(clipListener)
            val prefs = getSharedPreferences("PureLinkPrefs", Context.MODE_PRIVATE)
            if (!prefs.contains("monitoring_active")) {
                prefs.edit { putBoolean("monitoring_active", true) }
            }
        } catch (e: Exception) {
            // A failed init in a system callback must not take the whole process down.
            Log.e(TAG, "Failed to start clipboard monitoring", e)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        if (::clipboard.isInitialized) {
            clipboard.removePrimaryClipChangedListener(clipListener)
        }
        // Drop any pending "reset the guard flag" callback so nothing runs after the service is gone.
        handler.removeCallbacksAndMessages(null)
        scope.cancel()
    }

    private fun checkAndClean() {
        if (isProcessing) {
            Log.d(TAG, "Skipping - already processing")
            return
        }

        val prefs = getSharedPreferences("PureLinkPrefs", Context.MODE_PRIVATE)
        val isMonitoringActive = prefs.getBoolean("monitoring_active", true)

        if (!isMonitoringActive) {
            Log.d(TAG, "Skipping - monitoring inactive")
            return
        }

        if (!clipboard.hasPrimaryClip()) {
            Log.d(TAG, "Skipping - no primary clip")
            return
        }

        val clipLabel = clipboard.primaryClip?.description?.label?.toString() ?: ""
        Log.d(TAG, "Clip label: '$clipLabel'")
        if (clipLabel.contains("PureLink", ignoreCase = true)) {
            Log.d(TAG, "Skipping - already cleaned by PureLink")
            return
        }

        val item = try {
            clipboard.primaryClip?.getItemAt(0)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting clip item", e)
            return
        }
        val text = item?.text?.toString()

        if (text.isNullOrBlank()) {
            Log.d(TAG, "Skipping - text is null or blank")
            return
        }

        scope.launch {
            try {
                isProcessing = true
                Log.d(TAG, "Processing clipboard content...")

                val smartCommandsEnabled = prefs.getBoolean("smart_commands", false)
                if (smartCommandsEnabled) {
                    val cmdResult = SmartCommands.parseAndExecute(text, this@ClipboardService)
                    if (cmdResult != null) {
                        Log.d(TAG, "Smart command matched")
                        val newClip = ClipData.newPlainText(getString(R.string.clipboard_label), cmdResult.output)
                        clipboard.setPrimaryClip(newClip)
                        FeedbackUtils.performHapticFeedback(this@ClipboardService)
                        FeedbackUtils.showToast(this@ClipboardService, getString(cmdResult.toastResId))
                        return@launch
                    }
                }

                Log.d(TAG, "No smart command matched. Processing URLs...")
                
                val unshortenEnabled = prefs.getBoolean("unshorten", false)
                val youtubeShortsEnabled = prefs.getBoolean("youtube_shorts", true)
                val ignoreListRaw = prefs.getString("ignore_list", "") ?: ""
                val ignoreList = if (ignoreListRaw.isBlank()) emptySet() else ignoreListRaw.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
                val cloudBoostEnabled = prefs.getBoolean("cloud_boost", false)
                val result = UrlCleaner.processText(text, unshortenEnabled, youtubeShortsEnabled, ignoreList, cloudBoostEnabled)
                val cleaned = result.resultText

                if (cleaned != text) {
                    Log.d(TAG, "Found dirty URLs. Cleaning...")
                    val newClip = ClipData.newPlainText(getString(R.string.clipboard_label), cleaned)
                    clipboard.setPrimaryClip(newClip)
                    
                    try {
                        historyRepository.addUrl(cleaned)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to save history", e)
                    }
                    
                    notifyUser()
                } else {
                    Log.d(TAG, "Skipping - no changes needed after processing")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed during background processing", e)
            } finally {
                // Reset flag after delay
                handler.postDelayed({
                    isProcessing = false
                    Log.d(TAG, "Reset isProcessing = false")
                }, 500)
            }
        }
    }

    private fun notifyUser() {
        FeedbackUtils.performHapticFeedback(this)
        FeedbackUtils.showToast(this, getString(R.string.toast_cleaned))
    }
}