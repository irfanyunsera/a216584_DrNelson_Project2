package com.example.a216584_drnelson_project2

import android.app.Application
import com.example.a216584_drnelson_project2.data.TransitDatabase
import com.example.a216584_drnelson_project2.data.TransitRepository
import com.google.firebase.FirebaseApp // 🎯 1. IMPORT FIREBASE UTAMA

class TransitApplication : Application() {
    val database by lazy { TransitDatabase.getDatabase(this) }
    val repository by lazy { TransitRepository(database.tripDao()) }

    // 🎯 2. TAMBAH BLOK ONCREATE UNTUK INITIALIZE FIREBASE SEBAIK APP DIBUKA
    override fun onCreate() {
        super.onCreate()
        // 🚀 CRITICAL: Mengejutkan enjin Firebase supaya sedia hantar data ke Cloud
        FirebaseApp.initializeApp(this)
    }
}