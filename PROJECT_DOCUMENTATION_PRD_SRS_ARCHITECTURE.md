# Local Job Connect (LJC)
## Comprehensive Engineering Documentation: PRD, SRS & System Architecture

> **Project Name:** Local Job Connect (LJC)  
> **Initiative Sub-branding:** KaamSetu • Community Employment Bridge  
> **Tagline:** Work • Dignity • Growth (పని • గౌరవం • ప్రగతి / काम • सम्मान • तरक्की)  
> **Platform:** Android Native (API 24+ / Android 7.0 to Android 15/16)  
> **UI Framework:** Jetpack Compose (Material 3)  
> **Architecture:** Single-Activity, Unidirectional Data Flow (UDF), Layered Domain-Data Architecture  
> **Status:** Production-Ready MVP  

---

# Table of Contents
1. [Executive Summary](#1-executive-summary)
2. [PART 1: Product Requirements Document (PRD)](#part-1-product-requirements-document-prd)
   - [1.1 Problem Statement & Market Opportunity](#11-problem-statement--market-opportunity)
   - [1.2 Target Audience & User Personas](#12-target-audience--user-personas)
   - [1.3 Core Product Principles & Market Innovations](#13-core-product-principles--market-innovations)
   - [1.4 User Journeys & End-to-End Workflows](#14-user-journeys--end-to-end-workflows)
   - [1.5 Feature Matrix & Scope](#15-feature-matrix--scope)
   - [1.6 Visual Interface Walkthrough & Live Screen Captures](#16-visual-interface-walkthrough--live-screen-captures)
3. [PART 2: Software Requirements Specification (SRS)](#part-2-software-requirements-specification-srs)
   - [2.1 Overall Description & System Context](#21-overall-description--system-context)
   - [2.2 Functional Requirements (FR-01 through FR-08)](#22-functional-requirements)
   - [2.3 Non-Functional Requirements (NFR-01 through NFR-06)](#23-non-functional-requirements)
   - [2.4 External Interface Specifications](#24-external-interface-specifications)
4. [PART 3: System Architecture & Technical Design](#part-3-system-architecture--technical-design)
   - [3.1 High-Level Architecture Diagram](#31-high-level-architecture-diagram)
   - [3.2 Presentation Layer & Component Hierarchy](#32-presentation-layer--component-hierarchy)
   - [3.3 Data Layer & Room Database Schema](#33-data-layer--room-database-schema)
   - [3.4 Multilingual & Voice Assistant Pipeline](#34-multilingual--voice-assistant-pipeline)
   - [3.5 Sequence Diagrams](#35-sequence-diagrams)
5. [PART 4: Quality Assurance, Security & Deployment](#part-4-quality-assurance-security--deployment)
   - [4.1 Test Cases & Acceptance Matrix](#41-test-cases--acceptance-matrix)
   - [4.2 Build, Release & Packaging](#42-build-release--packaging)

---

# 1. Executive Summary

**Local Job Connect (LJC)** is an offline-capable, voice-first Android application architected for the grassroots informal employment sector in India. It empowers daily-wage laborers, skilled artisans (masons, plumbers, electricians, carpenters, painters, drivers), and local employers (contractors, homeowners, small business owners, farmers) to discover, post, negotiate, and fulfill work opportunities with zero platform commissions, zero literacy hurdles, and direct cellular connectivity.

---

# PART 1: Product Requirements Document (PRD)

## 1.1 Problem Statement & Market Opportunity

India's informal workforce encompasses over 450 million workers, representing approximately 90% of the nation's total working population. Despite high smartphone penetration, existing digital recruitment platforms (such as LinkedIn, Indeed, and Naukri) remain inaccessible to this demographic due to:

1. **Textual & Language Barriers:** High reliance on complex English text navigation. A significant portion of local trade workers are semi-literate or communicate exclusively in regional languages (Telugu, Hindi).
2. **Forced Onboarding Friction:** Mainstream platforms enforce extensive resume submission, email verification, and KYC gates before allowing users to browse jobs, resulting in up to 45% abandonment on first launch.
3. **Hidden Contacts & Predatory Intermediaries:** Traditional contractor networks (the "Thekedar" system) and digital brokerages charge aggressive brokerage cuts (15%–30%) or lock employer contact numbers behind paid subscriptions.

### Solution Overview
Local Job Connect solves these issues by:
* Providing a **Voice-First** interface (Speech-to-Text and Text-to-Speech) supporting **Telugu, Hindi, and English**.
* Offering a **Guest Discovery Mode** allowing workers to inspect local jobs and wages before registering.
* Displaying **Direct Employer & Worker Phone Numbers** prominently on cards with one-tap native cellular dialing (`Intent.ACTION_DIAL`).
* Implementing an **AI/NLP Voice Job Poster** that converts spoken language into structured job postings in seconds.

---

## 1.2 Target Audience & User Personas

### Persona A: Worker (Supply Side)
* **Name:** Ramesh Babu (42 years old)
* **Occupation:** Daily-wage Plumber & Pipe Fitter
* **Location:** Rural Andhra Pradesh (Near Mangalagiri)
* **Language:** Native Telugu speaker; cannot read English fluently.
* **Tech Literacy:** Uses WhatsApp voice notes, YouTube, and phone dialer.
* **Pain Points:** Spends 2 hours every morning at the local labor crossroad ("Adda") hoping for work; loses 20% wage to local brokers.
* **App Needs:** Wants to open an app, hear what plumbing jobs are available nearby, see the exact wage (`₹650/day`), and tap to call the employer directly.

### Persona B: Employer (Demand Side)
* **Name:** Suresh Verma (38 years old)
* **Occupation:** Independent Construction Contractor & Homeowner
* **Location:** Guntur / Vijayawada suburbs
* **Language:** Hindi & English bilingual.
* **Tech Literacy:** Moderate to High.
* **Pain Points:** Urgent requirement for 3 masons and 1 electrician for a site starting tomorrow morning; calling contacts manually is slow and unreliable.
* **App Needs:** Wants to dictate the job requirements via voice mic in 15 seconds, have it posted immediately, and track calls from verified nearby workers.

---

## 1.3 Core Product Principles & Market Innovations

1. **Voice as a Primary Modality, Not an Afterthought:**
   Voice is integrated at every touchpoint: search queries, form inputs (name, phone, job details), and speech readouts (`Listen` button) for users who struggle to read screen text.
2. **Zero Hidden Information:**
   Every job posting explicitly details the **Daily Wage (₹ / day)**, **Trade Category**, **Location in km**, and **Employer Contact Number**.
3. **Frictionless Funnel (Low Cognitive Load):**
   No passwords, OTP delays, or email requirements. 1-tap onboarding with immediate persistence in local storage.
4. **Offline Resilience:**
   Complete local Room SQLite database architecture ensures seamless operation even in patchy rural 2G/3G connectivity zones.

---

## 1.4 User Journeys & End-to-End Workflows

### Journey 1: First-Time Worker Onboarding & Work Acceptance
```mermaid
sequenceDiagram
    autonumber
    actor W as Worker (Ramesh)
    participant App as Local Job Connect
    participant DB as Room SQLite DB
    participant Dial as Android Phone Dialer

    W->>App: Launches App (1.2s Animated Splash)
    App-->>W: Shows Language & Role Selection Screen
    W->>App: Taps "తెలుగు" (Telugu)
    Note over App: UI immediately localizes to Telugu text & audio
    W->>App: Taps "ముందుగా పనులను చూడండి" (Explore Jobs First / Guest Mode)
    App->>DB: Query open jobs ordered by proximity & wage
    DB-->>App: Returns available works
    App-->>W: Displays Worker Dashboard with Telugu Voice Banner & Job Cards
    W->>App: Taps "Listen" on Plumber card
    App-->>W: Speaks: "ప్లంబర్ పని. రోజువారీ వేతనం ₹650. మంగళగిరి..."
    W->>App: Taps "View Details"
    App-->>W: Opens JobDetailsDialog (Full description, Employer Name & 📞 Phone)
    W->>App: Taps "Call Now"
    App->>Dial: Triggers Intent.ACTION_DIAL (Pre-fills Employer Number)
```

### Journey 2: Employer Voice-Assisted Job Creation
```mermaid
sequenceDiagram
    autonumber
    actor E as Employer (Suresh)
    participant App as Local Job Connect
    participant STT as Google Speech Recognizer
    participant DB as Room SQLite DB

    E->>App: Switches to "Employer Mode" via top pill button
    App-->>E: Renders Employer Dashboard & Navigation
    E->>App: Selects "Post Job" tab
    E->>App: Taps Voice Assistant Mic
    App->>STT: Launches Speech-to-Text in selected language
    E->>STT: Speaks: "Need two electricians in Tenali for 750 rupees per day"
    STT-->>App: Returns parsed text transcript
    Note over App: Regex & NLP parser extracts Title, Wage (750), Category (Electrician), Location (Tenali)
    App-->>E: Pre-fills form fields with parsed values
    E->>App: Taps "📢 Post Job Now"
    App->>DB: Inserts Job entity into 'jobs' table
    App-->>E: Shows Success feedback & redirects to Activity tab
```

---

## 1.5 Feature Matrix & Scope

| Feature ID | Feature Name | Description | Priority |
|---|---|---|---|
| **FEAT-01** | **Animated Logo Splash Screen** | 1.2-second entrance animation with golden aura ring and brand emblem; loads database. | **P0 (Must Have)** |
| **FEAT-02** | **Language Gate & Dynamic Switcher** | Real-time localization across English, Telugu (తెలుగు), and Hindi (हिंदी). | **P0 (Must Have)** |
| **FEAT-03** | **Dual Perspective System** | Instant switching between Worker Mode and Employer Mode without re-login. | **P0 (Must Have)** |
| **FEAT-04** | **Guest Exploration Mode** | Ability for workers to explore jobs, wages, and categories before submitting phone number. | **P0 (Must Have)** |
| **FEAT-05** | **Available Works Feed** | Real-time job cards with title, trade badge, daily wage (`₹`), location, and employer phone. | **P0 (Must Have)** |
| **FEAT-06** | **Voice Assistance (STT & TTS)** | Voice search, voice form dictation, and card speech readouts in all 3 languages. | **P0 (Must Have)** |
| **FEAT-07** | **Interactive Job Details Modal** | Dedicated dialog showing full description, timing, and both Employer & Worker contacts. | **P0 (Must Have)** |
| **FEAT-08** | **Activity & Application Tracker** | Real-time status tracking for worker applications and employer incoming applicants. | **P0 (Must Have)** |
| **FEAT-09** | **Profile & Phone Management** | Self-serve screen to update phone number with voice mic, validation, and role toggle. | **P1 (Should Have)** |
| **FEAT-10** | **Direct Telephony Integration** | 1-tap call buttons invoking native Android dialer with validated 10-digit numbers. | **P0 (Must Have)** |

---

## 1.6 Visual Interface Walkthrough & Live Screen Captures

The following screen captures illustrate the end-to-end user experience, typography refinements, and multilingual execution verified on a physical target Android device (iQOO Z10x 5G / Vivo 1080x2408, Android 14):

### A. Live Physical Device Screen Captures (Production Run on Real Mobile Device)

The 8 live captures below were captured directly during hands-on testing on a physical 5G smartphone, demonstrating authentic user journeys across authentication, job discovery, real-time employer calling, application tracking, voice job posting, and employer workforce management:

| 1. Onboarding & Registration (Real Device) | 2. Worker Feed & Voice Guidance (Real Device) |
| :---: | :---: |
| ![Live Onboarding Welcome](docs/images/live_01_onboarding_welcome.jpg) | ![Live Worker Feed](docs/images/live_02_worker_dashboard_feed.jpg) |
| **Figure L1: Welcome & Onboarding Screen.** Shows multilingual chips (`English`, `हिंदी`, `తెలుగు`), dual role selection cards (`Worker` vs `Employer`), input fields with microphone speech-to-text triggers, and primary CTA. | **Figure L2: Worker Discovery Dashboard.** Displays personalized greeting ("Good morning, sports"), nearby job count, interactive Voice Banner ("Need help? Ask by voice"), search bar, and active job card ("electric", ₹200, guntur) with `Accept job` and `View details` actions. |

| 3. Instant Employer Calling (Real Device) | 4. Activity & Application Tracker (Real Device) |
| :---: | :---: |
| ![Live Call Employer Action](docs/images/live_03_worker_dashboard_call_employer.jpg) | ![Live Activity Tracker](docs/images/live_04_activity_applications_tracker.jpg) |
| **Figure L3: Dynamic State Transition to Direct Dialer.** Immediately upon tapping "Accept job", the card transforms to provide a direct `📞 Call employer` dialer button alongside `View details`, enabling instant phone connection without platform barriers. | **Figure L4: Decluttered Activity Screen.** Clean, readable tracking view with `✔ Applied` badge, exact application timestamp (`26 Nov, 01:31 PM`), `🔊 Listen` audio playback button, and quick navigation. |

| 5. Local Job Search & Discovery (Real Device) | 6. Employer Hub & Talent Directory (Real Device) |
| :---: | :---: |
| ![Live Find Local Jobs](docs/images/live_05_find_local_jobs_search.jpg) | ![Live Employer Dashboard](docs/images/live_06_employer_dashboard.jpg) |
| **Figure L5: Real-Time Job Search Engine.** Full listing view allowing search by trade, skill, or village name, showcasing job cards with direct `📞 Call` and `Apply Now` one-tap actions. | **Figure L6: Employer Hub & Talent Directory.** Header with role switcher, headline ("Let's get the work done"), prominent `+ Post a new job` CTA, live KPI metrics (4 Active jobs, 8 Responses, 3 Nearby workers), and Verified Local Workers list with direct `📞 Call worker` dialers. |

| 7. Voice-First Job Posting Screen (Real Device) | 8. Employer Postings & Responses (Real Device) |
| :---: | :---: |
| ![Live Voice Post Job](docs/images/live_07_employer_post_job_voice.jpg) | ![Live Employer Activity](docs/images/live_08_employer_activity_postings.jpg) |
| **Figure L7: Voice-Guided Job Creation.** Golden Voice Assistant banner (`🎤 TAP TO SPEAK`) with automatic multi-field entity extraction, quick-tap trade categories (`Electrician`, `Plumber`, `Masonry`, `Painting`), and voice-enabled form fields. | **Figure L8: Employer Activity & Response Management.** Segmented tabs (`My Posted Jobs` & `Applicant Responses`), active status badges, `+ Post Similar` quick reposting action, and `🔊 Read` TTS voice narration. |

---

### B. High-Fidelity Design Artifacts & Multilingual Variations

| 1. Adaptive App Launcher Icon | 2. Animated Splash Screen |
| :---: | :---: |
| ![App Launcher Icon on Device](docs/images/01_app_launcher_icon.png) | ![Animated Splash Screen](docs/images/02_animated_splash_screen.png) |
| **Figure 1:** Custom adaptive launcher icon on phone home screen featuring the Forest Green background, Harvest Gold connecting bridge, and "LJC" monogram. | **Figure 2:** 1.2-second cold start entrance animation with golden aura ring and brand emblem initializing Room DB. |

| 3. Onboarding (English + Guest Mode) | 4. Onboarding in Telugu (తెలుగు) | 5. Onboarding in Hindi (हिंदी) |
| :---: | :---: | :---: |
| ![Onboarding in English](docs/images/03_login_onboarding_english.png) | ![Onboarding in Telugu](docs/images/04_login_onboarding_telugu.png) | ![Onboarding in Hindi](docs/images/05_login_onboarding_hindi.png) |
| **Figure 3:** English onboarding with low-friction "Explore Jobs First (Browse as Guest)" button. | **Figure 4:** Native Telugu onboarding ("లోకల్ జాబ్ కనెక్ట్‌కు స్వాగతం", "కార్మికుడు", "యజమాని"). | **Figure 5:** Native Hindi onboarding ("लोकल जॉब कनेक्ट में आपका स्वागत है"). |

| 6. User Profile & Settings | 7. In-Place Phone Number Updater |
| :---: | :---: |
| ![User Profile Screen](docs/images/11_user_profile_screen.png) | ![Edit Phone Number](docs/images/12_user_profile_edit_phone.png) |
| **Figure 6:** Profile screen displaying user initial avatar, active role, language switcher, and registered mobile. | **Figure 7:** In-place phone number updater with speech-to-text microphone, 10-digit validation, and instant SharedPreferences persistence. |

---

# PART 2: Software Requirements Specification (SRS)

## 2.1 Overall Description & System Context

Local Job Connect is structured as a client-side Android application operating within the Android Runtime (ART). It utilizes modern architectural patterns recommended by Google, notably Android Jetpack Compose, Kotlin Coroutines, and Room Persistence.

```
+--------------------------------------------------------------------------+
|                              Android Device                              |
|                                                                          |
|  +--------------------------------------------------------------------+  |
|  |                 Presentation Layer (Jetpack Compose)               |  |
|  |  [SplashScreen]   [ProfileLogin]   [WorkerDash]   [EmployerDash]   |  |
|  |  [FindJobsScreen] [PostJobScreen]  [ActivityScreen] [UserProfile]  |  |
|  +--------------------------------------------------------------------+  |
|                                   |                                      |
|  +--------------------------------------------------------------------+  |
|  |                  Domain & State Management Layer                   |  |
|  |  - UserManager (SharedPreferences session persistence)              |  |
|  |  - KaamSetuStrings & AppLanguage (CompositionLocal provider)       |  |
|  |  - Voice Assistant (SpeechRecognizer & TextToSpeech engines)        |  |
|  +--------------------------------------------------------------------+  |
|                                   |                                      |
|  +--------------------------------------------------------------------+  |
|  |                        Local Data Layer (Room)                     |  |
|  |  - AppDatabase (v3/v4 SQLite DB)                                   |  |
|  |  - JobDao, WorkerDao                                               |  |
|  |  - Entities: Job, JobApplication, Worker                           |  |
|  +--------------------------------------------------------------------+  |
|                                   |                                      |
|  +--------------------------------------------------------------------+  |
|  |                       Android Hardware & OS APIs                   |  |
|  |  - Intent.ACTION_DIAL (Telephony SIM dialer)                       |  |
|  |  - RecognizerIntent (Google Speech Recognition engine)             |  |
|  |  - android.speech.tts.TextToSpeech                                 |  |
|  +--------------------------------------------------------------------+  |
+--------------------------------------------------------------------------+
```

---

## 2.2 Functional Requirements

### FR-01: Application Cold Start & Brand Splash
* **FR-01.1:** The app shall display a branded splash screen upon launch with spring scale and golden aura pulse animation for 1200ms.
* **FR-01.2:** Concurrently, the app shall asynchronously initialize the Room SQLite database instance via `Dispatchers.IO`.
* **FR-01.3:** Upon completion of animation, if `UserManager.isLoggedIn()` is `true`, the app shall navigate directly to the Main Dashboard (`AppFlowState.MAIN`). If `false`, it shall navigate to Onboarding (`AppFlowState.LOGIN`).

### FR-02: Localization & Multilingual Engine
* **FR-02.1:** The app shall support three active languages: English, Hindi (हिंदी), and Telugu (తెలుగు).
* **FR-02.2:** Language selection shall be accessible on the top-right header pill (`🌐 EN` / `🌐 हिं` / `🌐 తె`), the onboarding screen, and the profile screen.
* **FR-02.3:** Changing language shall dynamically re-bind all UI text strings via Compose `CompositionLocalProvider` without destroying or recreating the Activity.
* **FR-02.4:** Speech-to-Text and Text-to-Speech engines shall synchronize their active locale (`te-IN`, `hi-IN`, `en-IN`) immediately upon language change.

### FR-03: Low-Friction Onboarding & Profile Login
* **FR-03.1:** The onboarding screen shall provide a 1-tap option: "Explore Jobs First (Browse as Guest) / ముందుగా పనులను చూడండి".
* **FR-03.2:** The sign-in form shall require only two fields: Full Name and 10-digit Mobile Number.
* **FR-03.3:** Both fields shall feature dedicated voice microphone buttons invoking `RecognizerIntent`.
* **FR-03.4:** Mobile numbers shall be strictly validated to ensure exactly 10 numeric digits.

### FR-04: Available Works Feed (Worker Perspective)
* **FR-04.1:** The Worker Dashboard shall display a list of available jobs queried from Room SQLite database, ordered by ID descending.
* **FR-04.2:** Each job card shall visibly display: Job Title, Trade Category chip, Daily Wage in ₹, Location, Employer Name, and **Employer Mobile Number**.
* **FR-04.3:** Tapping "Call" or "Call Employer" shall launch the Android system dialer pre-populated with the employer's 10-digit number.
* **FR-04.4:** Tapping "Accept Job" or "Apply Now" shall insert a record into the `job_applications` table and record the application under the Activity tab.
* **FR-04.5:** Tapping "View Details" shall launch the `JobDetailsDialog`.

### FR-05: Smart Voice Job Posting (Employer Perspective)
* **FR-05.1:** The Post Job screen shall feature a dedicated "Smart Voice Assistant Card" with a one-tap microphone trigger.
* **FR-05.2:** Spoken transcripts shall be parsed for keywords identifying trade (e.g., "plumber", "electrician", "mason"), currency/numbers for daily wage, and location strings.
* **FR-05.3:** The form shall automatically pre-fill the Employer Name and Employer Phone from the active user profile stored in `UserManager`.
* **FR-05.4:** Submitting the form shall validate that required fields are non-blank and insert a new `Job` entity into the database.

### FR-06: Unified Activity & Application Tracking
* **FR-06.1:** When in Worker Mode, the Activity screen shall query `jobDao.getApplicationsForWorker(mobile)` and display all submitted applications with status badges (`Applied`, `Accepted`).
* **FR-06.2:** When in Employer Mode, the Activity screen shall provide a toggle between "My Posted Jobs" and "Applicant Responses".
* **FR-06.3:** Every application card shall prominently display the **Employer Phone Number** (for workers) and **Worker Phone Number** (for employers) along with 1-tap call buttons.

### FR-07: Interactive Job Details Dialog (`JobDetailsDialog`)
* **FR-07.1:** The dialog shall display full job parameters: category, wage, location, comprehensive description, and site timing.
* **FR-07.2:** The dialog shall include dedicated, styled contact cards with explicit phone numbers and call triggers for both parties.
* **FR-07.3:** The dialog shall include a "Listen" button triggering TTS speech synthesis of all key details.

### FR-08: Profile & Phone Management
* **FR-08.1:** The profile screen shall display user name, initial avatar, active perspective, and registered phone number.
* **FR-08.2:** The user shall be able to update their phone number in-place with speech mic input or keyboard, with instant validation and SharedPreferences persistence.

---

## 2.3 Non-Functional Requirements (NFR)

* **NFR-01 (Performance & Latency):** Cold start to interactive UI shall complete in under 1500ms on budget Android hardware (e.g., MediaTek Dimensity 6000 series, 4GB RAM).
* **NFR-02 (Offline Capability):** All core workflows (job browsing, job creation, application submission, profile updates) shall function 100% offline using local SQLite database storage.
* **NFR-03 (UI & Ergonomics):** Text typography shall adhere to high readability standards (headers 18–21sp, body 13–15sp, tags 10–12sp) to prevent visual clutter on 20:9 aspect ratio screens.
* **NFR-04 (Touch Target Sizing):** All interactive buttons and microphone icons shall maintain a minimum touch target size of 48dp x 48dp to accommodate manual labor workers with calloused hands.
* **NFR-05 (Audio Accessibility):** Text-To-Speech volume and speech rate shall conform to native Android accessibility defaults, supporting hands-free auditory job inspection.
* **NFR-06 (Data Integrity):** Room database shall employ transactional write operations (`suspend fun` via Kotlin Coroutines on `Dispatchers.IO`) to eliminate UI thread blocking or database locking exceptions.

---

## 2.4 External Interface Specifications

* **Telephony Dialer Interface:** Invoked via Android `Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))`. Does not require `android.permission.CALL_PHONE` (no direct telephony charges without user confirmation), ensuring high privacy and security compliance.
* **Speech Recognition Interface:** Invoked via `android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH` with extra `LANGUAGE_MODEL_FREE_FORM` and language tag configured to `te-IN`, `hi-IN`, or `en-IN`.
* **Text-to-Speech Interface:** Built on `android.speech.tts.TextToSpeech`, initialized with locale detection and fallback to English if regional voice data is missing.

---

# PART 3: System Architecture & Technical Design

## 3.1 High-Level Architecture Diagram

```
+------------------------------------------------------------------------------------+
|                                    UI Layer                                        |
|  MainActivity.kt                                                                   |
|   ├── KaamSetuApp()                                                                |
|   │    ├── KaamSetuSplashScreen                                                    |
|   │    ├── ProfileLoginScreen                                                      |
|   │    └── Scaffold                                                                |
|   │         ├── KaamSetuHeader (Brand Emblem, Language Pill, Role Switcher)        |
|   │         ├── BottomNav (Home, Jobs, Activity, Profile)                          |
|   │         └── Content Area:                                                      |
|   │              ├── WorkerDashboardScreen                                         |
|   │              ├── EmployerDashboardScreen                                       |
|   │              ├── FindJobsScreen                                                |
|   │              ├── PostJobScreen                                                 |
|   │              ├── ActivityScreen                                                |
|   │              ├── UserProfileScreen                                             |
|   │              └── JobDetailsDialog                                              |
+------------------------------------------------------------------------------------+
                                         │
                                         ▼
+------------------------------------------------------------------------------------+
|                                State & DI Layer                                    |
|  - LocalAppLanguage (CompositionLocal)                                             |
|  - LocalKaamSetuStrings (CompositionLocal)                                         |
|  - UserManager (Session Management via SharedPreferences)                          |
+------------------------------------------------------------------------------------+
                                         │
                                         ▼
+------------------------------------------------------------------------------------+
|                                   Data Layer                                       |
|  AppDatabase.kt (RoomDatabase)                                                     |
|   ├── JobDao (insertJob, getAllJobs, searchJobs, getJobById, etc.)                 |
|   └── WorkerDao (insertWorker, getAllWorkers, searchWorkers)                       |
|  Tables: 'jobs', 'job_applications', 'workers'                                     |
+------------------------------------------------------------------------------------+
```

---

## 3.2 Presentation Layer & Component Hierarchy

### Key Screens and Composables:
1. **`SplashScreen.kt` (`KaamSetuSplashScreen`):**
   * Manages entry scale (`Animatable(0.5f -> 1.0f)`) and text alpha.
   * Houses `LocalJobConnectLogo` with infinite pulsing aura animation.
2. **`ProfileLoginScreen.kt`:**
   * Houses language switcher chips (`English`, `हिंदी`, `తెలుగు`).
   * Role selector cards (Worker vs. Employer).
   * Voice-enabled text fields for Name and Phone Number.
   * Dual actions: "Continue to Local Job Connect" and "Explore Jobs First (Browse as Guest)".
3. **`KaamSetuNavigation.kt` (`KaamSetuHeader` & `KaamSetuBottomNav`):**
   * Top app bar hosting the 38dp custom LJC vector logo, brand title, language toggle button, role switch button, and notification bell.
   * Floating bottom navigation bar with rounded squircle shape (`RoundedCornerShape(28.dp)`) providing access to Home, Jobs/Post, Activity, and Profile.
4. **`WorkerDashboardScreen.kt`:**
   * Hero greeting localized by time of day.
   * Voice assistance card with quick sample prompt.
   * Horizontal trade category chips.
   * Job card feed featuring daily wages, distance, employer phone strip, and action buttons.
5. **`ActivityScreen.kt`:**
   * Role-adaptive view: Shows job applications with status pills for workers; shows posted job counts and applicant cards for employers.
   * Houses the interactive `JobDetailsDialog` trigger.
6. **`JobDetailsDialog.kt`:**
   * Standalone dialog displaying complete breakdown of work, transparent employer details (`📞 Phone`), applicant worker details, and audio readout.

---

## 3.3 Data Layer & Room Database Schema

### Entity: `Job` (`jobs` table)
```kotlin
@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val categorySkill: String,
    val wage: String,
    val location: String,
    val employerName: String,
    val employerMobile: String,
    val status: String = "OPEN",
    val timestamp: Long = System.currentTimeMillis()
)
```

### Entity: `JobApplication` (`job_applications` table)
```kotlin
@Entity(tableName = "job_applications")
data class JobApplication(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val jobId: Int,
    val jobTitle: String,
    val workerName: String,
    val workerMobile: String,
    val workerSkill: String,
    val status: String = "APPLIED",
    val appliedAt: Long = System.currentTimeMillis()
)
```

### Entity: `Worker` (`workers` table)
```kotlin
@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val skill: String,
    val location: String,
    val experience: String,
    val wage: String,
    val mobile: String,
    val verified: Boolean = true
)
```

### Data Access Object: `JobDao`
```kotlin
@Dao
interface JobDao {
    @Insert
    suspend fun insertJob(job: Job)

    @Query("SELECT * FROM jobs ORDER BY id DESC")
    suspend fun getAllJobs(): List<Job>

    @Query("SELECT * FROM jobs WHERE categorySkill LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' ORDER BY id DESC")
    suspend fun searchJobs(query: String): List<Job>

    @Query("SELECT * FROM jobs WHERE id = :jobId LIMIT 1")
    suspend fun getJobById(jobId: Int): Job?

    @Query("SELECT * FROM jobs WHERE employerMobile = :mobile ORDER BY id DESC")
    suspend fun getJobsByEmployer(mobile: String): List<Job>

    @Insert
    suspend fun insertApplication(application: JobApplication)

    @Query("SELECT * FROM job_applications WHERE jobId = :jobId ORDER BY id DESC")
    suspend fun getApplicationsForJob(jobId: Int): List<JobApplication>

    @Query("SELECT * FROM job_applications WHERE workerMobile = :mobile ORDER BY id DESC")
    suspend fun getApplicationsForWorker(mobile: String): List<JobApplication>

    @Query("SELECT * FROM job_applications ORDER BY id DESC")
    suspend fun getAllApplications(): List<JobApplication>

    @Query("SELECT COUNT(*) FROM job_applications WHERE jobId = :jobId")
    suspend fun countApplicationsForJob(jobId: Int): Int
}
```

---

## 3.4 Multilingual & Voice Assistant Pipeline

### Architecture:
```
[User Speech] 
      │
      ▼
[RecognizerIntent] (with language: "te-IN" / "hi-IN" / "en-IN")
      │
      ▼
[Speech Transcript String]
      │
      ▼
[Regex & Keyword Parser]
   ├── Category extraction (Matches against "plumber", "mason", "electrician", etc.)
   ├── Wage extraction (Extracts numeric digits following ₹ or preceding "rupees"/"roopayalu")
   └── Location extraction (Extracts village or town name)
      │
      ▼
[Reactive Compose State] (title, wage, location auto-populated)
```

### Supported Languages & TTS Locales:
* **English:** Speech Locale `en-IN`, TTS Locale `Locale("en", "IN")`
* **Hindi (हिंदी):** Speech Locale `hi-IN`, TTS Locale `Locale("hi", "IN")`
* **Telugu (తెలుగు):** Speech Locale `te-IN`, TTS Locale `Locale("te", "IN")`

---

## 3.5 Sequence Diagrams

### Sequence: Job Acceptance & Application Persistence
```mermaid
sequenceDiagram
    actor Worker as 👷 Worker
    participant UI as WorkerDashboardScreen
    participant Dao as JobDao
    participant DB as SQLite DB
    participant TTS as TextToSpeech

    Worker->>UI: Clicks "Accept job" on Job Card (ID: 101)
    UI->>Dao: insertApplication(JobApplication(jobId=101, workerName="Raju", workerMobile="9876543210", ...))
    Dao->>DB: INSERT INTO job_applications VALUES (...)
    DB-->>Dao: Success (Row ID)
    Dao-->>UI: Application Saved
    UI->>TTS: speak("Job accepted. Application recorded in your Activity.")
    UI-->>Worker: Shows Toast & Unlocks Direct Call Button
```

---

# PART 4: Quality Assurance, Security & Deployment

## 4.1 Test Cases & Acceptance Matrix

| Test Case ID | Test Category | Scenario | Expected Outcome | Status |
|---|---|---|---|---|
| **TC-01** | **Splash & Onboarding** | First launch on fresh install | Displays 1.2s pulsing logo splash, then routes to ProfileLoginScreen with Telugu, Hindi, and English options. | **PASSED** |
| **TC-02** | **Guest Browsing** | Tap "Explore Jobs First (Browse as Guest)" | Bypasses registration and opens Worker Dashboard displaying full job feed immediately. | **PASSED** |
| **TC-03** | **Multilingual Switch** | Tap `🌐 తె` pill in top bar | Re-localizes all labels, chips, and headers to Telugu without reloading activity. | **PASSED** |
| **TC-04** | **Phone Validation** | Enter 9-digit or non-numeric number | Blocks submission and highlights invalid phone number requirement. | **PASSED** |
| **TC-05** | **Direct Calling** | Tap "Call Employer" button | Launches native phone dialer with employer number pre-filled. | **PASSED** |
| **TC-06** | **Details Modal** | Tap "View Details" on card | Opens `JobDetailsDialog` showing complete description, employer phone, and "Listen" audio button. | **PASSED** |
| **TC-07** | **Voice Post Job** | Dictate requirement in Telugu/Hindi | Auto-populates Category, Wage, and Location in form. | **PASSED** |
| **TC-08** | **Activity Tracking** | Apply to job and open Activity tab | Displays applied job with timestamp, "Applied" status badge, and employer contact. | **PASSED** |
| **TC-09** | **Profile Update** | Update phone number from Profile tab | Persists new phone number and updates application records. | **PASSED** |

---

## 4.2 Build, Release & Packaging

### Android Manifest Permissions:
```xml
<!-- Network access for optional cloud synchronization -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- Voice search & Speech-To-Text -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />

<!-- Direct cellular dialing via native dialer (No special runtime grant needed) -->
<!-- Uses Intent.ACTION_DIAL which is safe and Google Play Store compliant -->
```

### Standalone Production Artifacts:
* **Production APK Binary:** [`D:\git\local-jobs-portal\LocalJobConnect.apk`](file:///d:/git/local-jobs-portal/LocalJobConnect.apk)
* **Build Variant:** Release / Debug APK (`minSdk = 24`, `targetSdk = 36`, `compileSdk = 37`)
* **Package Name:** `com.example.localworkconnect`
* **Size:** ~19.8 MB (Includes full Compose runtime, Room SQLite, vector drawables, and multilingual resource dictionaries).
