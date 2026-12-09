import type {
  AcademyResource,
  DeliveryRecord,
  EmergencyIncident,
  HostelSafetyMap,
  InventoryItem,
  ReliefHub,
  SupplyRequest
} from "../types/resq";

const now = Date.now();

export const DEMO_INCIDENTS: EmergencyIncident[] = [
  {
    id: "inc-1",
    title: "Budameru Canal Waterlogging (DEMO)",
    category: "Flood",
    severity: "CRITICAL",
    district: "Vijayawada North",
    latitude: 16.535,
    longitude: 80.642,
    affectedCount: 420,
    status: "ACTIVE_RESPONSE",
    reportedAt: now - 1_800_000,
    isDemo: true
  },
  {
    id: "inc-2",
    title: "Coastal Squall & Power Disruption (DEMO)",
    category: "Cyclone",
    severity: "HIGH",
    district: "Guntur East",
    latitude: 16.44,
    longitude: 80.615,
    affectedCount: 180,
    status: "MONITORING",
    reportedAt: now - 3_600_000,
    isDemo: true
  },
  {
    id: "inc-3",
    title: "Hostel Block B Transformer Smoke (DEMO)",
    category: "Fire",
    severity: "MODERATE",
    district: "Vaddeswaram",
    latitude: 16.442,
    longitude: 80.623,
    affectedCount: 65,
    status: "CONTAINED",
    reportedAt: now - 5_400_000,
    isDemo: true
  }
];

