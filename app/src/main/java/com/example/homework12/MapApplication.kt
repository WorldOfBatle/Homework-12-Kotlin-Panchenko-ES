package com.example.homework12

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class MapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapKitFactory.setApiKey(BuildConfig.MAPKIT_API_KEY)
    }
}