package com.alexandranstr.inside

import android.app.Application
import com.alexandranstr.inside.di.AppContainer

class InsideApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
