package com.dgmltn.worldclock.ui

import com.dgmltn.worldclock.domain.ALL_CITIES
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.CityRepository
import com.dgmltn.worldclock.domain.GeocoderRepository
import com.dgmltn.worldclock.domain.SettingsRepository
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakeCityRepository : CityRepository {
    val cities = MutableStateFlow<List<City>>(emptyList())

    override fun listAll() = cities

    override suspend fun addCity(city: City) {
        cities.update { current -> current.filter { it.id != city.id } + city }
    }

    override suspend fun removeCity(cityId: String) {
        cities.update { current -> current.filter { it.id != cityId } }
    }
}

private class FakeGeocoderRepository : GeocoderRepository {
    override suspend fun searchCityByName(name: String, limit: Int): List<City> =
        ALL_CITIES.filter { it.name.contains(name, ignoreCase = true) }.take(limit)
}

private class FakeSettingsRepository : SettingsRepository {
    val stored = MutableStateFlow(AppSettings())

    override val settings = stored

    override suspend fun setTimeFormat(value: TimeFormatSetting) {
        stored.update { it.copy(timeFormat = value) }
    }

    override suspend fun setTheme(value: ThemeSetting) {
        stored.update { it.copy(theme = value) }
    }
}

class MainViewModelTest {

    private val repository = FakeCityRepository()
    private val settingsRepository = FakeSettingsRepository()

    private fun viewModel() = MainViewModel(FakeGeocoderRepository(), repository, settingsRepository)

    @BeforeTest
    fun setUp() {
        @Suppress("OPT_IN_USAGE")
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        @Suppress("OPT_IN_USAGE")
        Dispatchers.resetMain()
    }

    @Test
    fun `seeds the local timezone city when repository is empty`() = runTest {
        val vm = viewModel()

        val cities = withTimeout(5_000) {
            vm.state.first { it.cities.isNotEmpty() }.cities
        }

        assertEquals(listOf(TimeZone.currentSystemDefault()), cities.map { it.timeZone })
    }

    @Test
    fun `cities are sorted by utc offset`() = runTest {
        val tokyo = ALL_CITIES.first { it.name == "Tokyo" }
        val london = ALL_CITIES.first { it.name == "London" }
        val losAngeles = ALL_CITIES.first { it.name == "Los Angeles" }
        repository.cities.value = listOf(tokyo, losAngeles, london)

        val vm = viewModel()
        val cities = withTimeout(5_000) {
            vm.state.first { it.cities.size == 3 }.cities
        }

        assertEquals(listOf("Los Angeles", "London", "Tokyo"), cities.map { it.name })
    }

    @Test
    fun `deleteCity removes it from state`() = runTest {
        val tokyo = ALL_CITIES.first { it.name == "Tokyo" }
        val london = ALL_CITIES.first { it.name == "London" }
        repository.cities.value = listOf(tokyo, london)

        val vm = viewModel()
        withTimeout(5_000) { vm.state.first { it.cities.size == 2 } }

        vm.deleteCity(tokyo)

        val cities = withTimeout(5_000) {
            vm.state.first { it.cities.size == 1 }.cities
        }
        assertEquals(listOf("London"), cities.map { it.name })
    }

    @Test
    fun `settings default to SYSTEM`() = runTest {
        val vm = viewModel()
        val settings = withTimeout(5_000) {
            vm.state.first { it.cities.isNotEmpty() }.settings
        }
        assertEquals(AppSettings(), settings)
    }

    @Test
    fun `setTimeFormat updates state`() = runTest {
        val vm = viewModel()
        withTimeout(5_000) { vm.state.first { it.cities.isNotEmpty() } }

        vm.setTimeFormat(TimeFormatSetting.TWENTY_FOUR_HOUR)

        val settings = withTimeout(5_000) {
            vm.state.first { it.settings.timeFormat == TimeFormatSetting.TWENTY_FOUR_HOUR }.settings
        }
        assertEquals(TimeFormatSetting.TWENTY_FOUR_HOUR, settings.timeFormat)
    }

    @Test
    fun `setTheme updates state`() = runTest {
        val vm = viewModel()
        withTimeout(5_000) { vm.state.first { it.cities.isNotEmpty() } }

        vm.setTheme(ThemeSetting.DARK)

        val settings = withTimeout(5_000) {
            vm.state.first { it.settings.theme == ThemeSetting.DARK }.settings
        }
        assertEquals(ThemeSetting.DARK, settings.theme)
    }
}
