package com.dgmltn.worldclock.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dgmltn.worldclock.domain.FAVORITE_CITIES
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CityRepositoryImplRoomTest {

    private lateinit var database: WorldClockDatabase
    private lateinit var repository: CityRepositoryImplRoom

    @BeforeTest
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<WorldClockDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        repository = CityRepositoryImplRoom(database.cityDao())
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun `starts empty`() = runTest {
        assertTrue(repository.listAll().first().isEmpty())
    }

    @Test
    fun `add and list round-trips a city`() = runTest {
        val city = FAVORITE_CITIES.first()
        repository.addCity(city)
        assertEquals(listOf(city), repository.listAll().first())
    }

    @Test
    fun `add is an upsert`() = runTest {
        val city = FAVORITE_CITIES.first()
        repository.addCity(city)
        repository.addCity(city.copy(name = "LA"))
        val cities = repository.listAll().first()
        assertEquals(1, cities.size)
        assertEquals("LA", cities.single().name)
    }

    @Test
    fun `remove deletes by id`() = runTest {
        val (first, second) = FAVORITE_CITIES
        repository.addCity(first)
        repository.addCity(second)
        repository.removeCity(first.id)
        assertEquals(listOf(second), repository.listAll().first())
    }
}
