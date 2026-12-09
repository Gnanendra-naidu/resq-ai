package com.resqai.features.compass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resqai.core.util.GeoMath
import com.resqai.data.sensors.CompassCalibrationState
import com.resqai.domain.model.HubType
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassScreen(
    viewModel: ResqAppViewModel,
    onBack: () -> Unit
) {
    val compassState by viewModel.compassState.collectAsState()
    val locationState by viewModel.locationState.collectAsState()
    val hubs by viewModel.hubs.collectAsState()

    val targetTypes = listOf(
        HubType.FOOD_CENTER,
        HubType.WATER_POINT,
        HubType.MEDICAL_CENTER,
        HubType.RELIEF_CAMP,
        HubType.SAFE_SHELTER,
        HubType.RESCUE_COORDINATION
    )
    var selectedType by remember { mutableStateOf(HubType.SAFE_SHELTER) }

    DisposableEffect(Unit) {
        viewModel.compassManager.start()
        viewModel.refreshLocation()
        onDispose {
            viewModel.compassManager.stop()
        }
    }

    val destinationHub = remember(hubs, selectedType) {
        hubs.firstOrNull { it.type == selectedType } ?: hubs.firstOrNull()
    }

    val destBearing: Float? = remember(locationState, destinationHub) {
        val lat = locationState.latitude
        val lon = locationState.longitude
        if (lat != null && lon != null && destinationHub != null) {
            GeoMath.bearingDegrees(lat, lon, destinationHub.latitude, destinationHub.longitude)
        } else null
    }

    val destDistance: String = remember(locationState, destinationHub) {
        val lat = locationState.latitude
        val lon = locationState.longitude
        if (lat != null && lon != null && destinationHub != null) {
            GeoMath.formatDistance(
                GeoMath.distanceMeters(lat, lon, destinationHub.latitude, destinationHub.longitude)
            )
        } else "GPS fix required"
    }

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("RESQ Compass") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Destination selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                targetTypes.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = t },
                        label = { Text(t.shortCode) }
                    )
                }
            }

            if (compassState.magneticInterferenceWarning || compassState.calibrationState == CompassCalibrationState.NEEDS_CALIBRATION) {
                ResqCard(borderColor = ResqColors.WarningAmber) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ResqColors.WarningAmber)
                        Text(
                            text = if (compassState.magneticInterferenceWarning) {
                                "Magnetic interference detected (${compassState.magneticFieldMicroTesla?.toInt()} µT). Move away from metal/electronics and wave phone in a figure-8."
                            } else {
                                compassState.calibrationState.label
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResqColors.WarningAmber
                        )
                    }
                }
            }

            // Live 360-degree Compass Dial
            val heading = compassState.azimuthDegrees
            ResqCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!compassState.isSensorAvailable) {
                        StatusPill("HARDWARE COMPASS UNAVAILABLE", ResqColors.EmergencyRed)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "This device/emulator lacks magnetic-field or rotation-vector sensors. RESQ AI never fabricates random compass readings.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        val degText = heading?.let { "${it.toInt()}° ${GeoMath.cardinalDirection(it)}" } ?: "Waiting for sensor..."
                        Text(degText, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = ResqColors.CyanAccent)
                        Text(
                            "${compassState.sensorSource} • ${compassState.calibrationState.label}",
                            fontSize = 11.sp,
                            color = ResqColors.TextMuted
                        )
                        Spacer(Modifier.height(16.dp))

                        CompassDialCanvas(
                            headingDegrees = heading ?: 0f,
                            destinationBearing = destBearing,
                            hasLiveHeading = heading != null
                        )
                    }
                }
            }

            // Destination & GPS Separation Card
            ResqCard {
                Text("Destination Bearing (GPS-Derived)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(destinationHub?.name ?: "No hub selected", style = MaterialTheme.typography.bodyLarge, color = ResqColors.CyanAccent)
                Text("Distance: $destDistance", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (destBearing != null) {
                        "Target Bearing: ${destBearing.toInt()}° (${GeoMath.cardinalDirection(destBearing)})"
                    } else {
                        "Target Bearing: Unavailable until GPS permission & fix are active"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "GPS Accuracy: ${locationState.accuracyMeters?.let { "±${it.toInt()} m" } ?: "Unavailable"} (${locationState.statusMessage})",
                    fontSize = 11.sp,
                    color = ResqColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun CompassDialCanvas(
    headingDegrees: Float,
    destinationBearing: Float?,
    hasLiveHeading: Boolean
) {
    Box(
        modifier = Modifier.size(250.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 14f

            // Outer bezel
            drawCircle(
                color = ResqColors.NavyBorder,
                radius = radius,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )

            // Rotate dial opposite to phone azimuth so North points to true magnetic North
            rotate(degrees = if (hasLiveHeading) -headingDegrees else 0f, pivot = center) {
                for (deg in 0 until 360 step 15) {
                    val rad = Math.toRadians(deg.toDouble() - 90.0)
                    val inner = if (deg % 45 == 0) radius - 22f else radius - 10f
                    val start = Offset(
                        center.x + (inner * cos(rad)).toFloat(),
                        center.y + (inner * sin(rad)).toFloat()
                    )
                    val end = Offset(
                        center.x + (radius * cos(rad)).toFloat(),
                        center.y + (radius * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = if (deg == 0) ResqColors.EmergencyRed else ResqColors.TextMuted,
                        start = start,
                        end = end,
                        strokeWidth = if (deg % 45 == 0) 4f else 2f
                    )
                }

                // North-South Needle
                val northTip = Offset(center.x, center.y - radius + 34f)
                val southTip = Offset(center.x, center.y + radius - 34f)
                val left = Offset(center.x - 10f, center.y)
                val right = Offset(center.x + 10f, center.y)

                val northPath = Path().apply {
                    moveTo(northTip.x, northTip.y)
                    lineTo(left.x, left.y)
                    lineTo(right.x, right.y)
                    close()
                }
                drawPath(northPath, color = ResqColors.EmergencyRed)

                val southPath = Path().apply {
                    moveTo(southTip.x, southTip.y)
                    lineTo(left.x, left.y)
                    lineTo(right.x, right.y)
                    close()
                }
                drawPath(southPath, color = ResqColors.TextSecondary)

                // Destination Bearing Indicator Marker
                if (destinationBearing != null) {
                    val rad = Math.toRadians(destinationBearing.toDouble() - 90.0)
                    val marker = Offset(
                        center.x + ((radius - 26f) * cos(rad)).toFloat(),
                        center.y + ((radius - 26f) * sin(rad)).toFloat()
                    )
                    drawCircle(color = ResqColors.SafeGreen, radius = 11f, center = marker)
                }
            }

            // Center pivot
            drawCircle(color = Color.White, radius = 7f, center = center)
        }

        // Fixed cardinal labels around rim for clarity
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("N • NE • NW", fontSize = 10.sp, color = ResqColors.TextMuted)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("W", fontSize = 10.sp, color = ResqColors.TextMuted)
                Text("E", fontSize = 10.sp, color = ResqColors.TextMuted)
            }
            Text("S • SE • SW", fontSize = 10.sp, color = ResqColors.TextMuted)
        }
    }
}
