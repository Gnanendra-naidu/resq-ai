package com.resqai.features.academy

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.AcademyCategory
import com.resqai.domain.model.AcademyResource
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyScreen(
    viewModel: ResqAppViewModel,
    onBack: () -> Unit
) {
    val resources by viewModel.academyResources.collectAsState()
    val hostelMaps by viewModel.hostelMaps.collectAsState()
    val session by viewModel.session.collectAsState()

    var selectedCat by remember { mutableStateOf<AcademyCategory?>(null) }
    var expandedResource by remember { mutableStateOf<String?>(null) }
    var showAddHostelDialog by remember { mutableStateOf(false) }

    val filtered = remember(resources, selectedCat) {
        if (selectedCat == null) resources else resources.filter { it.category == selectedCat }
    }

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("RESQ Academy & Hostel Safety") },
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
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCat == null,
                        onClick = { selectedCat = null },
                        label = { Text("All") }
                    )
                    AcademyCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = if (selectedCat == cat) null else cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            // Verified Hostel Safety Section
            item {
                ResqCard(borderColor = ResqColors.CyanAccent.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Verified Hostel Safety Maps", style = MaterialTheme.typography.titleMedium)
                        if (session?.role?.canManageHostelMaps() == true) {
                            FilledTonalButton(onClick = { showAddHostelDialog = true }) {
                                Text("Add Verified Map", fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Only authorized administrators may add verified building exits and assembly points. RESQ AI never invents hostel evacuation layouts.",
                        fontSize = 11.sp,
                        color = ResqColors.TextMuted
                    )
                }
            }

            items(hostelMaps, key = { it.id }) { hmap ->
                ResqCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${hmap.buildingName} (${hmap.floorLabel})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill(if (hmap.isDemo) "DEMO MAP" else "ADMIN VERIFIED", ResqColors.SafeGreen)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Exits: ${hmap.emergencyExits}", style = MaterialTheme.typography.bodyMedium)
                    Text("Assembly Point: ${hmap.assemblyPoint}", style = MaterialTheme.typography.bodyMedium)
                    Text("Medical Room: ${hmap.medicalRoomLocation}", style = MaterialTheme.typography.bodyMedium)
                    Text("Fire Equipment: ${hmap.fireEquipmentLocations}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Verified by: ${hmap.verifiedByAdmin} • ${TimeFormat.formatDateTime(hmap.updatedAtEpochMs)}",
                        fontSize = 11.sp,
                        color = ResqColors.TextMuted
                    )
                }
            }

            item {
                Text("Disaster Preparedness Library (${filtered.size})", style = MaterialTheme.typography.titleLarge)
            }

            items(filtered, key = { it.id }) { res ->
                val isOpen = expandedResource == res.id
                ResqCard(onClick = { expandedResource = if (isOpen) null else res.id }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(res.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill(res.language.code.uppercase(), ResqColors.ElectricBlueLight)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${res.category.label} • ${res.mediaType.label} • ${res.durationOrSize}", fontSize = 11.sp, color = ResqColors.CyanAccent)
                    Spacer(Modifier.height(4.dp))
                    Text(res.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Source: ${res.source} • Verified ${res.verificationDate}", fontSize = 11.sp, color = ResqColors.TextMuted)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { viewModel.toggleAcademyDownload(res) }) {
                            Icon(
                                if (res.isDownloaded) Icons.Default.OfflinePin else Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (res.isDownloaded) "Saved Offline" else "Save for Offline", fontSize = 12.sp)
                        }
                        Text(if (isOpen) "Hide Guide" else "Read Guide", color = ResqColors.CyanAccent, fontSize = 12.sp)
                    }
                    if (isOpen) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = ResqColors.NavyBorder)
                        Spacer(Modifier.height(8.dp))
                        Text(res.contentMarkdown, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    if (showAddHostelDialog) {
        var building by remember { mutableStateOf("") }
        var floor by remember { mutableStateOf("") }
        var exits by remember { mutableStateOf("") }
        var assembly by remember { mutableStateOf("") }
        var medical by remember { mutableStateOf("") }
        var fireEq by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddHostelDialog = false },
            title = { Text("Add Verified Hostel Safety Map") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = building, onValueChange = { building = it }, label = { Text("Building Name") })
                    OutlinedTextField(value = floor, onValueChange = { floor = it }, label = { Text("Floor Label") })
                    OutlinedTextField(value = exits, onValueChange = { exits = it }, label = { Text("Emergency Exits") })
                    OutlinedTextField(value = assembly, onValueChange = { assembly = it }, label = { Text("Assembly Point") })
                    OutlinedTextField(value = medical, onValueChange = { medical = it }, label = { Text("Medical Room") })
                    OutlinedTextField(value = fireEq, onValueChange = { fireEq = it }, label = { Text("Fire Equipment") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (building.isNotBlank() && exits.isNotBlank() && assembly.isNotBlank()) {
                        viewModel.addHostelSafetyMap(building, floor, exits, assembly, medical, fireEq)
                        showAddHostelDialog = false
                    }
                }) { Text("Save Verified Map") }
            },
            dismissButton = {
                TextButton(onClick = { showAddHostelDialog = false }) { Text("Cancel") }
            }
        )
    }
}
