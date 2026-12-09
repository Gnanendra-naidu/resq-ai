package com.resqai.features.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.*
import com.resqai.features.ResqAppViewModel
import com.resqai.navigation.ResqRoutes
import com.resqai.ui.components.QuickModuleTile
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.SectionHeader
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors

@Composable
fun DashboardScreen(
    viewModel: ResqAppViewModel,
    onNavigate: (String) -> Unit
) {
    val session by viewModel.session.collectAsState()
    val incidents by viewModel.incidents.collectAsState()
    val hubs by viewModel.hubs.collectAsState()
    val inventory by viewModel.inventory.collectAsState()
    val requests by viewModel.supplyRequests.collectAsState()
    val deliveries by viewModel.deliveries.collectAsState()
    val agents by viewModel.agentStates.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val backendHealth by viewModel.backendHealth.collectAsState()

    val weather = remember(isOnline, backendHealth) {
        viewModel.repository.currentWeatherSnapshot()
    }

    val totalFood = hubs.sumOf { it.foodPackets }
    val totalWater = hubs.sumOf { it.waterLiters }
    val totalMedical = hubs.sumOf { it.medicalKits }
    val pendingReqs = requests.count {
        it.status == RequestStatus.AWAITING_ADMIN_APPROVAL || it.status == RequestStatus.PENDING_TRIAGE
    }
    val activeDeliveries = deliveries.count { it.status != DeliveryStatus.DELIVERED }
    var expandedAgent by remember { mutableStateOf<AgentType?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("RESQ COMMAND", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${session?.fullName ?: "Responder"} • ${session?.role?.displayName ?: "Citizen"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ResqColors.CyanAccent
                    )
                }
                IconButton(onClick = { viewModel.syncNow() }) {
                    Icon(Icons.Default.Sync, contentDescription = "Sync now", tint = ResqColors.CyanAccent)
                }
            }
        }

        // Quick Action Tiles for secondary native tools
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickModuleTile(
                    title = "RESQ Compass",
                    subtitle = "Sensor Bearing",
                    icon = Icons.Default.Explore,
                    accent = ResqColors.CyanAccent,
                    onClick = { onNavigate(ResqRoutes.COMPASS) },
                    modifier = Modifier.weight(1f)
                )
                QuickModuleTile(
                    title = "RESQ Logistics",
                    subtitle = "$pendingReqs pending",
                    icon = Icons.Default.LocalShipping,
                    accent = ResqColors.ElectricBlue,
                    onClick = { onNavigate(ResqRoutes.LOGISTICS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickModuleTile(
                    title = "RESQ Academy",
                    subtitle = "Safety & Hostel",
                    icon = Icons.Default.MenuBook,
                    accent = ResqColors.SafeGreen,
                    onClick = { onNavigate(ResqRoutes.ACADEMY) },
                    modifier = Modifier.weight(1f)
                )
                QuickModuleTile(
                    title = if (session?.role?.canAccessAdminPanel() == true) "Admin Console" else "RESQ SOS",
                    subtitle = if (session?.role?.canAccessAdminPanel() == true) "Approvals & Maps" else "Offline Queue",
                    icon = if (session?.role?.canAccessAdminPanel() == true) Icons.Default.AdminPanelSettings else Icons.Default.Sos,
                    accent = if (session?.role?.canAccessAdminPanel() == true) ResqColors.WarningAmber else ResqColors.EmergencyRed,
                    onClick = {
                        onNavigate(if (session?.role?.canAccessAdminPanel() == true) ResqRoutes.ADMIN else ResqRoutes.SOS)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Supply & Relief Metrics Card
        item {
            ResqCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Relief Supply & Operations", style = MaterialTheme.typography.titleMedium)
                    StatusPill("DEMO DATA", ResqColors.CyanAccent)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricCol("Food Packs", "$totalFood", ResqColors.SafeGreen)
                    MetricCol("Water (L)", "$totalWater", ResqColors.CyanAccent)
                    MetricCol("Med Kits", "$totalMedical", ResqColors.ElectricBlueLight)
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ResqColors.NavyBorder)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricCol("Relief Hubs", "${hubs.size}", ResqColors.TextPrimary)
                    MetricCol("Pending Reqs", "$pendingReqs", ResqColors.WarningAmber)
                    MetricCol("Active Deliv.", "$activeDeliveries", ResqColors.ElectricBlue)
                    MetricCol("Volunteers", "42 (DEMO)", ResqColors.SafeGreen)
                }
            }
        }

        // Weather Telemetry Card
        item {
            ResqCard(borderColor = ResqColors.WarningAmber.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Thunderstorm, contentDescription = null, tint = ResqColors.WarningAmber)
                        Text("Weather Intelligence", style = MaterialTheme.typography.titleMedium)
                    }
                    StatusPill(weather.sourceLabel, ResqColors.WarningAmber)
                }
                Spacer(Modifier.height(6.dp))
                Text("${weather.locationName}: ${weather.condition}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Temp ${weather.temperatureCelsius}°C • Wind ${weather.windKmh} km/h • Rain ${weather.rainfallMmHr} mm/h • ${weather.alertLevel}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Active Emergencies
        item {
            SectionHeader(
                title = "Active Emergencies (${incidents.size})",
                subtitle = "Demo situational awareness feed",
                actionLabel = "View Map",
                onActionClick = { onNavigate(ResqRoutes.MAPS) }
            )
        }
        items(incidents, key = { it.id }) { inc ->
            val sevColor = when (inc.severity) {
                EmergencySeverity.CRITICAL -> ResqColors.EmergencyRed
                EmergencySeverity.HIGH -> ResqColors.WarningAmber
                EmergencySeverity.MODERATE -> ResqColors.CyanAccent
                EmergencySeverity.LOW -> ResqColors.SafeGreen
            }
            ResqCard(borderColor = sevColor.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(inc.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    StatusPill(inc.severity.label, sevColor)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${inc.category.label} • ${inc.district} • Est. affected: ${inc.affectedCount} • ${inc.status}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // 7-Agent Autonomous Swarm Section
        item {
            SectionHeader(
                title = "AI Multi-Agent Swarm (7 Agents)",
                subtitle = if (backendHealth?.aiConfigured == true && isOnline) {
                    "Connected to Backend AI Coordinator"
                } else {
                    "Running deterministic LOCAL DEMO LOGIC (no external AI key configured)"
                }
            )
        }
        items(agents, key = { it.type.name }) { agent ->
            val isExpanded = expandedAgent == agent.type
            val badgeColor = when (agent.status) {
                AgentRunStatus.AWAITING_HUMAN_APPROVAL -> ResqColors.WarningAmber
                AgentRunStatus.ANALYZING -> ResqColors.CyanAccent
                AgentRunStatus.COMPLETED -> ResqColors.SafeGreen
                AgentRunStatus.DEGRADED_OFFLINE -> ResqColors.ElectricBlueLight
                AgentRunStatus.IDLE -> ResqColors.TextMuted
            }
            ResqCard(onClick = {
                expandedAgent = if (isExpanded) null else agent.type
            }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(agent.type.displayName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    StatusPill(agent.modeLabel, badgeColor)
                }
                Spacer(Modifier.height(4.dp))
                Text(agent.type.purpose, style = MaterialTheme.typography.bodyMedium, color = ResqColors.TextMuted)
                Spacer(Modifier.height(6.dp))
                Text("Task: ${agent.currentTask}", style = MaterialTheme.typography.bodyMedium, color = ResqColors.TextPrimary)
                Text("Result: ${agent.resultSummary}", style = MaterialTheme.typography.bodyMedium, color = ResqColors.CyanAccent)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Status: ${agent.status.label} • ${TimeFormat.relativeTime(agent.lastActivityEpochMs)}",
                        fontSize = 11.sp,
                        color = ResqColors.TextMuted
                    )
                    if (agent.requiresHumanApproval) {
                        StatusPill("NEEDS HUMAN APPROVAL", ResqColors.WarningAmber)
                    }
                }
                if (isExpanded && agent.history.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = ResqColors.NavyBorder)
                    Spacer(Modifier.height(6.dp))
                    Text("Recent Activity History:", style = MaterialTheme.typography.labelMedium)
                    agent.history.forEach { h ->
                        Text(
                            "• ${h.action} -> ${h.outcome} (${TimeFormat.formatTime(h.timestampEpochMs)})",
                            fontSize = 11.sp,
                            color = ResqColors.TextSecondary,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCol(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 11.sp, color = ResqColors.TextMuted)
    }
}
