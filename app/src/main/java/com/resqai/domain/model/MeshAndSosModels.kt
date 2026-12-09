package com.resqai.domain.model

enum class MeshTransportMode(val label: String) {
    BLE_GATT("Bluetooth LE GATT (Physical Radio)"),
    WIFI_DIRECT("Wi-Fi Direct P2P (Physical Radio)"),
    SIMULATED_100_NODE("100-Node Hackathon Simulator")
}

enum class MeshDeliveryStatus(val label: String) {
    QUEUED("Queued Locally"),
    FORWARDING("Forwarding via Peer"),
    ACK_RECEIVED("Peer Acknowledged"),
    FAILED_RETRY_SCHEDULED("Retry Scheduled")
}

data class MeshPeerDevice(
    val deviceId: String,
    val displayName: String,
    val transport: MeshTransportMode,
    val rssiDbm: Int,
    val isConnected: Boolean,
    val lastSeenEpochMs: Long
)

data class MeshMessage(
    val messageId: String,
    val originDeviceId: String,
    val senderLabel: String,
    val payloadText: String,
    val priority: EmergencySeverity,
    val hopCount: Int,
    val maxHops: Int,
    val signatureHex: String,
    val createdAtEpochMs: Long,
    val deliveryStatus: MeshDeliveryStatus,
    val retryCount: Int,
    val isIncoming: Boolean,
    val isSimulated: Boolean
)

data class SimMeshNode(
    val id: Int,
    val label: String,
    val xNorm: Float, // 0f..1f
    val yNorm: Float, // 0f..1f
    val role: String, // "CITIZEN", "RELAY", "HUB"
    val batteryPct: Int,
    val isOnline: Boolean,
    val hasReceivedPacket: Boolean
)

data class SimMeshStats(
    val totalNodes: Int,
    val activeNodes: Int,
    val linkCount: Int,
    val packetHops: Int,
    val reachedNodes: Int,
    val averageLatencyMs: Int
)

enum class SosDeliveryStatus(val displayText: String) {
    QUEUED_OFFLINE("QUEUED — NOT YET DELIVERED"),
    RELAYED_VIA_MESH("RELAYED VIA RESQ MESH — AWAITING GATEWAY CONFIRMATION"),
    DELIVERED_ONLINE("CONFIRMED DELIVERED TO RESQ BACKEND"),
    FAILED("DELIVERY FAILED — SAVED LOCALLY")
}

data class SosAlert(
    val id: String,
    val userId: String,
    val category: EmergencyCategory,
    val message: String,
    val latitude: Double?,
    val longitude: Double?,
    val locationAccuracyMeters: Float?,
    val status: SosDeliveryStatus,
    val createdAtEpochMs: Long,
    val confirmedAtEpochMs: Long?,
    val meshMessageId: String?
)
