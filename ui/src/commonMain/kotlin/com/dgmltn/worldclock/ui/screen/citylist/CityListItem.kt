package com.dgmltn.worldclock.ui.screen.citylist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.dgmltn.worldclock.ui.component.SwipeActionRow
import com.dgmltn.worldclock.ui.component.deleteAction
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.Today
import com.dgmltn.worldclock.ui.resources.Tomorrow
import com.dgmltn.worldclock.ui.resources.Yesterday
import org.jetbrains.compose.resources.StringResource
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
    val delete = deleteAction(onDismiss)
    SwipeActionRow(
        startToEnd = delete,
        endToStart = delete,
        modifier = modifier,
    ) {
        CityListItem(
            city = city,
            modifier = Modifier.background(LocalColorPalette.current.background)
        )
    }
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
