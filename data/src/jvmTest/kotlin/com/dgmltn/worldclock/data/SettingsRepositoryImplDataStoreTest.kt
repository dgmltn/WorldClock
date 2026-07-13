package com.dgmltn.worldclock.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsRepositoryImplDataStoreTest {

    private lateinit var scope: CoroutineScope
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: SettingsRepositoryImplDataStore

    @BeforeTest
    fun setUp() {
        @Suppress("OPT_IN_USAGE")
        scope = CoroutineScope(UnconfinedTestDispatcher() + SupervisorJob())
        val file = File.createTempFile("settings-test", ".preferences_pb")
        file.delete() // DataStore wants to create the file itself
        dataStore = PreferenceDataStoreFactory.createWithPath(scope = scope) {
            file.absolutePath.toPath()
        }
        repository = SettingsRepositoryImplDataStore(dataStore)
    }

    @AfterTest
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `defaults to SYSTEM when nothing is persisted`() = runTest {
        assertEquals(AppSettings(), repository.settings.first())
    }

    @Test
    fun `setTimeFormat round-trips`() = runTest {
        repository.setTimeFormat(TimeFormatSetting.TWENTY_FOUR_HOUR)
        assertEquals(
            TimeFormatSetting.TWENTY_FOUR_HOUR,
            repository.settings.first().timeFormat,
        )
    }

    @Test
    fun `setTheme round-trips`() = runTest {
        repository.setTheme(ThemeSetting.DARK)
        assertEquals(ThemeSetting.DARK, repository.settings.first().theme)
    }

    @Test
    fun `settings are independent`() = runTest {
        repository.setTimeFormat(TimeFormatSetting.TWELVE_HOUR)
        repository.setTheme(ThemeSetting.LIGHT)
        assertEquals(
            AppSettings(timeFormat = TimeFormatSetting.TWELVE_HOUR, theme = ThemeSetting.LIGHT),
            repository.settings.first(),
        )
    }

    @Test
    fun `garbage persisted value falls back to SYSTEM`() = runTest {
        dataStore.edit { it[stringPreferencesKey("time_format")] = "BOGUS" }
        dataStore.edit { it[stringPreferencesKey("theme")] = "BOGUS" }
        assertEquals(AppSettings(), repository.settings.first())
    }
}
