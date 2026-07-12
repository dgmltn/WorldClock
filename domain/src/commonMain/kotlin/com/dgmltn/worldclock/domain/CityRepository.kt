package com.dgmltn.worldclock.domain

import kotlinx.coroutines.flow.Flow

interface CityRepository {
    fun listAll(): Flow<List<City>>

    suspend fun addCity(city: City)

    suspend fun removeCity(cityId: String)
}
