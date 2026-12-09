package com.resqai.domain.mesh

import com.resqai.domain.model.SimMeshNode
import com.resqai.domain.model.SimMeshStats
import kotlin.math.hypot
import kotlin.random.Random

/**
 * Hackathon 100-node network simulator.
 * Strictly separated from physical BLE/Wi-Fi Direct device-to-device radio transport.
 */
class MeshSimulator100Nodes {
    private val linkRadiusNorm = 0.16f
    private var nodes: List<SimMeshNode> = generateInitialNodes()
    private var edges: List<Pair<Int, Int>> = computeEdges(nodes)

    fun getNodes(): List<SimMeshNode> = nodes
    fun getEdges(): List<Pair<Int, Int>> = edges

    fun regenerate(outagePercent: Int = 10): SimMeshStats {
        nodes = generateInitialNodes(outagePercent)
        edges = computeEdges(nodes)
        return computeStats(maxHopObserved = 0, reached = 0)
    }

    /**
     * Simulates store-and-forward flood propagation from source node 0 (or first online node).
     */
    fun simulateEmergencyBroadcast(): Pair<List<SimMeshNode>, SimMeshStats> {
        val onlineSet = nodes.filter { it.isOnline }.map { it.id }.toSet()
        if (onlineSet.isEmpty()) {
            return nodes to computeStats(0, 0)
        }

        val startId = nodes.firstOrNull { it.isOnline }?.id ?: 0
        val adj = mutableMapOf<Int, MutableList<Int>>()
        for ((a, b) in edges) {
            if (a in onlineSet && b in onlineSet) {
                adj.getOrPut(a) { mutableListOf() }.add(b)
                adj.getOrPut(b) { mutableListOf() }.add(a)
            }
        }

        val visited = mutableSetOf(startId)
        val dist = mutableMapOf(startId to 0)
        val queue = ArrayDeque<Int>().apply { add(startId) }
        var maxHop = 0

        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            val d = dist[curr] ?: 0
            if (d >= MeshProtocolEngine.DEFAULT_MAX_HOPS) continue
            for (next in adj[curr].orEmpty()) {
                if (next !in visited) {
                    visited.add(next)
                    val nd = d + 1
                    dist[next] = nd
                    if (nd > maxHop) maxHop = nd
                    queue.add(next)
                }
            }
        }

        nodes = nodes.map { node ->
            node.copy(hasReceivedPacket = node.id in visited)
        }

        return nodes to computeStats(maxHopObserved = maxHop, reached = visited.size)
    }

    fun getStats(): SimMeshStats {
        val reached = nodes.count { it.hasReceivedPacket }
        return computeStats(maxHopObserved = if (reached > 1) 4 else 0, reached = reached)
    }

    private fun computeStats(maxHopObserved: Int, reached: Int): SimMeshStats {
        val active = nodes.count { it.isOnline }
        return SimMeshStats(
            totalNodes = nodes.size,
            activeNodes = active,
            linkCount = edges.size,
            packetHops = maxHopObserved,
            reachedNodes = reached,
            averageLatencyMs = if (reached > 0) 42 + maxHopObserved * 28 else 0
        )
    }

    private fun generateInitialNodes(outagePercent: Int = 10): List<SimMeshNode> {
        val rng = Random(2026)
        return (0 until 100).map { idx ->
            // 10x10 jittered grid for clean visualization on phone screens
            val gx = (idx % 10) / 9f
            val gy = (idx / 10) / 9f
            val jx = (gx * 0.84f + 0.08f + (rng.nextFloat() - 0.5f) * 0.06f).coerceIn(0.04f, 0.96f)
            val jy = (gy * 0.84f + 0.08f + (rng.nextFloat() - 0.5f) * 0.06f).coerceIn(0.04f, 0.96f)
            val role = when {
                idx == 0 || idx == 99 || idx == 45 -> "HUB"
                idx % 5 == 0 -> "RELAY"
                else -> "CITIZEN"
            }
            val online = idx == 0 || rng.nextInt(100) >= outagePercent
            SimMeshNode(
                id = idx,
                label = "SIM-${idx + 1}",
                xNorm = jx,
                yNorm = jy,
                role = role,
                batteryPct = rng.nextInt(25, 100),
                isOnline = online,
                hasReceivedPacket = false
            )
        }
    }

    private fun computeEdges(nodeList: List<SimMeshNode>): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        for (i in nodeList.indices) {
            for (j in i + 1 until nodeList.size) {
                val a = nodeList[i]
                val b = nodeList[j]
                if (!a.isOnline || !b.isOnline) continue
                val d = hypot((a.xNorm - b.xNorm).toDouble(), (a.yNorm - b.yNorm).toDouble()).toFloat()
                if (d <= linkRadiusNorm) {
                    result.add(a.id to b.id)
                }
            }
        }
        return result
    }
}
