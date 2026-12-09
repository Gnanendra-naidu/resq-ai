package com.resqai.domain.model

enum class AgentType(
    val displayName: String,
    val purpose: String
) {
    EMERGENCY_DETECTION(
        "Emergency Detection Agent",
        "Monitors SOS reports, incident severity, and anomaly clusters for triage."
    ),
    WEATHER_INTELLIGENCE(
        "Weather Intelligence Agent",
        "Assesses rainfall, wind alerts, and flood risk windows."
    ),
    SUPPLY_MANAGEMENT(
        "Supply Management Agent",
        "Audits food, water, and medical inventory and flags shortages."
    ),
    ROUTE_INTELLIGENCE(
        "Route Intelligence Agent",
        "Computes candidate hub-to-request corridors with unverified-road disclaimers."
    ),
    LOGISTICS_COORDINATION(
        "Logistics Coordination Agent",
        "Matches open supply requests to nearest surplus hubs for admin approval."
    ),
    COMMUNICATION(
        "Communication Agent",
        "Coordinates SOS delivery queues, RESQ MESH relays, and multilingual alerts."
    ),
    CENTRAL_COORDINATOR(
        "Central AI Coordinator",
        "Orchestrates the 6 specialist agents and enforces human-in-the-loop approval."
    )
}

enum class AgentRunStatus(val label: String) {
    IDLE("Idle"),
    ANALYZING("Analyzing"),
    AWAITING_HUMAN_APPROVAL("Awaiting Human Approval"),
    COMPLETED("Completed"),
    DEGRADED_OFFLINE("Offline Local Logic")
}

data class AgentState(
    val type: AgentType,
    val currentTask: String,
    val status: AgentRunStatus,
    val lastActivityEpochMs: Long,
    val resultSummary: String,
    val modeLabel: String, // "LOCAL DEMO LOGIC" or "CONNECTED BACKEND AI"
    val requiresHumanApproval: Boolean,
    val history: List<AgentHistoryEntry>
)

data class AgentHistoryEntry(
    val id: String,
    val agentType: AgentType,
    val action: String,
    val outcome: String,
    val timestampEpochMs: Long,
    val modeLabel: String
)
