package com.ahmedsamy.purelink

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ahmedsamy.purelink.data.HistoryItem
import com.ahmedsamy.purelink.data.HistoryRepository
import com.ahmedsamy.purelink.data.SettingsRepository
import com.ahmedsamy.purelink.utils.CloudBoost
import com.ahmedsamy.purelink.utils.DevTools
import com.ahmedsamy.purelink.utils.UrlCleaner
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.ahmedsamy.purelink.utils.FeedbackUtils

data class MainUiState(
        val isMonitoringActive: Boolean = true,
        val cleanCount: Int = 0,
        val unshortenCount: Int = 0,
        val filterCount: Int = 0,
        val inputText: String = "",
        val isServiceEnabled: Boolean = false,
        val unshortenEnabled: Boolean = false,
        val youtubeShortsEnabled: Boolean = true,
        val cloudBoostEnabled: Boolean = false,
        val smartCommandsEnabled: Boolean = false,
        val ignoreList: Set<String> = emptySet(),
        val vibrateEnabled: Boolean = true,
        val soundEnabled: Boolean = false,
        val toastEnabled: Boolean = true,
        val isResolving: Boolean = false,
        val toastMessage: ToastMessage? = null,
        val updateStatus: UpdateStatus = UpdateStatus.IDLE,
        val showWelcome: Boolean = false,
        val showAccessibilityDisclosure: Boolean = false,
        val showSmartCommandsHelp: Boolean = false,
        val selectedLanguage: String = "",
        val selectedTab: Int = 0,
        val selectedTheme: String = "matrix",
        val toolsOutputText: String = "",
        val showRatingDialog: Boolean = false,
        val showDonationDialog: Boolean = false
)

sealed class ToastMessage {
    /** A quantity string: [resId] is a plurals resource, [quantity] picks the grammatical form. */
    data class Quantity(val resId: Int, val quantity: Int, val args: List<Any> = emptyList()) : ToastMessage()

    data class Resource(val resId: Int, val args: List<Any> = emptyList()) : ToastMessage()
    data class Literal(val message: String) : ToastMessage()
}

