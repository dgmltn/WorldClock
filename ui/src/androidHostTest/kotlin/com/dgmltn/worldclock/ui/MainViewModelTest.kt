package com.dgmltn.worldclock.ui

import com.dgmltn.worldclock.domain.ALL_CITIES
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.CityRepository
import com.dgmltn.worldclock.domain.GeocoderRepository
import com.dgmltn.worldclock.domain.StaticMapUrlProvider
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

private class FakeMapUrlProvider : StaticMapUrlProvider {
    override fun url(latitude: Double, longitude: Double, widthPx: Int, heightPx: Int) =
        "map://$latitude,$longitude/${widthPx}x$heightPx"
}

class MainViewModelTest {

    private val repository = FakeCityRepository()

    private fun viewModel() = MainViewModel(FakeGeocoderRepository(), repository, FakeMapUrlProvider())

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
    fun `mapUrl delegates to the provider`() = runTest {
        val vm = viewModel()
        val tokyo = ALL_CITIES.first { it.name == "Tokyo" }
        assertEquals("map://35.6762,139.6503/480x240", vm.mapUrl(tokyo, 480, 240))
    }
}
