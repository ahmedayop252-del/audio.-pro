package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "audio_pro_settings")

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val language: AppLanguage = AppLanguage.ARABIC,
  val seekIntervalSeconds: Int = 10,
  val eqEnabled: Boolean = false,
  val eqPresetName: String = "Flat",
  val eqBandLevelsCsv: String = "0,0,0,0,0",
  val bassBoostEnabled: Boolean = false,
  val bassBoostStrength: Int = 400
)

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val SEEK_INTERVAL = intPreferencesKey("seek_interval_seconds")
    val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
    val EQ_PRESET_NAME = stringPreferencesKey("eq_preset_name")
    val EQ_BAND_LEVELS = stringPreferencesKey("eq_band_levels_csv")
    val BASS_BOOST_ENABLED = booleanPreferencesKey("bass_boost_enabled")
    val BASS_BOOST_STRENGTH = intPreferencesKey("bass_boost_strength")
  }

  val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
    UserPreferences(
      themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
      language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
      seekIntervalSeconds = prefs[Keys.SEEK_INTERVAL] ?: 10,
      eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
      eqPresetName = prefs[Keys.EQ_PRESET_NAME] ?: "Flat",
      eqBandLevelsCsv = prefs[Keys.EQ_BAND_LEVELS] ?: "0,0,0,0,0",
      bassBoostEnabled = prefs[Keys.BASS_BOOST_ENABLED] ?: false,
      bassBoostStrength = prefs[Keys.BASS_BOOST_STRENGTH] ?: 400
    )
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
  }

  suspend fun setSeekIntervalSeconds(seconds: Int) {
    context.dataStore.edit { it[Keys.SEEK_INTERVAL] = seconds.coerceIn(5, 30) }
  }

  suspend fun saveEqualizerSettings(
    enabled: Boolean,
    presetName: String,
    bandLevelsMb: List<Int>,
    bassEnabled: Boolean,
    bassStrength: Int
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.EQ_ENABLED] = enabled
      prefs[Keys.EQ_PRESET_NAME] = presetName
      prefs[Keys.EQ_BAND_LEVELS] = bandLevelsMb.joinToString(",")
      prefs[Keys.BASS_BOOST_ENABLED] = bassEnabled
      prefs[Keys.BASS_BOOST_STRENGTH] = bassStrength
    }
  }
}
