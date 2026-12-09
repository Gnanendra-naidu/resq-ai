package com.resqai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val roleCode: String,
    val district: String,
    val isDemoAccount: Boolean,
    val createdAtEpochMs: Long
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val phone: String,
    val relationship: String
)

@Entity(tableName = "emergency_incidents")
data class EmergencyIncidentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val severity: String,
    val district: String,
    val latitude: Double,
    val longitude: Double,
    val affectedCount: Int,
    val status: String,
    val reportedAtEpochMs: Long,
    val isDemo: Boolean
)

@Entity(tableName = "relief_hubs")
data class ReliefHubEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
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
    val isSavedOffline: Boolean,
    val isDemo: Boolean
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val id: String,
    val hubId: String,
    val hubName: String,
    val supplierId: String,
    val category: String,
    val quantityAvailable: Int,
    val reorderThreshold: Int,
    val updatedAtEpochMs: Long,
    val isDemo: Boolean
)

@Entity(tableName = "supply_requests")
data class SupplyRequestEntity(
    @PrimaryKey val id: String,
    val requesterId: String,
    val requesterName: String,
    val targetHubId: String,
    val targetHubName: String,
    val category: String,
    val quantityRequested: Int,
    val urgency: String,
    val notes: String,
    val status: String,
    val assignedAgentNote: String,
    val candidateRouteSummary: String,
    val approvedBy: String?,
    val createdAtEpochMs: Long,
    val syncedToServer: Boolean,
    val isDemo: Boolean
)

@Entity(tableName = "deliveries")
data class DeliveryEntity(
    @PrimaryKey val id: String,
    val requestId: String,
    val fromHubName: String,
    val toLocationName: String,
    val category: String,
    val quantity: Int,
    val routeSummary: String,
    val routeSafetyDisclaimer: String,
    val status: String,
    val approvedByAdmin: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val isDemo: Boolean
)

@Entity(tableName = "sos_alerts")
data class SosAlertEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val category: String,
    val message: String,
    val latitude: Double?,
    val longitude: Double?,
    val locationAccuracyMeters: Float?,
    val status: String,
    val createdAtEpochMs: Long,
    val confirmedAtEpochMs: Long?,
    val meshMessageId: String?
)

@Entity(tableName = "mesh_messages")
data class MeshMessageEntity(
    @PrimaryKey val messageId: String,
    val originDeviceId: String,
    val senderLabel: String,
    val payloadText: String,
    val priority: String,
    val hopCount: Int,
    val maxHops: Int,
    val signatureHex: String,
    val createdAtEpochMs: Long,
    val deliveryStatus: String,
    val retryCount: Int,
    val isIncoming: Boolean,
    val isSimulated: Boolean
)

@Entity(tableName = "agent_activity")
data class AgentActivityEntity(
    @PrimaryKey val id: String,
    val agentType: String,
    val action: String,
    val outcome: String,
    val modeLabel: String,
    val timestampEpochMs: Long
)

@Entity(tableName = "academy_resources")
data class AcademyResourceEntity(
    @PrimaryKey val id: String,
    val category: String,
    val mediaType: String,
    val title: String,
    val description: String,
    val source: String,
    val languageCode: String,
    val durationOrSize: String,
    val verificationDate: String,
    val isDownloaded: Boolean,
    val contentMarkdown: String
)

@Entity(tableName = "hostel_safety_maps")
data class HostelSafetyMapEntity(
    @PrimaryKey val id: String,
    val buildingName: String,
    val floorLabel: String,
    val emergencyExits: String,
    val assemblyPoint: String,
    val medicalRoomLocation: String,
    val fireEquipmentLocations: String,
    val verifiedByAdmin: String,
    val updatedAtEpochMs: Long,
    val isDemo: Boolean
)

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String,
    val label: String,
    val latitude: Double,
    val longitude: Double,
    val notes: String,
    val savedAtEpochMs: Long
)

@Entity(tableName = "offline_sync_records")
data class OfflineSyncRecordEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val entityId: String,
    val payloadJson: String,
    val idempotencyKey: String,
    val status: String, // "PENDING", "SYNCED", "CONFLICT_RESOLVED"
    val retryCount: Int,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)
