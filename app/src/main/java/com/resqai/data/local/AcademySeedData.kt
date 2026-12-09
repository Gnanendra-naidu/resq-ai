package com.resqai.data.local

import com.resqai.data.local.entity.AcademyResourceEntity
import com.resqai.data.local.entity.HostelSafetyMapEntity
import com.resqai.domain.model.AcademyCategory
import com.resqai.domain.model.AssistantLanguage
import com.resqai.domain.model.ResourceMediaType

object AcademySeedData {
    fun resources(): List<AcademyResourceEntity> = listOf(
        AcademyResourceEntity(
            id = "acad-hostel-1",
            category = AcademyCategory.HOSTEL_COLLEGE.name,
            mediaType = ResourceMediaType.CHECKLIST.name,
            title = "Hostel & Campus Evacuation Checklist",
            description = "Step-by-step hostel evacuation protocol: stairs only, assembly point roll-call, and emergency number 112.",
            source = "NDMA Campus Safety Framework (Reference Summary)",
            languageCode = AssistantLanguage.ENGLISH.code,
            durationOrSize = "4 min read • Offline",
            verificationDate = "2026-11-15",
            isDownloaded = true,
            contentMarkdown = """
                1. Never use elevators during fire, smoke, or earthquake alarms.
                2. Follow illuminated EXIT signs and verified floor evacuation maps.
                3. Assist roommates with mobility needs if safe to do so.
                4. Move briskly to your hostel's designated open Assembly Point.
                5. Report missing occupants to the Warden or Dial 112 immediately.
            """.trimIndent()
        ),
        AcademyResourceEntity(
            id = "acad-flood-1",
            category = AcademyCategory.FLOOD.name,
            mediaType = ResourceMediaType.PDF_GUIDE.name,
            title = "Urban & Riverine Flood Survival Guide",
            description = "Actions before, during, and after rising floodwaters, electrical isolation, and safe drinking water.",
            source = "NDMA Flood Guidelines (Summary)",
            languageCode = AssistantLanguage.ENGLISH.code,
            durationOrSize = "6 min read • Offline",
            verificationDate = "2026-11-10",
            isDownloaded = true,
            contentMarkdown = """
                • Move immediately to higher ground or upper sturdy floors.
                • Never walk, swim, or drive through moving floodwater (15 cm can knock you down).
                • Switch off main electricity and gas valves before water enters if safe.
                • Boil or chlorinate water before drinking; avoid downed power lines.
                • Call 112 or State Disaster Helpline if trapped.
            """.trimIndent()
        ),
        AcademyResourceEntity(
            id = "acad-flood-te",
            category = AcademyCategory.FLOOD.name,
            mediaType = ResourceMediaType.INFOGRAPHIC.name,
            title = "వరద సమయంలో భద్రతా సూచనలు (Flood Safety - Telugu)",
            description = "వరద నీటిలో నడవకండి, ఎత్తైన ప్రదేశానికి వెళ్ళండి మరియు అత్యవసర నంబర్ 112 కు కాల్ చేయండి.",
            source = "APSDMA Public Safety Reference (Summary)",
            languageCode = AssistantLanguage.TELUGU.code,
            durationOrSize = "3 min read • Offline",
            verificationDate = "2026-11-12",
            isDownloaded = true,
            contentMarkdown = """
                1. ప్రవహించే వరద నీటిలోకి ఎట్టి పరిస్థితుల్లోనూ వెళ్ళకండి.
                2. సురక్షితమైన ఎత్తైన ప్రదేశానికి లేదా సహాయ శిబిరానికి చేరుకోండి.
                3. విద్యుత్ మెయిన్ స్విచ్ ఆఫ్ చేయండి మరియు పడిపోయిన వైర్లకు దూరంగా ఉండండి.
                4. అత్యవసర సహాయం కోసం 112 కు కాల్ చేయండి.
            """.trimIndent()
        ),
        AcademyResourceEntity(
            id = "acad-quake-1",
            category = AcademyCategory.EARTHQUAKE.name,
            mediaType = ResourceMediaType.INFOGRAPHIC.name,
            title = "Drop, Cover, and Hold On — Earthquake Protocol",
            description = "Immediate indoor & outdoor earthquake protection actions and aftershock readiness.",
            source = "NDMA Earthquake Preparedness",
            languageCode = AssistantLanguage.ENGLISH.code,
            durationOrSize = "3 min read • Offline",
            verificationDate = "2026-11-08",
            isDownloaded = true,
            contentMarkdown = """
                • DROP to your hands and knees.
                • COVER your head and neck under a sturdy table or against an interior load-bearing wall away from windows.
                • HOLD ON until shaking stops completely.
                • Once shaking stops, evacuate via stairs to an open area away from buildings and power poles.
                • Expect aftershocks; do not re-enter damaged structures.
            """.trimIndent()
        ),
        AcademyResourceEntity(
            id = "acad-fire-hi",
            category = AcademyCategory.FIRE.name,
            mediaType = ResourceMediaType.CHECKLIST.name,
            title = "आग लगने पर सुरक्षा निर्देश (Fire Safety - Hindi)",
            description = "धुएं में झुककर चलें, लिफ्ट का उपयोग न करें और तुरंत 112 या 101 पर कॉल करें।",
            source = "NDMA Fire Safety Reference",
            languageCode = AssistantLanguage.HINDI.code,
            durationOrSize = "3 min read • Offline",
            verificationDate = "2026-11-05",
            isDownloaded = true,
            contentMarkdown = """
                1. फायर अलार्म बजाएं और दूसरों को सचेत करें।
                2. धुएं से बचने के लिए जमीन के करीब झुककर बाहर निकलें।
                3. लिफ्ट का उपयोग कभी न करें, केवल सीढ़ियों का उपयोग करें।
                4. सुरक्षित बाहर आने के बाद 112 या 101 पर कॉल करें।
            """.trimIndent()
        ),
        AcademyResourceEntity(
            id = "acad-firstaid-1",
            category = AcademyCategory.FIRST_AID.name,
            mediaType = ResourceMediaType.VIDEO_BRIEF.name,
            title = "Basic First Aid Awareness & Bleeding Control",
            description = "Conservative first-aid awareness: scene safety, direct pressure on wounds, burn cooling, and calling 112/108.",
            source = "Indian Red Cross First Aid Reference",
            languageCode = AssistantLanguage.ENGLISH.code,
            durationOrSize = "5 min guide • Offline",
            verificationDate = "2026-11-01",
            isDownloaded = false,
            contentMarkdown = """
                • Ensure the scene is safe before approaching an injured person.
                • Call 112 or 108 (Ambulance) immediately for serious injuries, chest pain, or unconsciousness.
                • For external bleeding: apply firm, steady direct pressure using a clean cloth.
                • For minor thermal burns: cool with clean running water for 15–20 minutes; do not apply ice or toothpaste.
                • Do not move a person with suspected neck or spine injury unless in immediate danger.
            """.trimIndent()
        ),
        AcademyResourceEntity(
            id = "acad-cyclone-1",
            category = AcademyCategory.CYCLONE.name,
            mediaType = ResourceMediaType.PDF_GUIDE.name,
            title = "Cyclone Preparedness & Eye-of-Storm Warning",
            description = "Securing shelter, emergency go-bag items, and avoiding premature exit during calm cyclone eye.",
            source = "IMD / NDMA Cyclone Advisory",
            languageCode = AssistantLanguage.ENGLISH.code,
            durationOrSize = "4 min read • Offline",
            verificationDate = "2026-11-18",
            isDownloaded = true,
            contentMarkdown = """
                • Keep a go-bag: drinking water, dry food, torch, power bank, essential medicines, ID copies.
                • Stay inside a reinforced safe shelter away from glass windows.
                • Beware the calm 'eye' of the cyclone — strong winds will resume from the opposite direction.
                • Wait for official all-clear bulletins before leaving shelter.
            """.trimIndent()
        )
    )

    fun hostelMaps(nowMs: Long): List<HostelSafetyMapEntity> = listOf(
        HostelSafetyMapEntity(
            id = "hmap-demo-1",
            buildingName = "Hostel Block C — Demo Reference",
            floorLabel = "Ground & 1st Floor (DEMO)",
            emergencyExits = "East Stairwell Exit A (main gate), West Fire Escape Stair B (open lawn)",
            assemblyPoint = "Central Cricket Ground — North Flagpole (80m from Block C)",
            medicalRoomLocation = "Ground Floor Room G-04 beside Warden Office",
            fireEquipmentLocations = "ABC Fire Extinguishers near Stairwell A & B landings; Fire Hose Reel at Corridor Center",
            verifiedByAdmin = "Dr. Meena Rao (DEMO)",
            updatedAtEpochMs = nowMs,
            isDemo = true
        )
    )
}
