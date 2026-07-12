package com.dgmltn.worldclock.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM city")
    fun observeAllCities(): Flow<List<CityEntity>>

    @Upsert
    suspend fun addCity(city: CityEntity)

    @Query("DELETE FROM city WHERE id = :cityId")
    suspend fun deleteCity(cityId: String)
}
