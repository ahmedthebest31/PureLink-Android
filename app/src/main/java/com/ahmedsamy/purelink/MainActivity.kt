package com.ahmedsamy.purelink

import android.content.ClipboardManager
import android.content.res.Configuration
import android.graphics.Color
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ahmedsamy.purelink.data.SettingsRepository
import com.ahmedsamy.purelink.ui.MainScreen
import com.ahmedsamy.purelink.ui.theme.PureLinkTheme

import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Constraints
import com.ahmedsamy.purelink.workers.UpdateRulesWorker
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private var lastHandledIntent: Intent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("PureLinkPrefs", Context.MODE_PRIVATE)

        super.onCreate(savedInstanceState)
        applySystemBarStyle(SettingsRepository(applicationContext).getTheme())
        
        // Schedule Background Updates
        setupPeriodicUpdates()

        val clipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager

        viewModel =
            ViewModelProvider(this, MainViewModel.provideFactory(applicationContext, prefs, clipboardManager))[
                MainViewModel::class.java]

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            LaunchedEffect(uiState.selectedTheme) {
                applySystemBarStyle(uiState.selectedTheme)
            }
            PureLinkTheme(theme = uiState.selectedTheme) {
                MainScreen(
                    viewModel = viewModel,
                    onServiceClick = ::handleServiceClick,
                    onBatteryClick = ::handleBatteryClick,
                    onWhatsAppClick = ::openWhatsApp,
                    onTelegramClick = ::openTelegram
                )
            }
        }

        handleIncomingIntent(intent)
    }

    private fun setupPeriodicUpdates() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val updateRequest = PeriodicWorkRequestBuilder<UpdateRulesWorker>(7, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "UpdateRules",
            ExistingPeriodicWorkPolicy.KEEP,
            updateRequest
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Keep the activity's intent in sync, otherwise onResume replays the previous share.
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateServiceEnabled(isAccessibilityServiceEnabled())
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null || intent === lastHandledIntent) return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)
        if (!text.isNullOrEmpty()) {
            lastHandledIntent = intent
            viewModel.handleIncomingText(text)
        }
    }

    /**
     * Only ever called after the in-app prominent disclosure was accepted, so the user has read
     * what the service does before the system settings screen opens.
     */
    private fun handleServiceClick() {
        if (isAccessibilityServiceEnabled()) {
            Toast.makeText(this, getString(R.string.service_already_running), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, getString(R.string.service_enable_prompt), Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.toast_open_failed), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Optional battery tweak. The app no longer holds REQUEST_IGNORE_BATTERY_OPTIMIZATIONS and never
     * shows the exemption dialog: this just opens the system list and lets the user decide.
     */
    private fun handleBatteryClick() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.battery_opt_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices =
            Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
        return enabledServices != null &&
                enabledServices.contains("$packageName/$packageName.ClipboardService")
    }

    private fun openWhatsApp(text: String) {
        if (text.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_paste_number), Toast.LENGTH_SHORT).show()
            return
        }
        val number = text.replace("+", "").replace(" ", "").replace("-", "")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, "https://wa.me/$number".toUri()))
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.toast_whatsapp_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    private fun openTelegram(text: String) {
        if (text.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_paste_username), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val username = text.replace("@", "")
            startActivity(Intent(Intent.ACTION_VIEW, "https://t.me/$username".toUri()))
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.toast_telegram_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Keeps the status and navigation bar icons readable on all seven themes.
     *
     * enableEdgeToEdge() with no arguments follows the system dark mode, which says nothing about
     * the theme chosen inside the app: a dark theme on a light-mode phone used to get dark icons
     * on a dark bar. This re-applies the style whenever the selected theme changes.
     */
    private fun applySystemBarStyle(theme: String) {
        val style = if (isLightTheme(theme)) {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        } else {
            SystemBarStyle.dark(Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private fun isLightTheme(theme: String): Boolean = when (theme) {
        "light", "high_contrast" -> true
        "system" -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) !=
                Configuration.UI_MODE_NIGHT_YES
        else -> false
    }

}
