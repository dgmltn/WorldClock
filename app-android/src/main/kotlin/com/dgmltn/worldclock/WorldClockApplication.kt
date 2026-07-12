package com.dgmltn.worldclock

import android.app.Application
import com.dgmltn.worldclock.data.di.dataModule
import com.dgmltn.worldclock.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class WorldClockApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@WorldClockApplication)
            modules(dataModule, uiModule)
        }
    }
}
