package com.example.aloprefeita

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AloPrefeitaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}