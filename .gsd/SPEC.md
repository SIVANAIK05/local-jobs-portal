# SPEC.md — KaamSetu Figma UI Implementation

> **Status**: `FINALIZED`
>
> ⚠️ **Planning Lock**: Spec confirmed with user. Implementation in progress.

## Vision
Transform the Local Work Connect app to match the visual and structural design from the **KaamSetu** Figma prototype ([elude-done-61752832.figma.site](https://elude-done-61752832.figma.site/)):
- Deep Forest Green (`#173b2a`), Warm Harvest Gold (`#e7b850`), Paper Cream (`#f8f6ee`), and Terracotta (`#d76842`) design system.
- Clean role switching icon/pill strictly located at the **top right** of the app header (removing any repetitive two-role selection blocks from the active dashboard).
- Full preservation and enhancement of the existing **Voice Assistant** (Speech-to-Text voice search, voice dictation on forms, and Text-to-Speech audio readouts).
- Floating 4-tab bottom navigation bar (`Home`, `Jobs`, `Activity`, `Profile`).
- High-fidelity job and worker cards matching the Figma layout (meta items: distance, location, daily wage, category tag, urgent badge, audio playback button, and 1-tap call/apply actions).

## Core Requirements & Scope

1. **Brand Identity & Theme Tokens:**
   - App Name: KaamSetu (Local Work Connect) with tagline "Work • Dignity • Growth".
   - Colors:
     - `ForestGreen` = `#173b2a` (Primary dark)
     - `ForestGreenLight` = `#2f6042` / `#4f7c51`
     - `HarvestGold` = `#e7b850` / `#efc866` (Tertiary / highlights)
     - `Terracotta` = `#d76842` / `#b95636` (Urgent badges / alerts)
     - `CreamBackground` = `#f8f6ee` / `#f6f3e9`
     - `SageSurface` = `#ffffff` with `#e1e4da` / `#dfe2d5` borders
     - `TextDark` = `#173b2a`, `TextMuted` = `#6e786f`

2. **Top App Bar with Role Switcher at Top Right:**
   - Displays brand logo & title on the left.
   - At the top right: Clean Role Switcher button (e.g. swap icon + "Worker" / "Employer") to instantly toggle between Worker Mode and Employer Mode.
   - No redundant dual-role cards inside the dashboard view.

3. **Floating Bottom Navigation Bar:**
   - 4 Tabs: `Home` (Dashboard), `Jobs` (Find Jobs / Manage Jobs), `Activity` (Applications & calls), `Profile` (Worker/Employer profile).

4. **Preservation of Voice Assistant:**
   - Speech Recognition via Android `RecognizerIntent` preserved for:
     - Finding jobs by voice
     - Searching workers by voice
     - Dictating job posting fields
     - Dictating worker registration fields
   - Text-to-Speech (TTS) preserved for reading out job/worker details and audio instructions.
   - Prominent "Need help? Ask by voice" banner inspired by the Figma design with prompt examples.

5. **Worker Dashboard View:**
   - Greeting ("Good morning, Raju • Find work near you")
   - Voice assistant banner
   - Jobs feed with categories, distance, wage, urgent badges, sound readout, and call/apply actions.
   - Weekly work summary widget.

6. **Employer Dashboard View:**
   - Overview metrics (`Active jobs`, `Responses`, `Workers nearby`)
   - `+ Post a new job` action
   - Verified workers directory.

## Success Criteria
- [ ] Theme tokens and colors match KaamSetu Figma specifications.
- [ ] Top-right role switcher seamlessly toggles perspective.
- [ ] Voice Assistant features remain 100% functional across search, forms, and TTS.
- [ ] Clean compilation with `./gradlew assembleDebug` and verification on connected phone.
