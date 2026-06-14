package com.example.a216584_drnelson_project2


data class TransitAlert(
    val id: String = "",
    val transitType: String = "",
    val destination: String = "",
    val issueType: String = "",
    val timestamp: Long = 0L
)

data class TransitUiState(
    val destination: String = "",
    val transitType: String = "", // "Bus" atau "Train"
    val selectedTerminal: String = "",
    val estimatedTime: String = "",
    val estimatedDistance: String = "",
    val isJourneyStarted: Boolean = false,

    val communityAlerts: List<TransitAlert> = emptyList()
)