export const DEMO_HUBS: ReliefHub[] = [
  {
    id: "hub-food-1",
    name: "Central Food Distribution Hub (DEMO)",
    type: "FOOD_CENTER",
    typeLabel: "Main Food Distribution Center",
    latitude: 16.5062,
    longitude: 80.648,
    address: "Benz Circle Relief Yard, Vijayawada",
    availableSuppliesSummary: "Food packets, dry rations, baby nutrition",
    foodPackets: 1850,
    waterLiters: 4200,
    medicalKits: 95,
    capacityTotal: 500,
    capacityOccupied: 210,
    verified: true,
    lastUpdated: now - 600_000,
    isSavedOffline: true,
    isDemo: true
  },
  {
    id: "hub-water-1",
    name: "Krishna Bank Water Supply Point (DEMO)",
    type: "WATER_POINT",
    typeLabel: "Drinking Water Supply Point",
    latitude: 16.5125,
    longitude: 80.618,
    address: "Prakasam Barrage East Tanker Bay",
    availableSuppliesSummary: "Potable water tankers & purification tablets",
    foodPackets: 320,
    waterLiters: 14500,
    medicalKits: 40,
    capacityTotal: 300,
    capacityOccupied: 85,
    verified: true,
    lastUpdated: now - 900_000,
    isSavedOffline: true,
    isDemo: true
  },
  {
    id: "hub-med-1",
    name: "GGH Medical Emergency Center (DEMO)",
    type: "MEDICAL_CENTER",
    typeLabel: "Medical Emergency Center",
    latitude: 16.517,
    longitude: 80.6305,
    address: "Government General Hospital Trauma Wing",
    availableSuppliesSummary: "Trauma kits, ORS, oxygen cylinders, insulin",
    foodPackets: 250,
    waterLiters: 2800,
    medicalKits: 440,
    capacityTotal: 400,
    capacityOccupied: 265,
    verified: true,
    lastUpdated: now - 300_000,
    isSavedOffline: true,
    isDemo: true
  },
  {
    id: "hub-camp-1",
    name: "Indira Stadium Relief Camp (DEMO)",
    type: "RELIEF_CAMP",
    typeLabel: "Relief Camp",
    latitude: 16.5015,
    longitude: 80.6402,
    address: "MG Road Stadium Complex",
    availableSuppliesSummary: "Cots, blankets, hygiene kits, community kitchen",
    foodPackets: 920,
    waterLiters: 6000,
    medicalKits: 130,
    capacityTotal: 1200,
    capacityOccupied: 740,
    verified: true,
    lastUpdated: now - 1_200_000,
    isSavedOffline: true,
    isDemo: true
  },
  {
    id: "hub-gov-1",
    name: "NTR Collectorate Command Center (DEMO)",
    type: "GOVERNMENT_CENTER",
    typeLabel: "Government Emergency Center",
    latitude: 16.5091,
    longitude: 80.6366,
    address: "District Emergency Operations Center",
    availableSuppliesSummary: "Dispatch authority, satellite uplink, SDRF desk",
    foodPackets: 400,
    waterLiters: 3000,
    medicalKits: 180,
    capacityTotal: 250,
    capacityOccupied: 110,
    verified: true,
    lastUpdated: now - 450_000,
    isSavedOffline: true,
    isDemo: true
  },
  {
    id: "hub-shelter-1",
    name: "KL University Safe Shelter Block (DEMO)",
    type: "SAFE_SHELTER",
    typeLabel: "Safe Shelter",
    latitude: 16.4419,
    longitude: 80.6226,
    address: "Vaddeswaram Elevated Campus Block C",
    availableSuppliesSummary: "Elevated shelter, backup generator, first aid",
    foodPackets: 640,
    waterLiters: 5100,
    medicalKits: 85,
    capacityTotal: 900,
    capacityOccupied: 310,
    verified: true,
    lastUpdated: now - 1_500_000,
    isSavedOffline: true,
    isDemo: true
  },
  {
    id: "hub-rescue-1",
    name: "Mangalagiri Police, Fire & SDRF Rescue Hub (DEMO)",
    type: "RESCUE_COORDINATION",
    typeLabel: "Police, Fire & Rescue Hub",
    latitude: 16.4307,
    longitude: 80.568,
    address: "APSDRF & Fire Staging Grounds, NH-16",
    availableSuppliesSummary: "Inflatable boats, fire tenders, rope rescue, emergency triage",
    foodPackets: 510,
    waterLiters: 3800,
    medicalKits: 210,
    capacityTotal: 350,
    capacityOccupied: 140,
    verified: true,
    lastUpdated: now - 1_100_000,
    isSavedOffline: false,
    isDemo: true
  },
  {
    id: "hub-highground-1",
    name: "Gunadala Hill High-Ground Evac Zone (DEMO)",
    type: "HIGH_GROUND",
    typeLabel: "Safe High-Ground & Evac Zone",
    latitude: 16.5245,
    longitude: 80.664,
    address: "Gunadala Ridge Elevated Assembly Plateau (+38m elevation)",
    availableSuppliesSummary: "Flood-safe high-ground staging, solar lights, drinking water",
    foodPackets: 450,
    waterLiters: 4600,
    medicalKits: 75,
    capacityTotal: 1500,
    capacityOccupied: 190,
    verified: true,
    lastUpdated: now - 700_000,
    isSavedOffline: false,
    isDemo: true
  }
];

export const DEMO_INVENTORY: InventoryItem[] = [
  { id: "inv-1", hubId: "hub-food-1", hubName: "Central Food Distribution Hub (DEMO)", category: "FOOD_PACKETS", quantityAvailable: 1850, reorderThreshold: 300, updatedAt: now, isDemo: true },
  { id: "inv-2", hubId: "hub-water-1", hubName: "Krishna Bank Water Supply Point (DEMO)", category: "DRINKING_WATER", quantityAvailable: 14500, reorderThreshold: 2000, updatedAt: now, isDemo: true },
  { id: "inv-3", hubId: "hub-med-1", hubName: "GGH Medical Emergency Center (DEMO)", category: "MEDICAL_KITS", quantityAvailable: 440, reorderThreshold: 100, updatedAt: now, isDemo: true },
  { id: "inv-4", hubId: "hub-camp-1", hubName: "Indira Stadium Relief Camp (DEMO)", category: "BLANKETS", quantityAvailable: 520, reorderThreshold: 150, updatedAt: now, isDemo: true },
  { id: "inv-5", hubId: "hub-camp-1", hubName: "Indira Stadium Relief Camp (DEMO)", category: "HYGIENE_KITS", quantityAvailable: 95, reorderThreshold: 120, updatedAt: now, isDemo: true },
  { id: "inv-6", hubId: "hub-shelter-1", hubName: "KL University Safe Shelter Block (DEMO)", category: "EMERGENCY_ESSENTIALS", quantityAvailable: 210, reorderThreshold: 80, updatedAt: now, isDemo: true }
];

