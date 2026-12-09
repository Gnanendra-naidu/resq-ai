package com.resqai.core.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

data class PermissionGroupInfo(
    val title: String,
    val rationale: String,
    val permissions: List<String>,
    val isGranted: Boolean
)

object PermissionHelper {
    fun locationPermissions(): List<String> = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun bluetoothPermissions(): List<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN
        )
    }

    fun nearbyWifiPermissions(): List<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        listOf(Manifest.permission.NEARBY_WIFI_DEVICES)
    } else {
        emptyList()
    }

    fun notificationPermissions(): List<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        listOf(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        emptyList()
    }

    fun microphonePermissions(): List<String> = listOf(Manifest.permission.RECORD_AUDIO)

    fun allCorePermissions(): List<String> = buildList {
        addAll(locationPermissions())
        addAll(bluetoothPermissions())
        addAll(nearbyWifiPermissions())
        addAll(notificationPermissions())
    }.distinct()

    fun areGranted(context: Context, permissions: List<String>): Boolean {
        if (permissions.isEmpty()) return true
        return permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun inspectGroups(context: Context): List<PermissionGroupInfo> = listOf(
        PermissionGroupInfo(
            title = "Location (GPS)",
            rationale = "Used to show your position on RESQ Maps, compute compass bearing to relief centers, and attach coordinates to SOS alerts only with your confirmation.",
            permissions = locationPermissions(),
            isGranted = areGranted(context, locationPermissions())
        ),
        PermissionGroupInfo(
            title = "Bluetooth & Nearby Devices",
            rationale = "Enables RESQ MESH peer-to-peer emergency message exchange over Bluetooth Low Energy and Wi-Fi Direct when mobile internet is unavailable.",
            permissions = (bluetoothPermissions() + nearbyWifiPermissions()).distinct(),
            isGranted = areGranted(context, bluetoothPermissions())
        ),
        PermissionGroupInfo(
            title = "Notifications",
            rationale = "Alerts you about SOS queue synchronization, critical weather warnings, and supply delivery updates.",
            permissions = notificationPermissions(),
            isGranted = areGranted(context, notificationPermissions())
        ),
        PermissionGroupInfo(
            title = "Microphone (Optional)",
            rationale = "Used only when you tap voice input inside RESQ ASSIST.",
            permissions = microphonePermissions(),
            isGranted = areGranted(context, microphonePermissions())
        )
    )
}
