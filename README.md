# MedKit — Campus First-Aid & Emergency Response App

**MedKit** (`medkit3`) is a cloud-connected Android emergency assistance, first-aid guidance, and campus medical dispatch application built with **Kotlin** and **Jetpack Compose** for **STI College – Global City**.

---

## Core Features

### Student & Bystander Features
- **One-Tap SOS Emergency Siren:**
  - Includes a 4-slide illustrated interactive onboarding tutorial (`Set up SOS`) and a 5-second Life360-style **Swipe to Cancel** countdown to prevent accidental triggers.
  - Overrides silent and low-volume settings via `AudioManager.STREAM_ALARM` to play a high-decibel dual-tone alarm while displaying a high-contrast **Passerby Medical ID** screen with one-tap Emergency Contact and 911 dialing.
  - Automatically links any floor location messaged within the **past 5 minutes** so campus responders know where to go immediately.
- **Check for Warning Signs (`WarningSignsScreen`):**
  - Standalone interactive assessment covering **11 student-friendly medical emergencies** (*Stroke*, *Seizure*, *Heart Attack*, *Anaphylaxis*, *Sepsis*, *Diabetic Ketoacidosis*, *Severe Hypoglycemia*, *Subarachnoid Hemorrhage*, *Cardiac Arrest*, *Pulmonary Embolism*, and *Aortic Dissection*) with plain-language descriptions and symptom/keyword search.
  - Includes interactive warning-sign checkboxes, a pre-check **911 & Campus Clinic** advisory, one-tap **Alert Emergency Contacts** (which silently alerts Guard and Nurse admins with `"Dial 911 ASAP"` and full student context), a bottom **Campus Floor** quick picker (`Basement`–`8th Floor`), and optional SMS escalation to saved parent/guardian contacts.
- **In-App Nurse & Security Messaging (`EmergencyChatScreen`):**
  - Real-time two-way messaging with the **Nurse Station** and **Guard Station**, displaying live **Clinic Available / Unavailable** status.
  - Includes a one-tap **Floor Selector** (`Basement` through `8th Floor`) beside the message box and a `"Reporting for someone else"` bystander toggle.
- **Illustrated First-Aid Guides & Voice Playback:**
  - Step-by-step first-aid instructions with custom step illustrations (including a 2-frame alternating animation loop for alternating choking/CPR steps), full English and Tagalog text, and `TextToSpeech` audio playback (featuring stateful Pause/Resume and adjustable speech rates).
- **Interactive Campus-to-Hospital Route Navigation:**
  - Embedded pinch-zoomable **OpenStreetMap (`osmdroid`)** route maps anchored at **STI College – Global City** with road polylines, start/destination pins, a one-tap **Re-center** control, and turn-by-turn landmark directions for 6 nearby hospitals (*St. Luke's Medical Center – Global City*, *Medical Center of Taguig City*, *Makati Life Medical Center*, *ACE Medical Center – Pateros*, *Ospital ng Makati*, and *Rizal Medical Center*), with one-tap Google Maps directions.
- **Emergency Student Look-Up:**
  - Search registered students by name or student number across devices to retrieve critical medical and emergency contact details.

### Role-Based Station & Admin Dashboards
- **Hardcoded Privileged Role Routing:**
  - Automatically routes **Guard Station**, **Nurse Station**, and **Super Admin** accounts to their dedicated interfaces upon login while bypassing student OTP checks.
- **Netflix-Style "Who's on Duty?" Station Profile Switcher:**
  - Allows multiple devices to stay logged into the shared Guard or Nurse station account simultaneously while enforcing a **single-device lock per individual 4-digit PIN profile** (`activeDeviceId` + `sessionToken`).
  - Includes validated staff profile creation (numeric Employee ID, `09` or `+63` Philippine mobile format), progressive PIN lockout (**30 seconds** after 5 wrong attempts, increasing by **30 minutes** per subsequent 5-attempt cycle), and `"Forgot PIN?"` escalation to the Super Admin dashboard.
- **Outside-App Background Notifications & Siren (`StationAlertForegroundService`):**
  - Keeps a foreground listener active on logged-in Guard and Nurse devices so incoming SOS alerts and emergency messages trigger heads-up system notifications and the loud alarm even when the app is minimized or closed.
- **Unified 6-Tab Admin Navigation (`Home`, `Hospitals`, `Activity`, `Dial`, `Look-up`, `Profile`):**
  - **Guard Dashboard (`GUARD`):** Personalized greeting, quick 911 dial, **Most Recent Activity** preview, 6-month **Activity** feed (auto-archiving records older than 180 days), hospitals, speed-dial, and data-minimized student lookup (academic & emergency contact info only, keeping clinical medical history private).
  - **Nurse Dashboard (`NURSE`):** Shared **Clinic Available / Unavailable** toggle, **Most Recent Activity** preview, 6-month **Activity** feed with integrated **Messages** hub for two-way student chat, and full clinical student lookup (`Blood Type`, `Allergies`, `Medical Conditions`) with direct `"Message Student"` follow-ups and audit logging.
  - **Super Admin Dashboard (`SUPER_ADMIN`):** Manage Guard and Nurse station profiles, fulfill `"Forgot PIN?"` reset requests, clear stuck device locks, inspect `audit_logs`, oversee campus SOS activity, and view **Archived Activity (> 6 Months)**.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3), Adaptive `WindowInsets` & Dynamic Font Scaling
- **Maps & Routing:** OpenStreetMap (`osmdroid-android`), Google Maps Intent Handoff
- **Backend & Database:** Firebase Authentication, Cloud Firestore (real-time `addSnapshotListener` sync + AES-256-GCM field encryption)
- **Email Verification:** EmailJS REST API (dedicated templates for Sign-Up OTP and Unrecognized Device Security Alerts)
- **Audio, Notifications & Services:** Android `AudioTrack` / `AudioManager` (`USAGE_ALARM` / `STREAM_ALARM`), `ForegroundService`, `NotificationCompat`, `SmsManager`, `VibratorManager`, `TextToSpeech` (`en-US` & `fil-PH`)

---

## Local Setup & Build

1. **Clone the repository:**
```
bash
git clone https://github.com/Cuki25/medkit3.git
cd medkit3

2. **Firebase Configuration:**
- Place your Firebase project's `google-services.json` inside `app/`.
- Enable **Email/Password Authentication** and **Cloud Firestore** in the Firebase Console.
3. **Build & Install on Android Device:**
powershell
.\gradlew assembleDebug --no-daemon
.\gradlew installDebug

