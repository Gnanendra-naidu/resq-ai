package com.resqai.domain.model

enum class AssistantLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    TELUGU("te", "తెలుగు (Telugu)"),
    HINDI("hi", "हिन्दी (Hindi)")
}

data class AssistantChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val language: AssistantLanguage,
    val modeUsed: String, // "OFFLINE KNOWLEDGE BASE" or "ONLINE BACKEND AI"
    val referenceNote: String?,
    val timestampEpochMs: Long
)

data class OfflineSafetyGuide(
    val id: String,
    val category: EmergencyCategory,
    val titleEn: String,
    val titleTe: String,
    val titleHi: String,
    val stepsEn: List<String>,
    val stepsTe: List<String>,
    val stepsHi: List<String>,
    val emergencyNumber: String,
    val source: String,
    val verifiedDate: String
)

enum class AcademyCategory(val label: String) {
    HOSTEL_COLLEGE("Hostel & College Safety"),
    FLOOD("Flood Safety"),
    EARTHQUAKE("Earthquake Safety"),
    FIRE("Fire Safety"),
    FIRST_AID("First Aid Awareness"),
    CYCLONE("Cyclone Safety")
}

enum class ResourceMediaType(val label: String) {
    PDF_GUIDE("Downloadable Guide"),
    INFOGRAPHIC("Infographic"),
    VIDEO_BRIEF("Video Brief"),
    CHECKLIST("Safety Checklist")
}

data class AcademyResource(
    val id: String,
    val category: AcademyCategory,
    val mediaType: ResourceMediaType,
    val title: String,
    val description: String,
    val source: String,
    val language: AssistantLanguage,
    val durationOrSize: String,
    val verificationDate: String,
    val isDownloaded: Boolean,
    val contentMarkdown: String
)

data class HostelSafetyMap(
    val id: String,
    val buildingName: String,
    val floorLabel: String,
    val emergencyExits: String,
    val assemblyPoint: String,
    val medicalRoomLocation: String,
    val fireEquipmentLocations: String,
    val verifiedByAdmin: String,
    val updatedAtEpochMs: Long,
    val isDemo: Boolean = true
)
