package com.metabol.app

import android.app.Application
import com.metabol.app.di.AppContainer

class MetabolApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
