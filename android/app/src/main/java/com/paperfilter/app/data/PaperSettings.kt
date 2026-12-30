package com.paperfilter.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "paper_filter")

/** Everything the user can tune, persisted with DataStore. */
data class PaperSettings(
    val enabled: Boolean = false,
    val warmth: Float = PaperPreset.CREAM.warmth,
    val intensity: Float = PaperPreset.CREAM.intensity,
    val grain: Float = PaperPreset.CREAM.grain,
    val dim: Float = PaperPreset.CREAM.dim,
    val presetName: String = PaperPreset.CREAM.name,
    val scheduleEnabled: Boolean = false,
    val scheduleStartMinutes: Int = 22 * 60,
    val scheduleEndMinutes: Int = 7 * 60,
)

object SettingsKeys {
    val ENABLED = booleanPreferencesKey("enabled")
    val WARMTH = floatPreferencesKey("warmth")
    val INTENSITY = floatPreferencesKey("intensity")
    val GRAIN = floatPreferencesKey("grain")
    val DIM = floatPreferencesKey("dim")
    val PRESET = stringPreferencesKey("preset")
    val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
    val SCHEDULE_START = intPreferencesKey("schedule_start_minutes")
    val SCHEDULE_END = intPreferencesKey("schedule_end_minutes")
}

class PaperSettingsRepository(private val context: Context) {

    val settings: Flow<PaperSettings> = context.dataStore.data.map { p ->
        PaperSettings(
            enabled = p[SettingsKeys.ENABLED] ?: false,
            warmth = p[SettingsKeys.WARMTH] ?: PaperPreset.CREAM.warmth,
            intensity = p[SettingsKeys.INTENSITY] ?: PaperPreset.CREAM.intensity,
            grain = p[SettingsKeys.GRAIN] ?: PaperPreset.CREAM.grain,
            dim = p[SettingsKeys.DIM] ?: PaperPreset.CREAM.dim,
            presetName = p[SettingsKeys.PRESET] ?: PaperPreset.CREAM.name,
            scheduleEnabled = p[SettingsKeys.SCHEDULE_ENABLED] ?: false,
            scheduleStartMinutes = p[SettingsKeys.SCHEDULE_START] ?: (22 * 60),
            scheduleEndMinutes = p[SettingsKeys.SCHEDULE_END] ?: (7 * 60),
        )
    }

    suspend fun current(): PaperSettings = settings.first()

    suspend fun setEnabled(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.ENABLED] = enabled }
    }

    suspend fun setWarmth(value: Float) {
        context.dataStore.edit { it[SettingsKeys.WARMTH] = value.coerceIn(0f, 1f) }
    }

    suspend fun setIntensity(value: Float) {
        context.dataStore.edit { it[SettingsKeys.INTENSITY] = value.coerceIn(0f, 1f) }
    }

    suspend fun setGrain(value: Float) {
        context.dataStore.edit { it[SettingsKeys.GRAIN] = value.coerceIn(0f, 1f) }
    }

    suspend fun setDim(value: Float) {
        context.dataStore.edit { it[SettingsKeys.DIM] = value.coerceIn(0f, 0.75f) }
    }

    suspend fun applyPreset(preset: PaperPreset) {
        context.dataStore.edit { p ->
            p[SettingsKeys.PRESET] = preset.name
            p[SettingsKeys.WARMTH] = preset.warmth
            p[SettingsKeys.INTENSITY] = preset.intensity
            p[SettingsKeys.GRAIN] = preset.grain
            p[SettingsKeys.DIM] = preset.dim
        }
    }

    suspend fun setScheduleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.SCHEDULE_ENABLED] = enabled }
    }

    suspend fun setScheduleStart(minutes: Int) {
        context.dataStore.edit { it[SettingsKeys.SCHEDULE_START] = minutes }
    }

    suspend fun setScheduleEnd(minutes: Int) {
        context.dataStore.edit { it[SettingsKeys.SCHEDULE_END] = minutes }
    }
}
