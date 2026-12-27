<div align="center">

# VoiceReplica AI (VoiceGuard)

**AI-Powered Real-Time Voice Integrity & Impersonation Protection**

![VoiceReplica AI — VoiceGuard Animated Banner](docs/images/voiceguard-banner.svg)

*Smart India Hackathon 2026 — Problem Statement 26104*

</div>

---

## App Screenshots

<div align="center">

| Splash Screen (Dark) | Splash Screen (Alliance) |
| :---: | :---: |
| <img src="docs/screenshots/splash-dark.jpg" width="260" alt="VoiceGuard Dark Splash Screen" /> | <img src="docs/screenshots/splash-alliance.jpg" width="260" alt="VoiceGuard Alliance Splash Screen" /> |
| **Protection Dashboard** | **Forensic Acoustic Analysis** |
| <img src="docs/screenshots/dashboard.jpg" width="260" alt="VoiceGuard Protection Dashboard" /> | <img src="docs/screenshots/acoustic-analysis.jpg" width="260" alt="Forensic Acoustic Analysis Verdict" /> |

</div>

---

## Overview

An Android application built with **Kotlin** and **Jetpack Compose** designed to detect AI voice cloning, caller impersonation, and multilingual social-engineering scams in real time. The Android project (`com.voiceguard`) is housed under [`android/`](android/).

---

## Features

- **Real-Time Call Screening & Monitoring (`telecom/`)**
  - Integrates with Android `CallScreeningService` (`ROLE_CALL_SCREENING`) and a `PHONE_STATE` `BroadcastReceiver` to detect incoming/active calls and surface high-priority full-screen protection notifications.
  - Resolves caller names via Android `ContactsContract` and checks local threat-intelligence reputation records in Room.
  - Includes a `RealCallManager` that captures live microphone audio amplitude/status via `AudioRecord` with haptic alerts and demo override controls (`AUTO`, `FORCE_SAFE`, `FORCE_ATTACK`).
- **Multi-Signal Risk Fusion Engine (`domain/risk/RiskFusionEngine.kt`)**
  - Combines voice synthesis risk (35%), caller reputation risk (20%), speaker mismatch risk (15%), conversation/social-engineering risk (20%), and historical risk (10%), rebalancing automatically when no enrolled voice profile is present.
  - Applies cross-signal amplifiers for *synthetic voice + financial urgency* and *claimed trusted identity + voice mismatch*.
  - Uses asymmetric exponential smoothing (fast escalation on threat spikes, smoother decay otherwise) and outputs risk tiers: `SAFE`, `CAUTION`, `SUSPICIOUS`, and `CRITICAL_IMPERSONATION`.
- **Indic Social-Engineering Classifier (`domain/nlu/IndicSocialEngineeringClassifier.kt`)**
  - Rule-based NLP/regex classifier supporting **English**, **Hindi**, and **Marathi** (Devanagari script detection).
  - Flags `CREDENTIAL_THEFT` (OTP, PIN, CVV, password), `FINANCIAL_FRAUD` (UPI, GPay, PhonePe, Paytm, transfers), `URGENCY_MANIPULATION`, and `AUTHORITY_IMPERSONATION` (CBI, police, RBI, cyber cell, arrest threats).
- **Attack Lab & Call Simulator (`simulator/`)**
  - Interactive simulation engine (`CallSimulatorEngine`) with pre-built scenarios (`DemoAttackScenarios`) including:
    1. Teammate Live Call — Normal Speech *(Safe, Marathi/English)*
    2. Teammate Live Call — AI Voice Clone & Bank KYC Scam *(Critical, Hindi)*
    3. Family Member Voice Clone ("Mom") *(Critical, Marathi)*
    4. Bank Officer KYC Impersonation *(Critical, Hindi)*
    5. Digital Arrest / CBI Extortion *(Critical, Hindi)*
    6. CEO / Executive Voice Clone *(Critical, English)*
    7. Genuine Colleague Call *(Safe, English)*
- **Forensics, History & Local Database (`data/local/`)**
  - Persists users, callers, protected contacts, call sessions, voice analyses, risk events, incidents, threat indicators, model predictions, and consent records using **Room** (`voiceguard_secure.db`).
  - Pre-populates initial demo data on first launch (protected family contacts, sample high-risk callers, and a sample historical incident).
  - Includes an in-app Room Database Inspector dialog and Privacy Center with one-tap local data purge.
- **Security & Reporting UI (`ui/screens/`)**
  - Splash, Login, Onboarding, Dashboard, Incoming Call HUD, Voice-CAPTCHA dialog, Explainability dialog, Attack Reconstruction timeline, Attack Lab, Protected Contacts, Call History, Incident Detail, Privacy Center, Enterprise & Banking API preview, Blockchain Explorer preview, and Cybercrime Dispatch (MHA I4C 1930 / Sanchar Saathi) workflow UI.

> **Prototype Note:** Several advanced modules—including simulated attack scenarios, blockchain ledger anchoring/Merkle root previews (`BlockchainExplorerDialog`), national LEA dispatch (`CybercrimeDispatchDialog`), and enterprise/banking API responses (`EnterpriseApiScreen`)—are implemented as client-side prototype/demo workflows rather than live backend or on-chain integrations.

---

## Directory Structure

