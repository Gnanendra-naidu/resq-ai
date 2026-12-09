package com.resqai.domain.model

enum class UserRole(val displayName: String, val code: String) {
    CITIZEN("Citizen", "CITIZEN"),
    VOLUNTEER("Volunteer", "VOLUNTEER"),
    SUPPLIER("Supplier", "SUPPLIER"),
    RELIEF_CENTER_ADMIN("Relief Center Administrator", "RELIEF_ADMIN"),
    SUPER_ADMIN("Super Administrator", "SUPER_ADMIN");

    fun canApproveDispatch(): Boolean =
        this == RELIEF_CENTER_ADMIN || this == SUPER_ADMIN

    fun canManageInventory(): Boolean =
        this == SUPPLIER || this == RELIEF_CENTER_ADMIN || this == SUPER_ADMIN

    fun canManageHostelMaps(): Boolean =
        this == RELIEF_CENTER_ADMIN || this == SUPER_ADMIN

    fun canAccessAdminPanel(): Boolean =
        this == RELIEF_CENTER_ADMIN || this == SUPER_ADMIN

    companion object {
        fun fromCode(code: String): UserRole =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true) }
                ?: CITIZEN
    }
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val district: String,
    val isDemoAccount: Boolean,
    val emergencyContacts: List<EmergencyContact> = emptyList()
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val relationship: String
)

data class AuthSession(
    val userId: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val token: String,
    val isDemoMode: Boolean,
    val loggedInAtEpochMs: Long
)
