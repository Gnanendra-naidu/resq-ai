package com.resqai.domain.model

enum class EmergencySeverity(val label: String, val priorityWeight: Int) {
    CRITICAL("CRITICAL", 4),
    HIGH("HIGH", 3),
    MODERATE("MODERATE", 2),
    LOW("LOW", 1)
}

enum class EmergencyCategory(val label: String) {
    FLOOD("Flood"),
    FIRE("Fire"),
    EARTHQUAKE("Earthquake"),
    MEDICAL("Medical Emergency"),
    CYCLONE("Cyclone"),
    HOSTEL_EVACUATION("Hostel Evacuation"),
    OTHER("Other")
}

data class EmergencyIncident(
    val id: String,
    val title: String,
    val category: EmergencyCategory,
    val severity: EmergencySeverity,
    val district: String,
    val latitude: Double,
    val longitude: Double,
    val affectedCount: Int,
    val status: String,
    val reportedAtEpochMs: Long,
    val isDemo: Boolean = true
)

enum class HubType(val label: String, val shortCode: String) {
    FOOD_CENTER("Main Food Distribution Center", "FOOD"),
    WATER_POINT("Drinking Water Supply Point", "WATER"),
    MEDICAL_CENTER("Medical Emergency Center", "MED"),
    RELIEF_CAMP("Relief Camp", "CAMP"),
    GOVERNMENT_CENTER("Government Emergency Center", "GOV"),
    SAFE_SHELTER("Safe Shelter", "SHELTER"),
    RESCUE_COORDINATION("Rescue Coordination Point", "RESCUE")
}

data class ReliefHub(
    val id: String,
    val name: String,
    val type: HubType,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val availableSuppliesSummary: String,
    val foodPackets: Int,
    val waterLiters: Int,
    val medicalKits: Int,
    val capacityTotal: Int,
    val capacityOccupied: Int,
    val verified: Boolean,
    val lastUpdatedEpochMs: Long,
    val isSavedOffline: Boolean = false,
    val isDemo: Boolean = true
)

data class WeatherSnapshot(
    val locationName: String,
    val condition: String,
    val temperatureCelsius: Double,
    val windKmh: Double,
    val rainfallMmHr: Double,
    val alertLevel: String,
    val sourceLabel: String, // "LIVE API" or "DEMO"
    val updatedAtEpochMs: Long
)
