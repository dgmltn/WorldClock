package com.dgmltn.worldclock.domain

/** User preference for how clock times are rendered. */
enum class TimeFormatSetting { TWELVE_HOUR, TWENTY_FOUR_HOUR, SYSTEM }

/** User preference for the app-wide color theme. */
enum class ThemeSetting { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val timeFormat: TimeFormatSetting = TimeFormatSetting.SYSTEM,
    val theme: ThemeSetting = ThemeSetting.SYSTEM,
)
