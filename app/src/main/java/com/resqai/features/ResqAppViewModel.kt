package com.resqai.features

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resqai.ResqApplication
import com.resqai.core.location.DeviceLocationState
import com.resqai.data.local.entity.OfflineSyncRecordEntity
import com.resqai.data.local.entity.SavedLocationEntity
import com.resqai.data.mesh.MeshRadioState
import com.resqai.data.remote.BackendHealthDto
import com.resqai.data.sensors.CompassSensorState
import com.resqai.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ResqAppViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as ResqApplication).container
    val repository = container.repository
    val locationTracker = container.locationTracker
    val compassManager = container.compassSensorManager
    val meshSimulator = container.meshSimulator

    val isOnline: StateFlow<Boolean> = repository.isOnline
    val session: StateFlow<AuthSession?> = repository.session
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val onboardingDone: StateFlow<Boolean> = repository.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val backendHealth: StateFlow<BackendHealthDto?> = repository.backendHealth

    val locationState: StateFlow<DeviceLocationState> = locationTracker.locationState
    val compassState: StateFlow<CompassSensorState> = compassManager.state
    val meshRadioState: StateFlow<MeshRadioState> = repository.meshRadio.radioState

    val incidents: StateFlow<List<EmergencyIncident>> = repository.incidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val hubs: StateFlow<List<ReliefHub>> = repository.hubs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val inventory: StateFlow<List<InventoryItem>> = repository.inventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val supplyRequests: StateFlow<List<SupplyRequest>> = repository.supplyRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val deliveries: StateFlow<List<DeliveryRecord>> = repository.deliveries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sosAlerts: StateFlow<List<SosAlert>> = repository.sosAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val meshMessages: StateFlow<List<MeshMessage>> = repository.meshMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val agentStates: StateFlow<List<AgentState>> = repository.agentStates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val academyResources: StateFlow<List<AcademyResource>> = repository.academyResources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val hostelMaps: StateFlow<List<HostelSafetyMap>> = repository.hostelMaps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val savedLocations: StateFlow<List<SavedLocationEntity>> = repository.savedLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val syncRecords: StateFlow<List<OfflineSyncRecordEntity>> = repository.syncRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assistantLanguage: StateFlow<AssistantLanguage> = repository.assistantLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AssistantLanguage.ENGLISH)
    val lastSyncEpoch: StateFlow<Long> = repository.lastSyncEpoch
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val apiBaseUrl: StateFlow<String> = repository.apiBaseUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val supabaseConfig: StateFlow<Pair<String, String>> = repository.supabaseConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "" to "")
    private val _supabaseStatus = MutableStateFlow<String?>(null)
    val supabaseStatus: StateFlow<String?> = _supabaseStatus.asStateFlow()
    val offlineMapStatus: StateFlow<Pair<Boolean, String>> = repository.offlineMapStatus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false to "Vijayawada-Amaravati Demo Region")
    val locationConsent: StateFlow<Boolean> = repository.locationConsent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // RESQ ASSIST chat messages
    private val _chatMessages = MutableStateFlow(
        listOf(
            AssistantChatMessage(
                id = "welcome-1",
                isUser = false,
                text = "RESQ ASSIST ready. Works offline using verified local safety rules (English, Telugu, Hindi). In any urgent emergency in India, call 112 immediately.",
                language = AssistantLanguage.ENGLISH,
                modeUsed = "OFFLINE KNOWLEDGE BASE",
                referenceNote = "National Emergency: 112 • Conservative Guidance",
                timestampEpochMs = System.currentTimeMillis()
            )
        )
    )
    val chatMessages: StateFlow<List<AssistantChatMessage>> = _chatMessages.asStateFlow()

    // RESQ MESH 100-node simulator state
    private val _simNodes = MutableStateFlow(meshSimulator.getNodes())
    val simNodes: StateFlow<List<SimMeshNode>> = _simNodes.asStateFlow()
    private val _simEdges = MutableStateFlow(meshSimulator.getEdges())
    val simEdges: StateFlow<List<Pair<Int, Int>>> = _simEdges.asStateFlow()
    private val _simStats = MutableStateFlow(meshSimulator.getStats())
    val simStats: StateFlow<SimMeshStats> = _simStats.asStateFlow()

    private val _meshRelayOptIn = MutableStateFlow(true)
    val meshRelayOptIn: StateFlow<Boolean> = _meshRelayOptIn.asStateFlow()

    init {
        viewModelScope.launch {
            repository.checkBackendHealth()
        }
        viewModelScope.launch {
            repository.meshRadio.incomingMessages.collect { msg ->
                repository.handleIncomingMeshMessage(msg, _meshRelayOptIn.value)
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun refreshLocation() {
        if (locationConsent.value) {
            locationTracker.startTracking()
        }
    }

    fun loginDemo(role: UserRole, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.loginDemoRole(role)
                .onSuccess { onSuccess() }
                .onFailure { _authError.value = it.message }
        }
    }

    fun loginCredentials(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.loginWithCredentials(email, password)
                .onSuccess { onSuccess() }
                .onFailure { _authError.value = it.message }
        }
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole,
        district: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authError.value = null
            repository.registerUser(fullName, email, phone, password, role, district)
                .onSuccess { onSuccess() }
                .onFailure { _authError.value = it.message }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }

    fun finishOnboarding() {
        viewModelScope.launch { repository.completeOnboarding() }
    }

    fun setLanguage(lang: AssistantLanguage) {
        viewModelScope.launch { repository.setLanguage(lang) }
    }

    fun askAssistant(question: String) {
        if (question.isBlank()) return
        val lang = assistantLanguage.value
        val userMsg = AssistantChatMessage(
            id = "u-${System.currentTimeMillis()}",
            isUser = true,
            text = question.trim(),
            language = lang,
            modeUsed = "USER",
            referenceNote = null,
            timestampEpochMs = System.currentTimeMillis()
        )
        _chatMessages.value = _chatMessages.value + userMsg
        viewModelScope.launch {
            val reply = repository.askAssistant(question, lang, session.value)
            _chatMessages.value = _chatMessages.value + reply
        }
    }

    fun toggleOfflineHub(hub: ReliefHub) {
        viewModelScope.launch {
            repository.toggleSaveHubOffline(hub.id, hub.isSavedOffline)
            _statusBanner.value = if (!hub.isSavedOffline) {
                "Cached ${hub.name} for offline access"
            } else {
                "Removed ${hub.name} from offline pin list"
            }
        }
    }

    fun saveCustomLocation(label: String, lat: Double, lon: Double, notes: String) {
        if (label.isBlank()) return
        viewModelScope.launch {
            repository.saveCustomLocation(label, lat, lon, notes)
            _statusBanner.value = "Saved '$label' locally"
        }
    }

    fun markOfflineMapPack(downloaded: Boolean, areaName: String) {
        viewModelScope.launch {
            repository.setOfflineMapDownloaded(downloaded, areaName)
            _statusBanner.value = if (downloaded) {
                "Offline map package cached for $areaName"
            } else {
                "Cleared offline map package marker"
            }
        }
    }

    fun createSupplyRequest(
        targetHub: ReliefHub,
        category: SupplyCategory,
        quantity: Int,
        urgency: EmergencySeverity,
        notes: String
    ) {
        val currentSession = session.value ?: return
        viewModelScope.launch {
            repository.createCitizenSupplyRequest(currentSession, targetHub, category, quantity, urgency, notes)
            _statusBanner.value = "Supply request staged by AI Agents -> Awaiting Admin approval"
        }
    }

    fun approveDispatch(requestId: String) {
        val currentSession = session.value ?: return
        viewModelScope.launch {
            repository.approveAndDispatchRequest(requestId, currentSession)
                .onSuccess { _statusBanner.value = "Dispatch approved, inventory updated, delivery created" }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun markDelivered(deliveryId: String) {
        val currentSession = session.value ?: return
        viewModelScope.launch {
            repository.markDeliveryArrived(deliveryId, currentSession)
                .onSuccess { _statusBanner.value = "Delivery marked DELIVERED" }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun restockItem(itemId: String, amount: Int) {
        val currentSession = session.value ?: return
        viewModelScope.launch {
            repository.restockInventory(itemId, amount, currentSession)
                .onSuccess { _statusBanner.value = "Inventory restocked (+$amount)" }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun sendSos(category: EmergencyCategory, message: String, relayViaMesh: Boolean) {
        val currentSession = session.value ?: return
        val loc = locationState.value
        val useCoords = locationConsent.value
        viewModelScope.launch {
            val alert = repository.submitSosAlert(
                session = currentSession,
                category = category,
                message = message.ifBlank { "Emergency assistance requested" },
                lat = if (useCoords) loc.latitude else null,
                lon = if (useCoords) loc.longitude else null,
                accuracy = if (useCoords) loc.accuracyMeters else null,
                alsoBroadcastViaMesh = relayViaMesh
            )
            _statusBanner.value = alert.status.displayText
        }
    }

    fun sendRealMeshMessage(text: String, priority: EmergencySeverity) {
        val currentSession = session.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            val msg = repository.sendMeshBroadcast(
                originDeviceId = currentSession.userId.takeLast(6),
                senderLabel = currentSession.fullName.take(16),
                payloadText = text,
                priority = priority
            )
            _statusBanner.value = "Mesh message ${msg.messageId}: ${msg.deliveryStatus.label}"
        }
    }

    fun setMeshRelayOptIn(enabled: Boolean) {
        _meshRelayOptIn.value = enabled
    }

    fun startMeshRadio() {
        repository.meshRadio.startMeshRadio()
    }

    fun stopMeshRadio() {
        repository.meshRadio.stopMeshRadio()
    }

    fun runSimBroadcast() {
        val (nodes, stats) = meshSimulator.simulateEmergencyBroadcast()
        _simNodes.value = nodes
        _simStats.value = stats
    }

    fun resetSimTopology(outagePercent: Int) {
        _simStats.value = meshSimulator.regenerate(outagePercent)
        _simNodes.value = meshSimulator.getNodes()
        _simEdges.value = meshSimulator.getEdges()
    }

    fun toggleAcademyDownload(resource: AcademyResource) {
        viewModelScope.launch {
            repository.toggleAcademyDownload(resource.id, resource.isDownloaded)
        }
    }

    fun addHostelSafetyMap(
        building: String,
        floor: String,
        exits: String,
        assembly: String,
        medical: String,
        fireEq: String
    ) {
        val currentSession = session.value ?: return
        viewModelScope.launch {
            repository.addVerifiedHostelMap(currentSession, building, floor, exits, assembly, medical, fireEq)
                .onSuccess { _statusBanner.value = "Verified hostel safety map added" }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun addEmergencyContact(name: String, phone: String, relation: String) {
        val uid = session.value?.userId ?: return
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            repository.addEmergencyContact(uid, name, phone, relation)
            _statusBanner.value = "Saved emergency contact"
        }
    }

    fun updateApiBaseUrl(url: String) {
        viewModelScope.launch {
            repository.setApiBaseUrl(url)
            repository.checkBackendHealth()
            _statusBanner.value = "Updated backend URL & probed health"
        }
    }

    fun updateSupabaseConfig(projectUrl: String, anonKey: String) {
        viewModelScope.launch {
            repository.setSupabaseConfig(projectUrl, anonKey)
            repository.testDirectSupabaseConnection()
                .onSuccess { count ->
                    _supabaseStatus.value = "Connected to Supabase! Read $count relief_centers row(s)."
                    _statusBanner.value = "Supabase connected"
                }
                .onFailure { err ->
                    _supabaseStatus.value = "Supabase check: ${err.message}"
                    _statusBanner.value = err.message
                }
        }
    }

    fun setLocationConsent(consented: Boolean) {
        viewModelScope.launch { repository.setLocationConsent(consented) }
    }

    fun syncNow() {
        viewModelScope.launch {
            repository.checkBackendHealth()
            repository.triggerImmediateSync()
            _statusBanner.value = "Background synchronization scheduled"
        }
    }
}
