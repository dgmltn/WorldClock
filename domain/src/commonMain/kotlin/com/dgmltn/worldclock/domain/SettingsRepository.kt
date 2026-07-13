package com.dgmltn.worldclock.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** Emits the current settings, starting with defaults when nothing is persisted. */
    val settings: Flow<AppSettings>
    suspend fun setTimeFormat(value: TimeFormatSetting)
    suspend fun setTheme(value: ThemeSetting)
}
