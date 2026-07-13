package com.dgmltn.worldclock.ui.screen.citylist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.LocalColorPalette
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.design.component.AnalogClockMini
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.isDay
import com.dgmltn.worldclock.ui.component.WorldMapThumbnail
import com.dgmltn.worldclock.ui.resources.Add_Clock
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.ic_minus_circle
import com.dgmltn.worldclock.ui.resources.ic_plus_circle
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchResultItem(
    city: City,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .background(
                color = LocalColorPalette.current.searchResultContainer,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        // Result row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickable { isExpanded = !isExpanded }
        ) {
            AnalogClockMini(
                timeZone = city.timeZone,
                isDay = city.isDay,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .size(48.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                CompositionLocalProvider(LocalContentColor provides LocalColorPalette.current.searchResultText) {
                    Text(city.name)
                    if (city.detail.isNotEmpty()) Text(city.detail)
                    else Text(city.country)
                    Text(city.timeZone.id)
                }
            }
            IconButton(onClick = { isExpanded = !isExpanded }) {
                Icon(
                    painter = painterResource(if (isExpanded) Res.drawable.ic_minus_circle else Res.drawable.ic_plus_circle),
                    contentDescription = null,
                    tint = LocalColorPalette.current.searchResultExpandIcon
                )
            }
        }
        AnimatedVisibility(isExpanded) {
            Column {
                // Map
                WorldMapThumbnail(
                    latitude = city.latitude,
                    longitude = city.longitude,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { contentDescription = "Map of ${city.name}" }
                )
                // Button to add to clock
                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalColorPalette.current.button,
                        contentColor = LocalColorPalette.current.buttonText,
                    )
                ) {
                    Text(
                        text = stringResource(Res.string.Add_Clock).uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = Bold),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview_SearchResultItem() {
    WcPreview {
        SearchResultItem(
            city = City(
                name = "New York",
                country = "USA",
                timeZone = TimeZone.of("America/New_York"),
                detail = "New York County, NY, USA",
                latitude = 40.7128,
                longitude = -74.0060
            ),
            onClick = {},
        )
    }
}
