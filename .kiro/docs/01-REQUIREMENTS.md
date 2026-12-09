# MedKit — System Requirements Document

**Version:** 1.0  
**Date:** December 9, 2026  
**Project:** MedKit Campus Emergency Response Application  
**Institution:** STI College – Global City  

---

## 1. EXECUTIVE SUMMARY

MedKit is a comprehensive Android-based campus emergency response and first-aid guidance system designed to:
- Provide immediate first-aid reference information to students
- Enable rapid emergency incident reporting with SOS activation
- Facilitate real-time communication between students and campus medical/security personnel
- Support coordinated emergency response workflows across Guard and Nurse stations
- Provide institutional oversight and management through Super Admin capabilities

---

## 2. FUNCTIONAL REQUIREMENTS

### 2.1 STUDENT ACCOUNT FEATURES

#### 2.1.1 Authentication & Registration
- **REQ-S-001:** Students shall register using institutional email, student number, and campus affiliation
- **REQ-S-002:** EmailJS OTP verification shall be required for new account creation
- **REQ-S-003:** Trusted device management shall detect new device logins and require security OTP
- **REQ-S-004:** Password recovery shall be available with appropriate security measures
- **REQ-S-005:** Students shall accept terms and conditions during registration
- **REQ-S-006:** Registration shall collect academic level (SHS/College), course/strand, section

#### 2.1.2 Profile Management
- **REQ-S-007:** Students shall maintain basic profile (name, student number, campus)
- **REQ-S-008:** Students shall optionally provide medical profile (blood type, allergies, conditions)
- **REQ-S-009:** Students shall configure multiple emergency contacts with primary designation
- **REQ-S-010:** Students shall be able to edit profile information
- **REQ-S-011:** Profile updates shall synchronize across trusted devices
- **REQ-S-012:** Medical information shall be encrypted at rest

#### 2.1.3 Emergency SOS System
- **REQ-S-013:** Students shall activate SOS with illustrated onboarding tutorial
- **REQ-S-014:** SOS shall include 5-second cancellation countdown to prevent accidental activation
- **REQ-S-015:** SOS shall trigger local alarm overriding silent mode (STREAM_ALARM)
- **REQ-S-016:** SOS shall display emergency medical ID overlay with critical information
- **REQ-S-017:** SOS shall allow campus floor/location selection
- **REQ-S-018:** SOS shall reuse recent floor location (past 5 minutes) when available
- **REQ-S-019:** SOS incident shall be transmitted to Firestore with PENDING status
- **REQ-S-020:** Students shall receive visible confirmation of incident transmission status
- **REQ-S-021:** Students shall receive real-time status updates (acknowledged, assigned, responding)
- **REQ-S-022:** Students shall be able to view active incident status on home dashboard
- **REQ-S-023:** Stopping local siren shall be separate from cancelling remote incident

#### 2.1.4 First-Aid Guidance
- **REQ-S-024:** System shall provide 10 illustrated first-aid modules
- **REQ-S-025:** First-aid content shall be available in English and Tagalog
- **REQ-S-026:** Each module shall include step-by-step instructions with illustrations
- **REQ-S-027:** Text-to-speech narration shall be available with pause/resume controls
- **REQ-S-028:** Narration speed shall be adjustable
- **REQ-S-029:** First-aid modules shall be searchable and filterable by severity
- **REQ-S-030:** First-aid content shall remain accessible offline

#### 2.1.5 Warning Signs Assessment
- **REQ-S-031:** System shall provide warning-sign assessments for 11 emergency conditions
- **REQ-S-032:** Each condition shall have plain-language description
- **REQ-S-033:** Assessment shall include searchable symptom checklists
- **REQ-S-034:** System shall provide appropriate emergency advisories without diagnosis
- **REQ-S-035:** Assessment shall link to relevant first-aid modules
- **REQ-S-036:** Assessment shall display current clinic availability
- **REQ-S-037:** Assessment shall provide emergency messaging shortcuts
- **REQ-S-038:** Assessment shall provide emergency calling shortcuts

#### 2.1.6 Hospital Directory & Navigation
- **REQ-S-039:** System shall maintain directory of 6 nearby hospitals
- **REQ-S-040:** Each hospital entry shall include name, address, emergency contact
- **REQ-S-041:** System shall display interactive OpenStreetMap with campus-to-hospital routes
- **REQ-S-042:** Maps shall support pinch-zoom, pan, and recenter controls
- **REQ-S-043:** System shall provide external navigation handoff to Google Maps
- **REQ-S-044:** Hospital information shall include last-verified timestamp

