package com.dgmltn.worldclock.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.dgmltn.worldclock.data.WorldClockDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.java.Java
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

actual val platformDataModule: Module = module {
    single<RoomDatabase.Builder<WorldClockDatabase>> {
        Room.databaseBuilder<WorldClockDatabase>(
            name = File(System.getProperty("java.io.tmpdir"), "worldclock-config.db").absolutePath,
        )
    }
    single<HttpClientEngine> { Java.create() }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath {
            File(System.getProperty("java.io.tmpdir"), "worldclock.preferences_pb")
                .absolutePath.toPath()
        }
    }
}
