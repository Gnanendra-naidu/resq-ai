package com.resqai.data.mesh

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Looper
import android.os.ParcelUuid
import androidx.core.content.ContextCompat
import com.resqai.domain.mesh.MeshProtocolEngine
import com.resqai.domain.model.MeshMessage
import com.resqai.domain.model.MeshPeerDevice
import com.resqai.domain.model.MeshTransportMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class MeshRadioState(
    val bleSupported: Boolean = false,
    val bleEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val isScanning: Boolean = false,
    val isAdvertising: Boolean = false,
    val wifiDirectPeersCount: Int = 0,
    val statusText: String = "Radio idle. Grant Bluetooth/Nearby permissions to scan physical devices.",
    val nearbyPeers: List<MeshPeerDevice> = emptyList()
)

/**
 * Physical Android BLE GATT + Wi-Fi Direct peer manager for RESQ MESH.
 * Handles missing hardware (emulators), denied permissions, and GATT packet transfer safely.
 */
class BleAndWifiMeshManager(private val context: Context) {

    companion object {
        val RESQ_SERVICE_UUID: UUID = UUID.fromString("0000FE42-0000-1000-8000-00805F9B34FB")
        val RESQ_CHAR_UUID: UUID = UUID.fromString("0000FE43-0000-1000-8000-00805F9B34FB")
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter
    private val wifiP2pManager = context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
    private var wifiChannel: WifiP2pManager.Channel? = null

    private var gattServer: BluetoothGattServer? = null
    private val discoveredDevices = linkedMapOf<String, BluetoothDevice>()

    private val _radioState = MutableStateFlow(inspectHardwareCapabilities())
    val radioState: StateFlow<MeshRadioState> = _radioState.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<MeshMessage>(extraBufferCapacity = 32)
    val incomingMessages: SharedFlow<MeshMessage> = _incomingMessages.asSharedFlow()

    private fun inspectHardwareCapabilities(): MeshRadioState {
        val hasBle = context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE) &&
            bluetoothAdapter != null
        val enabled = bluetoothAdapter?.isEnabled == true
        val perms = hasBlePermissions()
        val status = when {
            !hasBle -> "BLE hardware unavailable on this device/emulator. Use 100-Node Simulator tab."
            !perms -> "Bluetooth permissions required for physical device discovery."
            !enabled -> "Bluetooth radio is turned off. Enable Bluetooth to discover nearby phones."
            else -> "BLE radio ready. Start Scan & Advertise to exchange offline messages."
        }
        return MeshRadioState(
            bleSupported = hasBle,
            bleEnabled = enabled,
            hasPermissions = perms,
            statusText = status
        )
    }

    fun refreshCapabilities() {
        _radioState.value = inspectHardwareCapabilities().copy(
            isScanning = _radioState.value.isScanning,
            isAdvertising = _radioState.value.isAdvertising,
            nearbyPeers = _radioState.value.nearbyPeers
        )
    }

    fun hasBlePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun startMeshRadio() {
        refreshCapabilities()
        val state = _radioState.value
        if (!state.bleSupported || !state.bleEnabled || !state.hasPermissions) return

        startGattServer()
        startBleAdvertising()
        startBleScan()
        discoverWifiDirectPeers()
    }

