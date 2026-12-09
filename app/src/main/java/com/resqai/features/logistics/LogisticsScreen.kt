package com.resqai.features.logistics

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.*
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogisticsScreen(
    viewModel: ResqAppViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.session.collectAsState()
    val hubs by viewModel.hubs.collectAsState()
    val inventory by viewModel.inventory.collectAsState()
    val requests by viewModel.supplyRequests.collectAsState()
    val deliveries by viewModel.deliveries.collectAsState()

    var tab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("RESQ Logistics & Supply") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ResqColors.NavySurface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = ResqColors.ElectricBlue
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Supply Request")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = ResqColors.NavySurface,
                contentColor = ResqColors.CyanAccent
            ) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Requests (${requests.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Inventory (${inventory.size})") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Deliveries (${deliveries.size})") })
            }

            when (tab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(requests, key = { it.id }) { req ->
                            val statusColor = when (req.status) {
                                RequestStatus.AWAITING_ADMIN_APPROVAL -> ResqColors.WarningAmber
                                RequestStatus.IN_TRANSIT, RequestStatus.APPROVED_FOR_DISPATCH -> ResqColors.ElectricBlueLight
                                RequestStatus.DELIVERED -> ResqColors.SafeGreen
                                else -> ResqColors.CyanAccent
                            }
                            ResqCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${req.category.label} x${req.quantityRequested}", style = MaterialTheme.typography.titleMedium)
                                    StatusPill(req.status.label, statusColor)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("Target: ${req.targetHubName} • By ${req.requesterName}", style = MaterialTheme.typography.bodyMedium)
                                Text(req.assignedAgentNote, fontSize = 12.sp, color = ResqColors.CyanAccent)
                                Text(req.candidateRouteSummary, fontSize = 11.sp, color = ResqColors.WarningAmber)
                                if (req.status == RequestStatus.AWAITING_ADMIN_APPROVAL) {
                                    Spacer(Modifier.height(8.dp))
                                    if (session?.role?.canApproveDispatch() == true) {
                                        Button(
                                            onClick = { viewModel.approveDispatch(req.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqColors.SafeGreen)
                                        ) {
                                            Text("Admin Approve & Dispatch", color = ResqColors.NavyBackground)
                                        }
                                    } else {
                                        Text(
                                            "Sign in as Relief Center Admin or Super Admin to approve dispatch.",
                                            fontSize = 11.sp,
                                            color = ResqColors.TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(inventory, key = { it.id }) { item ->
                            ResqCard(borderColor = if (item.isLowStock) ResqColors.EmergencyRed else ResqColors.NavyBorder) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.category.label, style = MaterialTheme.typography.titleMedium)
                                    StatusPill(
                                        text = if (item.isLowStock) "LOW STOCK ALERT" else "STOCKED",
                                        color = if (item.isLowStock) ResqColors.EmergencyRed else ResqColors.SafeGreen
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${item.hubName}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "Available: ${item.quantityAvailable} ${item.category.unit} (Threshold: ${item.reorderThreshold})",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (session?.role?.canManageInventory() == true) {
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedButton(onClick = { viewModel.restockItem(item.id, 100) }) {
                                        Text("+100 Restock")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(deliveries, key = { it.id }) { del ->
                            ResqCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${del.category.label} x${del.quantity}", style = MaterialTheme.typography.titleMedium)
                                    StatusPill(del.status.label, if (del.status == DeliveryStatus.DELIVERED) ResqColors.SafeGreen else ResqColors.ElectricBlueLight)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${del.fromHubName} -> ${del.toLocationName}", style = MaterialTheme.typography.bodyMedium)
                                Text("Route: ${del.routeSummary}", fontSize = 11.sp, color = ResqColors.CyanAccent)
                                Text(del.routeSafetyDisclaimer, fontSize = 11.sp, color = ResqColors.WarningAmber)
                                Text(
                                    "Approved by: ${del.approvedByAdmin} • ${TimeFormat.relativeTime(del.updatedAtEpochMs)}",
                                    fontSize = 11.sp,
                                    color = ResqColors.TextMuted
                                )
                                if (del.status != DeliveryStatus.DELIVERED &&
                                    (session?.role?.canApproveDispatch() == true || session?.role == UserRole.VOLUNTEER)
                                ) {
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = { viewModel.markDelivered(del.id) }) {
                                        Text("Confirm Delivery Arrival")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog && hubs.isNotEmpty()) {
        var selectedHub by remember { mutableStateOf(hubs.first()) }
        var selectedCategory by remember { mutableStateOf(SupplyCategory.FOOD_PACKETS) }
        var qtyText by remember { mutableStateOf("50") }
        var urgency by remember { mutableStateOf(EmergencySeverity.HIGH) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Citizen Relief Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target Hub: ${selectedHub.name}", fontSize = 12.sp, color = ResqColors.CyanAccent)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        hubs.forEach { h ->
                            FilterChip(
                                selected = selectedHub.id == h.id,
                                onClick = { selectedHub = h },
                                label = { Text(h.type.shortCode, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SupplyCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(value = qtyText, onValueChange = { qtyText = it.filter { c -> c.isDigit() } }, label = { Text("Quantity") })
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Household count") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 25
                    viewModel.createSupplyRequest(selectedHub, selectedCategory, qty, urgency, notes)
                    showCreateDialog = false
                }) { Text("Submit to AI Swarm") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