```text
VoiceReplica-AI/
├── .gitignore
├── LICENSE
├── README.md
├── docs/
│   ├── images/
│   │   └── voiceguard-banner.svg
│   └── screenshots/
│       ├── acoustic-analysis.jpg
│       ├── dashboard.jpg
│       ├── splash-alliance.jpg
│       └── splash-dark.jpg
└── android/
    ├── build.gradle.kts
    ├── gradle.properties
    ├── gradlew
    ├── gradlew.bat
    ├── settings.gradle.kts
    ├── gradle/
    │   ├── libs.versions.toml
    │   └── wrapper/
    │       ├── gradle-wrapper.jar
    │       └── gradle-wrapper.properties
    └── app/
        ├── build.gradle.kts
        └── src/
            └── main/
                ├── AndroidManifest.xml
                ├── res/
                │   ├── drawable/
                │   │   ├── ic_aicte_logo.xml
                │   │   ├── ic_certin_logo.xml
                │   │   ├── ic_dot_logo.xml
                │   │   ├── ic_npci_logo.xml
                │   │   └── voiceguard_app_logo.jpg
                │   └── values/
                │       └── strings.xml
                └── java/
                    └── com/
                        └── voiceguard/
                            ├── MainActivity.kt
                            ├── VoiceGuardApplication.kt
                            ├── data/
                            │   ├── local/
                            │   │   ├── PreferencesManager.kt
                            │   │   ├── VoiceGuardDatabase.kt
                            │   │   ├── dao/
                            │   │   │   └── VoiceGuardDao.kt
                            │   │   └── entity/
                            │   │       └── Entities.kt
                            │   └── repository/
                            │       └── VoiceGuardRepository.kt
                            ├── domain/
                            │   ├── model/
                            │   │   └── DomainModels.kt
                            │   ├── nlu/
                            │   │   └── IndicSocialEngineeringClassifier.kt
                            │   └── risk/
                            │       └── RiskFusionEngine.kt
                            ├── simulator/
                            │   ├── CallSimulatorEngine.kt
                            │   └── DemoAttackScenarios.kt
                            ├── telecom/
                            │   ├── RealCallManager.kt
                            │   └── TelecomIntegration.kt
                            └── ui/
                                ├── components/
                                │   ├── DynamicRiskRing.kt
                                │   ├── RiskFactorBar.kt
                                │   └── ThreatTimelineView.kt
                                ├── navigation/
                                │   └── VoiceGuardNavigation.kt
                                ├── theme/
                                │   ├── Color.kt
                                │   └── Theme.kt
                                └── screens/
                                    ├── api/
                                    │   └── EnterpriseApiScreen.kt
                                    ├── attacklab/
                                    │   └── AttackLabScreen.kt
                                    ├── auth/
                                    │   └── LoginScreen.kt
                                    ├── call/
                                    │   ├── IncomingCallScreen.kt
                                    │   └── VoiceCaptchaDialog.kt
                                    ├── contacts/
                                    │   └── ProtectedContactsScreen.kt
                                    ├── dashboard/
                                    │   └── DashboardScreen.kt
                                    ├── database/
                                    │   └── RoomDatabaseInspectorDialog.kt
                                    ├── explain/
                                    │   └── ExplainabilityDialog.kt
                                    ├── history/
                                    │   └── CallHistoryScreen.kt
                                    ├── incidents/
                                    │   ├── BlockchainExplorerDialog.kt
                                    │   ├── CybercrimeDispatchDialog.kt
                                    │   └── IncidentDetailScreen.kt
                                    ├── onboarding/
                                    │   └── OnboardingScreen.kt
                                    ├── privacy/
                                    │   └── PrivacyCenterScreen.kt
                                    ├── reconstruction/
                                    │   └── AttackReconstructionScreen.kt
                                    └── splash/
                                        └── SplashScreen.kt
```

---

## Tech Stack

| Category | Technology |
| --- | --- |
| Language | Kotlin `2.0.21` (JVM 17) |
| UI Framework | Jetpack Compose (BOM `2024.09.00`), Material 3, Material Icons Extended |
| Navigation | Navigation Compose `2.8.3` |
| Persistence | Room `2.6.1` with KSP `2.0.21-1.0.28` |
| Async | Kotlin Coroutines Android `1.8.1` |
| Serialization | Gson `2.10.1` |
| Android Build | AGP `8.9.0`, Gradle `8.11.1`, `minSdk 26`, `targetSdk 35`, `compileSdk 35` |

---

## Getting Started

### Prerequisites

- **Android Studio** (Ladybug or newer recommended, supporting AGP `8.9.0`)
- **JDK 17**
- **Android SDK 35** (minimum device API level: **Android 8.0 / API 26**)

### Open & Run in Android Studio

1. Clone this repository:
   ```bash
   git clone https://github.com/pallavigodase9561-code/VoiceReplica-AI.git
   ```
2. Open the **`android/`** directory in Android Studio.
3. Let Gradle sync dependencies automatically.
4. Run the `app` configuration on an Android emulator or physical device (API 26+).

### Build from the Command Line

From the `android/` directory:

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

---

## Permissions & Privacy

The app declares the following Android permissions in [`AndroidManifest.xml`](android/app/src/main/AndroidManifest.xml):

- `RECORD_AUDIO` — Real-time on-device acoustic monitoring (raw audio is not recorded/uploaded).
- `READ_PHONE_STATE`, `READ_CALL_LOG`, `READ_CONTACTS` — Call state detection, caller identification, and contact lookup.
- `POST_NOTIFICATIONS`, `SYSTEM_ALERT_WINDOW`, `USE_FULL_SCREEN_INTENT`, `FOREGROUND_SERVICE`, `VIBRATE` — Live call alerts and warning HUD.
- `MODIFY_AUDIO_SETTINGS`, `INTERNET` — Audio routing and network capability.

Backup is disabled (`android:fullBackupContent="false"`), and users can wipe all local Room data from the **Privacy Center** screen.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
