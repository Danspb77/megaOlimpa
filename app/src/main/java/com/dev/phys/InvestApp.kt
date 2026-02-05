package com.dev.phys

import android.app.Application
import com.dev.phys.di.AppContainer

class InvestApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
