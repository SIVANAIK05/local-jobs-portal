---
milestone: KaamSetu Figma Implementation
version: 1.2.0
updated: 2026-11-18T11:01:00+05:30
---

# Roadmap

> **Current Phase:** Phase 1 - KaamSetu Theme & Design Tokens
> **Status:** executing

## Phases

### Phase 1: KaamSetu Theme & Design Tokens
**Status:** 🔄 In Progress
**Objective:** Implement Figma palette (Forest Green `#173b2a`, Cream `#f8f6ee`, Harvest Gold `#e7b850`, Terracotta `#d76842`).
**Tasks:**
- [ ] Task 1.1: Update `Color.kt` and `Theme.kt` with exact Figma color tokens.

### Phase 2: Navigation, Header & Bottom Bar
**Status:** ⬜ Not Started
**Objective:** Build Figma top header with top-right role switcher icon and floating 4-tab bottom navigation bar.
**Tasks:**
- [ ] Task 2.1: Implement `KaamSetuHeader` with top-right role switch action and `KaamSetuBottomNav`.
- [ ] Task 2.2: Refactor `MainActivity.kt` to house the floating nav and active role state.

### Phase 3: Worker & Employer Dashboards (Figma Layouts + Voice Assistant)
**Status:** ⬜ Not Started
**Objective:** Upgrade `WorkerDashboardScreen`, `EmployerDashboardScreen`, `FindJobsScreen`, `EmployerScreen`, `PostJobScreen`, and `WorkerScreen`.
**Tasks:**
- [ ] Task 3.1: Upgrade Worker Dashboard with voice banner, weekly summary, and Figma job cards while preserving STT and TTS.
- [ ] Task 3.2: Upgrade Employer Dashboard with metrics cards, worker directory, and post job flow.
- [ ] Task 3.3: Ensure search & forms retain voice dictation and TTS readouts.

### Phase 4: Build, Test & Device Verification
**Status:** ⬜ Not Started
**Objective:** Assemble debug APK, install on connected phone, capture screenshots, and commit atomically.
**Tasks:**
- [ ] Task 4.1: `./gradlew assembleDebug`, install via ADB, capture screenshots, and commit.
