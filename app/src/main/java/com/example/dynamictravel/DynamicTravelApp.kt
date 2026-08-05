package com.example.dynamictravel.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DynamicTravelApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Hilt initialization hook resides here implicitly
    }
}
