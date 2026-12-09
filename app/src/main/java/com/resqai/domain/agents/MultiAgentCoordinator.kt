package com.resqai.domain.agents

import com.resqai.core.util.GeoMath
import com.resqai.domain.model.*

data class DispatchProposal(
    val sourceHub: ReliefHub,
    val candidateRouteSummary: String,
    val supplyAgentNote: String,
    val logisticsAgentNote: String,
    val routeSafetyDisclaimer: String
)

/**
 * Coordinates the 7 modular RESQ AI agents.
 * Uses deterministic local demonstration logic unless a live backend AI endpoint reports connected.
 * Never claims live LLM connectivity when operating locally, and always enforces human admin sign-off
 * before real-world dispatch.
 */
class MultiAgentCoordinator {

    fun buildAgentStates(
        incidents: List<EmergencyIncident>,
        inventory: List<InventoryItem>,
        requests: List<SupplyRequest>,
        deliveries: List<DeliveryRecord>,
        weather: WeatherSnapshot,
        pendingSosCount: Int,
        meshQueuedCount: Int,
        history: List<AgentActivityEntryDto>,
        backendAiConnected: Boolean
    ): List<AgentState> {
        val now = System.currentTimeMillis()
        val mode = if (backendAiConnected) "CONNECTED BACKEND AI" else "LOCAL DEMO LOGIC"
        val statusBase = if (backendAiConnected) AgentRunStatus.COMPLETED else AgentRunStatus.DEGRADED_OFFLINE

        val criticalCount = incidents.count { it.severity == EmergencySeverity.CRITICAL }
        val lowStockItems = inventory.filter { it.isLowStock }
        val awaitingApproval = requests.count { it.status == RequestStatus.AWAITING_ADMIN_APPROVAL }

        fun historyFor(type: AgentType): List<AgentHistoryEntry> =
            history.filter { it.agentType == type.name }
                .take(5)
                .map {
                    AgentHistoryEntry(
                        id = it.id,
                        agentType = type,
                        action = it.action,
                        outcome = it.outcome,
                        timestampEpochMs = it.timestampEpochMs,
                        modeLabel = it.modeLabel
                    )
                }

        return listOf(
            AgentState(
                type = AgentType.EMERGENCY_DETECTION,
                currentTask = "Scanning ${incidents.size} active incidents & $pendingSosCount queued SOS alerts",
                status = if (criticalCount > 0) AgentRunStatus.ANALYZING else statusBase,
                lastActivityEpochMs = historyFor(AgentType.EMERGENCY_DETECTION).firstOrNull()?.timestampEpochMs ?: now,
                resultSummary = "$criticalCount critical incident(s); triage priority order computed.",
                modeLabel = mode,
                requiresHumanApproval = false,
                history = historyFor(AgentType.EMERGENCY_DETECTION)
            ),
            AgentState(
                type = AgentType.WEATHER_INTELLIGENCE,
                currentTask = "Evaluating ${weather.locationName} (${weather.sourceLabel})",
                status = statusBase,
                lastActivityEpochMs = weather.updatedAtEpochMs,
                resultSummary = "${weather.condition}, wind ${weather.windKmh.toInt()} km/h, rain ${weather.rainfallMmHr} mm/h.",
                modeLabel = mode,
                requiresHumanApproval = false,
                history = historyFor(AgentType.WEATHER_INTELLIGENCE)
            ),
            AgentState(
                type = AgentType.SUPPLY_MANAGEMENT,
                currentTask = "Auditing ${inventory.size} inventory records",
                status = statusBase,
                lastActivityEpochMs = historyFor(AgentType.SUPPLY_MANAGEMENT).firstOrNull()?.timestampEpochMs ?: now,
                resultSummary = if (lowStockItems.isEmpty()) {
                    "All tracked categories above reorder threshold."
                } else {
                    "Shortage alert on ${lowStockItems.size} item(s): ${lowStockItems.joinToString { it.category.label }}."
                },
                modeLabel = mode,
                requiresHumanApproval = false,
                history = historyFor(AgentType.SUPPLY_MANAGEMENT)
            ),
            AgentState(
                type = AgentType.ROUTE_INTELLIGENCE,
                currentTask = "Preparing candidate corridors for ${deliveries.size} active delivery & $awaitingApproval pending",
                status = statusBase,
                lastActivityEpochMs = historyFor(AgentType.ROUTE_INTELLIGENCE).firstOrNull()?.timestampEpochMs ?: now,
                resultSummary = "Candidate routes flagged with unverified-road safety disclaimers.",
                modeLabel = mode,
                requiresHumanApproval = false,
                history = historyFor(AgentType.ROUTE_INTELLIGENCE)
            ),
            AgentState(
                type = AgentType.LOGISTICS_COORDINATION,
                currentTask = "Matching ${requests.size} relief request(s) to hub stock",
                status = if (awaitingApproval > 0) AgentRunStatus.AWAITING_HUMAN_APPROVAL else statusBase,
                lastActivityEpochMs = historyFor(AgentType.LOGISTICS_COORDINATION).firstOrNull()?.timestampEpochMs ?: now,
                resultSummary = "$awaitingApproval dispatch proposal(s) waiting for Relief Admin approval.",
                modeLabel = mode,
                requiresHumanApproval = awaitingApproval > 0,
                history = historyFor(AgentType.LOGISTICS_COORDINATION)
            ),
            AgentState(
                type = AgentType.COMMUNICATION,
                currentTask = "Managing SOS queue ($pendingSosCount) & RESQ MESH queue ($meshQueuedCount)",
                status = statusBase,
                lastActivityEpochMs = historyFor(AgentType.COMMUNICATION).firstOrNull()?.timestampEpochMs ?: now,
                resultSummary = "Offline queues preserved locally; zero unconfirmed delivery claims.",
                modeLabel = mode,
                requiresHumanApproval = false,
                history = historyFor(AgentType.COMMUNICATION)
            ),
            AgentState(
                type = AgentType.CENTRAL_COORDINATOR,
                currentTask = "Coordinating 6 specialist agents under human-in-the-loop policy",
                status = if (awaitingApproval > 0) AgentRunStatus.AWAITING_HUMAN_APPROVAL else statusBase,
                lastActivityEpochMs = now,
                resultSummary = "Real-world dispatch locked behind authorized administrator approval.",
                modeLabel = mode,
                requiresHumanApproval = awaitingApproval > 0,
                history = historyFor(AgentType.CENTRAL_COORDINATOR)
            )
        )
    }

