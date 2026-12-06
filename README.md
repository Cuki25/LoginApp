
## Recent Updates & Upgrades (`medkit-core-upgrades`)

### Authentication, Validation & Profile Sync
* **OTP Clipboard Support:** Added multi-digit paste handling across all 6 input boxes plus a one-tap **Paste Code** button with auto-verification.
* **Date of Birth Constraints:** Restricted `DatePicker` dialogs to `1920` through the current year and blocked future date selection.
* **Philippine Mobile Validation:** Enforced strict `+639XXXXXXXXX` (13 chars) or `9XXXXXXXXX` (10 chars) formatting across sign-up, profile, and SOS dialogs.
* **Dynamic Medical Chips:** Replaced single-text inputs with preset quick-toggle chips and custom `+ Add` removable chips for allergies and medical conditions.
* **Greeting & Profile Sync:** Fixed the Home greeting card to display the user's actual inputted name and wired `ProfileScreen` to pre-populate and save Account and Medical details to `SessionManager` and Cloud Firestore (`AES-256-GCM` encrypted).

### Emergency Look-Up & UI/UX
* **Dark Mode & Contrast:** Replaced hardcoded colors in `LookupScreen` with theme-aware `MaterialTheme.colorScheme` tokens.
* **Cross-Device Student Search:** Added normalized search index fields (`fullNameLower`, `studentNumberNormalized`) in Firestore so responders can look up registered users across devices.
* **Navigation & Responsive Insets:** Fixed the "View all facilities" bottom-nav trap, applied `WindowInsets` for system bars/keyboards, and constrained max width (`640.dp`) for larger screens.
* **Auth Light Mode & Dynamic Font Scaling:** Enforced Light Mode on logout/auth screens and connected the Settings Text Size selector (`0.85x`–`1.30x`) to root `LocalDensity`.

### Clinical Tools, Localization & Routing
* **BE-FAST Stroke Screening:** Replaced the general symptom checker with an interactive Yes/No BE-FAST stroke assessment featuring an urgent high-contrast emergency alert and one-tap 911/SOS actions.
* **Stateful TTS Playback:** Implemented character-offset tracking in `FirstAidModuleScreen` so Pause/Resume continues from the exact spoken position, and wired the Settings Speech Rate **Test** button.
* **Full Tagalog Localization:** Added complete Tagalog translations across all first-aid guides, TTS audio (`fil-PH`), hospital routes, dialogs, and validation messages.
* **STI College Global City Hospital Map:** Upgraded `HospitalsScreen` with GPS-projected polylines, landmarks, travel estimates, and turn-by-turn Google Maps links for all 6 nearby hospitals.