#### 2.1.7 Emergency Messaging
- **REQ-S-045:** Students shall initiate emergency conversations with Nurse Station
- **REQ-S-046:** Students shall initiate emergency conversations with Guard Station
- **REQ-S-047:** Students shall receive real-time message updates
- **REQ-S-048:** Students shall be able to report their current campus floor
- **REQ-S-049:** Students shall be able to submit bystander reports
- **REQ-S-050:** Students shall see clinic availability status in messaging interface
- **REQ-S-051:** Students shall access emergency chat from home dashboard shortcut

#### 2.1.8 Student Look-Up
- **REQ-S-052:** Students shall search for other registered students by name or number
- **REQ-S-053:** Student look-up shall display basic identity and emergency contact information
- **REQ-S-054:** Student look-up shall not expose clinical medical information to other students

#### 2.1.9 Student Dashboard
- **REQ-S-055:** Home dashboard shall display personalized greeting and campus
- **REQ-S-056:** Dashboard shall show current clinic availability indicator
- **REQ-S-057:** Dashboard shall include prominent SOS button
- **REQ-S-058:** Dashboard shall provide shortcuts to all major features
- **REQ-S-059:** Dashboard shall display active incident status when present
- **REQ-S-060:** Dashboard shall show recent emergency activity preview

---

### 2.2 GUARD STATION FEATURES

#### 2.2.1 Station Authentication
- **REQ-G-001:** Guard Station shall authenticate using hardcoded privileged email
- **REQ-G-002:** System shall present staff profile picker after station authentication
- **REQ-G-003:** Each Guard staff shall authenticate with individual 4-digit PIN
- **REQ-G-004:** System shall enforce progressive PIN lockout (30s, then 30min increments)
- **REQ-G-005:** Guard staff shall be able to request PIN recovery from Super Admin
- **REQ-G-006:** System shall enforce single active device per staff profile
- **REQ-G-007:** Guard staff shall be able to switch profiles or sign out

#### 2.2.2 Staff Profile Management
- **REQ-G-008:** Guard staff profiles shall include name, employee ID, contact info
- **REQ-G-009:** New Guard profiles shall require Super Admin approval
- **REQ-G-010:** Guard staff shall manage their own profile information
- **REQ-G-011:** System shall prevent duplicate employee IDs

#### 2.2.3 Emergency Incident Management
- **REQ-G-012:** Guard dashboard shall display active emergency count
- **REQ-G-013:** Guard staff shall receive real-time SOS notifications
- **REQ-G-014:** Notifications shall function when app is minimized or terminated
- **REQ-G-015:** Guard staff shall be able to acknowledge new incidents
- **REQ-G-016:** Guard staff shall be able to accept incident assignments
- **REQ-G-017:** Guard staff shall update response status (responding, on-scene)
- **REQ-G-018:** Guard staff shall mark incidents as resolved with appropriate authorization
- **REQ-G-019:** Guard staff shall be able to request Nurse assistance
- **REQ-G-020:** Guard staff shall add non-clinical incident notes

#### 2.2.4 Activity Feed
- **REQ-G-021:** Guard Activity shall display incidents filtered by status
- **REQ-G-022:** Activity feed shall support filtering by date, type, floor, responder
- **REQ-G-023:** Activity feed shall auto-archive incidents older than 180 days
- **REQ-G-024:** Guard staff shall access incident detail screens

#### 2.2.5 Student Look-Up
- **REQ-G-025:** Guard staff shall search students by name or student number
- **REQ-G-026:** Guard lookup shall display academic and emergency contact information
- **REQ-G-027:** Guard lookup shall NOT expose clinical medical histories
- **REQ-G-028:** System shall audit Guard access to sensitive records

#### 2.2.6 Duty Management
- **REQ-G-029:** Guard staff shall indicate on-duty/off-duty status
- **REQ-G-030:** System shall track duty session start/end timestamps
- **REQ-G-031:** System shall warn if ending duty with unresolved assigned incidents

---

### 2.3 NURSE STATION FEATURES

#### 2.3.1 Station Authentication
- **REQ-N-001:** Nurse Station shall authenticate using hardcoded privileged email
- **REQ-N-002:** System shall present staff profile picker after station authentication
- **REQ-N-003:** Each Nurse staff shall authenticate with individual 4-digit PIN
- **REQ-N-004:** System shall enforce progressive PIN lockout
- **REQ-N-005:** Nurse staff shall be able to request PIN recovery
- **REQ-N-006:** System shall enforce single active device per staff profile

