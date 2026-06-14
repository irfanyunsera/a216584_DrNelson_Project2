package com.example.a216584_drnelson_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val destination: String,
    val transitType: String, // "Bus" atau "Train"
    val timestamp: Long = System.currentTimeMillis() // Menyusun mengikut carian terbaru
)