    @SuppressLint("MissingPermission")
    fun stopMeshRadio() {
        if (hasBlePermissions()) {
            runCatching { bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback) }
            runCatching { bluetoothAdapter?.bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback) }
            runCatching { gattServer?.close() }
        }
        gattServer = null
        _radioState.value = _radioState.value.copy(
            isScanning = false,
            isAdvertising = false,
            statusText = "Physical BLE mesh radio paused."
        )
    }

    @SuppressLint("MissingPermission")
    fun sendFrameToConnectedPeers(message: MeshMessage): Boolean {
        if (!hasBlePermissions() || bluetoothAdapter?.isEnabled != true) return false
        val frame = MeshProtocolEngine.encodeFrame(message)
        val targets = discoveredDevices.values.toList()
        if (targets.isEmpty()) return false

        targets.take(5).forEach { device ->
            device.connectGatt(context, false, object : BluetoothGattCallback() {
                override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                    if (newState == BluetoothProfile.STATE_CONNECTED) {
                        gatt.discoverServices()
                    } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                        gatt.close()
                    }
                }

                override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                    val service = gatt.getService(RESQ_SERVICE_UUID)
                    val char = service?.getCharacteristic(RESQ_CHAR_UUID)
                    if (char != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            gatt.writeCharacteristic(
                                char,
                                frame,
                                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            char.value = frame
                            @Suppress("DEPRECATION")
                            gatt.writeCharacteristic(char)
                        }
                    } else {
                        gatt.disconnect()
                    }
                }

                override fun onCharacteristicWrite(
                    gatt: BluetoothGatt,
                    characteristic: BluetoothGattCharacteristic,
                    status: Int
                ) {
                    gatt.disconnect()
                }
            })
        }
        return true
    }

    @SuppressLint("MissingPermission")
    private fun startGattServer() {
        if (gattServer != null) return
        val server = bluetoothManager?.openGattServer(context, object : BluetoothGattServerCallback() {
            override fun onCharacteristicWriteRequest(
                device: BluetoothDevice,
                requestId: Int,
                characteristic: BluetoothGattCharacteristic,
                preparedWrite: Boolean,
                responseNeeded: Boolean,
                offset: Int,
                value: ByteArray
            ) {
                if (characteristic.uuid == RESQ_CHAR_UUID) {
                    MeshProtocolEngine.decodeAndVerifyFrame(value)?.let { parsed ->
                        _incomingMessages.tryEmit(parsed)
                    }
                }
                if (responseNeeded) {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
                }
            }
        }) ?: return

        val service = BluetoothGattService(RESQ_SERVICE_UUID, BluetoothGattService.SERVICE_TYPE_PRIMARY)
        val char = BluetoothGattCharacteristic(
            RESQ_CHAR_UUID,
            BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_WRITE or BluetoothGattCharacteristic.PERMISSION_READ
        )
        service.addCharacteristic(char)
        server.addService(service)
        gattServer = server
    }

    @SuppressLint("MissingPermission")
    private fun startBleAdvertising() {
        val advertiser = bluetoothAdapter?.bluetoothLeAdvertiser ?: return
        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_BALANCED)
            .setConnectable(true)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
            .build()
        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .addServiceUuid(ParcelUuid(RESQ_SERVICE_UUID))
            .build()
        runCatching { advertiser.startAdvertising(settings, data, advertiseCallback) }
    }

    @SuppressLint("MissingPermission")
    private fun startBleScan() {
        val scanner = bluetoothAdapter?.bluetoothLeScanner ?: return
        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(RESQ_SERVICE_UUID))
            .build()
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_BALANCED)
            .build()
        runCatching {
            scanner.startScan(listOf(filter), settings, scanCallback)
            _radioState.value = _radioState.value.copy(
                isScanning = true,
                statusText = "Scanning nearby RESQ BLE peers (physical radio)..."
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun discoverWifiDirectPeers() {
        val mgr = wifiP2pManager ?: return
        if (wifiChannel == null) {
            wifiChannel = mgr.initialize(context, Looper.getMainLooper(), null)
        }
        val channel = wifiChannel ?: return
        runCatching {
            mgr.discoverPeers(channel, object : WifiP2pManager.ActionListener {
                override fun onSuccess() {
                    mgr.requestPeers(channel) { peerList ->
                        val wifiPeers = peerList.deviceList.map { dev ->
                            MeshPeerDevice(
                                deviceId = dev.deviceAddress,
                                displayName = dev.deviceName ?: "Wi-Fi Direct Peer",
                                transport = MeshTransportMode.WIFI_DIRECT,
                                rssiDbm = -65,
                                isConnected = false,
                                lastSeenEpochMs = System.currentTimeMillis()
                            )
                        }
                        val merged = (_radioState.value.nearbyPeers.filter { it.transport == MeshTransportMode.BLE_GATT } + wifiPeers)
                            .distinctBy { it.deviceId }
                        _radioState.value = _radioState.value.copy(
                            wifiDirectPeersCount = wifiPeers.size,
                            nearbyPeers = merged
                        )
                    }
                }

                override fun onFailure(reason: Int) {
                    // Graceful non-fatal fallback: BLE remains primary physical transport
                }
            })
        }
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
            _radioState.value = _radioState.value.copy(isAdvertising = true)
        }

        override fun onStartFailure(errorCode: Int) {
            _radioState.value = _radioState.value.copy(
                isAdvertising = false,
                statusText = "BLE advertising failed (code $errorCode). Scan still active."
            )
        }
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device ?: return
            discoveredDevices[device.address] = device
            val peer = MeshPeerDevice(
                deviceId = device.address,
                displayName = runCatching { device.name }.getOrNull() ?: "RESQ BLE Node",
                transport = MeshTransportMode.BLE_GATT,
                rssiDbm = result.rssi,
                isConnected = true,
                lastSeenEpochMs = System.currentTimeMillis()
            )
            val updated = _radioState.value.nearbyPeers
                .filterNot { it.deviceId == peer.deviceId } + peer
            _radioState.value = _radioState.value.copy(nearbyPeers = updated)
        }
    }
}
