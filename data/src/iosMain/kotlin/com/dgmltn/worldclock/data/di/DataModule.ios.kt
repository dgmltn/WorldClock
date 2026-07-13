package com.dgmltn.worldclock.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.dgmltn.worldclock.data.WorldClockDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual val platformDataModule: Module = module {
    single<RoomDatabase.Builder<WorldClockDatabase>> {
        Room.databaseBuilder<WorldClockDatabase>(
            name = documentDirectoryPath() + "/config.db",
        )
    }
    single<HttpClientEngine> { Darwin.create() }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath {
            (documentDirectoryPath() + "/worldclock.preferences_pb").toPath()
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectoryPath(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(documentDirectory?.path) { "Unable to resolve iOS documents directory" }
}
