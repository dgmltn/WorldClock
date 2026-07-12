package com.dgmltn.worldclock.ui.screen.citylist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dgmltn.worldclock.design.LocalColorPalette
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.design.aileronFamily
import com.dgmltn.worldclock.design.component.AnalogClockMini
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.FAVORITE_CITIES
import com.dgmltn.worldclock.domain.RelativeDay
import com.dgmltn.worldclock.domain.isDay
import com.dgmltn.worldclock.domain.relativeDay
import com.dgmltn.worldclock.ui.component.DigitalClock
import com.dgmltn.worldclock.ui.resources.Delete_Clock
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.Today
import com.dgmltn.worldclock.ui.resources.Tomorrow
import com.dgmltn.worldclock.ui.resources.Yesterday
import com.dgmltn.worldclock.ui.resources.ic_trash_outline
import com.dgmltn.worldclock.ui.resources.ic_trash_outline_open
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

val RelativeDay.label: StringResource
    get() = when (this) {
        RelativeDay.Yesterday -> Res.string.Yesterday
        RelativeDay.Today -> Res.string.Today
        RelativeDay.Tomorrow -> Res.string.Tomorrow
    }

@Composable
fun DismissableCityListItem(
    city: City,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isDismissEnabled: Boolean = true,
) {
    if (isDismissEnabled) {
        DismissableCityListItem(
            city = city,
            onDismiss = onDismiss,
            modifier = modifier
        )
    } else {
        CityListItem(
            city = city,
            modifier = modifier
        )
    }
}

@Composable
fun DismissableCityListItem(
    city: City,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val positionThreshold = with(LocalDensity.current) { 96.dp.toPx() }
    var composableWidth by remember { mutableIntStateOf(0) }
    var hasReachedThreshold by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it != SwipeToDismissBoxValue.Settled && hasReachedThreshold) {
                onDismiss()
                true
            } else {
                false
            }
        },
        positionalThreshold = { positionThreshold }
    )

    LaunchedEffect(dismissState.progress) {
        val distance = dismissState.progress * composableWidth
        val next = distance > positionThreshold && composableWidth != 0 && dismissState.targetValue != SwipeToDismissBoxValue.Settled
        if (next != hasReachedThreshold) {
            hasReachedThreshold = next
            if (next) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            }
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .onSizeChanged { composableWidth = it.width },
        backgroundContent = {
            val res = if (hasReachedThreshold) Res.drawable.ic_trash_outline_open else Res.drawable.ic_trash_outline
            if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red)
                ) {
                    Icon(
                        painter = painterResource(res),
                        contentDescription = stringResource(Res.string.Delete_Clock),
                        modifier = Modifier
                            .padding(horizontal = 30.dp)
                            .size(36.dp)
                            .align(Alignment.CenterStart),
                    )
                }
            } else if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Red)) {
                    Icon(
                        painter = painterResource(res),
                        contentDescription = stringResource(Res.string.Delete_Clock),
                        modifier = Modifier
                            .padding(horizontal = 30.dp)
                            .size(36.dp)
                            .align(Alignment.CenterEnd),
                    )
                }
            }
        },
        content = {
            CityListItem(
                city = city,
                modifier = Modifier.background(LocalColorPalette.current.background)
            )
        },
    )
}

@Composable
fun CityListItem(
    city: City,
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier
            .padding(vertical = 16.dp),
        headlineContent = {
            Text(
                text = city.name,
                fontSize = 24.sp,
                fontFamily = aileronFamily(),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        },
        supportingContent = { DigitalClock(city.timeZone) },
        trailingContent = {
            Text(
                text = stringResource(relativeDay(city.timeZone).label),
                fontFamily = aileronFamily(),
            )
        },
        leadingContent = {
            AnalogClockMini(
                timeZone = city.timeZone,
                isDay = city.isDay,
                modifier = Modifier.padding(horizontal = 16.dp).size(48.dp)
            )
        },
        colors = ListItemDefaults.colors(
            headlineColor = MaterialTheme.colorScheme.onBackground,
            supportingColor = MaterialTheme.colorScheme.onBackground,
            containerColor = Color.Transparent,
        )
    )
}

@Preview
@Composable
private fun Preview_CityListItem() {
    WcPreview {
        CityListItem(city = FAVORITE_CITIES.first())
    }
}

@Preview
@Composable
private fun Preview_DismissableCityListItem() {
    var cities by remember { mutableStateOf(FAVORITE_CITIES) }
    WcPreview {
        LazyColumn(modifier = Modifier.size(width = 360.dp, height = 430.dp)) {
            itemsIndexed(items = cities, key = { i, city -> city.id }) { i, city ->
                DismissableCityListItem(
                    onDismiss = {
                        cities = cities.filter { it.id != city.id }
                    },
                    city = city,
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}
