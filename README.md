# RESQ AI — Autonomous Emergency Response & Supply Chain Logistics Swarm

**Tagline:** Rescue. Respond. Reconnect.  
**Platform:** Web Application (React + TypeScript + Vite + Tailwind + MapLibre GL) + Native Android Project (Kotlin + Jetpack Compose) + TypeScript/Express/SQLite/Supabase Backend

> [!IMPORTANT]
> **Environment Inspection Note (Current Machine):**
> This workspace was created on a machine where **JDK 17**, **Gradle**, and the **Android SDK (`platforms;android-35`, `build-tools;35.0.0`, `platform-tools`)** are not yet installed. Therefore, the APK has **not** been compiled yet on this machine. Follow the exact installation & build steps below to compile and install the debug APK.
> The **Node.js + TypeScript + SQLite backend** is built and tested.

---

## 1. Project Structure

```
RESQ-AI/
  app/
    src/main/
      java/com/resqai/
        core/          # DI, LocationTracker, ConnectivityObserver, Permissions, Security (PBKDF2 + Keystore AES-GCM), GeoMath
        data/          # Room Database (14 entities), DataStore SessionPreferences, BLE/Wi-Fi Mesh Radio, Compass Sensors, Retrofit API, WorkManager SyncWorker
        domain/        # Domain models, RBAC roles, 7-Agent Coordinator, MeshProtocolEngine, 100-Node Simulator, OfflineSafetyEngine (EN/TE/HI)
        navigation/    # Typed routes & 5-tab Bottom Bar
        ui/            # Dark Navy + Electric Blue Material 3 Theme & Reusable Components
        features/      # Auth, Dashboard, Maps (MapLibre), Compass, Mesh, Assistant, Academy, Logistics, SOS, Admin/Profile/Settings
      res/             # Themes, Colors, Network Security Config, Adaptive Launcher Icons
      AndroidManifest.xml
    src/test/java/com/resqai/  # JUnit 4 unit tests
  backend/             # Node.js + Express + TypeScript + SQLite/Supabase REST API + automated tests
  supabase/            # PostgreSQL schema, indexes, RLS policies, and seed data (schema.sql)
  web/                 # React + TypeScript + Vite + Tailwind + MapLibre GL website application
  docs/                # Implementation plan & API reference
  gradle/              # libs.versions.toml & wrapper properties (Gradle 8.9)
  .env.example
```

---

## 2. Exact APK Build & Installation Instructions

### Prerequisites (Missing on current machine)
1. **Install Android Studio** (Ladybug or newer) **OR** install:
   - **JDK 17** (Eclipse Temurin 17) and set `JAVA_HOME`
   - **Android SDK** (`ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk`) with:
     - `platforms;android-35`
     - `build-tools;35.0.0`
     - `platform-tools`
2. **Generate or verify the Gradle Wrapper JAR** (one-time if opening from CLI without Android Studio):
   - Option A (Recommended): Open `RESQ-AI/` in **Android Studio** -> click **Sync Project with Gradle Files** -> **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
   - Option B (CLI with Gradle installed):
     ```powershell
     cd RESQ-AI
     gradle wrapper --gradle-version 8.9
     .\gradlew.bat testDebugUnitTest
     .\gradlew.bat assembleDebug
     ```

### Expected Debug APK Output Path
After `assembleDebug` succeeds:
```
RESQ-AI/app/build/outputs/apk/debug/app-debug.apk
```

### Install on Physical Android Phone (Android 8.0+ / API 26+, Target API 35)
1. Enable **Developer Options** -> **USB Debugging** on the Android phone.
2. Connect via USB and run:
   ```powershell
   adb devices
   adb install -r RESQ-AI\app\build\outputs\apk\debug\app-debug.apk
   ```

---

## 3. Web Application (Website Model) Run Instructions

1. Start the Backend (optional, for live auth/SQLite/Supabase sync):
   ```powershell
   cd RESQ-AI\backend
   npm.cmd start
   ```
2. Start the Website (`http://localhost:5173`):
   ```powershell
   cd RESQ-AI\web
   npm.cmd install
   npm.cmd run dev
   ```
   *(Or build static production files into `RESQ-AI/web/dist` with `npm.cmd run build`.)*

---

## 4. Backend & Supabase Setup Instructions

### Option 1: Backend Connected to Supabase PostgreSQL (Recommended)
1. In your **Supabase Dashboard -> SQL Editor**, run the contents of [supabase/schema.sql](supabase/schema.sql) to create all 16 tables, indexes, RLS policies, and demo relief centers.
2. Copy `.env.example` to `backend/.env` and set your Supabase Postgres URI (`Project Settings -> Database -> Connection string`):
   ```env
   DATABASE_URL=postgresql://postgres.<PROJECT_REF>:<PASSWORD>@aws-0-ap-south-1.pooler.supabase.com:6543/postgres
   SUPABASE_URL=https://<PROJECT_REF>.supabase.co
   SUPABASE_ANON_KEY=<YOUR_ANON_KEY>
   SUPABASE_SERVICE_ROLE_KEY=<YOUR_SERVICE_ROLE_KEY>
   ```
   *(If `DATABASE_URL` is left blank, the backend automatically uses local SQLite.)*
3. Run the backend:
   ```powershell
   cd RESQ-AI\backend
   npm.cmd install
   npm.cmd test
   npm.cmd start
   ```

### Option 2: Direct Android-to-Supabase Sync (No Backend Server Needed)
1. Run [supabase/schema.sql](supabase/schema.sql) in Supabase SQL Editor.
2. In the Android app, open **Profile -> Settings -> Direct Supabase Connection**, paste your **Supabase Project URL** (`https://xxx.supabase.co`) and **Public Anon Key**, and tap **Save & Test Supabase**.
   *(Only the public Anon Key with RLS is ever stored on the device — never embed `service_role` keys in Android.)*

- Default local URL for Android Emulator: `http://10.0.2.2:4000/api/`
- Default local URL for Physical Phone on same Wi-Fi: set your PC's LAN IP in **Profile -> Settings -> Backend Base URL** (note: cleartext HTTP is restricted by `network_security_config.xml` to `10.0.2.2`, `localhost`, `127.0.0.1`; use HTTPS for LAN/production).

---

## 4. Hardware & Permission Requirements
- **Minimum Android Version:** Android 8.0 (API 26); Target: Android 15 (API 35).
- **Permissions:** Fine/Coarse Location, Bluetooth Scan/Advertise/Connect (Android 12+), Nearby Wi-Fi Devices (Android 13+), Notifications (Android 13+), Record Audio (optional voice input).
- **Physical Hardware Needed For:**
  - Live GPS positioning (outdoor sky view or mock location)
  - Digital Compass (`TYPE_ROTATION_VECTOR` or `TYPE_ACCELEROMETER` + `TYPE_MAGNETIC_FIELD`)
  - Real BLE GATT / Wi-Fi Direct peer-to-peer RESQ MESH message exchange (2+ physical phones)
