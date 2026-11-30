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

## 🏗️ Full-Stack Project Structure (Frontend & Backend)

The project is structured into dedicated **Frontend** and **Backend** directories:

```text
local-jobs-portal/
├── backend/                                               # Backend Services & Cloud Data Layer
│   ├── database/
│   │   ├── schema.sql                                     # Relational SQL schema (jobs, workers, applications)
│   │   └── seed_data.json                                 # Initial verified seed data for jobs & artisans
│   ├── server.js                                          # Node.js & Express REST API server
│   ├── package.json                                       # Server dependencies (express, cors)
│   └── README.md                                          # Backend architecture & REST API documentation
│
├── frontend/                                              # Frontend Presentation Layer
│   ├── web/                                               # Responsive Web Portal (Desktop / Kiosk / Tablet)
│   │   ├── index.html                                     # Web portal entry point with live job cards
│   │   ├── style.css                                      # Material 3 styling (Forest Green & Gold palette)
│   │   └── app.js                                         # REST API sync & local offline fallback
│   └── README.md                                          # Frontend architecture & UI guidelines
│
├── app/                                                   # Android Native Client (Jetpack Compose)
│   ├── src/main/
│   │   ├── java/com/example/localworkconnect/
│   │   │   ├── MainActivity.kt                            # Single-Activity host & navigation controller
│   │   │   ├── WorkerDashboardScreen.kt                   # Worker feed, voice banner, job acceptance
│   │   │   ├── EmployerDashboardScreen.kt                 # Employer metrics, post job CTA, talent directory
│   │   │   ├── FindJobsScreen.kt                          # Filterable job search engine with voice mic
│   │   │   ├── PostJobScreen.kt                           # Voice-assisted job posting form
│   │   │   ├── data/                                      # Local Backend / Persistence Layer
│   │   │   │   ├── AppDatabase.kt                         # Room database configuration (SQLite v3/v4)
│   │   │   │   ├── Job.kt                                 # Entity: Job postings & wage metadata
│   │   │   │   ├── JobApplication.kt                      # Entity: Worker-Job junction & status
│   │   │   │   ├── Worker.kt                              # Entity: Worker trade profiles & ratings
│   │   │   │   ├── JobDao.kt                              # Room DAO for Job CRUD operations
│   │   │   │   ├── workerDao.kt                           # Room DAO for worker directory
│   │   │   │   └── UserManager.kt                         # SharedPreferences session manager
│   │   │   ├── model/
│   │   │   │   ├── AppLanguage.kt                         # Language enum (English, Telugu, Hindi)
│   │   │   │   └── KaamSetuStrings.kt                     # CompositionLocal multilingual string provider
│   │   │   └── ui/                                        # Mobile Presentation Layer
│   │   │       ├── SplashScreen.kt                        # Brand emblem cold-start animation
│   │   │       ├── ProfileLoginScreen.kt                  # Onboarding, role selection, phone editor
│   │   │       ├── ActivityScreen.kt                      # Worker applications & employer responses
│   │   │       ├── JobDetailsDialog.kt                    # Full job breakdown modal with direct dialer
│   │   │       ├── JobUiUtils.kt                          # Wage standardization & industry badge formatters
│   │   │       ├── KaamSetuNavigation.kt                  # Bottom navigation bar & routing
│   │   │       ├── LocalJobConnectLogo.kt                 # Custom vector emblem & brand colors
│   │   │       ├── VoiceBanner.kt                         # Hands-free voice discovery component
│   │   │       └── theme/                                 # Color, Theme, and Type tokens
│   │   └── res/                                           # Adaptive icons and string resources
│   └── build.gradle.kts                                   # Jetpack Compose & Room dependencies
│
├── docs/                                                  # Architecture diagrams & live phone captures
│   └── images/                                            # All 8 live physical phone captures & brand assets
│
├── scripts/                                               # Automation & documentation generator tools
│   ├── generate_pdf.js                                    # Publication-grade PDF generator (21 pages)
│   └── package.json                                       # Dependencies for PDF tool
│
├── LocalJobConnect.apk                                    # Pre-compiled standalone debug APK (direct install)
├── Local_Job_Connect_PRD_SRS_Architecture.pdf             # 21-page publication-grade engineering PDF
├── PROJECT_DOCUMENTATION.html                             # Web-ready standalone HTML documentation
├── PROJECT_DOCUMENTATION_PRD_SRS_ARCHITECTURE.md          # Comprehensive PRD, SRS & Architecture doc
└── README.md                                              # Master project overview & setup guide
```

---

## 🚀 How to Run the Project

### 1. Run the Backend REST API Server
To start the cloud synchronization backend server:
```bash
cd backend
npm install
npm start
```
- Server URL: **`http://localhost:5000`**
- Health Check: `http://localhost:5000/api/health`
- Jobs Endpoint: `http://localhost:5000/api/jobs`

---

### 2. Run the Frontend Web Portal
Open [`frontend/web/index.html`](frontend/web/index.html) in any browser, or serve via:
```bash
# Using Node:
npx serve frontend/web

# Or using Python:
python -m http.server 3000 --directory frontend/web
```
The web portal connects to `http://localhost:5000/api/jobs` automatically, and falls back to embedded seed data if the backend is offline.

---

### 3. Run the Android Native Mobile App

#### Option A: Install Pre-built APK (Fastest — 1 minute)
```powershell
adb install -r LocalJobConnect.apk
```
*Or transfer `LocalJobConnect.apk` directly to your phone via USB or WhatsApp.*

#### Option B: Run via Android Studio
1. Open Android Studio -> **Open** -> Select `local-jobs-portal`.
2. Wait for Gradle sync to complete.
3. Connect your Android phone with **USB Debugging** enabled (or start an Emulator).
4. Click the green **Run (▶)** button or press `Shift + F10`.

#### Option C: Run in Desktop 1080p Emulator View
1. In Android Studio, open **Device Manager** -> Click **`+` (Create Virtual Device)**.
2. Select **Desktop** -> choose **Large Desktop** (1920 × 1080, mdpi).
3. Select **API 34 (UpsideDownCake)** x86_64 system image and click **Finish**.
4. Click **Play (▶)** and launch the app in desktop multi-window mode!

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
