---
milestone: UI Refresh, Animations & Viewer Perspective
version: 1.1.0
updated: 2026-11-17T20:23:00+05:30
---

# Roadmap

> **Current Phase:** Phase 1 - Modern Professional Theme Foundation
> **Status:** executing

## Must-Haves (from SPEC)

- [ ] Modern Professional design system (Deep Slate & Vibrant Emerald/Teal palette)
- [ ] Staggered on-load entrance animations for screens, cards, and buttons
- [ ] Viewer Perspective mode toggle (Worker 👷 ↔ Employer 🏢)
- [ ] Fluid screen transition animations via `AnimatedContent`
- [ ] Clean compilation and verification on device

---

## Phases

### Phase 1: Modern Professional Theme Foundation
**Status:** 🔄 In Progress
**Objective:** Define modern color tokens, elevation styles, typography, and card shapes.
**Tasks:**
- [ ] Task 1.1: Update `Color.kt` and `Theme.kt` with Deep Slate, Emerald/Teal accents, and dark/light color schemes.

---

### Phase 2: Animation Utilities & Entrance System
**Status:** ⬜ Not Started
**Objective:** Build reusable staggered entry animation components and transitions.
**Tasks:**
- [ ] Task 2.1: Create `AnimationUtils.kt` with `StaggeredAnimatedEntry`, `FadeSlideEntry`, and interaction effects.

---

### Phase 3: Viewer Perspective & Animated Navigation
**Status:** 🔄 In Progress
**Objective:** Add persistent Perspective Switcher and wrap screen transitions in `AnimatedContent`.
**Tasks:**
- [ ] Task 3.1: Refactor `MainActivity.kt` with `PerspectiveSwitcherBar`, dynamic perspective state, and animated transitions.

---

### Phase 4: Refined Screens with Animated Cards
**Status:** ⬜ Not Started
**Objective:** Upgrade dashboard and detail screens to utilize the new design tokens and staggered animations.
**Tasks:**
- [ ] Task 4.1: Modernize `HomeScreen`, `WorkerDashboardScreen`, and `EmployerDashboardScreen`.
- [ ] Task 4.2: Modernize `FindJobsScreen`, `EmployerScreen`, `PostJobScreen`, and `WorkerScreen`.

---

### Phase 5: Empirical Verification & Device Deployment
**Status:** ⬜ Not Started
**Objective:** Build debug APK, verify zero compilation errors, install to device, and capture visual proof.
**Tasks:**
- [ ] Task 5.1: Execute `assembleDebug`, install APK, and capture device screenshot proof.
