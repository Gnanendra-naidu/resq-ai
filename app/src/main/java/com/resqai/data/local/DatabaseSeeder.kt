package com.resqai.data.local

import com.resqai.core.security.PasswordHasher
import com.resqai.data.local.entity.*
import com.resqai.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseSeeder(private val db: ResqDatabase) {

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()

        // Seed clearly labelled DEMO accounts for all 5 roles (passwords hashed via PBKDF2, never plaintext)
        val demoHash = PasswordHasher.hashPassword("ResqDemo#2026")
        val demoUsers = listOf(
            UserEntity("demo-citizen", "Aarav Reddy (DEMO)", "citizen@demo.resq.ai", "+91-90000-00001", demoHash, UserRole.CITIZEN.code, "Vijayawada", true, now),
            UserEntity("demo-volunteer", "Priya Sharma (DEMO)", "volunteer@demo.resq.ai", "+91-90000-00002", demoHash, UserRole.VOLUNTEER.code, "Guntur", true, now),
            UserEntity("demo-supplier", "Kiran Logistics (DEMO)", "supplier@demo.resq.ai", "+91-90000-00003", demoHash, UserRole.SUPPLIER.code, "Vijayawada", true, now),
            UserEntity("demo-admin", "Dr. Meena Rao (DEMO)", "admin@demo.resq.ai", "+91-90000-00004", demoHash, UserRole.RELIEF_CENTER_ADMIN.code, "Vijayawada", true, now),
            UserEntity("demo-superadmin", "Command HQ (DEMO)", "superadmin@demo.resq.ai", "+91-90000-00005", demoHash, UserRole.SUPER_ADMIN.code, "State Control", true, now)
        )
        db.userDao().insertAllIgnore(demoUsers)

        if (db.emergencyContactDao().getForUser("demo-citizen").isEmpty()) {
            db.emergencyContactDao().insert(
                EmergencyContactEntity("ec-1", "demo-citizen", "India National Emergency", "112", "Emergency Helpline")
            )
            db.emergencyContactDao().insert(
                EmergencyContactEntity("ec-2", "demo-citizen", "Hostel Warden Desk (DEMO)", "+91-90000-11223", "Campus Safety")
            )
        }

        if (db.reliefHubDao().count() == 0) {
            val hubs = listOf(
                ReliefHubEntity(
                    id = "hub-food-1",
                    name = "Central Food Distribution Hub (DEMO)",
                    type = HubType.FOOD_CENTER.name,
                    latitude = 16.5062,
                    longitude = 80.6480,
                    address = "Benz Circle Relief Yard, Vijayawada",
                    availableSuppliesSummary = "Food packets, dry rations, baby nutrition",
                    foodPackets = 1850,
                    waterLiters = 4200,
                    medicalKits = 95,
                    capacityTotal = 500,
                    capacityOccupied = 210,
                    verified = true,
                    lastUpdatedEpochMs = now - 600_000L,
                    isSavedOffline = true,
                    isDemo = true
                ),
                ReliefHubEntity(
                    id = "hub-water-1",
                    name = "Krishna Bank Water Supply Point (DEMO)",
                    type = HubType.WATER_POINT.name,
                    latitude = 16.5125,
                    longitude = 80.6180,
                    address = "Prakasam Barrage East Tanker Bay",
                    availableSuppliesSummary = "Potable water tankers & purification tablets",
                    foodPackets = 320,
                    waterLiters = 14500,
                    medicalKits = 40,
                    capacityTotal = 300,
                    capacityOccupied = 85,
                    verified = true,
                    lastUpdatedEpochMs = now - 900_000L,
                    isSavedOffline = true,
                    isDemo = true
                ),
                ReliefHubEntity(
                    id = "hub-med-1",
                    name = "GGH Medical Emergency Center (DEMO)",
                    type = HubType.MEDICAL_CENTER.name,
                    latitude = 16.5170,
                    longitude = 80.6305,
                    address = "Government General Hospital Trauma Wing",
                    availableSuppliesSummary = "Trauma kits, ORS, oxygen cylinders, insulin",
                    foodPackets = 250,
                    waterLiters = 2800,
                    medicalKits = 440,
                    capacityTotal = 400,
                    capacityOccupied = 265,
                    verified = true,
                    lastUpdatedEpochMs = now - 300_000L,
                    isSavedOffline = true,
                    isDemo = true
                ),
                ReliefHubEntity(
                    id = "hub-camp-1",
                    name = "Indira Stadium Relief Camp (DEMO)",
                    type = HubType.RELIEF_CAMP.name,
                    latitude = 16.5015,
                    longitude = 80.6402,
                    address = "MG Road Stadium Complex",
                    availableSuppliesSummary = "Cots, blankets, hygiene kits, community kitchen",
                    foodPackets = 920,
                    waterLiters = 6000,
                    medicalKits = 130,
                    capacityTotal = 1200,
                    capacityOccupied = 740,
                    verified = true,
                    lastUpdatedEpochMs = now - 1_200_000L,
                    isSavedOffline = true,
                    isDemo = true
                ),
                ReliefHubEntity(
                    id = "hub-gov-1",
                    name = "NTR Collectorate Command Center (DEMO)",
                    type = HubType.GOVERNMENT_CENTER.name,
                    latitude = 16.5091,
                    longitude = 80.6366,
                    address = "District Emergency Operations Center",
                    availableSuppliesSummary = "Dispatch authority, satellite uplink, SDRF desk",
                    foodPackets = 400,
                    waterLiters = 3000,
                    medicalKits = 180,
                    capacityTotal = 250,
                    capacityOccupied = 110,
                    verified = true,
                    lastUpdatedEpochMs = now - 450_000L,
                    isSavedOffline = true,
                    isDemo = true
                ),
                ReliefHubEntity(
                    id = "hub-shelter-1",
                    name = "KL University Safe Shelter Block (DEMO)",
                    type = HubType.SAFE_SHELTER.name,
                    latitude = 16.4419,
                    longitude = 80.6226,
                    address = "Vaddeswaram Elevated Campus Block C",
                    availableSuppliesSummary = "Elevated shelter, backup generator, first aid",
                    foodPackets = 640,
                    waterLiters = 5100,
                    medicalKits = 85,
                    capacityTotal = 900,
                    capacityOccupied = 310,
                    verified = true,
                    lastUpdatedEpochMs = now - 1_500_000L,
                    isSavedOffline = true,
                    isDemo = true
                ),
                ReliefHubEntity(
                    id = "hub-rescue-1",
                    name = "Mangalagiri Rescue Coordination Point (DEMO)",
                    type = HubType.RESCUE_COORDINATION.name,
                    latitude = 16.4307,
                    longitude = 80.5680,
                    address = "APSDRF Staging Grounds, NH-16",
                    availableSuppliesSummary = "Inflatable boats, rope rescue, emergency essentials",
                    foodPackets = 510,
                    waterLiters = 3800,
                    medicalKits = 210,
                    capacityTotal = 350,
                    capacityOccupied = 140,
                    verified = false,
                    lastUpdatedEpochMs = now - 2_400_000L,
                    isSavedOffline = false,
                    isDemo = true
                )
            )
            db.reliefHubDao().insertAll(hubs)
        }

        if (db.incidentDao().count() == 0) {
            db.incidentDao().insertAll(
                listOf(
                    EmergencyIncidentEntity("inc-1", "Budameru Canal Waterlogging (DEMO)", EmergencyCategory.FLOOD.name, EmergencySeverity.CRITICAL.name, "Vijayawada North", 16.535, 80.642, 420, "ACTIVE_RESPONSE", now - 1_800_000L, true),
                    EmergencyIncidentEntity("inc-2", "Coastal Squall & Power Disruption (DEMO)", EmergencyCategory.CYCLONE.name, EmergencySeverity.HIGH.name, "Guntur East", 16.440, 80.615, 180, "MONITORING", now - 3_600_000L, true),
                    EmergencyIncidentEntity("inc-3", "Hostel Block B Transformer Smoke (DEMO)", EmergencyCategory.FIRE.name, EmergencySeverity.MODERATE.name, "Vaddeswaram", 16.442, 80.623, 65, "CONTAINED", now - 5_400_000L, true)
                )
            )
        }

        if (db.inventoryDao().count() == 0) {
            db.inventoryDao().insertAll(
                listOf(
                    InventoryEntity("inv-1", "hub-food-1", "Central Food Distribution Hub (DEMO)", "demo-supplier", SupplyCategory.FOOD_PACKETS.name, 1850, 300, now, true),
                    InventoryEntity("inv-2", "hub-water-1", "Krishna Bank Water Supply Point (DEMO)", "demo-supplier", SupplyCategory.DRINKING_WATER.name, 14500, 2000, now, true),
                    InventoryEntity("inv-3", "hub-med-1", "GGH Medical Emergency Center (DEMO)", "demo-supplier", SupplyCategory.MEDICAL_KITS.name, 440, 100, now, true),
                    InventoryEntity("inv-4", "hub-camp-1", "Indira Stadium Relief Camp (DEMO)", "demo-supplier", SupplyCategory.BLANKETS.name, 520, 150, now, true),
                    InventoryEntity("inv-5", "hub-camp-1", "Indira Stadium Relief Camp (DEMO)", "demo-supplier", SupplyCategory.HYGIENE_KITS.name, 95, 120, now, true), // Low stock alert!
                    InventoryEntity("inv-6", "hub-shelter-1", "KL University Safe Shelter Block (DEMO)", "demo-supplier", SupplyCategory.EMERGENCY_ESSENTIALS.name, 210, 80, now, true)
                )
            )
        }

        if (db.supplyRequestDao().count() == 0) {
            db.supplyRequestDao().insertAll(
                listOf(
                    SupplyRequestEntity(
                        id = "req-demo-1",
                        requesterId = "demo-citizen",
                        requesterName = "Ward 14 Volunteer Desk (DEMO)",
                        targetHubId = "hub-camp-1",
                        targetHubName = "Indira Stadium Relief Camp (DEMO)",
                        category = SupplyCategory.FOOD_PACKETS.name,
                        quantityRequested = 150,
                        urgency = EmergencySeverity.HIGH.name,
                        notes = "Evening meal rations for displaced families (DEMO).",
                        status = RequestStatus.AWAITING_ADMIN_APPROVAL.name,
                        assignedAgentNote = "Supply Agent verified 1,850 packs at Central Food Hub. Logistics Agent matched 150 packs.",
                        candidateRouteSummary = "Candidate Route: Benz Circle -> MG Road (2.1 km). Verify road flood clearance before dispatch.",
                        approvedBy = null,
                        createdAtEpochMs = now - 900_000L,
                        syncedToServer = true,
                        isDemo = true
                    )
                )
            )
        }

        if (db.deliveryDao().count() == 0) {
            db.deliveryDao().insertAll(
                listOf(
                    DeliveryEntity(
                        id = "del-demo-1",
                        requestId = "req-demo-0",
                        fromHubName = "Krishna Bank Water Supply Point (DEMO)",
                        toLocationName = "KL University Safe Shelter Block (DEMO)",
                        category = SupplyCategory.DRINKING_WATER.name,
                        quantity = 1200,
                        routeSummary = "NH-16 Prakasam Barrage Bypass (10.4 km)",
                        routeSafetyDisclaimer = "UNVERIFIED REAL-TIME ROAD CONDITIONS — Confirm with local authorities before departure.",
                        status = DeliveryStatus.EN_ROUTE.name,
                        approvedByAdmin = "Dr. Meena Rao (DEMO)",
                        createdAtEpochMs = now - 2_400_000L,
                        updatedAtEpochMs = now - 600_000L,
                        isDemo = true
                    )
                )
            )
        }

        if (db.agentActivityDao().count() == 0) {
            db.agentActivityDao().insertAll(
                listOf(
                    AgentActivityEntity("ag-1", AgentType.EMERGENCY_DETECTION.name, "Triaged Budameru Canal report", "Severity CRITICAL; escalated to Central Coordinator", "LOCAL DEMO LOGIC", now - 300_000L),
                    AgentActivityEntity("ag-2", AgentType.WEATHER_INTELLIGENCE.name, "Evaluated regional rainfall window", "Moderate-heavy squall warning active (DEMO telemetry)", "LOCAL DEMO LOGIC", now - 250_000L),
                    AgentActivityEntity("ag-3", AgentType.SUPPLY_MANAGEMENT.name, "Audited 6 inventory SKUs", "Shortage alert: Hygiene Kits at Indira Stadium (95 <= 120)", "LOCAL DEMO LOGIC", now - 200_000L),
                    AgentActivityEntity("ag-4", AgentType.ROUTE_INTELLIGENCE.name, "Scored candidate corridor Benz Circle -> MG Road", "Proposed 2.1 km candidate route with safety disclaimer", "LOCAL DEMO LOGIC", now - 180_000L),
                    AgentActivityEntity("ag-5", AgentType.LOGISTICS_COORDINATION.name, "Matched req-demo-1 (150 Food Packets)", "Awaiting Relief Center Admin dispatch approval", "LOCAL DEMO LOGIC", now - 150_000L),
                    AgentActivityEntity("ag-6", AgentType.COMMUNICATION.name, "Checked offline SOS & Mesh queues", "Offline knowledge base ready in EN / TE / HI", "LOCAL DEMO LOGIC", now - 120_000L),
                    AgentActivityEntity("ag-7", AgentType.CENTRAL_COORDINATOR.name, "Swarm cycle synchronized", "1 dispatch pending human administrator sign-off", "LOCAL DEMO LOGIC", now - 100_000L)
                )
            )
        }

        if (db.academyDao().resourceCount() == 0) {
            db.academyDao().insertResources(AcademySeedData.resources())
            db.academyDao().insertHostelMaps(AcademySeedData.hostelMaps(now))
        }
    }
}
