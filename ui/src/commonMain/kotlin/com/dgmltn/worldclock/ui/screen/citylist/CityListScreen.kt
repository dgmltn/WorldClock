package com.dgmltn.worldclock.ui.screen.citylist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.NightBackground
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.design.component.fadeInOut
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.FAVORITE_CITIES

@Composable
fun CityListScreen(
    cities: List<City>,
    suggestions: List<City>,
    onClickSuggestion: (City) -> Unit,
    onQueryChange: (String) -> Unit,
    onDeleteCity: (City) -> Unit,
    mapUrlFor: (City, IntSize) -> String,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val searchBarHeight = 96.dp
    val bottomNavBarHeight = 96.dp
    val topBarHeight = contentPadding.calculateTopPadding() + searchBarHeight
    val bottomBarHeight = contentPadding.calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(top = topBarHeight, bottom = bottomBarHeight),
            modifier = Modifier
                .fillMaxSize()
                .fadeInOut(
                    topHeight = topBarHeight,
                    bottomHeight = bottomNavBarHeight + 24.dp,
                    color = MaterialTheme.colorScheme.background
                )
        ) {
            itemsIndexed(items = cities, key = { i, city -> city.id }) { i, city ->
                DismissableCityListItem(
                    city = city,
                    onDismiss = { onDeleteCity(city) },
                    modifier = Modifier.animateItem(),
                    isDismissEnabled = cities.size > 1 // Don't allow deletion if there's only one city
                )
                if (i != cities.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        // Search overlay
        Search(
            suggestions = suggestions,
            onQueryChange = onQueryChange,
            onClick = onClickSuggestion,
            mapUrlFor = mapUrlFor,
            contentPadding = contentPadding,
            modifier = Modifier
                .align(Alignment.TopCenter),
        )
    }
}

@PreviewLightDark
@Composable
private fun Preview_CityListScreen() {
    WcPreview {
        CityListScreen(
            cities = FAVORITE_CITIES,
            suggestions = emptyList(),
            onClickSuggestion = {},
            onQueryChange = {},
            onDeleteCity = {},
            mapUrlFor = { _, _ -> "" },
            contentPadding = PaddingValues(top = 24.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun Preview_CityListScreen_SingleCity() {
    WcPreview {
        CityListScreen(
            cities = FAVORITE_CITIES.take(1),
            suggestions = emptyList(),
            onClickSuggestion = {},
            onQueryChange = {},
            onDeleteCity = {},
            mapUrlFor = { _, _ -> "" },
            contentPadding = PaddingValues(top = 24.dp),
        )
    }
}
