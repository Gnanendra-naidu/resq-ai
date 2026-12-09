export type UserRoleCode = "CITIZEN" | "VOLUNTEER" | "SUPPLIER" | "RELIEF_ADMIN" | "SUPER_ADMIN";

export interface AuthSession {
  userId: string;
  fullName: string;
  email: string;
  role: UserRoleCode;
  token: string;
  isDemoMode: boolean;
}

export type EmergencySeverity = "CRITICAL" | "HIGH" | "MODERATE" | "LOW";
export type EmergencyCategory = "Flood" | "Fire" | "Earthquake" | "Medical Emergency" | "Cyclone" | "Hostel Evacuation" | "Other";

export interface EmergencyIncident {
  id: string;
  title: string;
  category: EmergencyCategory;
  severity: EmergencySeverity;
  district: string;
  latitude: number;
  longitude: number;
  affectedCount: number;
  status: string;
  reportedAt: number;
  isDemo: boolean;
}

export type HubType =
  | "FOOD_CENTER"
  | "WATER_POINT"
  | "MEDICAL_CENTER"
  | "RELIEF_CAMP"
  | "GOVERNMENT_CENTER"
  | "SAFE_SHELTER"
  | "HIGH_GROUND"
  | "RESCUE_COORDINATION";

export interface ReliefHub {
  id: string;
  name: string;
  type: HubType;
  typeLabel: string;
  latitude: number;
  longitude: number;
  address: string;
  availableSuppliesSummary: string;
  foodPackets: number;
  waterLiters: number;
  medicalKits: number;
  capacityTotal: number;
  capacityOccupied: number;
  verified: boolean;
  lastUpdated: number;
  isSavedOffline: boolean;
  isDemo: boolean;
}

export type SupplyCategory =
  | "FOOD_PACKETS"
  | "DRINKING_WATER"
  | "MEDICAL_KITS"
  | "BLANKETS"
  | "CLOTHING"
  | "HYGIENE_KITS"
  | "EMERGENCY_ESSENTIALS";

export interface InventoryItem {
  id: string;
  hubId: string;
  hubName: string;
  category: SupplyCategory;
  quantityAvailable: number;
  reorderThreshold: number;
  updatedAt: number;
  isDemo: boolean;
}

export type RequestStatus = "AWAITING_ADMIN_APPROVAL" | "IN_TRANSIT" | "DELIVERED" | "REJECTED";

export interface SupplyRequest {
  id: string;
  requesterName: string;
  targetHubId: string;
  targetHubName: string;
  category: SupplyCategory;
  quantityRequested: number;
  urgency: EmergencySeverity;
  notes: string;
  status: RequestStatus;
  assignedAgentNote: string;
  candidateRouteSummary: string;
  approvedBy: string | null;
  createdAt: number;
  isDemo: boolean;
}

export interface DeliveryRecord {
  id: string;
  requestId: string;
  fromHubName: string;
  toLocationName: string;
  category: SupplyCategory;
  quantity: number;
  routeSummary: string;
  routeSafetyDisclaimer: string;
  status: "DISPATCHED" | "EN_ROUTE" | "DELIVERED";
  approvedByAdmin: string;
  updatedAt: number;
  isDemo: boolean;
}

export interface SosAlert {
  id: string;
  category: EmergencyCategory;
  message: string;
  latitude: number | null;
  longitude: number | null;
  accuracyMeters: number | null;
  status: "QUEUED — NOT YET DELIVERED" | "RELAYED VIA RESQ MESH" | "CONFIRMED DELIVERED";
  createdAt: number;
  confirmedAt: number | null;
}

export interface MeshMessage {
  messageId: string;
  senderLabel: string;
  payloadText: string;
  priority: EmergencySeverity;
  hopCount: number;
  maxHops: number;
  signatureHex: string;
  createdAt: number;
  status: "Queued Locally" | "Peer Acknowledged";
}

export interface SimMeshNode {
  id: number;
  label: string;
  xNorm: number;
  yNorm: number;
  role: "CITIZEN" | "RELAY" | "HUB";
  isOnline: boolean;
  hasReceivedPacket: boolean;
}

export type AssistantLanguage = "en" | "te" | "hi";

export interface AssistantMessage {
  id: string;
  isUser: boolean;
  text: string;
  language: AssistantLanguage;
  modeUsed: string;
  referenceNote?: string;
  timestamp: number;
}

export interface AcademyResource {
  id: string;
  category: string;
  mediaType: string;
  title: string;
  description: string;
  source: string;
  language: AssistantLanguage;
  durationOrSize: string;
  verificationDate: string;
  isDownloaded: boolean;
  content: string;
}

export interface HostelSafetyMap {
  id: string;
  buildingName: string;
  floorLabel: string;
  emergencyExits: string;
  assemblyPoint: string;
  medicalRoomLocation: string;
  fireEquipmentLocations: string;
  verifiedByAdmin: string;
  updatedAt: number;
  isDemo: boolean;
}

export interface AgentActivity {
  id: string;
  agentName: string;
  purpose: string;
  currentTask: string;
  status: string;
  resultSummary: string;
  modeLabel: string;
  requiresHumanApproval: boolean;
  timestamp: number;
}
