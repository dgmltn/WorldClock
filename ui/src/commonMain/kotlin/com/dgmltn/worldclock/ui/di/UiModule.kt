package com.dgmltn.worldclock.ui.di

import com.dgmltn.worldclock.ui.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule = module {
    viewModelOf(::MainViewModel)
}
