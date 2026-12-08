package com.ahmedsamy.purelink.data

import android.content.Context
import androidx.core.content.edit

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("PureLinkPrefs", Context.MODE_PRIVATE)

    fun hasSeenOnboarding(): Boolean {
        return prefs.getBoolean("has_seen_onboarding", false)
    }

    fun setOnboardingSeen() {
        prefs.edit { putBoolean("has_seen_onboarding", true) }
    }

    fun isVibrateEnabled(): Boolean {
        return prefs.getBoolean("vibrate", true)
    }

    fun isSoundEnabled(): Boolean {
        return prefs.getBoolean("sound", false)
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("sound", enabled) }
    }

    fun isToastEnabled(): Boolean {
        return prefs.getBoolean("toast", true)
    }
    
    fun setVibrateEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("vibrate", enabled) }
    }
    
    fun setToastEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("toast", enabled) }
    }

    fun isUnshortenEnabled(): Boolean {
        return prefs.getBoolean("unshorten", false)
    }

    fun setUnshortenEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("unshorten", enabled) }
    }

    fun getLanguage(): String {
        return prefs.getString("selected_language", "") ?: ""
    }

    fun setLanguage(lang: String) {
        prefs.edit { putString("selected_language", lang) }
    }

    fun isYoutubeShortsEnabled(): Boolean {
        return prefs.getBoolean("youtube_shorts", true)
    }

    fun setYoutubeShortsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("youtube_shorts", enabled) }
    }

    fun getIgnoreList(): Set<String> {
        val raw = prefs.getString("ignore_list", "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
    }

    fun setIgnoreList(domains: Set<String>) {
        prefs.edit { putString("ignore_list", domains.joinToString(",")) }
    }

    fun isCloudBoostEnabled(): Boolean {
        return prefs.getBoolean("cloud_boost", false)
    }

    fun setCloudBoostEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("cloud_boost", enabled) }
    }

    fun isSmartCommandsEnabled(): Boolean {
        return prefs.getBoolean("smart_commands", false)
    }

    fun setSmartCommandsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("smart_commands", enabled) }
    }

    fun hasSeenSmartCommandsHelp(): Boolean {
        return prefs.getBoolean("smart_commands_help_seen", false)
    }

    fun setSmartCommandsHelpSeen() {
        prefs.edit { putBoolean("smart_commands_help_seen", true) }
    }

    fun getTheme(): String {
        return prefs.getString("app_theme", "matrix") ?: "matrix"
    }

    fun setTheme(theme: String) {
        prefs.edit { putString("app_theme", theme) }
    }

    fun getFirstLaunchTime(): Long {
        return prefs.getLong("first_launch_time", 0L)
    }

    fun setFirstLaunchTime(time: Long) {
        prefs.edit { putLong("first_launch_time", time) }
    }

    fun hasSeenRatingPrompt(): Boolean {
        return prefs.getBoolean("rating_prompt_seen", false)
    }

    fun setRatingPromptSeen() {
        prefs.edit { putBoolean("rating_prompt_seen", true) }
    }

    fun hasSeenDonationPrompt(): Boolean {
        return prefs.getBoolean("donation_prompt_seen", false)
    }

    fun setDonationPromptSeen() {
        prefs.edit { putBoolean("donation_prompt_seen", true) }
    }
}
