# Humyn Operator — Android app

Native Kotlin + Jetpack Compose + Material 3. Targets minSdk 26, compileSdk 34.

## Stack

| Layer | Tech |
| --- | --- |
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation-Compose |
| Networking | Retrofit + OkHttp + kotlinx.serialization |
| Persistence | DataStore (Preferences) for auth token; Room cache to come |
| Build | AGP 8.7 + Gradle Kotlin DSL + Version catalog |
| DI | Manual constructor injection (Hilt later if it grows) |

## Open in Android Studio

1. Install **Android Studio Ladybug (2024.2.1)** or newer
2. `File → Open` → select `android-app/`
3. Wait for Gradle sync (first run downloads ~600 MB of SDK + Compose deps)
4. Pick the `app` configuration, an emulator or a connected device, hit Run

If Android Studio asks for a JDK, point it at the bundled JBR (JetBrains Runtime 17) — that's the default.

## Running against the backend

The default `API_BASE_URL` is `http://10.0.2.2:8000/` (which is how the Android emulator reaches the host machine's `localhost`).

So as long as the backend's `docker compose up` is running, the emulator can login against it.

If you're testing on a **physical device** on the same Wi-Fi:
1. Find your dev machine's LAN IP: `ipconfig getifaddr en0`
2. Either edit `app/build.gradle.kts` `API_BASE_URL` to `http://<your-LAN-IP>:8000/` and rebuild, OR
3. Once the AWS infra is up, change to `https://api.humynlabs.ai/` (release build does this automatically)

## What's built (V1)

- ✅ Black-canvas login screen, branded with the H/Y mark + Humyn orange button
- ✅ Login → POST `/auth/login` → JWT stored in DataStore → auto-attached to every subsequent call
- ✅ Home screen showing user name, active project, 4 action tiles (Mount, SD Tag, QR, EOD)
- ✅ Logout clears token + returns to login
- ⏳ Mount-camera flow (next)
- ⏳ SD-card tag flow (next)
- ⏳ Offline cache via Room (next)
- ⏳ QR scanning (ML Kit) and fingerprint capture (after hardware accessory lands)

## Project layout

```
android-app/
├── settings.gradle.kts        Kotlin DSL settings
├── build.gradle.kts           Root build (plugin aliases)
├── gradle.properties
├── gradle/libs.versions.toml  Version catalog
├── app/
│   ├── build.gradle.kts       App-level Gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/ai/humynlabs/operator/
│       │   ├── HumynApp.kt              Application + manual DI
│       │   ├── MainActivity.kt          Compose entry
│       │   ├── ui/
│       │   │   ├── AppNavigation.kt     NavHost (login | home)
│       │   │   ├── theme/               Color, Type, Theme
│       │   │   └── screens/
│       │   │       ├── LoginScreen.kt
│       │   │       ├── LoginViewModel.kt
│       │   │       └── HomeScreen.kt
│       │   └── data/
│       │       ├── api/                 ApiService, ApiModels, HttpClient
│       │       └── auth/                TokenStore, AuthRepository
│       └── res/
│           ├── values/                  strings, themes
│           └── xml/                     network_security_config, backup rules
└── README.md
```

## Branding

Colors locked from humynlabs.ai:
- **#FF6E42** — Humyn Orange (primary)
- **#0A0A0A** — Humyn Black
- **#FFFFFF** — White

Fonts: stand-in system Serif (italic) for the display heading and SansSerif for body. Swap to the real Fraunces + Rethink Sans via the Compose Google Fonts API in a follow-up — that just needs the Google Fonts cert array added to `res/values/`.

## Permissions

Declared in the manifest, not yet requested at runtime:
- INTERNET, ACCESS_NETWORK_STATE — for API calls
- CAMERA — for QR scanning (ML Kit)
- ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION — to stamp mount/SD-tag events with GPS

Runtime permission prompts will be added when the flows that need them ship.

## Build a debug APK from CLI

```bash
cd android-app
./gradlew assembleDebug
# APK at app/build/outputs/apk/debug/app-debug.apk
```

(`gradlew` wrapper script needs to be added in a follow-up — for now, open in Android Studio.)
