package com.dgmltn.worldclock.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.domain.currentLocalTime
import com.dgmltn.worldclock.ui.util.formatWithSystemDefault
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

// Stateful: ticks along with the wall clock in [timeZone].
@Composable
fun DigitalClock(
    timeZone: TimeZone,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    autoSize: TextAutoSize? = null,
) {
    var time by remember(timeZone) { mutableStateOf(timeZone.currentLocalTime()) }

    // Update every second
    LaunchedEffect(timeZone) {
        while (true) {
            time = timeZone.currentLocalTime()
            delay(1000)
        }
    }

    DigitalClock(
        localTime = time,
        modifier = modifier,
        style = style,
        autoSize = autoSize,
    )
}

@Composable
fun DigitalClock(
    localTime: LocalTime,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    autoSize: TextAutoSize? = null,
) {
    Text(
        text = localTime.formatWithSystemDefault(),
        style = style,
        autoSize = autoSize,
        maxLines = if (autoSize != null) 1 else Int.MAX_VALUE,
        modifier = modifier
    )
}

@Preview
@Composable
private fun Preview_DigitalClock() {
    WcPreview {
        DigitalClock(localTime = LocalTime(15, 3))
    }
}

@Preview
@Composable
private fun Preview_DigitalClock_Morning() {
    WcPreview {
        DigitalClock(localTime = LocalTime(8, 5))
    }
}

// Auto-sized: shrinks to fit a narrow container on one line instead of wrapping.
@Preview
@Composable
private fun Preview_DigitalClock_AutoSize() {
    WcPreview {
        Box(modifier = Modifier.width(160.dp)) {
            DigitalClock(
                localTime = LocalTime(15, 3),
                style = MaterialTheme.typography.displayLarge,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 20.sp,
                    maxFontSize = MaterialTheme.typography.displayLarge.fontSize,
                ),
            )
        }
    }
}
