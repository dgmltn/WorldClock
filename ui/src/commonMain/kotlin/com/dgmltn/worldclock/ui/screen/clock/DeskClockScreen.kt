package com.dgmltn.worldclock.ui.screen.clock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.design.component.AnalogClock
import com.dgmltn.worldclock.design.component.WormPagerIndicator
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.FAVORITE_CITIES
import com.dgmltn.worldclock.ui.component.DigitalClock
import com.dgmltn.worldclock.ui.util.HideSystemBarsEffect
import kotlinx.datetime.TimeZone

/**
 * Full-screen landscape "desk clock": a pager of two-pane city clocks with a
 * subtle worm indicator at the bottom. Hides the system bars while visible.
 */
@Composable
fun DeskClockScreen(
    cities: List<City>,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    onPageChanged: (Int) -> Unit = {},
) {
    HideSystemBarsEffect()

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (cities.size - 1).coerceAtLeast(0)),
        pageCount = { cities.size },
    )

    val latestOnPageChanged by rememberUpdatedState(onPageChanged)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { latestOnPageChanged(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val city = cities[page]
            DeskClockPage(
                name = city.name,
                country = city.country,
                timeZone = city.timeZone,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Subtle by design: the clocks are the focus.
        WormPagerIndicator(
            count = pagerState.pageCount,
            currentPage = pagerState.currentPage,
            pageOffset = pagerState.currentPageOffsetFraction,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
            selectedColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
            modifier = Modifier
                .align(BottomCenter)
                .padding(bottom = 16.dp),
        )
    }
}

@Composable
fun DeskClockPage(
    name: String,
    country: String,
    timeZone: TimeZone,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnalogClock(
                timeZone = timeZone,
                modifier = Modifier.aspectRatio(1f),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = CenterHorizontally,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            DigitalClock(
                timeZone = timeZone,
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Text(
                text = country,
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
            )
        }
    }
}

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun Preview_DeskClockScreen() {
    WcPreview {
        DeskClockScreen(cities = FAVORITE_CITIES)
    }
}

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun Preview_DeskClockScreen_Empty() {
    WcPreview {
        DeskClockScreen(cities = emptyList())
    }
}

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun Preview_DeskClockPage() {
    WcPreview {
        DeskClockPage(
            name = "Tokyo",
            country = "Japan",
            timeZone = TimeZone.of("Asia/Tokyo"),
        )
    }
}
