package com.resqai.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DeviceLocationState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val hasPermission: Boolean = false,
    val provider: String = "Unavailable",
    val updatedAtEpochMs: Long = 0L,
    val statusMessage: String = "Waiting for GPS permission"
)

/**
 * Provides real device GPS measurements when permitted.
 * Never fabricates random GPS coordinates when location is unavailable.
 */
class LocationTracker(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _locationState = MutableStateFlow(DeviceLocationState())
    val locationState: StateFlow<DeviceLocationState> = _locationState.asStateFlow()

    private var activeCallback: LocationCallback? = null
    private var legacyListener: LocationListener? = null

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        val permitted = hasLocationPermission()
        if (!permitted) {
            _locationState.value = DeviceLocationState(
                hasPermission = false,
                statusMessage = "Location permission not granted. Enable GPS to measure real position."
            )
            return
        }

        _locationState.value = _locationState.value.copy(
            hasPermission = true,
            statusMessage = "Acquiring GPS fix..."
        )

        fusedClient.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) updateFromLocation(loc, "Fused LastKnown")
            }
            .addOnFailureListener {
                tryLegacyLastKnown()
            }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4_000L)
            .setMinUpdateIntervalMillis(2_000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { updateFromLocation(it, "Fused GPS") }
            }
        }
        activeCallback = callback
        runCatching {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        }.onFailure {
            startLegacyListener()
        }
    }

    @SuppressLint("MissingPermission")
    private fun tryLegacyLastKnown() {
        if (!hasLocationPermission()) return
        val gps = runCatching { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
        val net = runCatching { locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
        val best = gps ?: net
        if (best != null) {
            updateFromLocation(best, best.provider ?: "LocationManager")
        } else {
            _locationState.value = _locationState.value.copy(
                hasPermission = true,
                statusMessage = "GPS signal unavailable indoors or on emulator without mock fix."
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLegacyListener() {
        if (!hasLocationPermission() || legacyListener != null) return
        val listener = LocationListener { loc ->
            updateFromLocation(loc, loc.provider ?: "GPS")
        }
        legacyListener = listener
        runCatching {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                4_000L,
                2f,
                listener,
                Looper.getMainLooper()
            )
        }
    }

    fun stopTracking() {
        activeCallback?.let { fusedClient.removeLocationUpdates(it) }
        activeCallback = null
        legacyListener?.let { locationManager.removeUpdates(it) }
        legacyListener = null
    }

    private fun updateFromLocation(location: Location, providerName: String) {
        _locationState.value = DeviceLocationState(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
            hasPermission = true,
            provider = providerName,
            updatedAtEpochMs = System.currentTimeMillis(),
            statusMessage = "Live GPS fix active"
        )
    }
}