enum class UpdateStatus {
    IDLE, LOADING, SUCCESS, ERROR
}
class MainViewModel(
        private val prefs: SharedPreferences,
        private val settingsRepository: SettingsRepository,
        private val clipboardManager: ClipboardManager,
        private val historyRepository: HistoryRepository,
        private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _historyList = MutableStateFlow<List<HistoryItem>>(emptyList())
    val historyList: StateFlow<List<HistoryItem>> = _historyList.asStateFlow()

    private val prefsListener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == "monitoring_active") {
                    _uiState.update {
                        it.copy(isMonitoringActive = prefs.getBoolean("monitoring_active", true))
                    }
                }
            }

    init {
        ensureFirstLaunchTime()
        loadInitialState()
        applyInitialLocale()
        loadHistory()
        checkWelcome()
        checkFeedbackDialogs()
        viewModelScope.launch {
             UrlCleaner.reloadRules(context)
        }
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    }

    private fun applyInitialLocale() {
        val lang = settingsRepository.getLanguage()
        if (lang.isNotEmpty()) {
            val appLocale = LocaleListCompat.forLanguageTags(lang)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }
    
    private fun checkWelcome() {
        val hasSeen = settingsRepository.hasSeenOnboarding()
        _uiState.update { it.copy(showWelcome = !hasSeen) }
    }

    fun markWelcomeSeen() {
        settingsRepository.setOnboardingSeen()
        _uiState.update { it.copy(showWelcome = false) }
    }

    /** The service is only requested after the user reads and accepts the prominent disclosure. */
    fun requestAccessibilityDisclosure() {
        _uiState.update { it.copy(showAccessibilityDisclosure = true) }
    }

    fun dismissAccessibilityDisclosure() {
        _uiState.update { it.copy(showAccessibilityDisclosure = false) }
    }

    fun updateRules() {
        _uiState.update { it.copy(updateStatus = UpdateStatus.LOADING) }
        viewModelScope.launch {
            val repo = com.ahmedsamy.purelink.data.RulesRepository(context)
            val success = repo.fetchAndSaveRules()
            if (success) {
                UrlCleaner.reloadRules(context)
                _uiState.update { it.copy(updateStatus = UpdateStatus.SUCCESS) }
            } else {
                _uiState.update { it.copy(updateStatus = UpdateStatus.ERROR) }
            }
        }
    }

    fun resetUpdateStatus() {
        _uiState.update { it.copy(updateStatus = UpdateStatus.IDLE) }
    }

    private fun loadInitialState() {
        _uiState.update {
            it.copy(
                    isMonitoringActive = prefs.getBoolean("monitoring_active", true),
                    cleanCount = prefs.getInt("stats_count", 0),
                    unshortenCount = prefs.getInt("stats_unshorten", 0),
                    filterCount = UrlCleaner.getFilterCount(),
                    unshortenEnabled = settingsRepository.isUnshortenEnabled(),
                    youtubeShortsEnabled = settingsRepository.isYoutubeShortsEnabled(),
                    cloudBoostEnabled = settingsRepository.isCloudBoostEnabled(),
                    smartCommandsEnabled = settingsRepository.isSmartCommandsEnabled(),
                    ignoreList = settingsRepository.getIgnoreList(),
                    vibrateEnabled = settingsRepository.isVibrateEnabled(),
                    soundEnabled = settingsRepository.isSoundEnabled(),
                    toastEnabled = settingsRepository.isToastEnabled(),
                    selectedLanguage = settingsRepository.getLanguage(),
                    selectedTheme = settingsRepository.getTheme()
            )
        }
    }

    fun setLanguage(lang: String) {
        settingsRepository.setLanguage(lang)
        _uiState.update { it.copy(selectedLanguage = lang) }
        
        val appLocale: LocaleListCompat = if (lang.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(lang)
        }
        AppCompatDelegate.setApplicationLocales(appLocale)
    }

    private fun loadHistory() {
        viewModelScope.launch {
            // A damaged or unreadable history database must not take the app down.
            try {
                _historyList.value = historyRepository.getRecentHistory()
            } catch (e: Exception) {
                _historyList.value = emptyList()
            }
        }
    }

    fun updateServiceEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isServiceEnabled = enabled) }
    }

    fun toggleMonitoring() {
        val newActive = !_uiState.value.isMonitoringActive
        prefs.edit { putBoolean("monitoring_active", newActive) }
    }

    fun updateInputText(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun pasteFromClipboard() {
        val clip = clipboardManager.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text?.toString() ?: ""
            _uiState.update { it.copy(inputText = text) }
        }
    }

    fun executeClean() {
        val text = _uiState.value.inputText
        if (text.isEmpty()) return

        _uiState.update {
            it.copy(isResolving = true, toastMessage = ToastMessage.Resource(R.string.btn_resolving))
        }

        viewModelScope.launch {
            try {
                val result = UrlCleaner.processText(
                    text,
                    _uiState.value.unshortenEnabled,
                    _uiState.value.youtubeShortsEnabled,
                    _uiState.value.ignoreList,
                    _uiState.value.cloudBoostEnabled
                )
                finalizeClean(result, text)
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isResolving = false) }
                showToast(ToastMessage.Resource(R.string.toast_error, listOf(e.message ?: "")))
            }
        }
    }

    private fun finalizeClean(result: UrlCleaner.ProcessingResult, originalText: String) {
        val cleanedText = result.resultText
        _uiState.update { it.copy(inputText = cleanedText, isResolving = false) }
        
        if (cleanedText != originalText) {
            copyToClipboard(cleanedText)
            
            if (result.cleanCount > 0 || result.unshortenCount > 0) {
                incrementStats(result.unshortenCount)
                checkFeedbackDialogs()
                viewModelScope.launch {
                    try {
                        historyRepository.addUrl(cleanedText)
                        loadHistory()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                
                if (result.unshortenCount > 0) {
                    showToast(ToastMessage.Quantity(R.plurals.toast_unshortened_plural, result.cleanCount, listOf(result.cleanCount, result.unshortenCount)))
                } else {
                    showToast(ToastMessage.Quantity(R.plurals.toast_cleaned_plural, result.cleanCount, listOf(result.cleanCount)))
                }
            } else {
                 // Technically shouldn't happen if cleanedText != originalText but for safety
                showToast(ToastMessage.Resource(R.string.toast_cleaned))
            }
        } else {
            // Text is the same. Was there a URL at all?
            if (originalText.contains("http", ignoreCase = true)) {
                showToast(ToastMessage.Resource(R.string.toast_nothing_to_clean))
            } else {
                showToast(ToastMessage.Resource(R.string.toast_no_links))
            }
        }
    }

    private fun incrementStats(unshortenDelta: Int = 0) {
        val newCount = _uiState.value.cleanCount + 1
        val newUnshorten = _uiState.value.unshortenCount + unshortenDelta
        prefs.edit {
            putInt("stats_count", newCount)
            putInt("stats_unshorten", newUnshorten)
        }
        _uiState.update { it.copy(cleanCount = newCount, unshortenCount = newUnshorten) }
    }

    fun setUnshortenEnabled(enabled: Boolean) {
        settingsRepository.setUnshortenEnabled(enabled)
        _uiState.update { it.copy(unshortenEnabled = enabled) }
    }

    fun setCloudBoostEnabled(enabled: Boolean) {
        settingsRepository.setCloudBoostEnabled(enabled)
        _uiState.update { it.copy(cloudBoostEnabled = enabled) }
    }

    fun setYoutubeShortsEnabled(enabled: Boolean) {
        settingsRepository.setYoutubeShortsEnabled(enabled)
        _uiState.update { it.copy(youtubeShortsEnabled = enabled) }
    }

    fun setIgnoreList(domains: Set<String>) {
        settingsRepository.setIgnoreList(domains)
        _uiState.update { it.copy(ignoreList = domains) }
    }

    fun setSmartCommandsEnabled(enabled: Boolean) {
        settingsRepository.setSmartCommandsEnabled(enabled)
        _uiState.update { it.copy(smartCommandsEnabled = enabled) }
        if (enabled && !settingsRepository.hasSeenSmartCommandsHelp()) {
            _uiState.update { it.copy(showSmartCommandsHelp = true) }
        }
    }

    fun dismissSmartCommandsHelp() {
        settingsRepository.setSmartCommandsHelpSeen()
        _uiState.update { it.copy(showSmartCommandsHelp = false) }
    }

    fun showSmartCommandsHelp() {
        _uiState.update { it.copy(showSmartCommandsHelp = true) }
    }

    fun setSelectedTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setToolsOutput(text: String) {
        _uiState.update { it.copy(toolsOutputText = text) }
    }

    fun clearToolsOutput() {
        _uiState.update { it.copy(toolsOutputText = "") }
    }

    fun getFilterCount(): Int {
        return UrlCleaner.getFilterCount()
    }

    fun setTheme(theme: String) {
        settingsRepository.setTheme(theme)
        _uiState.update { it.copy(selectedTheme = theme) }
    }

    fun setVibrateEnabled(enabled: Boolean) {
        settingsRepository.setVibrateEnabled(enabled)
        _uiState.update { it.copy(vibrateEnabled = enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        settingsRepository.setSoundEnabled(enabled)
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun setToastEnabled(enabled: Boolean) {
        settingsRepository.setToastEnabled(enabled)
        _uiState.update { it.copy(toastEnabled = enabled) }
    }

    fun encodeBase64() {
        val text = _uiState.value.inputText.trim()
        if (text.isNotEmpty()) {
            val encoded = Base64.encodeToString(text.toByteArray(), Base64.NO_WRAP)
            _uiState.update { it.copy(toolsOutputText = encoded) }
            copyToClipboard(encoded)
        }
    }

    fun decodeBase64() {
        val text = _uiState.value.inputText.trim()
        if (text.isNotEmpty()) {
            try {
                val decoded = String(Base64.decode(text, Base64.NO_WRAP))
                _uiState.update { it.copy(toolsOutputText = decoded) }
                copyToClipboard(decoded)
            } catch (_: Exception) {
                showToast(ToastMessage.Resource(R.string.toast_base64_invalid))
            }
        }
    }

    fun generateUuid() {
        val uuid = UUID.randomUUID().toString()
        _uiState.update { it.copy(toolsOutputText = uuid) }
        copyToClipboard(uuid)
    }

    private fun publishToolOutput(text: String) {
        _uiState.update { it.copy(toolsOutputText = text) }
        copyToClipboard(text)
    }

    private fun runTextTool(errorResId: Int, transform: (String) -> String?) {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) {
            showToast(ToastMessage.Resource(R.string.toast_no_input))
            return
        }
        val result = try {
            transform(text)
        } catch (e: Exception) {
            null
        }
        if (result.isNullOrEmpty()) {
            showToast(ToastMessage.Resource(errorResId))
            return
        }
        publishToolOutput(result)
    }

    fun urlEncodeInput() = runTextTool(R.string.toast_no_input) { DevTools.urlEncode(it) }

    fun urlDecodeInput() = runTextTool(R.string.toast_url_invalid) { DevTools.urlDecode(it) }

    /** Direct Link: rewrites a supported cloud share link into a download link, on device only. */
    fun convertDirectLink() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) {
            showToast(ToastMessage.Resource(R.string.toast_no_input))
            return
        }
        val boosted = try {
            CloudBoost.boost(text)
        } catch (e: Exception) {
            null
        }
        if (boosted.isNullOrEmpty()) {
            showToast(ToastMessage.Resource(R.string.toast_direct_unsupported))
            return
        }
        publishToolOutput(boosted)
    }

    fun handleIncomingText(text: String?) {
        if (!text.isNullOrEmpty()) {
            viewModelScope.launch {
                try {
                    val result = UrlCleaner.processText(
                        text,
                        settingsRepository.isUnshortenEnabled(),
                        settingsRepository.isYoutubeShortsEnabled(),
                        settingsRepository.getIgnoreList(),
                        settingsRepository.isCloudBoostEnabled()
                    )
                    finalizeClean(result, text)
                } catch (e: Exception) {
                    e.printStackTrace()
                    showToast(ToastMessage.Resource(R.string.toast_error, listOf(e.message ?: "")))
                }
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: ToastMessage) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun copyToClipboard(text: String) {
        clipboardManager.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.clipboard_label), text))
        FeedbackUtils.performHapticFeedback(context)
        showToast(ToastMessage.Resource(R.string.toast_copied))
    }
    
    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: android.content.ActivityNotFoundException) {
            showToast(ToastMessage.Resource(R.string.toast_open_browser_failed))
        } catch (e: Exception) {
             showToast(ToastMessage.Resource(R.string.toast_open_failed))
        }
    }

    fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_text))
        }
        val chooser = Intent.createChooser(intent, null)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun rateApp() {
        val packageName = context.packageName
        val playStoreInstalled = try {
            context.packageManager.getPackageInfo("com.android.vending", 0)
            true
        } catch (_: Exception) {
            false
        }
        if (playStoreInstalled) {
            val uri = Uri.parse("market://details?id=$packageName")
            val goToMarket = Intent(Intent.ACTION_VIEW, uri)
            goToMarket.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(goToMarket)
                return
            } catch (_: Exception) {
                openUrl("https://play.google.com/store/apps/details?id=$packageName")
            }
        } else {
            openUrl("https://f-droid.org/packages/$packageName/")
        }
    }

    private fun ensureFirstLaunchTime() {
        if (settingsRepository.getFirstLaunchTime() == 0L) {
            settingsRepository.setFirstLaunchTime(System.currentTimeMillis())
        }
    }

    private fun checkFeedbackDialogs() {
        if (_uiState.value.showRatingDialog || _uiState.value.showDonationDialog) return

        if (!settingsRepository.hasSeenRatingPrompt() &&
            _uiState.value.cleanCount >= 3 &&
            daysSinceInstall() >= 2
        ) {
            _uiState.update { it.copy(showRatingDialog = true) }
            return
        }

        if (!settingsRepository.hasSeenDonationPrompt() &&
            _uiState.value.cleanCount >= 5 &&
            daysSinceInstall() >= 5
        ) {
            _uiState.update { it.copy(showDonationDialog = true) }
        }
    }

    private fun daysSinceInstall(): Long {
        val firstLaunch = settingsRepository.getFirstLaunchTime()
        if (firstLaunch == 0L) return 0L
        return (System.currentTimeMillis() - firstLaunch) / (24L * 60 * 60 * 1000)
    }

    fun dismissRatingDialog() {
        settingsRepository.setRatingPromptSeen()
        _uiState.update { it.copy(showRatingDialog = false) }
    }

    fun dismissDonationDialog() {
        settingsRepository.setDonationPromptSeen()
        _uiState.update { it.copy(showDonationDialog = false) }
    }

    fun openRatingStore() {
        dismissRatingDialog()
        rateApp()
    }

    fun showDonationDialog() {
        _uiState.update { it.copy(showDonationDialog = true) }
    }

    fun openRepo() {
        openUrl("https://github.com/ahmedthebest31/PureLink-Android")
    }

    fun openPayPal() {
        openUrl("https://www.paypal.com/paypalme/ahmedthebest31")
    }

    fun openInstaPay() {
        openUrl("https://ipn.eg/S/ahmedsamyelkhouly/instapay/1KWwcR")
    }

    override fun onCleared() {
        super.onCleared()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    }

    companion object {
        fun provideFactory(
                context: Context,
                prefs: SharedPreferences,
                clipboardManager: ClipboardManager
        ): ViewModelProvider.Factory =
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        val historyRepository = HistoryRepository(context)
                        val settingsRepository = SettingsRepository(context)
                        return MainViewModel(prefs, settingsRepository, clipboardManager, historyRepository, context) as T
                    }
                }
    }
}