export const DEMO_REQUESTS: SupplyRequest[] = [
  {
    id: "req-demo-1",
    requesterName: "Ward 14 Volunteer Desk (DEMO)",
    targetHubId: "hub-camp-1",
    targetHubName: "Indira Stadium Relief Camp (DEMO)",
    category: "FOOD_PACKETS",
    quantityRequested: 150,
    urgency: "HIGH",
    notes: "Evening meal rations for displaced families (DEMO).",
    status: "AWAITING_ADMIN_APPROVAL",
    assignedAgentNote: "Supply Agent verified 1,850 packs at Central Food Hub. Logistics Agent matched 150 packs.",
    candidateRouteSummary: "Candidate Route: Benz Circle -> MG Road (2.1 km). Verify road flood clearance before dispatch.",
    approvedBy: null,
    createdAt: now - 900_000,
    isDemo: true
  }
];

export const DEMO_DELIVERIES: DeliveryRecord[] = [
  {
    id: "del-demo-1",
    requestId: "req-demo-0",
    fromHubName: "Krishna Bank Water Supply Point (DEMO)",
    toLocationName: "KL University Safe Shelter Block (DEMO)",
    category: "DRINKING_WATER",
    quantity: 1200,
    routeSummary: "NH-16 Prakasam Barrage Bypass (10.4 km)",
    routeSafetyDisclaimer: "UNVERIFIED REAL-TIME ROAD CONDITIONS — Confirm with local authorities before departure.",
    status: "EN_ROUTE",
    approvedByAdmin: "Dr. Meena Rao (DEMO)",
    updatedAt: now - 600_000,
    isDemo: true
  }
];