#### 2.3.2 Clinic Availability Management
- **REQ-N-007:** Nurse staff shall set clinic status (Available/Temporarily Unavailable/Busy/Closed)
- **REQ-N-008:** Clinic status shall be visible to all Students, Guards, and Super Admin
- **REQ-N-009:** System shall record clinic status changes with timestamp and responsible staff
- **REQ-N-010:** Clinic status shall not automatically imply staff availability

#### 2.3.3 Medical Incident Management
- **REQ-N-011:** Nurse dashboard shall display active medical incidents
- **REQ-N-012:** Nurse staff shall receive real-time medical SOS notifications
- **REQ-N-013:** Nurse staff shall acknowledge and accept medical incidents
- **REQ-N-014:** Nurse staff shall access authorized emergency-relevant medical information
- **REQ-N-015:** Nurse staff shall coordinate with Guard personnel
- **REQ-N-016:** Nurse staff shall document clinical observations (authorized notes only)
- **REQ-N-017:** Nurse staff shall record hospital referral information
- **REQ-N-018:** Nurse staff shall close incidents with appropriate documentation

#### 2.3.4 Student Medical Look-Up
- **REQ-N-019:** Nurse staff shall search students with comprehensive medical access
- **REQ-N-020:** Nurse lookup shall display blood type, allergies, conditions, medications
- **REQ-N-021:** System shall clearly distinguish self-reported vs verified information
- **REQ-N-022:** System shall audit Nurse access to medical records
- **REQ-N-023:** Nurse staff shall initiate conversations from lookup screen

#### 2.3.5 Emergency Messaging
- **REQ-N-024:** Nurse staff shall respond to student emergency messages
- **REQ-N-025:** Nurse Messages hub shall display unread count
- **REQ-N-026:** Nurse staff shall access student conversations directly
- **REQ-N-027:** Message threads shall display correct student names

---

### 2.4 SUPER ADMIN FEATURES

#### 2.4.1 Administrative Authentication
- **REQ-SA-001:** Super Admin shall authenticate using privileged email and password
- **REQ-SA-002:** Sensitive admin operations shall require reauthentication
- **REQ-SA-003:** Super Admin shall have secure session management

#### 2.4.2 Overview Dashboard
- **REQ-SA-004:** Overview shall display total registered students
- **REQ-SA-005:** Overview shall show total registered Guard and Nurse personnel
- **REQ-SA-006:** Overview shall display active incident counts
- **REQ-SA-007:** Overview shall show pending PIN recovery requests
- **REQ-SA-008:** Overview shall display current clinic availability
- **REQ-SA-009:** All dashboard statistics shall reflect actual database data
- **REQ-SA-010:** Overview cards shall navigate to respective management screens

#### 2.4.3 Personnel Management
- **REQ-SA-011:** Super Admin shall view searchable staff directory
- **REQ-SA-012:** Super Admin shall approve new staff enrollment requests
- **REQ-SA-013:** Super Admin shall edit staff administrative information
- **REQ-SA-014:** Super Admin shall suspend/reactivate staff accounts
- **REQ-SA-015:** Super Admin shall assign personnel to stations
- **REQ-SA-016:** Super Admin shall archive departed personnel
- **REQ-SA-017:** Personnel records shall not be destructively deleted if linked to incidents

#### 2.4.4 PIN Recovery Management
- **REQ-SA-018:** Super Admin shall view pending PIN recovery requests
- **REQ-SA-019:** Super Admin shall approve or reject recovery requests
- **REQ-SA-020:** System shall prevent duplicate pending requests
- **REQ-SA-021:** PIN recovery shall use secure reset mechanism (not retrieval)
- **REQ-SA-022:** System shall revoke old sessions upon PIN reset
- **REQ-SA-023:** System shall audit all recovery actions

#### 2.4.5 Session & Device Management
- **REQ-SA-024:** Super Admin shall view active staff sessions
- **REQ-SA-025:** Super Admin shall revoke specific staff sessions
- **REQ-SA-026:** Super Admin shall resolve stuck device locks
- **REQ-SA-027:** Session revocation shall force staff reauthentication

#### 2.4.6 Incident Oversight
- **REQ-SA-028:** Super Admin shall view all campus incidents
- **REQ-SA-029:** Incident view shall support search, filter, sort, pagination
- **REQ-SA-030:** Super Admin shall access incident timelines
- **REQ-SA-031:** Super Admin shall reassign incidents when authorized
- **REQ-SA-032:** Super Admin shall NOT silently rewrite clinical notes
- **REQ-SA-033:** Super Admin shall NOT have unrestricted access to medical histories

