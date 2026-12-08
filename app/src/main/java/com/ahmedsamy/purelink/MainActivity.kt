package com.ahmedsamy.purelink

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.res.Configuration
import android.graphics.Color
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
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
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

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
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateServiceEnabled(isAccessibilityServiceEnabled())

        // Handle intents that arrived while paused
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null || intent === lastHandledIntent) return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)
        if (!text.isNullOrEmpty()) {
            lastHandledIntent = intent
            viewModel.handleIncomingText(text)
        }
    }

    private fun handleServiceClick() {
        if (!isBatteryOptimized()) {
            askForBatteryOptimization()
        } else if (!isAccessibilityServiceEnabled()) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, getString(R.string.service_enable_prompt), Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, getString(R.string.service_already_running), Toast.LENGTH_SHORT).show()
        }
    }

    private fun isBatteryOptimized(): Boolean {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    @SuppressLint("BatteryLife")
    private fun askForBatteryOptimization() {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = "package:$packageName".toUri()
            startActivity(intent)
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
