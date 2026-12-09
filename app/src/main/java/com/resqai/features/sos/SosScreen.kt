package com.resqai.features.sos

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.EmergencyCategory
import com.resqai.domain.model.SosDeliveryStatus
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosScreen(
    viewModel: ResqAppViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.session.collectAsState()
    val locationState by viewModel.locationState.collectAsState()
    val hubs by viewModel.hubs.collectAsState()
    val sosAlerts by viewModel.sosAlerts.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    val contacts by remember(session?.userId) {
        viewModel.repository.observeEmergencyContacts(session?.userId ?: "demo-citizen")
    }.collectAsState(initial = emptyList())

    var selectedCategory by remember { mutableStateOf(EmergencyCategory.FLOOD) }
    var message by remember { mutableStateOf("") }
    var relayViaMesh by remember { mutableStateOf(true) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshLocation()
    }

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("RESQ Emergency SOS") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ResqColors.NavySurface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ResqCard(borderColor = ResqColors.EmergencyRed.copy(alpha = 0.6f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = { showConfirmDialog = true },
                            modifier = Modifier.size(136.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ResqColors.EmergencyRed)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Sos, contentDescription = "SOS", modifier = Modifier.size(44.dp))
                                Text("SEND SOS", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isOnline) {
                                "Online mode: Will attempt immediate backend delivery; otherwise queues locally."
                            } else {
                                "Offline mode: Alert will be saved as QUEUED — NOT YET DELIVERED and synced when online."
                            },
                            fontSize = 12.sp,
                            color = ResqColors.WarningAmber
                        )
                    }
                }
            }

            item {
                ResqCard {
                    Text("Emergency Details", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EmergencyCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label, fontSize = 11.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Describe situation & people needing help") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    val curLat = locationState.latitude
                    val curLon = locationState.longitude
                    Text(
                        text = if (curLat != null && curLon != null) {
                            "Attached GPS: ${String.format("%.4f", curLat)}, ${String.format("%.4f", curLon)} (±${locationState.accuracyMeters?.toInt() ?: "?"}m)"
                        } else {
                            "GPS: ${locationState.statusMessage}"
                        },
                        fontSize = 12.sp,
                        color = ResqColors.CyanAccent
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Also broadcast over RESQ MESH", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = relayViaMesh, onCheckedChange = { relayViaMesh = it })
                    }
                }
            }

            item {
                ResqCard {
                    Text("Saved Emergency Contacts (${contacts.size})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    contacts.forEach { c ->
                        Text("• ${c.name} (${c.relationship}): ${c.phone}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Nearby Cached Centers: ${hubs.count { it.isSavedOffline }} saved offline", fontSize = 12.sp, color = ResqColors.TextMuted)
                }
            }

            item {
                Text("SOS Queue & Delivery History (${sosAlerts.size})", style = MaterialTheme.typography.titleLarge)
            }
            items(sosAlerts, key = { it.id }) { alert ->
                val color = when (alert.status) {
                    SosDeliveryStatus.DELIVERED_ONLINE -> ResqColors.SafeGreen
                    SosDeliveryStatus.RELAYED_VIA_MESH -> ResqColors.CyanAccent
                    SosDeliveryStatus.QUEUED_OFFLINE -> ResqColors.WarningAmber
                    SosDeliveryStatus.FAILED -> ResqColors.EmergencyRed
                }
                ResqCard(borderColor = color.copy(alpha = 0.5f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(alert.category.label, style = MaterialTheme.typography.titleMedium)
                        StatusPill(alert.status.displayText, color)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(alert.message, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Created: ${TimeFormat.formatDateTime(alert.createdAtEpochMs)} • Coords: ${alert.latitude?.let { String.format("%.4f", it) } ?: "N/A"}, ${alert.longitude?.let { String.format("%.4f", it) } ?: "N/A"}",
                        fontSize = 11.sp,
                        color = ResqColors.TextMuted
                    )
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Emergency SOS") },
            text = {
                Text(
                    "Send ${selectedCategory.label} SOS alert? If offline, it will be saved locally as 'QUEUED — NOT YET DELIVERED' and relayed via RESQ MESH if enabled. For immediate danger in India, dial 112."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.sendSos(selectedCategory, message, relayViaMesh)
                        message = ""
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqColors.EmergencyRed)
                ) {
                    Text("Confirm & Queue SOS")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }
}
