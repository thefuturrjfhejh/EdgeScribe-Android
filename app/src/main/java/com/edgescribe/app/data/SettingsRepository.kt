package com.edgescribe.app.data

import android.content.Context
import android.content.SharedPreferences
import com.edgescribe.app.model.IslandSize
import com.edgescribe.app.model.UserSettings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val settingsFlow: Flow<UserSettings> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(snapshot())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(snapshot())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged()

    fun snapshot(): UserSettings = UserSettings(
        onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, true),
        overlayEnabled = prefs.getBoolean(KEY_OVERLAY_ENABLED, true),
        polishText = prefs.getBoolean(KEY_POLISH_TEXT, true),
        overlayOpacity = prefs.getFloat(KEY_OVERLAY_OPACITY, 0.8f),
        islandSize = IslandSize.entries.firstOrNull { it.name == prefs.getString(KEY_ISLAND_SIZE, IslandSize.MEDIUM.name) }
            ?: IslandSize.MEDIUM,
        accessibilityShortcutEnabled = prefs.getBoolean(KEY_ACCESSIBILITY_SHORTCUT_ENABLED, false),
        selectedLanguage = prefs.getString(KEY_SELECTED_LANGUAGE, "Auto") ?: "Auto",
        selectedModelId = prefs.getString(KEY_SELECTED_MODEL_ID, null)
    )

    fun setOnboardingCompleted(value: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()
    }

    fun setOverlayEnabled(value: Boolean) {
        prefs.edit().putBoolean(KEY_OVERLAY_ENABLED, value).apply()
    }

    fun setPolishText(value: Boolean) {
        prefs.edit().putBoolean(KEY_POLISH_TEXT, value).apply()
    }

    fun setOverlayOpacity(value: Float) {
        prefs.edit().putFloat(KEY_OVERLAY_OPACITY, value.coerceIn(0.2f, 1f)).apply()
    }

    fun setIslandSize(value: IslandSize) {
        prefs.edit().putString(KEY_ISLAND_SIZE, value.name).apply()
    }

    fun setAccessibilityShortcutEnabled(value: Boolean) {
        prefs.edit().putBoolean(KEY_ACCESSIBILITY_SHORTCUT_ENABLED, value).apply()
    }

    fun setSelectedLanguage(value: String) {
        prefs.edit().putString(KEY_SELECTED_LANGUAGE, value).apply()
    }

    fun setSelectedModelId(value: String?) {
        prefs.edit().putString(KEY_SELECTED_MODEL_ID, value).apply()
    }

    companion object {
        private const val PREFS_NAME = "edgescribe_settings"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_OVERLAY_ENABLED = "overlay_enabled"
        private const val KEY_POLISH_TEXT = "polish_text"
        private const val KEY_OVERLAY_OPACITY = "overlay_opacity"
        private const val KEY_ISLAND_SIZE = "island_size"
        private const val KEY_ACCESSIBILITY_SHORTCUT_ENABLED = "accessibility_shortcut_enabled"
        private const val KEY_SELECTED_LANGUAGE = "selected_language"
        private const val KEY_SELECTED_MODEL_ID = "selected_model_id"
    }
}
