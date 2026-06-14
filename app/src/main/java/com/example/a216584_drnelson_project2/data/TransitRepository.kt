package com.example.a216584_drnelson_project2.data

import kotlinx.coroutines.flow.Flow

class TransitRepository(private val tripDao: TripDao) {
    val allHistory: Flow<List<TripEntity>> = tripDao.getAllHistory()

    suspend fun insertHistory(destination: String, transitType: String) {
        val historyItem = TripEntity(destination = destination, transitType = transitType)
        tripDao.insertHistory(historyItem)
    }

    suspend fun clearHistory() {
        tripDao.clearAllHistory()
    }
}