package com.easyobd

import android.app.Application
import com.easyobd.logging.CrashLogger
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EasyOBDApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashLogger.init(this)
        CrashLogger.log("APP", "EasyOBD started")
    }
}
