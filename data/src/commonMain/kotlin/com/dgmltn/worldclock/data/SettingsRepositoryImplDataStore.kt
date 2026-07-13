package com.dgmltn.worldclock.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.SettingsRepository
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException

private val TIME_FORMAT_KEY = stringPreferencesKey("time_format")
private val THEME_KEY = stringPreferencesKey("theme")

class SettingsRepositoryImplDataStore(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            AppSettings(
                timeFormat = prefs[TIME_FORMAT_KEY].toEnumOrDefault(TimeFormatSetting.SYSTEM),
                theme = prefs[THEME_KEY].toEnumOrDefault(ThemeSetting.SYSTEM),
            )
        }

    override suspend fun setTimeFormat(value: TimeFormatSetting) {
        dataStore.edit { it[TIME_FORMAT_KEY] = value.name }
    }

    override suspend fun setTheme(value: ThemeSetting) {
        dataStore.edit { it[THEME_KEY] = value.name }
    }
}

/** Unknown or missing persisted names (e.g. from a future version) fall back to [default]. */
private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
    this?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default
