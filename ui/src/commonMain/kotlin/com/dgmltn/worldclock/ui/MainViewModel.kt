package com.dgmltn.worldclock.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.worldclock.domain.ALL_CITIES
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.CityRepository
import com.dgmltn.worldclock.domain.GeocoderRepository
import com.dgmltn.worldclock.domain.SettingsRepository
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

data class MainUiState(
    val cities: List<City> = emptyList(),
    val suggestions: List<City> = ALL_CITIES,
    val settings: AppSettings = AppSettings(),
)

@OptIn(ExperimentalTime::class, FlowPreview::class)
class MainViewModel(
    private val geocoder: GeocoderRepository,
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val cityQueryText = MutableStateFlow("")

    private val cities = cityRepository
        .listAll()
        .map { cities ->
            // Sort cities by tz offset, and then by longitude
            cities.sortedWith(
                compareBy<City>(
                    { it.timeZone.offsetAt(Clock.System.now()).totalSeconds },
                    { it.longitude }
                )
            )
        }
        .onEach {
            if (it.isEmpty()) {
                // If no cities are present, add the user's timezone city
                cityRepository.addCity(ALL_CITIES.first { it.timeZone == TimeZone.currentSystemDefault() })
            }
        }

    private val suggestions = cityQueryText
        .map { it.trim() }
        .debounce(300.milliseconds)
        .map {
            if (it.isBlank()) {
                ALL_CITIES
            } else {
                geocoder.searchCityByName(it, 5)
            }
        }

    val state: StateFlow<MainUiState> =
        combine(cities, suggestions, settingsRepository.settings) { cities, suggestions, settings ->
            MainUiState(cities = cities, suggestions = suggestions, settings = settings)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), MainUiState())

    fun updateQuery(query: String) {
        cityQueryText.update { query.trim() }
    }

    fun addCity(city: City) {
        viewModelScope.launch {
            cityRepository.addCity(city)
        }
    }

    fun deleteCity(city: City) {
        viewModelScope.launch {
            cityRepository.removeCity(city.id)
        }
    }

    fun setTimeFormat(value: TimeFormatSetting) {
        viewModelScope.launch {
            settingsRepository.setTimeFormat(value)
        }
    }

    fun setTheme(value: ThemeSetting) {
        viewModelScope.launch {
            settingsRepository.setTheme(value)
        }
    }
}
