package com.example.myapplication

import android.app.Application
import android.util.Log

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.d("DailySyncWorker", "Application onCreate после ребута!")
    }
}