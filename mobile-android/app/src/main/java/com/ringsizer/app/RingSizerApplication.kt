package com.ringsizer.app

import android.app.Application
import com.ringsizer.app.data.local.AppDatabase

class RingSizerApplication : Application() {
    
    val database: AppDatabase by lazy {
        try {
            AppDatabase.getDatabase(this)
        } catch (e: Exception) {
            e.printStackTrace()
            // Return a fallback or handle error
            throw e
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        try {
            // Initialize any global components here if needed
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

