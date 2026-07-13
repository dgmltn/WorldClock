package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable

// No-op: iPhone hides the status bar automatically in landscape, and the home
// indicator can't be controlled without subclassing the Compose view controller.
@Composable
actual fun HideSystemBarsEffect() {
}
