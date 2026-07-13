package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable

/** The host app's marketing version, e.g. "1.0". Empty string if unavailable. */
@Composable
expect fun rememberAppVersionName(): String
