package com.lt.calculator.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lt.calculator.core.model.AngleUnit
import com.lt.calculator.core.model.NotationFormat
import com.lt.calculator.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lt_calculator_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.AMOLED_DARK,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val decimalPrecision: Int = 8,
    val notationFormat: NotationFormat = NotationFormat.AUTO,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val reducedMotion: Boolean = false,
    val showParticles: Boolean = true,
    val ansValue: Double = 0.0,
    val memoryValue: Double = 0.0,
    val variables: Map<String, Double> = mapOf(
        "A" to 0.0, "B" to 0.0, "C" to 0.0,
        "D" to 0.0, "E" to 0.0, "F" to 0.0,
        "X" to 0.0, "Y" to 0.0
    )
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val NOTATION_FORMAT = stringPreferencesKey("notation_format")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val SHOW_PARTICLES = booleanPreferencesKey("show_particles")
        val ANS_VALUE = doublePreferencesKey("ans_value")
        val MEMORY_VALUE = doublePreferencesKey("memory_value")
        val VARIABLES_JSON = stringPreferencesKey("variables_csv")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.AMOLED_DARK

        val angle = prefs[Keys.ANGLE_UNIT]?.let { name ->
            AngleUnit.entries.firstOrNull { it.name == name }
        } ?: AngleUnit.DEG

        val notation = prefs[Keys.NOTATION_FORMAT]?.let { name ->
            NotationFormat.entries.firstOrNull { it.name == name }
        } ?: NotationFormat.AUTO

        val varsMap = decodeVariables(prefs[Keys.VARIABLES_JSON])

        UserPreferences(
            themeMode = theme,
            angleUnit = angle,
            decimalPrecision = (prefs[Keys.DECIMAL_PRECISION] ?: 8).coerceIn(2, 12),
            notationFormat = notation,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            showParticles = prefs[Keys.SHOW_PARTICLES] ?: true,
            ansValue = prefs[Keys.ANS_VALUE] ?: 0.0,
            memoryValue = prefs[Keys.MEMORY_VALUE] ?: 0.0,
            variables = varsMap
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAngleUnit(unit: AngleUnit) {
        context.dataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.dataStore.edit { it[Keys.DECIMAL_PRECISION] = precision.coerceIn(2, 12) }
    }

    suspend fun setNotationFormat(format: NotationFormat) {
        context.dataStore.edit { it[Keys.NOTATION_FORMAT] = format.name }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setShowParticles(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_PARTICLES] = enabled }
    }

    suspend fun setAnsValue(value: Double) {
        context.dataStore.edit { it[Keys.ANS_VALUE] = value }
    }

    suspend fun setMemoryValue(value: Double) {
        context.dataStore.edit { it[Keys.MEMORY_VALUE] = value }
    }

    suspend fun setVariable(name: String, value: Double) {
        context.dataStore.edit { prefs ->
            val current = decodeVariables(prefs[Keys.VARIABLES_JSON]).toMutableMap()
            current[name] = value
            prefs[Keys.VARIABLES_JSON] = encodeVariables(current)
        }
    }

    private fun decodeVariables(raw: String?): Map<String, Double> {
        val base = mutableMapOf(
            "A" to 0.0, "B" to 0.0, "C" to 0.0,
            "D" to 0.0, "E" to 0.0, "F" to 0.0,
            "X" to 0.0, "Y" to 0.0
        )
        if (raw.isNullOrBlank()) return base
        raw.split(";").forEach { entry ->
            val parts = entry.split("=")
            if (parts.size == 2) {
                parts[1].toDoubleOrNull()?.let { base[parts[0]] = it }
            }
        }
        return base
    }

    private fun encodeVariables(map: Map<String, Double>): String =
        map.entries.joinToString(";") { "${it.key}=${it.value}" }
}
