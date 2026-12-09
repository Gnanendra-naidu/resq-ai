# RESQ AI — Phase 1 Inspection & Implementation Plan

## 1. Environment & Toolchain Inspection Results

Workspace inspected: `C:\Users\AKULA VISHNUVARDHAN\.antigravity-ide` (existing `vishnu-royal` web project left untouched; native Android + backend created in `RESQ-AI/`).

| Component | Status | Finding | Action Required to Build APK |
|---|---|---|---|
| Java / JDK | Missing | No `java` on PATH or standard install dirs | Install **JDK 17** (Eclipse Temurin / Android Studio JBR) and set `JAVA_HOME` |
| Android SDK | Missing | `ANDROID_HOME` / `ANDROID_SDK_ROOT` unset; no SDK in `%LOCALAPPDATA%\Android\Sdk` | Install **Android Studio** (Ladybug or newer) or **Android Command-Line Tools** |
| Android Build Tools & Platform | Missing | No `platforms/android-35` or `build-tools/35.0.0` | Install via SDK Manager: `platforms;android-35`, `build-tools;35.0.0`, `platform-tools` |
| Gradle | Missing globally | No `gradle` binary on PATH | Gradle Wrapper (`gradle/wrapper/gradle-wrapper.properties`) configured for Gradle 8.9 |
| Kotlin | Managed by Gradle | Resolved via `org.jetbrains.kotlin.android` 2.0.21 | Automatic once JDK + Gradle run |
| Node.js / npm | Installed | Node `v26.13.1`, npm `11.20.0` (`npm.cmd`) | Ready for backend build and tests |

## 2. Architecture & Module Plan

Clean MVVM + Clean Architecture inside `RESQ-AI/app/src/main/java/com/resqai/`:
- `core/` — Theme (Dark Navy + Electric Blue), Security (PBKDF2 password hashing, AES-GCM local storage helper), Permissions manager, Location/Connectivity helpers, DI `AppContainer`, Date/Geo math utilities
- `domain/` — Immutable domain models, Role RBAC permissions, Multi-Agent contracts & coordinator, Mesh protocol & 100-node simulation engine, Offline safety knowledge rules
- `data/` — Room Database (`ResqDatabase`, 14 entities + DAOs), DataStore session/preferences, Offline knowledge seed data, Retrofit API client + DTOs, WorkManager `SyncWorker`, Repositories
- `navigation/` — Typed routes, 5-tab Bottom Bar (`Home`, `Maps`, `RESQ ASSIST`, `RESQ MESH`, `Profile`) + secondary routes (`Compass`, `Academy`, `Logistics`, `SOS`, `Admin`, `Settings`)
- `ui/` — Reusable Compose components (`ResqCard`, `StatusBadge`, `DemoBanner`, `PermissionRationaleCard`, `EmergencyQuickBar`)
- `features/` —
  - `auth/` (Splash, Onboarding, Permissions Intro, Login/Demo Login, Registration)
  - `dashboard/` (Command Dashboard, Weather, Supply Summary, Multi-Agent Swarm Monitor)
  - `maps/` (MapLibre Native interactive map, Emergency Hubs, Offline region download/cache demo, Route warning banners)
  - `compass/` (SensorManager RotationVector / Accel+Mag compass, calibration state, interference warning, GPS bearing to selected hub)
  - `mesh/` (Tab A: Real Android BLE GATT + Wi-Fi Direct P2P device discovery & store-and-forward; Tab B: Clearly labelled 100-node hackathon mesh simulator)
  - `assistant/` (RESQ ASSIST: Online backend mode + Offline keyword/category rule-based safety engine in EN/TE/HI, Voice input & TTS output, India 112 priority banner)
  - `academy/` (Disaster categories, localized guides, checklists, Hostel Safety Admin map/exit manager)
  - `logistics/` (Supplier/inventory, citizen relief requests, 8-step AI-assisted + Admin-approved dispatch workflow)
  - `sos/` (SOS confirmation dialog, categories, offline `QUEUED — NOT YET DELIVERED` persistence, MESH relay fallback)
  - `admin/` (Admin approvals, Role-protected controls, Hostel safety floor/exit editor, Settings, Profile)

## 3. Android Permissions Matrix

| Permission | API Level | Purpose | Fallback if Denied |
|---|---|---|---|
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | All | Current GPS coordinates, bearing to hubs, SOS coordinates | Manual hub selection; GPS unavailable badge on Compass/Maps |
| `BLUETOOTH_SCAN`, `BLUETOOTH_ADVERTISE`, `BLUETOOTH_CONNECT` | API 31+ | RESQ MESH real BLE peer discovery & GATT message exchange | 100-node simulator remains usable; real BLE shows permission prompt |
| `BLUETOOTH`, `BLUETOOTH_ADMIN` | API <= 30 | Legacy BLE scan/advertise | Same as above |
| `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`, `NEARBY_WIFI_DEVICES` | API 33+ / All | Wi-Fi Direct peer discovery (`WifiP2pManager`) | Graceful fallback to BLE or offline queue |
| `POST_NOTIFICATIONS` | API 33+ | Emergency alerts, SOS queue sync status, delivery updates | In-app banner alerts still function |
| `RECORD_AUDIO` | All | Optional voice input in RESQ ASSIST | Text input works fully without microphone |
| `INTERNET`, `ACCESS_NETWORK_STATE` | All | Backend sync, weather, online AI assistant, permitted map styles | Full offline-first Room/DataStore/Cache mode |

## 4. Hardware-Dependent Features
- **Digital Compass**: Requires `TYPE_ROTATION_VECTOR` or `TYPE_ACCELEROMETER` + `TYPE_MAGNETIC_FIELD`. Emulators/devices without magnetometer show explicit "Compass sensor unavailable" fallback.
- **RESQ MESH Real P2P**: Requires two physical Android devices with BLE 5.0 / Wi-Fi Direct radios in proximity. Emulators lack real BLE radio peer exchange; 100-node simulation runs deterministically in software.
- **GPS Accuracy**: Physical outdoor GPS fix required for real coordinates; indoor/emulator uses last known or mock provider.

## 5. External APIs & Credentials
- **Backend REST API** (`RESQ-AI/backend`): Node.js + Express + TypeScript + SQLite.
- **AI Assistant & Agent Intelligence**: Configured via backend env var (`GEMINI_API_KEY` or `OPENAI_API_KEY`). When unconfigured, backend and Android app cleanly report `LOCAL DEMO LOGIC` and never fabricate live LLM connectivity.
- **Weather API**: Optional `OPENWEATHER_API_KEY` on backend; otherwise returns clearly labelled `DEMO` weather telemetry.
- **MapLibre Tiles**: Uses MapLibre Native SDK with compliant OpenFreeMap / Demotiles style URL or offline local MBTiles/OfflineManager region cache; never scrapes or violates tile provider terms.

## 6. Phased Implementation Strategy
1. Gradle + Android project skeleton + Theme + Security + DI
2. Domain models + Room Database (14 entities) + DataStore + Repositories + SyncWorker
3. Auth, Splash, Onboarding, Navigation, Command Dashboard & Multi-Agent Swarm
4. RESQ Maps (MapLibre) + RESQ Compass (Sensors) + RESQ MESH (BLE/Wi-Fi Direct + 100-node sim)
5. RESQ ASSIST (Online/Offline EN/TE/HI) + RESQ ACADEMY + RESQ LOGISTICS + RESQ SOS + Profile/Admin/Settings
6. Node.js/TypeScript/SQLite Backend + API validation + Automated backend tests
7. Android unit tests + Documentation + Build verification
