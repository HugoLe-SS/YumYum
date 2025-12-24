package com.example.yumyum

import android.app.Application
import com.example.utilities.AppLogger
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class YumYumApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppLogger.d(message = "Application is launched")
    }

    companion object {
        const val TAG = "YumYumApplication"
    }
}