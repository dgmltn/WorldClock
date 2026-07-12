package com.dgmltn.worldclock.data

import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CityRepositoryImplRoom(private val dao: CityDao) : CityRepository {
    override fun listAll(): Flow<List<City>> =
        dao.observeAllCities().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addCity(city: City) {
        dao.addCity(city.toEntity())
    }

    override suspend fun removeCity(cityId: String) {
        dao.deleteCity(cityId)
    }
}
