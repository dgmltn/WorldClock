package com.dgmltn.worldclock.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.dgmltn.worldclock.domain.City
import kotlinx.datetime.TimeZone

// The timezone is persisted as its IANA id — the same TEXT column the Room 2.x TypeConverter
// produced, so existing databases stay compatible.
@Entity(tableName = "city")
data class CityEntity(
    val name: String,
    val country: String,
    val detail: String,
    val latitude: Double,
    val longitude: Double,
    val timeZone: String,
    @PrimaryKey val id: String,
)

internal fun CityEntity.toDomain() = City(
    name = name,
    country = country,
    detail = detail,
    latitude = latitude,
    longitude = longitude,
    timeZone = TimeZone.of(timeZone),
    id = id,
)

internal fun City.toEntity() = CityEntity(
    name = name,
    country = country,
    detail = detail,
    latitude = latitude,
    longitude = longitude,
    timeZone = timeZone.id,
    id = id,
)
