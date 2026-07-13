package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable

/**
 * Hides the system bars (status + navigation) while this composable is in
 * composition and restores them when it leaves.
 */
@Composable
expect fun HideSystemBarsEffect()
