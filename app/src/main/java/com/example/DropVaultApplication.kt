package com.example

import android.app.Application
import com.example.diagnostics.AppLogger

class DropVaultApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLogger.init(this)
        AppLogger.installCrashHandler(this)
    }
}