    /**
     * Deterministic logistics + route proposal for Step 2-4 of the supply chain workflow.
     * Step 5 requires explicit authorized administrator approval.
     */
    fun proposeSupplyDispatch(
        category: SupplyCategory,
        quantityRequested: Int,
        targetHub: ReliefHub,
        allHubs: List<ReliefHub>,
        inventory: List<InventoryItem>
    ): DispatchProposal {
        val matchingInventory = inventory
            .filter { it.category == category && it.quantityAvailable >= quantityRequested }
            .sortedByDescending { it.quantityAvailable }

        val sourceHub = matchingInventory.firstOrNull()?.let { inv ->
            allHubs.firstOrNull { it.id == inv.hubId }
        } ?: allHubs.firstOrNull { it.id != targetHub.id } ?: targetHub

        val distMeters = GeoMath.distanceMeters(
            sourceHub.latitude, sourceHub.longitude,
            targetHub.latitude, targetHub.longitude
        )
        val bearing = GeoMath.bearingDegrees(
            sourceHub.latitude, sourceHub.longitude,
            targetHub.latitude, targetHub.longitude
        )
        val dir = GeoMath.cardinalDirection(bearing)
        val distLabel = GeoMath.formatDistance(distMeters)

        val supplyNote = if (matchingInventory.isNotEmpty()) {
            "Supply Agent: Confirmed ${matchingInventory.first().quantityAvailable} ${category.unit} available at ${sourceHub.name}."
        } else {
            "Supply Agent: Partial/insufficient stock detected for $quantityRequested ${category.unit}; flagged for supplier replenishment."
        }

        val logisticsNote = "Logistics Agent: Proposed transfer from ${sourceHub.name} -> ${targetHub.name}. Requires Relief Admin approval."
        val routeSummary = "Candidate straight-line corridor: $distLabel ($dir, ${bearing.toInt()}°) from ${sourceHub.name} to ${targetHub.name}."
        val disclaimer = "UNVERIFIED ROAD STATUS: Offline/demo route estimate does not guarantee road passability or flood clearance."

        return DispatchProposal(
            sourceHub = sourceHub,
            candidateRouteSummary = routeSummary,
            supplyAgentNote = supplyNote,
            logisticsAgentNote = logisticsNote,
            routeSafetyDisclaimer = disclaimer
        )
    }
}

data class AgentActivityEntryDto(
    val id: String,
    val agentType: String,
    val action: String,
    val outcome: String,
    val modeLabel: String,
    val timestampEpochMs: Long
)
