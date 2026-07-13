package com.dgmltn.worldclock.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.dgmltn.worldclock.data.WorldClockDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformDataModule: Module = module {
    single<RoomDatabase.Builder<WorldClockDatabase>> {
        val context = androidContext()
        Room.databaseBuilder<WorldClockDatabase>(
            context = context,
            name = context.getDatabasePath("config").absolutePath,
        )
    }
    single<HttpClientEngine> { OkHttp.create() }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath {
            androidContext().filesDir.resolve("worldclock.preferences_pb").absolutePath.toPath()
        }
    }
}
