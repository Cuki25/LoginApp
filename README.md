# MedKit — Campus First-Aid & Emergency Response App

**MedKit** (`medkit3`) is a cloud-connected Android emergency assistance, first-aid guidance, and campus medical dispatch application built with **Kotlin** and **Jetpack Compose** for **STI College – Global City**.

---

## Core Features

### Student & Bystander Features
- **One-Tap SOS Emergency Siren:**
  - Includes a 4-slide interactive onboarding tutorial (`Set up SOS`) and a 5-second Life360-style **Swipe to Cancel** countdown to prevent accidental triggers.
  - Overrides silent and low-volume settings via `AudioManager.STREAM_ALARM` to play a high-decibel dual-tone alarm while displaying a high-contrast **Passerby Medical ID** screen with one-tap Emergency Contact and 911 dialing.
  - Automatically links any floor location messaged within the **past 5 minutes** so campus responders know where to go immediately.
- **Simultaneous Security & Clinic Messaging (`EmergencyChatScreen`):**
  - Real-time two-way messaging with both the **Guard Station** and **Nurse Station**.
  - Includes a one-tap **Floor Selector** (`Basement` through `8th Floor`) beside the message box and a **"Reporting for someone else"** bystander toggle.
- **Interactive First-Aid Guides & Voice Playback:**
  - Step-by-step first-aid instructions with full **English and Tagalog** text and `TextToSpeech` audio playback (featuring stateful Pause/Resume and adjustable speech rates).
- **BE-FAST Stroke Screening:**
  - Interactive checklist for **B**alance, **E**yes, **F**ace drooping, **A**rm weakness, **S**peech difficulty, and **T**ime to act, with direct escalation to 911, SOS Siren, and stroke-capable hospitals.
- **Campus-to-Hospital Route Navigation:**
  - Interactive schematic route map and turn-by-turn road/landmark guide anchored at **STI College – Global City** for 6 nearby hospitals (*St. Luke's Medical Center – BGC*, *Medical Center of Taguig City*, *Makati Life Medical Center*, *ACE Medical Center – Pateros*, *Ospital ng Makati*, and *Rizal Medical Center*), with one-tap Google Maps directions.
- **Emergency Student Lookup:**
  - Search registered students by name or student number across devices to retrieve critical medical and emergency contact details.

### Role-Based Station & Admin Dashboards
- **Hardcoded Privileged Role Routing:**
  - Automatically routes **Guard Station**, **Nurse Station**, and **Super Admin** accounts to their dedicated interfaces upon login while bypassing student OTP checks.
- **Netflix-Style "Who's on Duty?" Station Profile Switcher:**
  - Allows multiple devices to stay logged into the shared Guard or Nurse station account simultaneously while enforcing a **single-device lock per individual 4-digit PIN profile** (`activeDeviceId` + `sessionToken`).
- **Guard Dashboard (`GUARD`):**
  - Real-time loud SOS alerts (with 5-minute floor correlation), floor dispatch replies, and data-minimized student lookup (academic & emergency contact info only, keeping clinical medical history private).
- **Nurse Dashboard (`NURSE`):**
  - Real-time loud SOS alerts, **Activity** triage panel with full clinical medical profiles (`Blood Type`, `Allergies`, `Medical Conditions`), clinical triage notes, resolution tracking, and full clinical student lookup with audit logging.
- **Super Admin Dashboard (`SUPER_ADMIN`):**
  - Manage Guard and Nurse station profiles, reset PINs or stuck device locks, inspect `audit_logs`, and oversee campus SOS activity.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3), Adaptive `WindowInsets` & Dynamic Font Scaling
- **Backend & Database:** Firebase Authentication, Cloud Firestore (real-time `addSnapshotListener` sync + AES-256-GCM field encryption)
- **Email Verification:** EmailJS REST API (dedicated templates for Sign-Up OTP and Unrecognized Device Security Alerts)
- **Audio & Sensors:** Android `AudioTrack` / `AudioManager` (`USAGE_ALARM`), `VibratorManager`, `TextToSpeech` (`en-US` & `fil-PH`)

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
