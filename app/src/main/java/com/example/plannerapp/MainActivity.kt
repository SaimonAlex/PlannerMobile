package com.example.plannerapp

import android.app.Application
import android.content.Context
import android.util.Log
import com.jakewharton.threetenabp.AndroidThreeTen

class MainActivity : Application() {
    companion object {
        lateinit var instance: MainActivity
        lateinit var appContext: Context
            private set
        const val TAG = "PlannerApp"
    }

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        instance = this
        AndroidThreeTen.init(this)
        Log.d(TAG, "Application started")
    }
}