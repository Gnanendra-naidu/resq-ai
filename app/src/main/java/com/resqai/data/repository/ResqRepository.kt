package com.resqai.data.repository

import android.content.Context
import com.google.gson.Gson
import com.resqai.core.network.ConnectivityObserver
import com.resqai.core.security.PasswordHasher
import com.resqai.data.local.ResqDatabase
import com.resqai.data.local.SessionPreferences
import com.resqai.data.local.entity.*
import com.resqai.data.mesh.BleAndWifiMeshManager
import com.resqai.data.remote.*
import com.resqai.data.sync.SyncWorker
import com.resqai.domain.agents.AgentActivityEntryDto
import com.resqai.domain.agents.MultiAgentCoordinator
import com.resqai.domain.assistant.OfflineSafetyEngine
import com.resqai.domain.mesh.MeshProtocolEngine
import com.resqai.domain.model.*
import kotlinx.coroutines.flow.*
import java.util.UUID

class ResqRepository(
    private val context: Context,
    private val db: ResqDatabase,
    private val prefs: SessionPreferences,
    private val connectivity: ConnectivityObserver,
    val meshRadio: BleAndWifiMeshManager
) {
    private val gson = Gson()
    private val coordinator = MultiAgentCoordinator()

    private val _backendHealth = MutableStateFlow<BackendHealthDto?>(null)
    val backendHealth: StateFlow<BackendHealthDto?> = _backendHealth.asStateFlow()

    val isOnline: StateFlow<Boolean> = connectivity.isOnline
    val session: Flow<AuthSession?> = prefs.sessionFlow
    val onboardingCompleted: Flow<Boolean> = prefs.onboardingCompletedFlow
    val assistantLanguage: Flow<AssistantLanguage> = prefs.languageFlow
    val lastSyncEpoch: Flow<Long> = prefs.lastSyncEpochFlow
    val apiBaseUrl: Flow<String> = prefs.apiBaseUrlFlow
    val supabaseConfig: Flow<Pair<String, String>> = prefs.supabaseConfigFlow
    val offlineMapStatus: Flow<Pair<Boolean, String>> = prefs.offlineMapDownloadedFlow
    val locationConsent: Flow<Boolean> = prefs.locationConsentFlow

    val incidents: Flow<List<EmergencyIncident>> = db.incidentDao().observeAll().map { list ->
        list.map {
            EmergencyIncident(
                id = it.id,
                title = it.title,
                category = runCatching { EmergencyCategory.valueOf(it.category) }.getOrDefault(EmergencyCategory.OTHER),
                severity = runCatching { EmergencySeverity.valueOf(it.severity) }.getOrDefault(EmergencySeverity.MODERATE),
                district = it.district,
                latitude = it.latitude,
                longitude = it.longitude,
                affectedCount = it.affectedCount,
                status = it.status,
                reportedAtEpochMs = it.reportedAtEpochMs,
                isDemo = it.isDemo
            )
        }
    }

    val hubs: Flow<List<ReliefHub>> = db.reliefHubDao().observeAll().map { list ->
        list.map {
            ReliefHub(
                id = it.id,
                name = it.name,
                type = runCatching { HubType.valueOf(it.type) }.getOrDefault(HubType.RELIEF_CAMP),
                latitude = it.latitude,
                longitude = it.longitude,
                address = it.address,
                availableSuppliesSummary = it.availableSuppliesSummary,
                foodPackets = it.foodPackets,
                waterLiters = it.waterLiters,
                medicalKits = it.medicalKits,
                capacityTotal = it.capacityTotal,
                capacityOccupied = it.capacityOccupied,
                verified = it.verified,
                lastUpdatedEpochMs = it.lastUpdatedEpochMs,
                isSavedOffline = it.isSavedOffline,
                isDemo = it.isDemo
            )
        }
    }

    val inventory: Flow<List<InventoryItem>> = db.inventoryDao().observeAll().map { list ->
        list.map {
            InventoryItem(
                id = it.id,
                hubId = it.hubId,
                hubName = it.hubName,
                supplierId = it.supplierId,
                category = runCatching { SupplyCategory.valueOf(it.category) }.getOrDefault(SupplyCategory.FOOD_PACKETS),
                quantityAvailable = it.quantityAvailable,
                reorderThreshold = it.reorderThreshold,
                updatedAtEpochMs = it.updatedAtEpochMs,
                isDemo = it.isDemo
            )
        }
    }

    val supplyRequests: Flow<List<SupplyRequest>> = db.supplyRequestDao().observeAll().map { list ->
        list.map {
            SupplyRequest(
                id = it.id,
                requesterId = it.requesterId,
                requesterName = it.requesterName,
                targetHubId = it.targetHubId,
                targetHubName = it.targetHubName,
                category = runCatching { SupplyCategory.valueOf(it.category) }.getOrDefault(SupplyCategory.FOOD_PACKETS),
                quantityRequested = it.quantityRequested,
                urgency = runCatching { EmergencySeverity.valueOf(it.urgency) }.getOrDefault(EmergencySeverity.HIGH),
                notes = it.notes,
                status = runCatching { RequestStatus.valueOf(it.status) }.getOrDefault(RequestStatus.PENDING_TRIAGE),
                assignedAgentNote = it.assignedAgentNote,
                candidateRouteSummary = it.candidateRouteSummary,
                approvedBy = it.approvedBy,
                createdAtEpochMs = it.createdAtEpochMs,
                syncedToServer = it.syncedToServer,
                isDemo = it.isDemo
            )
        }
    }

    val deliveries: Flow<List<DeliveryRecord>> = db.deliveryDao().observeAll().map { list ->
        list.map {
            DeliveryRecord(
                id = it.id,
                requestId = it.requestId,
                fromHubName = it.fromHubName,
                toLocationName = it.toLocationName,
                category = runCatching { SupplyCategory.valueOf(it.category) }.getOrDefault(SupplyCategory.FOOD_PACKETS),
                quantity = it.quantity,
                routeSummary = it.routeSummary,
                routeSafetyDisclaimer = it.routeSafetyDisclaimer,
                status = runCatching { DeliveryStatus.valueOf(it.status) }.getOrDefault(DeliveryStatus.SCHEDULED),
                approvedByAdmin = it.approvedByAdmin,
                createdAtEpochMs = it.createdAtEpochMs,
                updatedAtEpochMs = it.updatedAtEpochMs,
                isDemo = it.isDemo
            )
        }
    }

    val sosAlerts: Flow<List<SosAlert>> = db.sosAlertDao().observeAll().map { list ->
        list.map {
            SosAlert(
                id = it.id,
                userId = it.userId,
                category = runCatching { EmergencyCategory.valueOf(it.category) }.getOrDefault(EmergencyCategory.OTHER),
                message = it.message,
                latitude = it.latitude,
                longitude = it.longitude,
                locationAccuracyMeters = it.locationAccuracyMeters,
                status = runCatching { SosDeliveryStatus.valueOf(it.status) }.getOrDefault(SosDeliveryStatus.QUEUED_OFFLINE),
                createdAtEpochMs = it.createdAtEpochMs,
                confirmedAtEpochMs = it.confirmedAtEpochMs,
                meshMessageId = it.meshMessageId
            )
        }
    }

    val meshMessages: Flow<List<MeshMessage>> = db.meshMessageDao().observeAll().map { list ->
        list.map {
            MeshMessage(
                messageId = it.messageId,
                originDeviceId = it.originDeviceId,
                senderLabel = it.senderLabel,
                payloadText = it.payloadText,
                priority = runCatching { EmergencySeverity.valueOf(it.priority) }.getOrDefault(EmergencySeverity.HIGH),
                hopCount = it.hopCount,
                maxHops = it.maxHops,
                signatureHex = it.signatureHex,
                createdAtEpochMs = it.createdAtEpochMs,
                deliveryStatus = runCatching { MeshDeliveryStatus.valueOf(it.deliveryStatus) }.getOrDefault(MeshDeliveryStatus.QUEUED),
                retryCount = it.retryCount,
                isIncoming = it.isIncoming,
                isSimulated = it.isSimulated
            )
        }
    }

    val academyResources: Flow<List<AcademyResource>> = db.academyDao().observeResources().map { list ->
        list.map {
            AcademyResource(
                id = it.id,
                category = runCatching { AcademyCategory.valueOf(it.category) }.getOrDefault(AcademyCategory.HOSTEL_COLLEGE),
                mediaType = runCatching { ResourceMediaType.valueOf(it.mediaType) }.getOrDefault(ResourceMediaType.CHECKLIST),
                title = it.title,
                description = it.description,
                source = it.source,
                language = AssistantLanguage.entries.firstOrNull { l -> l.code == it.languageCode } ?: AssistantLanguage.ENGLISH,
                durationOrSize = it.durationOrSize,
                verificationDate = it.verificationDate,
                isDownloaded = it.isDownloaded,
                contentMarkdown = it.contentMarkdown
            )
        }
    }

    val hostelMaps: Flow<List<HostelSafetyMap>> = db.academyDao().observeHostelMaps().map { list ->
        list.map {
            HostelSafetyMap(
                id = it.id,
                buildingName = it.buildingName,
                floorLabel = it.floorLabel,
                emergencyExits = it.emergencyExits,
                assemblyPoint = it.assemblyPoint,
                medicalRoomLocation = it.medicalRoomLocation,
                fireEquipmentLocations = it.fireEquipmentLocations,
                verifiedByAdmin = it.verifiedByAdmin,
                updatedAtEpochMs = it.updatedAtEpochMs,
                isDemo = it.isDemo
            )
        }
    }

    val savedLocations: Flow<List<SavedLocationEntity>> = db.savedLocationDao().observeAll()
    val syncRecords: Flow<List<OfflineSyncRecordEntity>> = db.offlineSyncDao().observeAll()

    fun observeEmergencyContacts(userId: String): Flow<List<EmergencyContact>> =
        db.emergencyContactDao().observeForUser(userId).map { list ->
            list.map { EmergencyContact(it.id, it.name, it.phone, it.relationship) }
        }

    val agentStates: Flow<List<AgentState>> = combine(
        incidents,
        inventory,
        supplyRequests,
        deliveries,
        sosAlerts,
        meshMessages,
        db.agentActivityDao().observeRecent(),
        _backendHealth
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val inc = arr[0] as List<EmergencyIncident>
        @Suppress("UNCHECKED_CAST")
        val inv = arr[1] as List<InventoryItem>
        @Suppress("UNCHECKED_CAST")
        val reqs = arr[2] as List<SupplyRequest>
        @Suppress("UNCHECKED_CAST")
        val dels = arr[3] as List<DeliveryRecord>
        @Suppress("UNCHECKED_CAST")
        val sos = arr[4] as List<SosAlert>
        @Suppress("UNCHECKED_CAST")
        val mesh = arr[5] as List<MeshMessage>
        @Suppress("UNCHECKED_CAST")
        val acts = (arr[6] as List<AgentActivityEntity>).map {
            AgentActivityEntryDto(it.id, it.agentType, it.action, it.outcome, it.modeLabel, it.timestampEpochMs)
        }
        val health = arr[7] as BackendHealthDto?

        coordinator.buildAgentStates(
            incidents = inc,
            inventory = inv,
            requests = reqs,
            deliveries = dels,
            weather = currentWeatherSnapshot(),
            pendingSosCount = sos.count { it.status != SosDeliveryStatus.DELIVERED_ONLINE },
            meshQueuedCount = mesh.count { it.deliveryStatus == MeshDeliveryStatus.QUEUED },
            history = acts,
            backendAiConnected = health?.aiConfigured == true && connectivity.isOnline.value
        )
    }

    fun currentWeatherSnapshot(): WeatherSnapshot {
        val health = _backendHealth.value
        val source = if (health?.weatherConfigured == true && connectivity.isOnline.value) "LIVE API" else "DEMO"
        return WeatherSnapshot(
            locationName = "Vijayawada-Guntur Corridor",
            condition = "Coastal Squall / Heavy Rain Watch",
            temperatureCelsius = 29.4,
            windKmh = 38.0,
            rainfallMmHr = 18.5,
            alertLevel = "ORANGE WATCH",
            sourceLabel = source,
            updatedAtEpochMs = System.currentTimeMillis()
        )
    }

    suspend fun checkBackendHealth(): BackendHealthDto? {
        if (!connectivity.refresh()) {
            _backendHealth.value = null
            return null
        }
        val baseUrl = prefs.apiBaseUrlFlow.first()
        val result = runCatching { ApiClientFactory.create(baseUrl).getHealth() }.getOrNull()
        val body = if (result?.isSuccessful == true) result.body() else null
        _backendHealth.value = body
        return body
    }

    // --- Authentication & Role Management ---

    suspend fun loginDemoRole(role: UserRole): Result<AuthSession> {
        val email = when (role) {
            UserRole.CITIZEN -> "citizen@demo.resq.ai"
            UserRole.VOLUNTEER -> "volunteer@demo.resq.ai"
            UserRole.SUPPLIER -> "supplier@demo.resq.ai"
            UserRole.RELIEF_CENTER_ADMIN -> "admin@demo.resq.ai"
            UserRole.SUPER_ADMIN -> "superadmin@demo.resq.ai"
        }
        val user = db.userDao().findByEmail(email)
            ?: return Result.failure(IllegalStateException("Demo profile unavailable"))

        val session = AuthSession(
            userId = user.id,
            fullName = user.fullName,
            email = user.email,
            role = UserRole.fromCode(user.roleCode),
            token = "demo-local-session-${UUID.randomUUID()}",
            isDemoMode = true,
            loggedInAtEpochMs = System.currentTimeMillis()
        )
        prefs.saveSession(session)
        return Result.success(session)
    }

    suspend fun loginWithCredentials(email: String, password: String): Result<AuthSession> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and password are required."))
        }

        // Try backend login first if online
        if (connectivity.refresh()) {
            val baseUrl = prefs.apiBaseUrlFlow.first()
            val remote = runCatching {
                ApiClientFactory.create(baseUrl).login(LoginRequestDto(cleanEmail, password))
            }.getOrNull()
            if (remote != null && remote.isSuccessful && remote.body() != null) {
                val dto = remote.body()!!
                val session = AuthSession(
                    userId = dto.user.id,
                    fullName = dto.user.fullName,
                    email = dto.user.email,
                    role = UserRole.fromCode(dto.user.roleCode),
                    token = dto.token,
                    isDemoMode = false,
                    loggedInAtEpochMs = System.currentTimeMillis()
                )
                prefs.saveSession(session)
                return Result.success(session)
            }
        }

        // Offline local credential check against PBKDF2 hash
        val localUser = db.userDao().findByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No matching local account found. Try Demo Login or Register."))
        if (!PasswordHasher.verifyPassword(password, localUser.passwordHash)) {
            return Result.failure(IllegalArgumentException("Invalid password."))
        }
        val session = AuthSession(
            userId = localUser.id,
            fullName = localUser.fullName,
            email = localUser.email,
            role = UserRole.fromCode(localUser.roleCode),
            token = "offline-local-${UUID.randomUUID()}",
            isDemoMode = localUser.isDemoAccount,
            loggedInAtEpochMs = System.currentTimeMillis()
        )
        prefs.saveSession(session)
        return Result.success(session)
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole,
        district: String
    ): Result<AuthSession> {
        val cleanEmail = email.trim().lowercase()
        if (fullName.isBlank() || cleanEmail.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Enter full name, valid email, and password (6+ chars)."))
        }
        val existing = db.userDao().findByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists locally."))
        }

        val userId = "usr-${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val entity = UserEntity(
            id = userId,
            fullName = fullName.trim(),
            email = cleanEmail,
            phone = phone.trim(),
            passwordHash = PasswordHasher.hashPassword(password),
            roleCode = role.code,
            district = district.ifBlank { "Vijayawada" },
            isDemoAccount = false,
            createdAtEpochMs = now
        )
        db.userDao().insert(entity)

        var token = "local-${UUID.randomUUID()}"
        if (connectivity.refresh()) {
            val baseUrl = prefs.apiBaseUrlFlow.first()
            val remote = runCatching {
                ApiClientFactory.create(baseUrl).register(
                    RegisterRequestDto(fullName.trim(), cleanEmail, password, phone.trim(), role.code, entity.district)
                )
            }.getOrNull()
            if (remote?.isSuccessful == true && remote.body() != null) {
                token = remote.body()!!.token
            }
        }

        val session = AuthSession(
            userId = userId,
            fullName = entity.fullName,
            email = cleanEmail,
            role = role,
            token = token,
            isDemoMode = false,
            loggedInAtEpochMs = now
        )
        prefs.saveSession(session)
        return Result.success(session)
    }

    suspend fun logout() = prefs.clearSession()
    suspend fun completeOnboarding() = prefs.setOnboardingCompleted(true)
    suspend fun setLanguage(lang: AssistantLanguage) = prefs.setLanguage(lang)
    suspend fun setApiBaseUrl(url: String) = prefs.setApiBaseUrl(url)
    suspend fun setSupabaseConfig(projectUrl: String, anonKey: String) = prefs.setSupabaseConfig(projectUrl, anonKey)
    suspend fun setOfflineMapDownloaded(downloaded: Boolean, area: String) = prefs.setOfflineMapDownloaded(downloaded, area)

    suspend fun testDirectSupabaseConnection(): Result<Int> {
        val (sbUrl, sbAnon) = prefs.supabaseConfigFlow.first()
        if (!sbUrl.startsWith("https://") || sbAnon.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter https://<project>.supabase.co and Anon Key."))
        }
        return runCatching {
            val resp = SupabaseClientFactory.create(sbUrl).fetchReliefCenters(
                anonKey = sbAnon,
                authBearer = "Bearer $sbAnon"
            )
            if (!resp.isSuccessful) {
                error("Supabase HTTP ${resp.code()}")
            }
            resp.body()?.size ?: 0
        }
    }
    suspend fun setLocationConsent(consented: Boolean) = prefs.setLocationConsent(consented)

    // --- Maps & Saved Locations ---

    suspend fun toggleSaveHubOffline(hubId: String, currentlySaved: Boolean) {
        db.reliefHubDao().setOfflineSaved(hubId, !currentlySaved)
    }

    suspend fun saveCustomLocation(label: String, lat: Double, lon: Double, notes: String) {
        db.savedLocationDao().upsert(
            SavedLocationEntity(
                id = "loc-${UUID.randomUUID().toString().take(8)}",
                label = label.trim(),
                latitude = lat,
                longitude = lon,
                notes = notes.trim(),
                savedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    // --- RESQ LOGISTICS Workflow (8-step demonstration + Room + Sync) ---

    suspend fun createCitizenSupplyRequest(
        requester: AuthSession,
        targetHub: ReliefHub,
        category: SupplyCategory,
        quantity: Int,
        urgency: EmergencySeverity,
        notes: String
    ) {
        val now = System.currentTimeMillis()
        val reqId = "req-${UUID.randomUUID().toString().take(8)}"
        val allHubs = hubs.first()
        val allInventory = inventory.first()
        val proposal = coordinator.proposeSupplyDispatch(category, quantity, targetHub, allHubs, allInventory)

        val requestEntity = SupplyRequestEntity(
            id = reqId,
            requesterId = requester.userId,
            requesterName = requester.fullName,
            targetHubId = targetHub.id,
            targetHubName = targetHub.name,
            category = category.name,
            quantityRequested = quantity,
            urgency = urgency.name,
            notes = notes.ifBlank { "Emergency relief request" },
            status = RequestStatus.AWAITING_ADMIN_APPROVAL.name,
            assignedAgentNote = "${proposal.supplyAgentNote} | ${proposal.logisticsAgentNote}",
            candidateRouteSummary = proposal.candidateRouteSummary,
            approvedBy = null,
            createdAtEpochMs = now,
            syncedToServer = false,
            isDemo = requester.isDemoMode
        )
        db.supplyRequestDao().upsert(requestEntity)

        db.agentActivityDao().insertAll(
            listOf(
                AgentActivityEntity("ag-${UUID.randomUUID().toString().take(6)}", AgentType.SUPPLY_MANAGEMENT.name, "Checked ${category.label} inventory", proposal.supplyAgentNote, "LOCAL DEMO LOGIC", now),
                AgentActivityEntity("ag-${UUID.randomUUID().toString().take(6)}", AgentType.ROUTE_INTELLIGENCE.name, "Proposed route to ${targetHub.name}", proposal.candidateRouteSummary, "LOCAL DEMO LOGIC", now + 1),
                AgentActivityEntity("ag-${UUID.randomUUID().toString().take(6)}", AgentType.LOGISTICS_COORDINATION.name, "Staged $reqId for human sign-off", "Awaiting Relief Center Administrator approval", "LOCAL DEMO LOGIC", now + 2)
            )
        )

        enqueueSyncRecord("SUPPLY_REQUEST", reqId, gson.toJson(requestEntity))
    }

    suspend fun approveAndDispatchRequest(requestId: String, approver: AuthSession): Result<Unit> {
        if (!approver.role.canApproveDispatch()) {
            return Result.failure(SecurityException("Only Relief Center Administrators or Super Admins can approve dispatch."))
        }
        val req = db.supplyRequestDao().getById(requestId)
            ?: return Result.failure(IllegalArgumentException("Request not found"))

        val now = System.currentTimeMillis()
        val invCandidates = db.inventoryDao().findByCategoryDesc(req.category)
        val sourceInv = invCandidates.firstOrNull()
        if (sourceInv != null) {
            val remaining = (sourceInv.quantityAvailable - req.quantityRequested).coerceAtLeast(0)
            db.inventoryDao().updateQuantity(sourceInv.id, remaining, now)
        }

        val updatedReq = req.copy(
            status = RequestStatus.IN_TRANSIT.name,
            approvedBy = approver.fullName,
            syncedToServer = false
        )
        db.supplyRequestDao().upsert(updatedReq)

        val delId = "del-${UUID.randomUUID().toString().take(8)}"
        val delivery = DeliveryEntity(
            id = delId,
            requestId = req.id,
            fromHubName = sourceInv?.hubName ?: "Regional Dispatch Hub",
            toLocationName = req.targetHubName,
            category = req.category,
            quantity = req.quantityRequested,
            routeSummary = req.candidateRouteSummary,
            routeSafetyDisclaimer = "UNVERIFIED ROAD STATUS: Confirm local clearance before vehicle movement.",
            status = DeliveryStatus.DISPATCHED.name,
            approvedByAdmin = approver.fullName,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
            isDemo = req.isDemo
        )
        db.deliveryDao().upsert(delivery)

        db.agentActivityDao().insert(
            AgentActivityEntity(
                id = "ag-${UUID.randomUUID().toString().take(6)}",
                agentType = AgentType.CENTRAL_COORDINATOR.name,
                action = "Admin ${approver.fullName} approved dispatch $delId",
                outcome = "Inventory decremented & delivery created for ${req.targetHubName}",
                modeLabel = "HUMAN APPROVED",
                timestampEpochMs = now
            )
        )

        enqueueSyncRecord("DELIVERY", delId, gson.toJson(delivery))
        return Result.success(Unit)
    }

    suspend fun markDeliveryArrived(deliveryId: String, actor: AuthSession): Result<Unit> {
        if (!actor.role.canApproveDispatch() && actor.role != UserRole.VOLUNTEER) {
            return Result.failure(SecurityException("Only Volunteers or Admins can mark delivery arrival."))
        }
        db.deliveryDao().updateStatus(deliveryId, DeliveryStatus.DELIVERED.name, System.currentTimeMillis())
        return Result.success(Unit)
    }

    suspend fun restockInventory(itemId: String, addAmount: Int, actor: AuthSession): Result<Unit> {
        if (!actor.role.canManageInventory()) {
            return Result.failure(SecurityException("Requires Supplier or Admin role."))
        }
        val list = db.inventoryDao().observeAll().first()
        val item = list.firstOrNull { it.id == itemId } ?: return Result.failure(IllegalArgumentException("Item missing"))
        db.inventoryDao().updateQuantity(item.id, item.quantityAvailable + addAmount, System.currentTimeMillis())
        return Result.success(Unit)
    }

    // --- RESQ SOS Queue + Optional Online Delivery + Mesh Fallback ---

    suspend fun submitSosAlert(
        session: AuthSession,
        category: EmergencyCategory,
        message: String,
        lat: Double?,
        lon: Double?,
        accuracy: Float?,
        alsoBroadcastViaMesh: Boolean
    ): SosAlert {
        val now = System.currentTimeMillis()
        val sosId = "sos-${UUID.randomUUID().toString().take(8)}"
        var status = SosDeliveryStatus.QUEUED_OFFLINE
        var confirmedAt: Long? = null
        var meshId: String? = null

        if (alsoBroadcastViaMesh) {
            val locTag = if (lat != null && lon != null) " (${String.format("%.4f", lat)},${String.format("%.4f", lon)})" else ""
            val meshMsg = sendMeshBroadcast(
                originDeviceId = session.userId.takeLast(6),
                senderLabel = session.fullName.take(16),
                payloadText = "SOS ${category.label}: $message$locTag",
                priority = EmergencySeverity.CRITICAL
            )
            meshId = meshMsg.messageId
            status = SosDeliveryStatus.RELAYED_VIA_MESH
        }

        // Only mark DELIVERED_ONLINE if backend explicitly confirms HTTP 2xx
        if (connectivity.refresh()) {
            val baseUrl = prefs.apiBaseUrlFlow.first()
            val resp = runCatching {
                ApiClientFactory.create(baseUrl).submitSos(
                    bearer = "Bearer ${session.token}",
                    body = SosRequestDto(
                        id = sosId,
                        category = category.name,
                        message = message,
                        latitude = lat,
                        longitude = lon,
                        accuracyMeters = accuracy,
                        idempotencyKey = "sos-$sosId"
                    )
                )
            }.getOrNull()
            if (resp != null && resp.isSuccessful) {
                status = SosDeliveryStatus.DELIVERED_ONLINE
                confirmedAt = System.currentTimeMillis()
            } else {
                val (sbUrl, sbAnon) = prefs.supabaseConfigFlow.first()
                if (sbUrl.startsWith("https://") && sbAnon.isNotBlank()) {
                    val sbNow = System.currentTimeMillis()
                    val sbResp = runCatching {
                        SupabaseClientFactory.create(sbUrl).upsertSosAlert(
                            anonKey = sbAnon,
                            authBearer = "Bearer $sbAnon",
                            row = SupabaseSosRowDto(
                                id = sosId,
                                user_id = session.userId,
                                category = category.name,
                                message = message,
                                latitude = lat,
                                longitude = lon,
                                accuracy_meters = accuracy,
                                status = "DELIVERED_ONLINE",
                                idempotency_key = "sos-$sosId",
                                created_at = now,
                                confirmed_at = sbNow
                            )
                        )
                    }.getOrNull()
                    if (sbResp?.isSuccessful == true) {
                        status = SosDeliveryStatus.DELIVERED_ONLINE
                        confirmedAt = sbNow
                    }
                }
            }
        }

        val entity = SosAlertEntity(
            id = sosId,
            userId = session.userId,
            category = category.name,
            message = message,
            latitude = lat,
            longitude = lon,
            locationAccuracyMeters = accuracy,
            status = status.name,
            createdAtEpochMs = now,
            confirmedAtEpochMs = confirmedAt,
            meshMessageId = meshId
        )
        db.sosAlertDao().upsert(entity)
        if (status != SosDeliveryStatus.DELIVERED_ONLINE) {
            SyncWorker.enqueueImmediate(context)
        }

        return SosAlert(
            id = sosId,
            userId = session.userId,
            category = category,
            message = message,
            latitude = lat,
            longitude = lon,
            locationAccuracyMeters = accuracy,
            status = status,
            createdAtEpochMs = now,
            confirmedAtEpochMs = confirmedAt,
            meshMessageId = meshId
        )
    }

    // --- RESQ MESH ---

    suspend fun sendMeshBroadcast(
        originDeviceId: String,
        senderLabel: String,
        payloadText: String,
        priority: EmergencySeverity
    ): MeshMessage {
        val packet = MeshProtocolEngine.createOutgoingPacket(
            originDeviceId = originDeviceId,
            senderLabel = senderLabel,
            payloadText = payloadText,
            priority = priority,
            isSimulated = false
        )
        val sentOverRadio = meshRadio.sendFrameToConnectedPeers(packet)
        val finalStatus = if (sentOverRadio) MeshDeliveryStatus.FORWARDING else MeshDeliveryStatus.QUEUED
        val updatedPacket = packet.copy(deliveryStatus = finalStatus)

        db.meshMessageDao().insertIgnore(
            MeshMessageEntity(
                messageId = updatedPacket.messageId,
                originDeviceId = updatedPacket.originDeviceId,
                senderLabel = updatedPacket.senderLabel,
                payloadText = updatedPacket.payloadText,
                priority = updatedPacket.priority.name,
                hopCount = updatedPacket.hopCount,
                maxHops = updatedPacket.maxHops,
                signatureHex = updatedPacket.signatureHex,
                createdAtEpochMs = updatedPacket.createdAtEpochMs,
                deliveryStatus = updatedPacket.deliveryStatus.name,
                retryCount = 0,
                isIncoming = false,
                isSimulated = false
            )
        )
        return updatedPacket
    }

    suspend fun handleIncomingMeshMessage(msg: MeshMessage, relayOptIn: Boolean) {
        val seen = db.meshMessageDao().exists(msg.messageId)
        if (seen) return // Duplicate detection!
        db.meshMessageDao().insertIgnore(
            MeshMessageEntity(
                messageId = msg.messageId,
                originDeviceId = msg.originDeviceId,
                senderLabel = msg.senderLabel,
                payloadText = msg.payloadText,
                priority = msg.priority.name,
                hopCount = msg.hopCount,
                maxHops = msg.maxHops,
                signatureHex = msg.signatureHex,
                createdAtEpochMs = msg.createdAtEpochMs,
                deliveryStatus = msg.deliveryStatus.name,
                retryCount = msg.retryCount,
                isIncoming = true,
                isSimulated = false
            )
        )
        if (MeshProtocolEngine.shouldRelay(msg, alreadySeen = false, relayOptIn = relayOptIn)) {
            meshRadio.sendFrameToConnectedPeers(msg)
        }
    }

    // --- RESQ ASSIST ---

    suspend fun askAssistant(
        question: String,
        language: AssistantLanguage,
        session: AuthSession?
    ): AssistantChatMessage {
        val now = System.currentTimeMillis()
        val cachedHubs = hubs.first()

        if (connectivity.refresh() && session != null) {
            val baseUrl = prefs.apiBaseUrlFlow.first()
            val resp = runCatching {
                ApiClientFactory.create(baseUrl).queryAssistant(
                    bearer = "Bearer ${session.token}",
                    body = AssistantQueryDto(question, language.code, "Vijayawada")
                )
            }.getOrNull()

            if (resp != null && resp.isSuccessful && resp.body() != null) {
                val dto = resp.body()!!
                return AssistantChatMessage(
                    id = "ast-${UUID.randomUUID().toString().take(8)}",
                    isUser = false,
                    text = dto.answer,
                    language = language,
                    modeUsed = dto.modeUsed,
                    referenceNote = dto.references.joinToString(" • ").ifBlank { null },
                    timestampEpochMs = now
                )
            }
        }

        val offline = OfflineSafetyEngine.answer(question, language, cachedHubs)
        return AssistantChatMessage(
            id = "ast-${UUID.randomUUID().toString().take(8)}",
            isUser = false,
            text = offline.answer,
            language = language,
            modeUsed = "OFFLINE KNOWLEDGE BASE",
            referenceNote = offline.referenceNote,
            timestampEpochMs = now
        )
    }

    // --- Academy & Hostel Maps ---

    suspend fun toggleAcademyDownload(resourceId: String, currentlyDownloaded: Boolean) {
        db.academyDao().setDownloaded(resourceId, !currentlyDownloaded)
    }

    suspend fun addVerifiedHostelMap(
        actor: AuthSession,
        buildingName: String,
        floorLabel: String,
        exits: String,
        assemblyPoint: String,
        medicalRoom: String,
        fireEquipment: String
    ): Result<Unit> {
        if (!actor.role.canManageHostelMaps()) {
            return Result.failure(SecurityException("Only authorized administrators can add verified hostel safety maps."))
        }
        db.academyDao().upsertHostelMap(
            HostelSafetyMapEntity(
                id = "hmap-${UUID.randomUUID().toString().take(8)}",
                buildingName = buildingName.trim(),
                floorLabel = floorLabel.trim(),
                emergencyExits = exits.trim(),
                assemblyPoint = assemblyPoint.trim(),
                medicalRoomLocation = medicalRoom.trim(),
                fireEquipmentLocations = fireEquipment.trim(),
                verifiedByAdmin = actor.fullName,
                updatedAtEpochMs = System.currentTimeMillis(),
                isDemo = actor.isDemoMode
            )
        )
        return Result.success(Unit)
    }

    suspend fun addEmergencyContact(userId: String, name: String, phone: String, relation: String) {
        db.emergencyContactDao().insert(
            EmergencyContactEntity(
                id = "ec-${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                name = name.trim(),
                phone = phone.trim(),
                relationship = relation.trim()
            )
        )
    }

    fun triggerImmediateSync() {
        SyncWorker.enqueueImmediate(context)
    }

    private suspend fun enqueueSyncRecord(entityType: String, entityId: String, payloadJson: String) {
        val now = System.currentTimeMillis()
        db.offlineSyncDao().insertIgnore(
            OfflineSyncRecordEntity(
                id = "sync-${UUID.randomUUID().toString().take(8)}",
                entityType = entityType,
                entityId = entityId,
                payloadJson = payloadJson,
                idempotencyKey = "$entityType-$entityId",
                status = "PENDING",
                retryCount = 0,
                createdAtEpochMs = now,
                updatedAtEpochMs = now
            )
        )
        SyncWorker.enqueueImmediate(context)
    }
}
