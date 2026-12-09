package com.resqai.features.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.permissions.PermissionHelper
import com.resqai.domain.model.UserRole
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    hasSession: Boolean,
    onboardingDone: Boolean,
    onNavigateNext: (String) -> Unit
) {
    LaunchedEffect(hasSession, onboardingDone) {
        delay(1200L)
        val target = when {
            hasSession -> "home"
            onboardingDone -> "auth"
            else -> "onboarding"
        }
        onNavigateNext(target)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ResqColors.NavyBackground, ColorMixNavy(), ResqColors.NavyBackground)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(ResqColors.ElectricBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "RESQ AI Shield",
                    tint = ResqColors.ElectricBlue,
                    modifier = Modifier.size(52.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "RESQ AI",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ResqColors.TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Rescue. Respond. Reconnect.",
                fontSize = 15.sp,
                color = ResqColors.CyanAccent,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(color = ResqColors.ElectricBlue, strokeWidth = 3.dp)
        }
    }
}

private fun ColorMixNavy() = androidx.compose.ui.graphics.Color(0xFF0D1E3A)

@Composable
fun OnboardingScreen(
    onContinueToPermissions: () -> Unit
) {
    val pages = listOf(
        Triple(
            "Autonomous Emergency Command",
            "Coordinate disaster relief with 7 specialized AI agents, live incident triage, and human-approved dispatch.",
            Icons.Default.Hub
        ),
        Triple(
            "Offline-First Maps, Compass & SOS",
            "Navigate to verified relief centers with native MapLibre offline caches, real sensor compass, and queued SOS alerts.",
            Icons.Default.Explore
        ),
        Triple(
            "RESQ MESH & Multilingual Assist",
            "Exchange emergency messages via BLE/Wi-Fi Direct when cellular networks fail, plus EN/TE/HI safety guidance.",
            Icons.Default.BluetoothSearching
        )
    )
    var page by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ResqColors.NavyBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill("RESQ AI • NATIVE ANDROID", ResqColors.CyanAccent)
            TextButton(onClick = onContinueToPermissions) {
                Text("Skip", color = ResqColors.TextSecondary)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            val (title, desc, icon) = pages[page]
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(ResqColors.ElectricBlue.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ResqColors.ElectricBlue, modifier = Modifier.size(56.dp))
            }
            Spacer(Modifier.height(28.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(
                desc,
                style = MaterialTheme.typography.bodyLarge,
                color = ResqColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == page) 24.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (idx == page) ResqColors.ElectricBlue else ResqColors.NavyBorder)
                    )
                }
            }
        }

        Button(
            onClick = {
                if (page < pages.lastIndex) page++ else onContinueToPermissions()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
        ) {
            Text(
                text = if (page < pages.lastIndex) "Next" else "Review App Permissions",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PermissionIntroScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var groups by remember { mutableStateOf(PermissionHelper.inspectGroups(context)) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        groups = PermissionHelper.inspectGroups(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ResqColors.NavyBackground)
            .padding(20.dp)
    ) {
        Text("Permissions & Privacy", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "RESQ AI requests only essential hardware permissions and never transmits GPS coordinates without your awareness.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            groups.forEach { g ->
                ResqCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(g.title, style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            text = if (g.isGranted) "GRANTED" else "OPTIONAL / NEEDED",
                            color = if (g.isGranted) ResqColors.SafeGreen else ResqColors.WarningAmber
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(g.rationale, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onFinished,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Continue Anyway")
            }
            Button(
                onClick = {
                    val req = PermissionHelper.allCorePermissions().toTypedArray()
                    launcher.launch(req)
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
            ) {
                Text("Grant Core Permissions", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AuthScreen(
    viewModel: ResqAppViewModel,
    onAuthenticated: () -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Vijayawada") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.CITIZEN) }
    val error by viewModel.authError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ResqColors.NavyBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = ResqColors.ElectricBlue, modifier = Modifier.size(34.dp))
            Column {
                Text("RESQ AI", style = MaterialTheme.typography.headlineMedium)
                Text("Rescue. Respond. Reconnect.", style = MaterialTheme.typography.bodyMedium, color = ResqColors.CyanAccent)
            }
        }

        // Clearly labelled Demo Login Mode for all 5 roles
        ResqCard(borderColor = ResqColors.CyanAccent.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("DEMO LOGIN MODE", style = MaterialTheme.typography.titleMedium, color = ResqColors.CyanAccent)
                StatusPill("LOCAL DEMO", ResqColors.CyanAccent)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "One-tap role sign-in for hackathon testing (credentials hashed locally with PBKDF2).",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UserRole.entries.forEach { role ->
                    OutlinedButton(
                        onClick = { viewModel.loginDemo(role, onAuthenticated) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Enter Demo as ${role.displayName}", color = ResqColors.TextPrimary)
                    }
                }
            }
        }

        // Standard Login / Registration Card
        ResqCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isRegister) "Create Account" else "Sign In", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = {
                    viewModel.clearAuthError()
                    isRegister = !isRegister
                }) {
                    Text(if (isRegister) "Have an account? Sign In" else "New user? Register", color = ResqColors.CyanAccent)
                }
            }

            if (error != null) {
                Text(error!!, color = ResqColors.EmergencyRed, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }

            if (isRegister) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("District / City") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text("Select Role:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    UserRole.entries.forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedRole == r, onClick = { selectedRole = r })
                            Text(r.displayName, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    if (isRegister) {
                        viewModel.register(fullName, email, phone, password, selectedRole, district, onAuthenticated)
                    } else {
                        viewModel.loginCredentials(email, password, onAuthenticated)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ResqColors.ElectricBlue)
            ) {
                Text(if (isRegister) "Register & Continue" else "Sign In", fontWeight = FontWeight.Bold)
            }
        }
    }
}
