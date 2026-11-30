# Local Job Connect (KaamSetu) — Frontend Layer

The **Frontend Layer** of Local Job Connect consists of two complementary user interfaces:
1. **Android Native Mobile Client (`app/`):** The primary production client for daily-wage workers and local employers on Android smartphones.
2. **Web Portal Client (`web/`):** A lightweight, responsive web interface for desktop browsers, contractors, community kiosks, and tablets.

---

## 📱 1. Android Native Client (`/app`)

Built with modern Google Android standards:
- **UI Toolkit:** Jetpack Compose (Material 3)
- **Language:** Kotlin 2.0 (Coroutines & StateFlow)
- **Voice Pipeline:** Android `SpeechRecognizer` (speech-to-text) & `TextToSpeech` (audio narration)
- **Telephony:** Direct SIM card dialer integration (`Intent.ACTION_DIAL`)
- **Offline Storage:** Room Persistence Library (SQLite)

### Android UI Package Structure:
- `com.example.localworkconnect.ui.screens`:
  - `SplashScreen.kt`: Cold-start brand emblem animation
  - `ProfileLoginScreen.kt`: Multilingual role selector & phone updater
  - `WorkerDashboardScreen.kt`: Opportunity feed & voice assistance banner
  - `EmployerDashboardScreen.kt`: Employer metrics & verified talent directory
  - `FindJobsScreen.kt`: Filterable search by skill or village
  - `PostJobScreen.kt`: Voice-guided job creation form
  - `ActivityScreen.kt`: Decluttered application tracker
  - `UserProfileScreen.kt`: Profile settings & perspective toggle
- `com.example.localworkconnect.ui.components`:
  - `JobDetailsDialog.kt`: Detailed modal with direct phone calling
  - `VoiceBanner.kt`: Hands-free voice discovery component
  - `LocalJobConnectLogo.kt`: Custom vector emblem
  - `KaamSetuNavigation.kt`: Material 3 bottom navigation bar
- `com.example.localworkconnect.ui.theme`:
  - `Color.kt`, `Theme.kt`, `Type.kt`: Forest Green (`#1B4332`), Cream, Harvest Gold palette

---

## 🌐 2. Web Portal Client (`/web`)

A responsive, zero-dependency HTML5/CSS3/JavaScript portal for desktop and mobile web browsers.

### Features:
- Browse live job listings with trade badges and wage chips.
- Search by skill, trade category, or location.
- Post new job opportunities directly to the backend REST API.
- Direct `tel:` phone call links for instant employer/worker connection.

### How to Run the Web Client:
Simply open [`frontend/web/index.html`](web/index.html) in any web browser, or serve it with any static server:
```bash
# Using Python:
python -m http.server 3000 --directory frontend/web

# Or using Node:
npx serve frontend/web
```
