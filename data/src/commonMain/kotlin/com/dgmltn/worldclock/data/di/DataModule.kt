package com.dgmltn.worldclock.data.di

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dgmltn.worldclock.data.CityRepositoryImplRoom
import com.dgmltn.worldclock.data.SettingsRepositoryImplDataStore
import com.dgmltn.worldclock.data.GeocoderRepositoryImplOpenMeteo
import com.dgmltn.worldclock.data.WorldClockDatabase
import com.dgmltn.worldclock.domain.CityRepository
import com.dgmltn.worldclock.domain.GeocoderRepository
import com.dgmltn.worldclock.domain.SettingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.dsl.module

/** Provides the platform-specific pieces: a Room database builder and a Ktor engine. */
expect val platformDataModule: Module

val dataModule = module {
    includes(platformDataModule)

    // Database
    single<WorldClockDatabase> {
        get<RoomDatabase.Builder<WorldClockDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .fallbackToDestructiveMigration(true) // Only true during development
            .build()
    }

    // DAOs
    single { get<WorldClockDatabase>().cityDao() }

    // Repositories
    single<GeocoderRepository> { GeocoderRepositoryImplOpenMeteo(get()) }
    single<CityRepository> { CityRepositoryImplRoom(get()) }
    single<SettingsRepository> { SettingsRepositoryImplDataStore(get()) }

    // Utility
    single<HttpClient> {
        HttpClient(get<HttpClientEngine>()) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }
}
