package com.dgmltn.worldclock

import com.dgmltn.worldclock.data.di.dataModule
import com.dgmltn.worldclock.ui.di.uiModule
import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(dataModule, uiModule)
    }
}