#### 2.4.7 Student Account Management
- **REQ-SA-034:** Super Admin shall search and view student accounts
- **REQ-SA-035:** Super Admin shall verify student enrollment where applicable
- **REQ-SA-036:** Super Admin shall suspend/reactivate student accounts
- **REQ-SA-037:** Super Admin shall resolve account correction requests
- **REQ-SA-038:** Super Admin shall NOT retrieve student passwords

#### 2.4.8 Audit Logging
- **REQ-SA-039:** System shall audit staff authentication events
- **REQ-SA-040:** System shall audit PIN recovery actions
- **REQ-SA-041:** System shall audit session revocations
- **REQ-SA-042:** System shall audit sensitive record access
- **REQ-SA-043:** System shall audit incident assignments and status changes
- **REQ-SA-044:** Audit logs shall be protected from unauthorized modification
- **REQ-SA-045:** Audit logs shall NOT contain passwords or authentication secrets

#### 2.4.9 Archived Activity
- **REQ-SA-046:** Super Admin shall access incidents archived beyond 180 days
- **REQ-SA-047:** Archived view shall support date range and category filters
- **REQ-SA-048:** Archival shall be controlled backend process (not client-triggered)

#### 2.4.10 Reports & Analytics
- **REQ-SA-049:** System shall generate daily/weekly/monthly incident summaries
- **REQ-SA-050:** Reports shall include incident category distribution
- **REQ-SA-051:** Reports shall calculate average acknowledgment and response times
- **REQ-SA-052:** Reports shall show incidents by campus floor
- **REQ-SA-053:** Reports shall display station workload metrics
- **REQ-SA-054:** Metrics shall be calculated from actual timestamps
- **REQ-SA-055:** Reports shall not expose unnecessary identifiable student information

#### 2.4.11 Campus Configuration
- **REQ-SA-056:** Super Admin shall configure campus name and contact information
- **REQ-SA-057:** Super Admin shall manage building floors and location categories
- **REQ-SA-058:** Super Admin shall configure incident categories
- **REQ-SA-059:** Super Admin shall manage emergency directory
- **REQ-SA-060:** Configuration changes shall propagate to all interfaces

---

## 3. NON-FUNCTIONAL REQUIREMENTS

### 3.1 Security & Privacy
- **REQ-NF-001:** Medical information shall be encrypted at rest (AES-256-GCM)
- **REQ-NF-002:** Network communication shall use HTTPS/TLS
- **REQ-NF-003:** Role-based authorization shall be enforced server-side
- **REQ-NF-004:** Users shall not assign or modify their own privileges
- **REQ-NF-005:** Database security rules shall enforce access restrictions
- **REQ-NF-006:** Authentication credentials shall not be stored in plaintext
- **REQ-NF-007:** System shall implement rate limiting on sensitive operations
- **REQ-NF-008:** System shall redact sensitive information from logs
- **REQ-NF-009:** Application shall comply with Philippine Data Privacy Act (RA 10173)

### 3.2 Reliability & Performance
- **REQ-NF-010:** SOS transmission shall provide visible status feedback
- **REQ-NF-011:** System shall handle duplicate SOS submissions gracefully
- **REQ-NF-012:** Database queries shall use pagination for large datasets
- **REQ-NF-013:** Firestore listeners shall be properly cleaned up
- **REQ-NF-014:** Application shall handle missing Firestore fields safely

### 3.3 Usability & Accessibility
- **REQ-NF-015:** Application shall support English and Tagalog localization
- **REQ-NF-016:** Application shall support adjustable text size
- **REQ-NF-017:** Application shall maintain readable contrast in Light and Dark modes
- **REQ-NF-018:** UI elements shall have appropriate touch target sizes
- **REQ-NF-019:** Screen readers shall receive meaningful content descriptions
- **REQ-NF-020:** Emergency flashing shall respect accessibility considerations

### 3.4 Offline Capability
- **REQ-NF-021:** First-aid reference content shall be available offline
- **REQ-NF-022:** Essential emergency contacts shall be cached
- **REQ-NF-023:** Hospital directory shall be available offline
- **REQ-NF-024:** System shall clearly indicate online/offline status
- **REQ-NF-025:** Failed transmissions shall provide retry mechanisms

### 3.5 Maintainability
- **REQ-NF-026:** Code shall follow consistent Kotlin and Compose conventions
- **REQ-NF-027:** Database schema shall be version-controlled
- **REQ-NF-028:** Configuration shall be centralized (not hardcoded in composables)
- **REQ-NF-029:** Error handling shall be consistent across features

