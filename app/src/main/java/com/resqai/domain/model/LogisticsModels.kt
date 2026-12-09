package com.resqai.domain.model

enum class SupplyCategory(val label: String, val unit: String) {
    FOOD_PACKETS("Food Packets", "packs"),
    DRINKING_WATER("Drinking Water", "liters"),
    MEDICAL_KITS("Medical Kits", "kits"),
    BLANKETS("Blankets", "units"),
    CLOTHING("Clothing", "sets"),
    HYGIENE_KITS("Hygiene Kits", "kits"),
    EMERGENCY_ESSENTIALS("Emergency Essentials", "kits")
}

data class SupplierInfo(
    val id: String,
    val name: String,
    val contactPhone: String,
    val hubOrCity: String,
    val verified: Boolean,
    val isDemo: Boolean = true
)

data class InventoryItem(
    val id: String,
    val hubId: String,
    val hubName: String,
    val supplierId: String,
    val category: SupplyCategory,
    val quantityAvailable: Int,
    val reorderThreshold: Int,
    val updatedAtEpochMs: Long,
    val isDemo: Boolean = true
) {
    val isLowStock: Boolean get() = quantityAvailable <= reorderThreshold
}

enum class RequestStatus(val label: String) {
    PENDING_TRIAGE("Pending Agent Triage"),
    AWAITING_ADMIN_APPROVAL("Awaiting Admin Approval"),
    APPROVED_FOR_DISPATCH("Approved for Dispatch"),
    IN_TRANSIT("In Transit"),
    DELIVERED("Delivered"),
    REJECTED("Rejected")
}

data class SupplyRequest(
    val id: String,
    val requesterId: String,
    val requesterName: String,
    val targetHubId: String,
    val targetHubName: String,
    val category: SupplyCategory,
    val quantityRequested: Int,
    val urgency: EmergencySeverity,
    val notes: String,
    val status: RequestStatus,
    val assignedAgentNote: String,
    val candidateRouteSummary: String,
    val approvedBy: String?,
    val createdAtEpochMs: Long,
    val syncedToServer: Boolean,
    val isDemo: Boolean = true
)

enum class DeliveryStatus(val label: String) {
    SCHEDULED("Scheduled"),
    DISPATCHED("Dispatched"),
    EN_ROUTE("En Route"),
    DELIVERED("Delivered")
}

data class DeliveryRecord(
    val id: String,
    val requestId: String,
    val fromHubName: String,
    val toLocationName: String,
    val category: SupplyCategory,
    val quantity: Int,
    val routeSummary: String,
    val routeSafetyDisclaimer: String,
    val status: DeliveryStatus,
    val approvedByAdmin: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val isDemo: Boolean = true
)
