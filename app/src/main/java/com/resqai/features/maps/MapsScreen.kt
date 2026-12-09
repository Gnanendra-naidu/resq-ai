package com.resqai.features.maps

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.resqai.BuildConfig
import com.resqai.core.util.GeoMath
import com.resqai.core.util.TimeFormat
import com.resqai.domain.model.HubType
import com.resqai.domain.model.ReliefHub
import com.resqai.features.ResqAppViewModel
import com.resqai.ui.components.ResqCard
import com.resqai.ui.components.StatusPill
import com.resqai.ui.theme.ResqColors
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@Composable
fun MapsScreen(
    viewModel: ResqAppViewModel,
    onOpenCompass: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hubs by viewModel.hubs.collectAsState()
    val savedLocations by viewModel.savedLocations.collectAsState()
    val locationState by viewModel.locationState.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val lastSyncEpoch by viewModel.lastSyncEpoch.collectAsState()
    val offlineMapStatus by viewModel.offlineMapStatus.collectAsState()

    var selectedFilter by remember { mutableStateOf<HubType?>(null) }
    var selectedHub by remember { mutableStateOf<ReliefHub?>(null) }
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var mapReadyStatus by remember { mutableStateOf("Initializing MapLibre Native...") }
    var showSaveDialog by remember { mutableStateOf(false) }

    val filteredHubs = remember(hubs, selectedFilter) {
        if (selectedFilter == null) hubs else hubs.filter { it.type == selectedFilter }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshLocation()
    }

    val mapView = remember {
        MapView(context).apply {
            getMapAsync { map ->
                mapLibreRef = map
                map.setStyle(Style.Builder().fromUri(BuildConfig.MAP_STYLE_URL)) {
                    mapReadyStatus = if (isOnline) "MapLibre Style Loaded" else "Offline Cache View"
                }
                val initialLat = locationState.latitude ?: 16.5062
                val initialLon = locationState.longitude ?: 80.6480
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(initialLat, initialLon))
                    .zoom(12.0)
                    .build()
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Native MapLibre Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(ResqColors.NavySurfaceVariant)
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = ResqColors.NavyBackground.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = "MapLibre Native • $mapReadyStatus",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ResqColors.CyanAccent
                    )
                    val lat = locationState.latitude
                    val lon = locationState.longitude
                    val gpsText = if (lat != null && lon != null) {
                        "GPS: ${String.format("%.4f", lat)}, ${String.format("%.4f", lon)} (±${locationState.accuracyMeters?.toInt() ?: "?"}m)"
                    } else {
                        "GPS: ${locationState.statusMessage}"
                    }
                    Text(gpsText, fontSize = 10.sp, color = ResqColors.TextSecondary)
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(onClick = onOpenCompass) {
                    Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Compass", fontSize = 12.sp)
                }
                FilledTonalButton(onClick = { showSaveDialog = true }) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save Pin", fontSize = 12.sp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Offline Package & Safety Disclaimer Card
            item {
                ResqCard(borderColor = ResqColors.WarningAmber.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Offline Map & Sync Status", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Last Sync: ${TimeFormat.formatDateTime(lastSyncEpoch)} • Area: ${offlineMapStatus.second}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Switch(
                            checked = offlineMapStatus.first,
                            onCheckedChange = { checked ->
                                viewModel.markOfflineMapPack(checked, "Vijayawada-Amaravati Demo Region")
                            }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Safety Notice: Saved routes and cached hub counts may be outdated offline. RESQ AI never guarantees road passability; watch for unverified road markers.",
                        fontSize = 11.sp,
                        color = ResqColors.WarningAmber
                    )
                }
            }

            // Hub Type Filters
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All (${hubs.size})") }
                    )
                    HubType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedFilter == type,
                            onClick = { selectedFilter = if (selectedFilter == type) null else type },
                            label = { Text(type.shortCode) }
                        )
                    }
                }
            }

            items(filteredHubs, key = { it.id }) { hub ->
                val lat = locationState.latitude
                val lon = locationState.longitude
                val distText = if (lat != null && lon != null) {
                    GeoMath.formatDistance(
                        GeoMath.distanceMeters(lat, lon, hub.latitude, hub.longitude)
                    )
                } else {
                    "GPS needed for dist"
                }

                ResqCard(
                    borderColor = if (selectedHub?.id == hub.id) ResqColors.ElectricBlue else ResqColors.NavyBorder,
                    onClick = {
                        selectedHub = hub
                        mapLibreRef?.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(LatLng(hub.latitude, hub.longitude), 14.0)
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hub.name, style = MaterialTheme.typography.titleMedium)
                            Text(hub.type.label, fontSize = 11.sp, color = ResqColors.CyanAccent)
                        }
                        StatusPill(
                            text = if (hub.verified) "VERIFIED" else "UNVERIFIED",
                            color = if (hub.verified) ResqColors.SafeGreen else ResqColors.WarningAmber
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Coords: ${String.format("%.4f", hub.latitude)}, ${String.format("%.4f", hub.longitude)} • $distText",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Supplies: ${hub.availableSuppliesSummary} (Food ${hub.foodPackets}, Water ${hub.waterLiters}L, Med ${hub.medicalKits})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Capacity: ${hub.capacityOccupied}/${hub.capacityTotal} • Updated ${TimeFormat.relativeTime(hub.lastUpdatedEpochMs)}",
                        fontSize = 11.sp,
                        color = ResqColors.TextMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.toggleOfflineHub(hub) }) {
                            Icon(
                                if (hub.isSavedOffline) Icons.Default.OfflinePin else Icons.Default.DownloadForOffline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (hub.isSavedOffline) "Cached Offline" else "Save Offline", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = onOpenCompass) {
                            Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bearing", fontSize = 12.sp)
                        }
                    }
                }
            }

            if (savedLocations.isNotEmpty()) {
                item {
                    Text("Custom Saved Locations (${savedLocations.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(savedLocations, key = { it.id }) { loc ->
                    ResqCard {
                        Text(loc.label, style = MaterialTheme.typography.titleMedium)
                        Text("${loc.latitude}, ${loc.longitude} • ${loc.notes}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var label by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Emergency Location") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Location Name") })
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Safety Notes") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lat = locationState.latitude ?: 16.5062
                    val lon = locationState.longitude ?: 80.6480
                    viewModel.saveCustomLocation(label.ifBlank { "Saved Safe Spot" }, lat, lon, notes)
                    showSaveDialog = false
                }) {
                    Text("Save Locally")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}
