# MedKit — Campus First-Aid & Emergency Response App

**MedKit** (`medkit3`) is a cloud-connected Android emergency assistance, first-aid guidance, and campus medical dispatch application built with **Kotlin** and **Jetpack Compose** for **STI College – Global City**.

---

## Core Features

### Student & Bystander Features
- **One-Tap SOS Emergency Siren:**
  - Features a 4-slide illustrated onboarding tutorial (`Set up SOS`) and a 5-second **Swipe to Cancel** countdown to prevent accidental triggers.
  - Overrides Silent and Vibrate modes via `AudioManager.STREAM_ALARM` to sound a high-decibel dual-tone alarm while displaying a high-contrast **Passerby Medical ID** screen with one-tap Emergency Contact and 911 dialing.
  - Automatically attaches any campus floor location messaged within the **past 5 minutes** so responders know where to go immediately.
- **Check for Warning Signs (`WarningSignsScreen`):**
  - Standalone interactive assessment covering **11 student-friendly medical emergencies** (*Stroke*, *Seizure*, *Heart Attack*, *Anaphylaxis*, *Sepsis*, *Diabetic Ketoacidosis*, *Severe Hypoglycemia*, *Subarachnoid Hemorrhage*, *Cardiac Arrest*, *Pulmonary Embolism*, and *Aortic Dissection*) with plain-language descriptions and symptom/keyword search.
  - Includes interactive warning-sign checkboxes, a pre-check **911 & Campus Clinic** advisory, one-tap **Alert Emergency Contacts** (which silently alerts Guard and Nurse admins with `"Dial 911 ASAP"` and full student context), a bottom **Campus Floor** quick picker (`Basement`–`8th Floor`), and optional SMS escalation to saved parent/guardian contacts.
- **In-App Nurse & Security Messaging (`EmergencyChatScreen`):**
  - Real-time two-way messaging with the **Nurse Station** and **Guard Station**, showing live **Clinic Available / Unavailable** status.
  - Includes a one-tap **Floor Selector** (`Basement` through `8th Floor`) beside the message input and a bystander reporting toggle.
- **Illustrated First-Aid Guides & Voice Playback:**
  - Bilingual (**English & Tagalog**) step-by-step first-aid guides with custom step illustrations (including a 2-frame alternating animation loop for alternating CPR/choking steps) and `TextToSpeech` audio playback.
- **Interactive Hospital Route Maps & Directory:**
  - Embedded pinch-zoomable **OpenStreetMap (`osmdroid`)** route maps anchored at **STI College – Global City** with custom road polylines, start/destination pins, and a one-tap **Re-center** control for 6 nearby hospitals (*St. Luke's Medical Center – Global City*, *Medical Center of Taguig City*, *Makati Life Medical Center*, *ACE Medical Center – Pateros*, *Ospital ng Makati*, and *Rizal Medical Center*), paired with turn-by-turn landmark directions and direct Google Maps launch.
- **Emergency Student Look-Up:**
  - Search registered students by student number or name across devices to retrieve critical medical and emergency contact records.

### Role-Based Station & Admin Dashboards
- **Hardcoded Privileged Role Routing:**
  - Automatically routes **Guard Station**, **Nurse Station**, and **Super Admin** accounts to dedicated dashboards upon login while bypassing student OTP checks.
- **Netflix-Style "Who's on Duty?" Station Profile Switcher:**
  - Supports multi-device login on shared Guard/Nurse station accounts while enforcing a **single-device lock per individual 4-digit PIN profile** (`activeDeviceId` + `sessionToken`).
- **Outside-App Background Notifications & Siren (`StationAlertForegroundService`):**
  - Keeps a foreground listener active on logged-in Guard and Nurse devices so incoming SOS alerts and emergency messages trigger heads-up system notifications and the loud alarm even when the app is minimized or closed.
- **Guard, Nurse & Super Admin Dashboards:**
  - **Guard (`GUARD`):** Real-time SOS alerts, floor dispatch replies, and data-minimized student lookup (academic & emergency contact details only).
  - **Nurse (`NURSE`):** Shared **Clinic Available / Unavailable** toggle, real-time SOS triage, full clinical medical profiles (`Blood Type`, `Allergies`, `Medical Conditions`), triage notes, and audit-logged clinical lookup.
  - **Super Admin (`SUPER_ADMIN`):** Manage station staff profiles, reset PINs or stuck device locks, inspect `audit_logs`, and monitor campus SOS activity.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3), Adaptive `WindowInsets` & Responsive Layouts
- **Maps & Routing:** OpenStreetMap (`osmdroid-android`), Google Maps Intent Handoff
- **Backend & Database:** Firebase Authentication, Cloud Firestore (real-time `addSnapshotListener` sync + AES-256-GCM field encryption)
- **Email Verification:** EmailJS REST API (Sign-Up OTP and Unrecognized Device Security Alerts)
- **Audio, Notifications & Services:** Android `AudioManager` (`STREAM_ALARM`), `ForegroundService`, `NotificationCompat`, `SmsManager`, `TextToSpeech` (`en-US` & `fil-PH`)

---

## Local Setup & Build

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/Cuki25/medkit3.git](https://github.com/Cuki25/medkit3.git)
   cd medkit3
   ```
2. **Firebase Configuration:**
   - Place your Firebase project's `google-services.json` inside `app/`.
   - Enable **Email/Password Authentication** and **Cloud Firestore** in the Firebase Console.
3. **Build & Install on Android Device:**
   ```powershell
   .\gradlew assembleDebug --no-daemon
   .\gradlew installDebug
   ```
