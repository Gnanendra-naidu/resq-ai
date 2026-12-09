package com.resqai.features.mesh

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.permissions.PermissionHelper
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.EmergencySeverity
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors

@Composable
fun MeshScreen(viewModel: ResqAppViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ResqColors.NavySurface,
            contentColor = ResqColors.CyanAccent
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Physical BLE / Wi-Fi Direct") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("100-Node Simulator (Demo)") }
            )
        }

        if (selectedTab == 0) {
            PhysicalMeshTab(viewModel)
        } else {
            Simulator100NodeTab(viewModel)
        }
    }
}

@Composable
private fun PhysicalMeshTab(viewModel: ResqAppViewModel) {
    val radioState by viewModel.meshRadioState.collectAsState()
    val messages by viewModel.meshMessages.collectAsState()
    val relayOptIn by viewModel.meshRelayOptIn.collectAsState()
    val lastSync by viewModel.lastSyncEpoch.collectAsState()

    var msgText by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(EmergencySeverity.HIGH) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.repository.meshRadio.refreshCapabilities()
    }

    val realMessages = remember(messages) { messages.filter { !it.isSimulated } }
    val sentCount = realMessages.count { !it.isIncoming }
    val recvCount = realMessages.count { it.isIncoming }
    val pendingCount = realMessages.count { it.deliveryStatus.name.contains("QUEUED") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ResqCard(borderColor = ResqColors.ElectricBlue.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Real Device-to-Device Radio", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        text = if (radioState.isScanning) "SCANNING BLE" else "IDLE",
                        color = if (radioState.isScanning) ResqColors.SafeGreen else ResqColors.WarningAmber
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(radioState.statusText, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Note: Real multi-phone mesh requires 2+ physical Android devices with BLE/Wi-Fi Direct in range. Wi-Fi Direct does not provide automatic multi-hop routing.",
                    fontSize = 11.sp,
                    color = ResqColors.TextMuted
                )
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!radioState.hasPermissions) {
                        Button(onClick = {
                            val req = (PermissionHelper.bluetoothPermissions() + PermissionHelper.nearbyWifiPermissions()).toTypedArray()
                            permLauncher.launch(req)
                        }) {
                            Text("Grant Radio Permissions")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (radioState.isScanning) viewModel.stopMeshRadio() else viewModel.startMeshRadio()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
                        ) {
                            Text(if (radioState.isScanning) "Pause Radio" else "Start BLE + Wi-Fi Direct")
                        }
                    }
                }
            }
        }

        // Stats & Privacy Relay Opt-In
        item {
            ResqCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MeshMetric("Nearby", "${radioState.nearbyPeers.size}")
                    MeshMetric("Sent", "$sentCount")
                    MeshMetric("Received", "$recvCount")
                    MeshMetric("Pending", "$pendingCount")
                }
                Spacer(Modifier.height(8.dp))
                Text("Last Sync: ${TimeFormat.formatDateTime(lastSync)}", fontSize = 11.sp, color = ResqColors.TextMuted)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Store-and-forward relay opt-in (max 4 hops)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = relayOptIn, onCheckedChange = { viewModel.setMeshRelayOptIn(it) })
                }
            }
        }

        // Compose Broadcast Packet
        item {
            ResqCard {
                Text("Queue / Send Mesh Emergency Packet", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = msgText,
                    onValueChange = { msgText = it },
                    label = { Text("Short emergency message (max 180 chars)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(EmergencySeverity.CRITICAL, EmergencySeverity.HIGH, EmergencySeverity.MODERATE).forEach { sev ->
                        FilterChip(
                            selected = priority == sev,
                            onClick = { priority = sev },
                            label = { Text(sev.label, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.sendRealMeshMessage(msgText, priority)
                        msgText = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign & Queue Packet")
                }
            }
        }

        if (radioState.nearbyPeers.isNotEmpty()) {
            item { Text("Nearby Discovered Peers", style = MaterialTheme.typography.titleMedium) }
            items(radioState.nearbyPeers, key = { it.deviceId }) { peer ->
                ResqCard {
                    Text("${peer.displayName} (${peer.deviceId})", style = MaterialTheme.typography.titleMedium)
                    Text("${peer.transport.label} • RSSI ${peer.rssiDbm} dBm", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item { Text("Local Store-and-Forward Message Queue (${realMessages.size})", style = MaterialTheme.typography.titleMedium) }
        items(realMessages, key = { it.messageId }) { msg ->
            ResqCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${msg.senderLabel} • #${msg.messageId}", style = MaterialTheme.typography.titleMedium)
                    StatusPill(msg.deliveryStatus.label, ResqColors.CyanAccent)
                }
                Spacer(Modifier.height(4.dp))
                Text(msg.payloadText, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Sig: ${msg.signatureHex} • Hops: ${msg.hopCount}/${msg.maxHops} • ${TimeFormat.formatTime(msg.createdAtEpochMs)}",
                    fontSize = 11.sp,
                    color = ResqColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun Simulator100NodeTab(viewModel: ResqAppViewModel) {
    val nodes by viewModel.simNodes.collectAsState()
    val edges by viewModel.simEdges.collectAsState()
    val stats by viewModel.simStats.collectAsState()
    var outagePct by remember { mutableFloatStateOf(10f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ResqCard(borderColor = ResqColors.WarningAmber) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("100-Node Hackathon Simulation", style = MaterialTheme.typography.titleMedium)
                    StatusPill("SIMULATED", ResqColors.WarningAmber)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "SIMULATED 100-NODE TOPOLOGY: Software model demonstrating multi-hop flood behavior under outages. Does NOT represent 100 physical Bluetooth radios.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResqColors.WarningAmber
                )
            }
        }

        item {
            ResqCard {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .background(ResqColors.NavyBackground, RoundedCornerShape(12.dp))
                ) {
                    val w = size.width
                    val h = size.height
                    edges.forEach { (aId, bId) ->
                        val a = nodes.getOrNull(aId)
                        val b = nodes.getOrNull(bId)
                        if (a != null && b != null) {
                            val bothReached = a.hasReceivedPacket && b.hasReceivedPacket
                            drawLine(
                                color = if (bothReached) ResqColors.CyanAccent.copy(alpha = 0.55f) else ResqColors.NavyBorder.copy(alpha = 0.45f),
                                start = Offset(a.xNorm * w, a.yNorm * h),
                                end = Offset(b.xNorm * w, b.yNorm * h),
                                strokeWidth = if (bothReached) 2.2f else 1f
                            )
                        }
                    }
                    nodes.forEach { n ->
                        val color = when {
                            !n.isOnline -> ResqColors.EmergencyRed.copy(alpha = 0.45f)
                            n.hasReceivedPacket -> ResqColors.SafeGreen
                            n.role == "HUB" -> ResqColors.WarningAmber
                            else -> ResqColors.ElectricBlue
                        }
                        drawCircle(
                            color = color,
                            radius = if (n.role == "HUB") 8f else 5f,
                            center = Offset(n.xNorm * w, n.yNorm * h)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MeshMetric("Nodes", "${stats.activeNodes}/${stats.totalNodes}")
                    MeshMetric("Links", "${stats.linkCount}")
                    MeshMetric("Reached", "${stats.reachedNodes}")
                    MeshMetric("Hops", "${stats.packetHops}")
                    MeshMetric("Avg ms", "${stats.averageLatencyMs}")
                }
                Spacer(Modifier.height(10.dp))
                Text("Simulated Node Outage: ${outagePct.toInt()}%", fontSize = 12.sp, color = ResqColors.TextSecondary)
                Slider(
                    value = outagePct,
                    onValueChange = { outagePct = it },
                    valueRange = 0f..50f
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { viewModel.resetSimTopology(outagePct.toInt()) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Rebuild Mesh")
                    }
                    Button(
                        onClick = { viewModel.runSimBroadcast() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
                    ) {
                        Text("Simulate SOS Flood")
                    }
                }
            }
        }
    }
}

@Composable
private fun MeshMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ResqColors.CyanAccent)
        Text(label, fontSize = 11.sp, color = ResqColors.TextMuted)
    }
}