---

## 4. ROLE-BASED PERMISSION MATRIX

| Capability | Student | Guard | Nurse | Super Admin |
|------------|---------|-------|-------|-------------|
| Access first-aid guides | ✓ | ✓ | ✓ | ✓ |
| Manage own profile | ✓ | ✓ | ✓ | ✓ |
| Activate personal SOS | ✓ | Profile | Profile | — |
| Submit bystander reports | ✓ | ✓ | ✓ | Appropriate |
| Access assigned incidents | Own | Authorized | Authorized | Oversight |
| Respond to incidents | — | ✓ | ✓ | Oversight |
| Emergency student messaging | Own threads | Authorized | Authorized | Restricted |
| Student identification lookup | Limited | ✓ | ✓ | Administrative |
| Clinical information access | Own | Minimum | Authorized | Restricted |
| Manage clinic availability | — | View | ✓ | Configure |
| Staff management | — | — | — | ✓ |
| Approve staff enrollment | — | — | — | ✓ |
| Resolve PIN recovery | — | — | — | ✓ |
| Manage device sessions | Own | Own | Own | ✓ |
| View system audit logs | — | Own | Own | ✓ |
| Manage campus settings | — | — | — | ✓ |
| View archived incidents | Own/Appropriate | Authorized | Authorized | ✓ |

---

## 5. ACCEPTANCE CRITERIA

### 5.1 Core Workflow Completion
1. Student can register, verify email, complete profile, and reach dashboard
2. Student can activate SOS, see transmission confirmation, receive status updates
3. Guard staff can authenticate, see new incidents, acknowledge, respond, and resolve
4. Nurse staff can set clinic availability, access medical information, document incidents
5. Super Admin can manage personnel, approve PIN resets, oversee incidents, generate reports
6. Emergency messaging connects Students with Guard/Nurse with real-time updates

### 5.2 Data Integrity
1. All incidents use consistent status values (PENDING/ACKNOWLEDGED/ASSIGNED/RESPONDING/ON_SCENE/RESOLVED/CANCELLED)
2. Medical information is properly encrypted
3. Role permissions are enforced at database level
4. Audit logs accurately track sensitive operations

### 5.3 User Experience
1. All navigation shortcuts function correctly
2. Empty, loading, and error states are handled
3. Light and Dark modes are consistent
4. English and Tagalog localization is complete for principal workflows
5. No placeholder buttons or empty onClick callbacks remain

### 5.4 Security
1. Hardcoded email-based roles are supplemented with appropriate authorization
2. Guards cannot access unrestricted clinical information
3. Super Admins do not have automatic unrestricted medical access
4. Database security rules prevent unauthorized queries

### 5.5 Testing
1. Project builds successfully without compilation errors
2. All four account types can authenticate
3. Major workflows can be tested with synthetic data
4. Multi-device emergency workflow functions correctly

---

## 6. OUT OF SCOPE (PHASE 1)

The following features are valuable but excluded from initial capstone demonstration:

1. Advanced biometric authentication
2. Automated external emergency service integration (actual 911 calls)
3. Live ambulance tracking
4. Real-time hospital bed availability
5. Integration with hospital electronic health records
6. Telemedicine video consultations
7. Automated medication reminders
8. Campus-wide panic button hardware integration
9. Integration with campus CCTV systems
10. Advanced AI-based symptom analysis

---

## 7. ASSUMPTIONS & CONSTRAINTS

### 7.1 Assumptions
1. STI College – Global City has approved deployment of emergency response system
2. Campus Nurse and Guard stations will adopt the application workflow
3. Firebase project is provisioned with adequate quota for prototype use
4. EmailJS service or equivalent is configured for OTP delivery
5. Students have Android devices capable of running the application
6. Campus has adequate WiFi/mobile connectivity
7. Medical content has been reviewed by qualified healthcare professionals
8. Institutional legal and privacy review has been conducted

### 7.2 Constraints
1. Android-only (no iOS version in Phase 1)
2. Single campus deployment (STI Global City)
3. Firebase Firestore as primary database
4. Email-based role assignment during prototype phase
5. Manual staff enrollment approval required
6. 180-day automatic archival is prototype setting (not legal requirement)
7. Demonstration uses synthetic test data only
8. No integration with external hospital systems

---

## 8. REVISION HISTORY

| Version | Date | Author | Description |
|---------|------|--------|-------------|
| 1.0 | 2026-12-09 | Development Team | Initial requirements document |

---

**Document Status:** APPROVED FOR IMPLEMENTATION  
**Next Phase:** Technical Design Document
