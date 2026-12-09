package com.resqai

import com.resqai.domain.agents.MultiAgentCoordinator
import com.resqai.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class MultiAgentCoordinatorTest {
    @Test
    fun `coordinator initializes all 7 agents and generates dispatch proposal`() {
        val coordinator = MultiAgentCoordinator()
        val hubA = ReliefHub("h1", "Food Hub", HubType.FOOD_CENTER, 16.50, 80.64, "Addr", "Food", 500, 100, 10, 100, 20, true, 1L)
        val hubB = ReliefHub("h2", "Camp", HubType.RELIEF_CAMP, 16.52, 80.65, "Addr2", "Camp", 20, 100, 10, 200, 150, true, 1L)
        val inv = listOf(InventoryItem("i1", "h1", "Food Hub", "s1", SupplyCategory.FOOD_PACKETS, 500, 100, 1L))

        val proposal = coordinator.proposeSupplyDispatch(SupplyCategory.FOOD_PACKETS, 100, hubB, listOf(hubA, hubB), inv)
        assertEquals("h1", proposal.sourceHub.id)
        assertTrue(proposal.routeSafetyDisclaimer.contains("UNVERIFIED"))

        val agents = coordinator.buildAgentStates(
            incidents = emptyList(),
            inventory = inv,
            requests = emptyList(),
            deliveries = emptyList(),
            weather = WeatherSnapshot("Vijayawada", "Rain", 28.0, 20.0, 5.0, "WATCH", "DEMO", 1L),
            pendingSosCount = 0,
            meshQueuedCount = 0,
            history = emptyList(),
            backendAiConnected = false
        )
        assertEquals(7, agents.size)
        assertTrue(agents.all { it.modeLabel == "LOCAL DEMO LOGIC" })
    }
}
