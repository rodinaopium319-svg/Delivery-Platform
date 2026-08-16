package com.example

import android.app.Application
import org.maplibre.android.MapLibre

class DeliveryApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize MapLibre Native SDK globally with application context
        try {
            MapLibre.getInstance(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
