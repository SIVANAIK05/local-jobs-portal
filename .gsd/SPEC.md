# SPEC.md — UI Modernization, Onload Animations & Viewer Perspective

> **Status**: `FINALIZED`
>
> ⚠️ **Planning Lock**: Requirements confirmed with user choices. Implementation enabled.

## Vision
Transform **Local Work Connect** into a modern, polished mobile experience featuring a "Modern Professional" visual theme (deep slate & vibrant emerald/teal), fluid staggered on-load/on-open animations across all screens and cards, and an intuitive **Viewer Perspective** mode that allows anyone to seamlessly switch and experience the app through both the Worker and Employer viewpoints.

## Goals
1. **Modern Professional Design System** — Overhaul theme, color palette, surface styling, elevated card containers, gradient hero banners, and rounded typography.
2. **On-Load & On-Open Animation Suite** — Implement staggered entrance animations (fade-in, slide-up, scale) when screens and items load, along with smooth transitions between views.
3. **Viewer Perspective Controller** — Introduce a top-level perspective switcher (Worker Perspective 👷 ↔ Employer Perspective 🏢) accessible across the app, enabling instant switching without losing workflow context.
4. **Enhanced Screen Layouts** — Upgrade `HomeScreen`, `WorkerDashboardScreen`, `EmployerDashboardScreen`, `FindJobsScreen`, `EmployerScreen`, `PostJobScreen`, and `WorkerScreen` to integrate the modern aesthetic and animated transitions.

## Non-Goals (Out of Scope)
- Replacing the underlying Room database schema (`Job`, `Worker`, `JobApplication`).
- Backend cloud syncing or authentication integrations (preserving local offline-first architecture).

## Constraints
- Must compile against Android SDK 37 using Jetpack Compose BOM 2026.02.01.
- Zero breaking changes to existing Room DAO operations and queries.
- Clean 60+ FPS animation performance on mid-tier mobile hardware.

## Success Criteria
- [ ] Modern design tokens (Deep Slate `#0F172A`, Vibrant Emerald `#10B981`, Teal `#0D9488`, Slate surfaces `#1E293B`, Warm accent `#F59E0B`) implemented in `Color.kt` and `Theme.kt`.
- [ ] Staggered on-load entrance animation component (`StaggeredAnimatedEntry` / animated item sequence) deployed across screens.
- [ ] Viewer Perspective switcher cleanly integrated into the navigation bar / header, allowing instant toggle between Worker & Employer views.
- [ ] Full app compiles cleanly with `./gradlew assembleDebug` and installs/runs on connected device with proof screenshots.

## Technical Requirements

| Requirement | Priority | Notes |
|-------------|----------|-------|
| Modern Professional Color & Theme | Must-have | Deep slate & emerald palette in Material 3 |
| Staggered On-Load Animations | Must-have | Cards, headers, and action buttons slide & fade in on load |
| Viewer Perspective Mode | Must-have | Segmented perspective switcher (Worker ↔ Employer) |
| Screen Transitions | Should-have | `AnimatedContent` crossfade/slide when navigating |
| Card & Button Micro-Interactions | Should-have | Rounded corners, elevation shadows, gradient touches |

---

*Last updated: 2026-11-17*
