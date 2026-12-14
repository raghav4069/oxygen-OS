package com.oxygen.experience

import android.app.Application

/**
 * Application entry point. Kept deliberately thin (no DI framework) to stay
 * light on a low-RAM target device (Galaxy J8 / Android 10).
 */
class OxygenExperienceApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
