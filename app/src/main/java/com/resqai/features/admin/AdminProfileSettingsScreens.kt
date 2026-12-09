package com.resqai.features.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.RequestStatus
import com.resqai.features.ResqAppViewModel
import com.resqai.navigation.ResqRoutes
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors

@Composable
fun ProfileScreen(
    viewModel: ResqAppViewModel,
    onNavigate: (String) -> Unit,
    onLoggedOut: () -> Unit
) {
    val session by viewModel.session.collectAsState()
    val syncRecords by viewModel.syncRecords.collectAsState()
    val lastSync by viewModel.lastSyncEpoch.collectAsState()

    val contacts by remember(session?.userId) {
        viewModel.repository.observeEmergencyContacts(session?.userId ?: "demo-citizen")
    }.collectAsState(initial = emptyList())

    var showContactDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ResqCard(borderColor = ResqColors.ElectricBlue.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = ResqColors.ElectricBlue, modifier = Modifier.size(48.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session?.fullName ?: "Guest", style = MaterialTheme.typography.titleLarge)
                        Text(session?.email ?: "", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(session?.role?.displayName ?: "Citizen", ResqColors.CyanAccent)
                            if (session?.isDemoMode == true) StatusPill("DEMO SESSION", ResqColors.WarningAmber)
                        }
                    }
                }
            }
        }

        item {
            ResqCard {
                Text("Role Permissions (RBAC)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                val role = session?.role
                Text("• Approve Dispatch: ${role?.canApproveDispatch() == true}", style = MaterialTheme.typography.bodyMedium)
                Text("• Manage Inventory: ${role?.canManageInventory() == true}", style = MaterialTheme.typography.bodyMedium)
                Text("• Manage Hostel Maps: ${role?.canManageHostelMaps() == true}", style = MaterialTheme.typography.bodyMedium)
                Text("• Access Admin Console: ${role?.canAccessAdminPanel() == true}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        item {
            ResqCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Emergency Contacts (${contacts.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { showContactDialog = true }) { Text("Add") }
                }
                contacts.forEach { c ->
                    Text("• ${c.name} (${c.relationship}): ${c.phone}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            ResqCard {
                Text("Offline Sync Queue (${syncRecords.size})", style = MaterialTheme.typography.titleMedium)
                Text("Last Sync: ${TimeFormat.formatDateTime(lastSync)}", fontSize = 12.sp, color = ResqColors.TextMuted)
                Spacer(Modifier.height(6.dp))
                Button(onClick = { viewModel.syncNow() }) { Text("Trigger Sync Now") }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onNavigate(ResqRoutes.SETTINGS) },
                    modifier = Modifier.weight(1f)
                ) { Text("Settings") }
                if (session?.role?.canAccessAdminPanel() == true) {
                    Button(
                        onClick = { onNavigate(ResqRoutes.ADMIN) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
                    ) { Text("Admin Console") }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { viewModel.logout(onLoggedOut) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ResqColors.EmergencyRed)
            ) {
                Text("Sign Out")
            }
        }
    }

    if (showContactDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var rel by remember { mutableStateOf("Family") }
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Add Emergency Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                    OutlinedTextField(value = rel, onValueChange = { rel = it }, label = { Text("Relationship") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addEmergencyContact(name, phone, rel)
                    showContactDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showContactDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(
    viewModel: ResqAppViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.session.collectAsState()
    val requests by viewModel.supplyRequests.collectAsState()
    val pendingApprovals = requests.filter { it.status == RequestStatus.AWAITING_ADMIN_APPROVAL }

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("Authorized Admin Console") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ResqColors.NavySurface)
            )
        }
    ) { padding ->
        if (session?.role?.canAccessAdminPanel() != true) {
            Box(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                ResqCard(borderColor = ResqColors.EmergencyRed) {
                    Text("Access Denied", style = MaterialTheme.typography.titleLarge, color = ResqColors.EmergencyRed)
                    Text("Administrative controls are protected and restricted to Relief Center Administrators and Super Administrators.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Pending Dispatch Approvals (${pendingApprovals.size})", style = MaterialTheme.typography.titleLarge)
                }
                items(pendingApprovals, key = { it.id }) { req ->
                    ResqCard(borderColor = ResqColors.WarningAmber) {
                        Text("${req.category.label} x${req.quantityRequested} -> ${req.targetHubName}", style = MaterialTheme.typography.titleMedium)
                        Text(req.assignedAgentNote, style = MaterialTheme.typography.bodyMedium)
                        Text(req.candidateRouteSummary, fontSize = 11.sp, color = ResqColors.WarningAmber)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.approveDispatch(req.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = ResqColors.SafeGreen)
                        ) {
                            Text("Approve Dispatch & Update Inventory", color = ResqColors.NavyBackground)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ResqAppViewModel,
    onBack: () -> Unit
) {
    val apiBaseUrl by viewModel.apiBaseUrl.collectAsState()
    val backendHealth by viewModel.backendHealth.collectAsState()
    val supabaseConfig by viewModel.supabaseConfig.collectAsState()
    val supabaseStatus by viewModel.supabaseStatus.collectAsState()
    val locationConsent by viewModel.locationConsent.collectAsState()

    var urlInput by remember(apiBaseUrl) { mutableStateOf(apiBaseUrl) }
    var sbUrlInput by remember(supabaseConfig.first) { mutableStateOf(supabaseConfig.first) }
    var sbAnonInput by remember(supabaseConfig.second) { mutableStateOf(supabaseConfig.second) }

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("RESQ AI Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ResqColors.NavySurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ResqCard {
                Text("Backend API Configuration", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Backend Base URL (e.g. http://10.0.2.2:4000/api/)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { viewModel.updateApiBaseUrl(urlInput) }) {
                    Text("Save URL & Test Connection")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (backendHealth != null) {
                        "Backend reachable: DB=${backendHealth?.database}, Supabase=${backendHealth?.supabaseConfigured}, AI=${backendHealth?.aiConfigured}"
                    } else {
                        "Backend unreachable — running in Offline-First Mode"
                    },
                    fontSize = 12.sp,
                    color = if (backendHealth != null) ResqColors.SafeGreen else ResqColors.WarningAmber
                )
            }

            ResqCard(borderColor = ResqColors.CyanAccent.copy(alpha = 0.45f)) {
                Text("Direct Supabase Connection (Public Anon Key)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Connect directly to Supabase PostgREST when no Node.js backend is hosted. Uses RLS + public Anon Key only (never paste service_role key here).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = sbUrlInput,
                    onValueChange = { sbUrlInput = it },
                    label = { Text("Supabase Project URL (https://xxx.supabase.co)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = sbAnonInput,
                    onValueChange = { sbAnonInput = it },
                    label = { Text("Supabase Public Anon Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { viewModel.updateSupabaseConfig(sbUrlInput, sbAnonInput) }) {
                    Text("Save & Test Supabase")
                }
                if (supabaseStatus != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(supabaseStatus!!, fontSize = 12.sp, color = ResqColors.CyanAccent)
                }
            }

            ResqCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Share GPS on SOS Alerts", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Never transmits location automatically without your consent.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(checked = locationConsent, onCheckedChange = { viewModel.setLocationConsent(it) })
                }
            }
        }
    }
}
