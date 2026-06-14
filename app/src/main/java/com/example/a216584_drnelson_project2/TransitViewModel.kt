package com.example.a216584_drnelson_project2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a216584_drnelson_project2.data.TripEntity
import com.example.a216584_drnelson_project2.data.TransitRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class TransitViewModel(private val repository: TransitRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TransitUiState())
    val uiState: StateFlow<TransitUiState> = _uiState.asStateFlow()

    // Membaca data sejarah carian dari Room DB secara automatik
    val searchHistory: StateFlow<List<TripEntity>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ☁️ Rujukan Instance Utama untuk Firebase Firestore
    private val firestore = FirebaseFirestore.getInstance()

    init {

        listenToCommunityAlerts()
    }

    fun setTransitType(type: String) {
        _uiState.update { it.copy(transitType = type) }
    }

    fun updateDestination(dest: String) {
        _uiState.update { it.copy(destination = dest) }

        // MENYIMPAN KE DALAM DATABASE LOCAL ROOM
        viewModelScope.launch {
            repository.insertHistory(destination = dest, transitType = _uiState.value.transitType)
        }
    }

    fun selectRoute(terminal: String, time: String, dist: String) {
        _uiState.update { it.copy(
            selectedTerminal = terminal,
            estimatedTime = time,
            estimatedDistance = dist
        ) }
    }

    fun startJourney() {
        _uiState.update { it.copy(isJourneyStarted = true) }
    }


    fun resetTrip() {
        _uiState.value = TransitUiState(communityAlerts = _uiState.value.communityAlerts)
    }

    // 🛠️ Fungsi ini baru betul-betul padam data dalam Room DB
    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // =================================================================
    // ☁️ FIREBASE CLOUD INTEGRATION FUNCTIONS
    // =================================================================

    // 1. 📤 FUNGSI UNTUK MENGHANTAR LAPORAN GANGGUAN KE FIREBASE CLOUD
    fun reportTransitIssue(issueType: String) {
        val currentDest = _uiState.value.destination
        val currentType = _uiState.value.transitType
        val uniqueId = UUID.randomUUID().toString()

        val alertData = TransitAlert(
            id = uniqueId,
            transitType = currentType,
            destination = currentDest,
            issueType = issueType,
            timestamp = System.currentTimeMillis()
        )

        firestore.collection("transit_alerts")
            .document(uniqueId)
            .set(alertData)
    }

    // 2. 📥 FUNGSI UNTUK MEMBACA DATA SECARA AUTOMATIK & REAL-TIME DARI FIREBASE CLOUD
    private fun listenToCommunityAlerts() {
        firestore.collection("transit_alerts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener


                val alerts = snapshot.toObjects(TransitAlert::class.java)
                _uiState.update { it.copy(communityAlerts = alerts) }
            }
    }

    class Factory(private val repository: TransitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TransitViewModel::class.java)) {
                return TransitViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}