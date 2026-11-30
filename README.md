# Local Job Connect (LJC)
### *KaamSetu • Community Employment Bridge*

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-brightgreen.svg)](https://developer.android.com)
[![UI Framework](https://img.shields.io/badge/UI-Jetpack%20Compose%20(Material%203)-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![Language](https://img.shields.io/badge/Language-Kotlin%202.0-7F52FF.svg)](https://kotlinlang.org)
[![Database](https://img.shields.io/badge/Storage-Room%20(SQLite)-00599C.svg)](https://developer.android.com/training/data-storage/room)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> **Tagline:** *Work • Dignity • Growth*  
> **తెలుగు:** *పని • గౌరవం • ప్రగతి*  
> **हिंदी:** *काम • सम्मान • तरक्की*

**Local Job Connect (LJC)** is an offline-capable, voice-first Android application designed specifically for India's informal labor ecosystem. It bridges the divide between daily-wage workers (masons, carpenters, plumbers, electricians, painters, agricultural hands) and local employers (homeowners, small businesses, contractors, farmers) with **zero commission fees**, **zero literacy barriers**, and **direct cellular calling**.

---

## 🌟 Key Value Highlights

- 🗣️ **Voice-First Interaction:** Built-in Speech-to-Text (`SpeechRecognizer`) and Text-to-Speech (`TextToSpeech`) across English, Telugu, and Hindi so semi-literate users can find and post work naturally.
- 📞 **Direct Cellular Connection:** Zero intermediate call centers or commission cuts. Workers and employers connect instantly via Android's native telephony dialer (`Intent.ACTION_DIAL`).
- ⚡ **Offline-First Resilience:** Fully functional in Tier-2/3 towns and rural villages with intermittent connectivity using a local Room SQLite database.
- 🔄 **Role-Switchable Architecture:** Switch seamlessly between **Worker mode** (searching & applying) and **Employer mode** (posting jobs & browsing verified artisans) from the top-right header with zero relogin friction.
- 📱 **Adaptive Form Factors:** Optimized for mobile phones (portrait) and Android Desktop / Tablet devices (1080p landscape multi-window freeform view).

---

## 📱 Live Physical Device Walkthrough

All screens below were captured during live end-to-end testing on a physical 5G Android smartphone (iQOO Z10x 5G / Vivo, Android 14):

| 1. Welcome & Onboarding | 2. Worker Discovery Dashboard |
| :---: | :---: |
| <img src="docs/images/live_01_onboarding_welcome.jpg" width="320"/> | <img src="docs/images/live_02_worker_dashboard_feed.jpg" width="320"/> |
| **Multilingual Onboarding:** Language chips (`English`, `हिंदी`, `తెలుగు`), dual role cards, voice-enabled credentials. | **Opportunity Feed:** Localized greeting, nearby counter, Voice Assistant banner, and structured job cards. |

| 3. Instant Employer Calling | 4. Activity & Application Tracker |
| :---: | :---: |
| <img src="docs/images/live_03_worker_dashboard_call_employer.jpg" width="320"/> | <img src="docs/images/live_04_activity_applications_tracker.jpg" width="320"/> |
| **One-Tap Telephony:** Tapping *"Accept job"* dynamically converts the action into a direct green `📞 Call employer` dialer. | **Status Tracking:** Decluttered layout with `✔ Applied` badge, exact application timestamp, and `🔊 Listen` audio playback. |

| 5. Filterable Job Search | 6. Employer Hub & Talent Directory |
| :---: | :---: |
| <img src="docs/images/live_05_find_local_jobs_search.jpg" width="320"/> | <img src="docs/images/live_06_employer_dashboard.jpg" width="320"/> |
| **Real-Time Search:** Search by trade, skill, or village with voice search, instant calling, and application triggers. | **Demand Management:** KPI counters (Active jobs, Responses, Nearby workers) and verified artisan talent directory. |

| 7. Voice-First Job Creation | 8. Employer Postings & Responses |
| :---: | :---: |
| <img src="docs/images/live_07_employer_post_job_voice.jpg" width="320"/> | <img src="docs/images/live_08_employer_activity_postings.jpg" width="320"/> |
| **Voice Dictation Banner:** Natural speech entity parsing with one-tap trade chips and microphone-assisted inputs. | **Response Tracking:** Segmented tabs (`My Posted Jobs` vs `Applicant Responses`), active badges, and `+ Post Similar`. |

---

## 🏗️ Codebase & Directory Structure

```text
local-jobs-portal/
├── app/
│   ├── src/main/
│   │   ├── java/
│   │   │   ├── JobDao.kt                                  # Room DAO for Job CRUD operations
│   │   │   └── com/example/localworkconnect/
│   │   │       ├── MainActivity.kt                        # Single-Activity host & navigation graph
│   │   │       ├── WorkerDashboardScreen.kt               # Worker feed, voice banner, job acceptance
│   │   │       ├── EmployerDashboardScreen.kt             # Employer metrics, post job CTA, talent directory
│   │   │       ├── FindJobsScreen.kt                      # Filterable job search engine with voice mic
│   │   │       ├── data/
│   │   │       │   ├── AppDatabase.kt                     # Room database configuration (SQLite v3/v4)
│   │   │       │   ├── Job.kt                             # Entity: Job postings & wage metadata
│   │   │       │   ├── JobApplication.kt                  # Entity: Worker-Job junction & status
│   │   │       │   ├── Worker.kt                          # Entity: Worker trade profiles & ratings
│   │   │       │   └── WorkerDao.kt                       # Room DAO for worker directory
│   │   │       ├── model/
│   │   │       │   ├── KaamSetuStrings.kt                 # CompositionLocal multilingual string provider
│   │   │       │   └── UserManager.kt                     # SharedPreferences session manager
│   │   │       └── ui/
│   │   │           ├── SplashScreen.kt                    # Brand emblem cold-start animation
│   │   │           ├── ProfileLoginScreen.kt              # Onboarding, role selection, phone editor
│   │   │           ├── ActivityScreen.kt                  # Worker applications & employer responses
│   │   │           ├── JobDetailsDialog.kt                # Full job breakdown modal with direct dialer
│   │   │           ├── KaamSetuNavigation.kt              # Bottom navigation bar & routing
│   │   │           └── LocalJobConnectLogo.kt             # Custom vector emblem & brand colors
│   │   └── res/
│   │       ├── drawable/                                  # Adaptive icons (foreground, background, logo)
│   │       └── values/                                    # Base strings and color tokens
│   └── build.gradle.kts                                   # Jetpack Compose & Room dependencies
│
├── docs/
│   └── images/                                            # High-res screenshots, live phone captures, icons
│
├── scripts/
│   ├── generate_pdf.js                                    # Headless Chromium publication PDF generator
│   └── package.json                                       # Node dependencies (marked)
│
├── LocalJobConnect.apk                                    # Pre-compiled standalone debug APK (direct install)
├── Local_Job_Connect_PRD_SRS_Architecture.pdf             # 21-page publication-grade engineering PDF
├── PROJECT_DOCUMENTATION.html                             # Web-ready standalone HTML documentation
├── PROJECT_DOCUMENTATION_PRD_SRS_ARCHITECTURE.md          # Comprehensive PRD, SRS & Architecture doc
└── README.md                                              # Project overview, structure & setup guide
```

---

## 🚀 How to Run the Project

### Method 1: Install the Pre-built APK (Fastest — 1 minute)
You can directly install the pre-compiled APK onto any physical Android phone or running emulator:

```powershell
# Using ADB:
adb install -r LocalJobConnect.apk
```
*Or simply transfer `LocalJobConnect.apk` directly to your phone via USB or WhatsApp and tap to install.*

---

### Method 2: Run via Android Studio

1. **Prerequisites:**
   - [Android Studio](https://developer.android.com/studio) (Hedgehog, Iguana, Koala, Ladybug or newer)
   - JDK 17, 21, or 25
   - Android SDK Platform API 34+

2. **Clone the Repository:**
   ```bash
   git clone https://github.com/SIVANAIK05/local-jobs-portal.git
   cd local-jobs-portal
   ```

3. **Open in Android Studio:**
   - Launch Android Studio -> **Open** -> Select `local-jobs-portal`.
   - Wait for Gradle to sync dependencies automatically.

4. **Launch on Device:**
   - Connect your Android phone with **USB Debugging enabled** (or select a Virtual Device in Device Manager).
   - Click the green **Run (▶)** button or press `Shift + F10`.

---

### Method 3: Build from Command Line (Gradle)

```powershell
# On Windows:
.\gradlew.bat assembleDebug

# On macOS / Linux:
./gradlew assembleDebug
```
The generated APK will be placed at:  
`app/build/outputs/apk/debug/app-debug.apk`

---

### Method 4: Run on Desktop 1080p Emulator View

To experience the app in **Android Desktop / Tablet multi-window view**:

1. In Android Studio, open **Device Manager** -> Click **`+` (Create Virtual Device)**.
2. Select **Desktop** -> choose **Large Desktop** (1920 × 1080, mdpi).
3. Select **API 34 (UpsideDownCake)** x86_64 system image and click **Finish**.
4. Click **Play (▶)** to boot the desktop emulator.
5. Run the app: the app will open in a resizable, floating desktop window with minimize, maximize, and taskbar integration!

---

## 📑 Comprehensive Documentation & PDF

For detailed engineering analysis, system architecture diagrams, and software requirements specifications:

- 📄 **21-Page Engineering PDF:** [`Local_Job_Connect_PRD_SRS_Architecture.pdf`](Local_Job_Connect_PRD_SRS_Architecture.pdf)
- 🌐 **Interactive Web Documentation:** [`PROJECT_DOCUMENTATION.html`](PROJECT_DOCUMENTATION.html)
- 📝 **Markdown Master Document:** [`PROJECT_DOCUMENTATION_PRD_SRS_ARCHITECTURE.md`](PROJECT_DOCUMENTATION_PRD_SRS_ARCHITECTURE.md)

---

## 🤝 Contributing & License

Contributions, issues, and feature requests are welcome!  
Licensed under the [MIT License](LICENSE).