export const DEMO_ACADEMY: AcademyResource[] = [
  {
    id: "acad-hostel-1",
    category: "Hostel & College Safety",
    mediaType: "Safety Checklist",
    title: "Hostel & Campus Evacuation Checklist",
    description: "Stairs only, assembly point roll-call, and emergency number 112.",
    source: "NDMA Campus Safety Framework (Summary)",
    language: "en",
    durationOrSize: "4 min read • Offline",
    verificationDate: "2026-11-15",
    isDownloaded: true,
    content: "1. Never use elevators during fire, smoke, or earthquake alarms.\n2. Follow illuminated EXIT signs and verified floor evacuation maps.\n3. Move briskly to your hostel's designated open Assembly Point.\n4. Report missing occupants to the Warden or Dial 112 immediately."
  },
  {
    id: "acad-flood-te",
    category: "Flood Safety",
    mediaType: "Infographic",
    title: "వరద సమయంలో భద్రతా సూచనలు (Flood Safety - Telugu)",
    description: "వరద నీటిలో నడవకండి, ఎత్తైన ప్రదేశానికి వెళ్ళండి మరియు 112 కు కాల్ చేయండి.",
    source: "APSDMA Public Safety Reference",
    language: "te",
    durationOrSize: "3 min read • Offline",
    verificationDate: "2026-11-12",
    isDownloaded: true,
    content: "1. ప్రవహించే వరద నీటిలోకి ఎట్టి పరిస్థితుల్లోనూ వెళ్ళకండి.\n2. సురక్షితమైన ఎత్తైన ప్రదేశానికి లేదా సహాయ శిబిరానికి చేరుకోండి.\n3. విద్యుత్ మెయిన్ స్విచ్ ఆఫ్ చేయండి.\n4. అత్యవసర సహాయం కోసం 112 కు కాల్ చేయండి."
  },
  {
    id: "acad-fire-hi",
    category: "Fire Safety",
    mediaType: "Safety Checklist",
    title: "आग लगने पर सुरक्षा निर्देश (Fire Safety - Hindi)",
    description: "धुएं में झुककर चलें, लिफ्ट का उपयोग न करें और तुरंत 112 पर कॉल करें।",
    source: "NDMA Fire Safety Reference",
    language: "hi",
    durationOrSize: "3 min read • Offline",
    verificationDate: "2026-11-05",
    isDownloaded: true,
    content: "1. फायर अलार्म बजाएं और दूसरों को सचेत करें।\n2. धुएं से बचने के लिए जमीन के करीब झुककर बाहर निकलें।\n3. लिफ्ट का उपयोग कभी न करें, केवल सीढ़ियों का उपयोग करें।\n4. सुरक्षित बाहर आने के बाद 112 या 101 पर कॉल करें।"
  },
  {
    id: "acad-quake-1",
    category: "Earthquake Safety",
    mediaType: "Infographic",
    title: "Drop, Cover, and Hold On — Earthquake Protocol",
    description: "Immediate indoor & outdoor earthquake protection actions and aftershock readiness.",
    source: "NDMA Earthquake Preparedness",
    language: "en",
    durationOrSize: "3 min read • Offline",
    verificationDate: "2026-11-08",
    isDownloaded: true,
    content: "• DROP to your hands and knees.\n• COVER head and neck under a sturdy table away from glass.\n• HOLD ON until shaking stops.\n• Evacuate via stairs to an open area after shaking stops."
  },
  {
    id: "acad-firstaid-1",
    category: "First Aid Awareness",
    mediaType: "Video Brief",
    title: "Basic First Aid Awareness & Bleeding Control",
    description: "Scene safety, direct pressure on wounds, burn cooling, and calling 112/108.",
    source: "Indian Red Cross Reference",
    language: "en",
    durationOrSize: "5 min guide • Offline",
    verificationDate: "2026-11-01",
    isDownloaded: false,
    content: "• Ensure scene safety first.\n• Call 112 or 108 immediately for severe trauma or chest pain.\n• Apply firm direct pressure with a clean cloth for bleeding.\n• Cool minor burns with clean running water for 15-20 minutes."
  },
  {
    id: "acad-cyclone-1",
    category: "Cyclone Safety",
    mediaType: "Downloadable Guide",
    title: "Cyclone Preparedness & Eye-of-Storm Warning",
    description: "Securing reinforced shelter and avoiding premature exit during the calm cyclone eye.",
    source: "IMD / NDMA Cyclone Advisory",
    language: "en",
    durationOrSize: "4 min read • Offline",
    verificationDate: "2026-11-18",
    isDownloaded: true,
    content: "• Stay inside a reinforced structure away from windows.\n• Keep drinking water, torch, power bank, and medicines ready.\n• Wait for official all-clear bulletins before leaving shelter."
  }
];

export const DEMO_HOSTEL_MAPS: HostelSafetyMap[] = [
  {
    id: "hmap-demo-1",
    buildingName: "Hostel Block C — Demo Reference",
    floorLabel: "Ground & 1st Floor (DEMO)",
    emergencyExits: "East Stairwell Exit A (main gate), West Fire Escape Stair B (open lawn)",
    assemblyPoint: "Central Cricket Ground — North Flagpole (80m from Block C)",
    medicalRoomLocation: "Ground Floor Room G-04 beside Warden Office",
    fireEquipmentLocations: "ABC Fire Extinguishers near Stairwell A & B landings; Fire Hose Reel at Corridor Center",
    verifiedByAdmin: "Dr. Meena Rao (DEMO)",
    updatedAt: now,
    isDemo: true
  }
];
