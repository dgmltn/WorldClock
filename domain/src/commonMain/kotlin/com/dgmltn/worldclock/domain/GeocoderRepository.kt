package com.dgmltn.worldclock.domain

/**
 * Repository interface for geocoding services.
 */
interface GeocoderRepository {
    suspend fun searchCityByName(name: String, limit: Int = 5): List<City>
}
