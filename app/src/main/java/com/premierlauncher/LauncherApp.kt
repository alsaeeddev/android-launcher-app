package com.premierlauncher

import android.app.Application

import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Application class annotated with @HiltAndroidApp to trigger Hilt's code
 * generation, which sets up the application-level DI component.
 *
 * This is the entry point for the entire DI graph.
 */
@HiltAndroidApp
class LauncherApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Plant Timber logging tree only in debug builds
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("PremierLauncher Application started")
    }
}
