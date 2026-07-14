package com.example.pawhome

import android.app.Application
import com.google.firebase.FirebaseApp
import com.mapbox.common.MapboxOptions

class PawHomeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
    }
}
