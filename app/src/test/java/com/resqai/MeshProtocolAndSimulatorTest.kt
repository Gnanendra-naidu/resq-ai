package com.resqai

import com.resqai.domain.mesh.MeshProtocolEngine
import com.resqai.domain.mesh.MeshSimulator100Nodes
import com.resqai.domain.model.EmergencySeverity
import org.junit.Assert.*
import org.junit.Test

class MeshProtocolAndSimulatorTest {
    @Test
    fun `mesh frame encodes, verifies signature, and rejects tampering`() {
        val packet = MeshProtocolEngine.createOutgoingPacket(
            originDeviceId = "dev-01",
            senderLabel = "CitizenA",
            payloadText = "Need drinking water at Block C",
            priority = EmergencySeverity.HIGH
        )
        val encoded = MeshProtocolEngine.encodeFrame(packet)
        val decoded = MeshProtocolEngine.decodeAndVerifyFrame(encoded)

        assertNotNull(decoded)
        assertEquals(packet.messageId, decoded!!.messageId)
        assertEquals(1, decoded.hopCount)
        assertTrue(MeshProtocolEngine.shouldRelay(decoded, alreadySeen = false, relayOptIn = true))
        assertFalse(MeshProtocolEngine.shouldRelay(decoded, alreadySeen = true, relayOptIn = true))

        // Tamper payload
        val tampered = String(encoded).replace("water", "fuel").toByteArray()
        assertNull(MeshProtocolEngine.decodeAndVerifyFrame(tampered))
    }

    @Test
    fun `100 node simulator builds 100 nodes and propagates emergency flood`() {
        val sim = MeshSimulator100Nodes()
        assertEquals(100, sim.getNodes().size)
        val (_, stats) = sim.simulateEmergencyBroadcast()
        assertEquals(100, stats.totalNodes)
        assertTrue(stats.reachedNodes > 1)
    }
}
