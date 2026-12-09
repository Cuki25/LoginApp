# MedKit — Implementation Task Breakdown

**Version:** 1.0  
**Date:** December 9, 2026  
**Project:** MedKit Campus Emergency Response Application  

---

## IMPLEMENTATION PHASES

This document breaks down the complete system implementation into manageable, prioritized tasks with dependencies and acceptance criteria.

**Status Legend:**
- ⬜ Not Started
- 🟨 In Progress
- ✅ Completed
- ⚠️ Blocked

---

## PHASE 1: REPOSITORY STABILIZATION & AUDIT

**Goal:** Understand current state, fix compilation errors, reconcile branches

### Task 1.1: Complete Code Audit
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Audit all files in `app/src/main/java/com/example/loginapp/`
- [ ] Document existing features vs README claims
- [ ] Identify compilation errors
- [ ] Find empty onClick handlers
- [ ] Find TODO comments
- [ ] Map navigation routes to actual screens
- [ ] Check for duplicate implementations
- [ ] Review Firestore field name inconsistencies

**Acceptance Criteria:**
- Audit report document created listing all findings
- Compilation errors identified
- Feature gap analysis completed

---

### Task 1.2: Branch Reconciliation
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Check out `warning-signs-and-step-illustrations` branch
- [ ] Identify WarningSignsScreen implementation
- [ ] Check out `interactive-osm-hospital-maps` branch
- [ ] Identify map implementation differences
- [ ] Document features to selectively integrate
- [ ] Create feature integration plan

**Acceptance Criteria:**
- Features from other branches documented
- Integration strategy defined
- No plan to blindly merge entire branches

**Dependencies:** Task 1.1

---

### Task 1.3: Fix Compilation Errors
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Resolve broken imports
- [ ] Fix missing dependencies
- [ ] Correct navigation route mismatches
- [ ] Fix type errors
- [ ] Ensure all composables compile

**Acceptance Criteria:**
- `./gradlew build` completes successfully
- Zero compilation errors
- All imports resolved

**Dependencies:** Task 1.1

---

### Task 1.4: Create Development Branch
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 15 minutes

**Subtasks:**
- [ ] Create branch `feature/complete-system-integration` from current
- [ ] Document branch strategy
- [ ] Set up for safe development

**Acceptance Criteria:**
- New branch created
- Original branch preserved
- Git history intact

---

## PHASE 2: SECURITY & DATA ARCHITECTURE

**Goal:** Establish secure authentication, proper authorization, consistent database schema

### Task 2.1: Review Existing Authentication
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Review `FirebaseAuthManager.kt` thoroughly
- [ ] Review `AuthViewModel.kt` thoroughly
- [ ] Review `SessionManager.kt` thoroughly
- [ ] Document security vulnerabilities
- [ ] Document improvements needed

**Acceptance Criteria:**
- Security assessment document created
- Vulnerabilities documented
- Improvement plan defined

---

### Task 2.2: Implement Secure PIN Verification
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Add bcrypt dependency (`implementation("org.mindrot:jbcrypt:0.4")`)
- [ ] Create `PinHashUtil.kt` with bcrypt hashing
- [ ] Update staff profile creation to hash PINs
- [ ] Move PIN verification to backend or use secure client checks
- [ ] Implement attempt counting with Firestore transactions
- [ ] Implement progressive lockout logic
- [ ] Test PIN lockout workflow

**Files to Modify:**
- `app/build.gradle.kts`
- New: `data/util/PinHashUtil.kt`
- `ui/admin/StationProfilePickerScreen.kt`
- `ui/admin/AddStationProfileScreen.kt`

**Acceptance Criteria:**
- PINs are bcrypt hashed before storage
- Verification uses hash comparison
- Lockout enforced with server timestamps
- Cannot bypass lockout client-side

**Dependencies:** Task 2.1

---

### Task 2.3: Standardize Firestore Schema
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 6 hours

**Subtasks:**
- [ ] Create `data/models/` package
- [ ] Define `User.kt` data class with encryption markers
- [ ] Define `StaffProfile.kt` data class
- [ ] Define `Incident.kt` with canonical status enum
- [ ] Define `IncidentEvent.kt` for timeline
- [ ] Define `Conversation.kt` and `Message.kt`
- [ ] Define `ClinicStatus.kt`
- [ ] Define `PinResetRequest.kt`
- [ ] Define `AuditLog.kt`
- [ ] Create Firestore converters for each model
- [ ] Update existing code to use new models

**Files to Create:**
- `data/models/User.kt`
- `data/models/StaffProfile.kt`
- `data/models/Incident.kt`
- `data/models/IncidentEvent.kt`
- `data/models/Conversation.kt`
- `data/models/Message.kt`
- `data/models/ClinicStatus.kt`
- `data/models/PinResetRequest.kt`
- `data/models/AuditLog.kt`
- `data/models/IncidentStatus.kt` (enum)

**Acceptance Criteria:**
- All data models defined with clear fields
- Firestore converters handle serialization
- Canonical incident statuses defined
- Field naming consistent across models

**Dependencies:** Task 2.1

---

### Task 2.4: Create Firestore Security Rules
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create `firestore.rules` file
- [ ] Define role-checking helper functions
- [ ] Write rules for `users/` collection
- [ ] Write rules for `staff_profiles/` collection
- [ ] Write rules for `incidents/` collection
- [ ] Write rules for `conversations/` collection
- [ ] Write rules for `clinic_status/` collection
- [ ] Write rules for `audit_logs/` collection (read-only for most)
- [ ] Write rules for `pin_reset_requests/`
- [ ] Test rules with Firebase Emulator Suite

**File to Create:**
- `firestore.rules`

**Acceptance Criteria:**
- Rules prevent unauthorized data access
- Students can only read own profiles
- Guard cannot access unrestricted medical data
- Nurse has authorized medical access
- Super Admin has oversight (with audit)
- Rules tested in emulator

**Dependencies:** Task 2.3

---

### Task 2.5: Implement Repositories
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 8 hours

**Subtasks:**
- [ ] Create `data/repository/StudentRepository.kt`
- [ ] Create `data/repository/StaffRepository.kt`
- [ ] Create `data/repository/IncidentRepository.kt`
- [ ] Create `data/repository/MessagingRepository.kt`
- [ ] Create `data/repository/ClinicRepository.kt`
- [ ] Create `data/repository/AdminRepository.kt`
- [ ] Create `data/repository/AuditRepository.kt`
- [ ] Implement CRUD operations with proper error handling
- [ ] Add caching where appropriate
- [ ] Add pagination support

**Files to Create:**
- `data/repository/StudentRepository.kt`
- `data/repository/StaffRepository.kt`
- `data/repository/IncidentRepository.kt`
- `data/repository/MessagingRepository.kt`
- `data/repository/ClinicRepository.kt`
- `data/repository/AdminRepository.kt`
- `data/repository/AuditRepository.kt`

**Acceptance Criteria:**
- All repositories follow consistent patterns
- Error handling is comprehensive
- Loading states are managed
- Repositories can be unit tested

**Dependencies:** Task 2.3

---

### Task 2.6: Migrate Existing Data
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Create migration script for incident status (ACTIVE → PENDING)
- [ ] Create migration script for field name normalization
- [ ] Test migration on dev Firestore
- [ ] Document migration process
- [ ] Add schemaVersion field to documents

**Files to Create:**
- `scripts/migrate_incident_statuses.kt` (or standalone script)

**Acceptance Criteria:**
- Legacy incidents migrated safely
- No data loss
- Migration is idempotent (can run multiple times)
- Rollback strategy documented

**Dependencies:** Task 2.3, Task 2.4

---

## PHASE 3: EMERGENCY RESPONSE INTEGRATION

**Goal:** Complete SOS lifecycle, messaging, notifications

### Task 3.1: Standardize Incident Creation
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Review existing SOS activation code
- [ ] Update to use canonical Incident model
- [ ] Ensure status starts as PENDING
- [ ] Add incident ID generation (INC-YYYYMMDD-NNN)
- [ ] Add server timestamp for createdAt
- [ ] Link to conversation
- [ ] Prevent duplicate submissions (debounce + transaction)
- [ ] Provide visible transmission status feedback

**Files to Modify:**
- `ui/sos/SosAlertOverlay.kt` (or wherever SOS submit happens)
- `data/repository/IncidentRepository.kt`

**Acceptance Criteria:**
- Incident document created with correct fields
- Status is PENDING
- Server timestamp used
- Duplicate prevention works
- Student sees "Incident reported" confirmation

**Dependencies:** Phase 2 complete

---

### Task 3.2: Implement Status Transition Logic
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create `IncidentViewModel.kt`
- [ ] Implement acknowledgment action
- [ ] Implement assignment action
- [ ] Implement status update actions (responding, on-scene, resolved)
- [ ] Validate allowed transitions
- [ ] Record each transition as IncidentEvent in subcollection
- [ ] Update incident timestamps (acknowledgedAt, assignedAt, etc.)
- [ ] Use Firestore transactions for atomic updates

**Files to Create/Modify:**
- New: `ui/viewmodels/IncidentViewModel.kt`
- `data/repository/IncidentRepository.kt`

**Acceptance Criteria:**
- Only valid status transitions allowed
- Each transition creates event record
- Timestamps properly recorded
- Atomic updates prevent race conditions

**Dependencies:** Task 3.1

---

### Task 3.3: Real-Time Incident Updates
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Implement Firestore snapshot listener in IncidentRepository
- [ ] Student screen observes own incident updates
- [ ] Guard/Nurse screens observe assigned incidents
- [ ] Display current status prominently
- [ ] Show status change timeline
- [ ] Properly remove listeners on cleanup

**Files to Modify:**
- `data/repository/IncidentRepository.kt`
- Student incident status screen
- Guard/Nurse incident detail screens

**Acceptance Criteria:**
- Status updates appear in real-time
- No memory leaks from listeners
- UI shows current status correctly
- Timeline shows all events

**Dependencies:** Task 3.2

---

### Task 3.4: Complete Emergency Messaging
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 6 hours

**Subtasks:**
- [ ] Review existing `EmergencyChatScreen.kt`
- [ ] Implement conversation creation (student-to-nurse, student-to-guard)
- [ ] Implement message sending with proper conversation model
- [ ] Link conversations to incidents
- [ ] Display unread counts
- [ ] Fix incorrect sender name bug (messages showing staff name instead of student)
- [ ] Implement read receipts
- [ ] Add floor location selector in message compose
- [ ] Add "reporting for someone else" toggle
- [ ] Connect to Student navigation (shortcut from home)

**Files to Modify:**
- `ui/chat/EmergencyChatScreen.kt`
- `data/repository/MessagingRepository.kt`
- `ui/main/MainAppScaffold.kt` (add navigation)
- `ui/home/HomeScreen.kt` (add shortcut)

**Acceptance Criteria:**
- Students can initiate conversations
- Staff can respond
- Real-time message updates
- Unread counts accurate
- Sender names display correctly
- Linked to incident when applicable

**Dependencies:** Task 3.1

---

### Task 3.5: Implement Notifications (FCM or Service)
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 8 hours

**Subtasks:**
- [ ] Research if StationAlertForegroundService exists
- [ ] If not: Implement Firebase Cloud Messaging
  - [ ] Add FCM dependency
  - [ ] Create notification channels
  - [ ] Implement `MyFirebaseMessagingService`
  - [ ] Handle foreground, background, terminated states
  - [ ] Store FCM tokens in staff sessions
- [ ] OR: Implement foreground service with Firestore listener
  - [ ] Create `StationAlertForegroundService`
  - [ ] Listen for new PENDING incidents
  - [ ] Play alarm sound
  - [ ] Show heads-up notification
- [ ] Create high-priority emergency notification
- [ ] Test notifications in all app states
- [ ] Add test notification button (simulated alert)

**Files to Create/Modify:**
- New: `service/StationAlertForegroundService.kt` OR
- New: `service/MyFirebaseMessagingService.kt`
- New: `util/NotificationChannels.kt`
- `ui/admin/AdminHomeScreen.kt` (test notification button)

**Acceptance Criteria:**
- Guard/Nurse devices receive notifications for new incidents
- Notifications work when app is minimized/terminated
- Alarm sound plays
- Test mode does not create real incidents
- Notification leads to incident detail when tapped

**Dependencies:** Task 3.1

---

## PHASE 4: GUARD & NURSE COMPLETION

**Goal:** Operational incident management, messaging, lookup

### Task 4.1: Complete Guard Home Dashboard
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Display personalized greeting with staff name
- [ ] Show station identity
- [ ] Display notification readiness indicator
- [ ] Show active emergency count (from Firestore)
- [ ] Show unacknowledged incident count
- [ ] Display duty status toggle
- [ ] Show recent emergency activity (5 most recent)
- [ ] Add quick emergency contact shortcuts
- [ ] Add navigation shortcuts (Lookup, Messages, Hospitals)
- [ ] Handle empty state properly

**Files to Modify:**
- `ui/admin/AdminHomeScreen.kt` (or create `GuardHomeScreen.kt`)

**Acceptance Criteria:**
- Dashboard displays real data (not hardcoded)
- Empty state shows "No active incidents"
- All shortcuts navigate correctly
- Duty status updates Firestore

**Dependencies:** Phase 3 complete

---

### Task 4.2: Complete Guard Activity Feed
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 5 hours

**Subtasks:**
- [ ] Implement incident feed with tabs/filters
  - [ ] New (PENDING, ACKNOWLEDGED)
  - [ ] Assigned (ASSIGNED, RESPONDING, ON_SCENE)
  - [ ] Resolved
  - [ ] Cancelled
- [ ] Add date range filter
- [ ] Add floor filter
- [ ] Add incident type filter
- [ ] Implement pagination (20 per page)
- [ ] Display incident cards with key info
- [ ] Navigate to incident detail on tap
- [ ] Implement 180-day auto-archive query filter

**Files to Modify:**
- `ui/admin/AdminActivityScreen.kt`
- Create: `ui/guard/GuardActivityScreen.kt`

**Acceptance Criteria:**
- Filters work correctly
- Pagination loads more incidents
- Only incidents for Guard station shown (where applicable)
- Archive query excludes old incidents

**Dependencies:** Task 4.1

---

### Task 4.3: Create Guard Incident Detail Screen
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 5 hours

**Subtasks:**
- [ ] Create `GuardIncidentDetailScreen.kt`
- [ ] Display incident reference number
- [ ] Show student information (academic + emergency contact only)
- [ ] Show reported location (floor, room, description)
- [ ] Display current status
- [ ] Show incident timeline (events)
- [ ] Add action buttons:
  - [ ] Acknowledge incident
  - [ ] Accept assignment
  - [ ] Update status (responding, on-scene)
  - [ ] Request Nurse assistance
  - [ ] Add operational note
  - [ ] Mark resolved
- [ ] Add "Contact Student" shortcut (open conversation)
- [ ] Validate authorized actions (only assigned staff can update)

**Files to Create:**
- `ui/guard/GuardIncidentDetailScreen.kt`

**Acceptance Criteria:**
- All incident information displayed
- Actions update Firestore correctly
- Status transitions validated
- Only assigned staff can perform certain actions
- Timeline updates in real-time

**Dependencies:** Task 4.2

---

### Task 4.4: Complete Guard Student Lookup
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Implement search by student name (case-insensitive)
- [ ] Implement search by student number
- [ ] Display results with:
  - [ ] Name
  - [ ] Student number
  - [ ] Course/strand
  - [ ] Section
  - [ ] Emergency contact name and phone
- [ ] Do NOT display medical information
- [ ] Implement pagination
- [ ] Log lookup in audit_logs
- [ ] Add empty state for no results

**Files to Modify:**
- `ui/admin/AdminLookupScreen.kt` (or create Guard-specific)

**Acceptance Criteria:**
- Search works correctly
- Only authorized information displayed
- Medical fields NOT visible
- Audit log entry created
- Performance acceptable (indexed queries)

**Dependencies:** Phase 2 complete

---

### Task 4.5: Complete Nurse Home Dashboard
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Display personalized greeting
- [ ] Show clinic availability status
- [ ] Add clinic status toggle (Available/Temporarily Unavailable/Busy/Closed)
- [ ] Display duty status
- [ ] Show active medical incidents count
- [ ] Show pending messages count
- [ ] Display assigned incidents
- [ ] Show recent activity preview
- [ ] Add navigation shortcuts

**Files to Modify:**
- Create: `ui/nurse/NurseHomeScreen.kt`
- `data/repository/ClinicRepository.kt`

**Acceptance Criteria:**
- Dashboard displays real data
- Clinic status updates sync across all users
- Empty states handled
- All shortcuts work

**Dependencies:** Task 4.1

---

### Task 4.6: Complete Nurse Medical Lookup
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Implement search with comprehensive medical access
- [ ] Display:
  - [ ] Student identity
  - [ ] Academic information
  - [ ] Blood type (decrypt if encrypted)
  - [ ] Allergies (decrypt)
  - [ ] Medical conditions (decrypt)
  - [ ] Medications (decrypt)
  - [ ] Emergency contacts
  - [ ] Profile last updated timestamp
- [ ] Distinguish self-reported vs verified information
- [ ] Add "Message Student" button
- [ ] Log access in audit_logs

**Files to Create:**
- `ui/nurse/NurseLookupScreen.kt`

**Acceptance Criteria:**
- Authorized medical information displayed
- Encryption properly handled
- Disclaimer about self-reported data shown
- Audit log created
- Can initiate conversation from lookup

**Dependencies:** Phase 2 complete

---

### Task 4.7: Nurse Messages Hub
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Create conversation list screen
- [ ] Display unread count per conversation
- [ ] Show student name correctly
- [ ] Show last message preview
- [ ] Navigate to conversation on tap
- [ ] Fix "Message Student" navigation (pass studentUid)
- [ ] Implement real-time conversation updates

**Files to Modify:**
- `ui/admin/AdminMessagesScreen.kt` (or create Nurse-specific)

**Acceptance Criteria:**
- Conversation list displays correctly
- Unread counts accurate
- Student names correct (not staff names)
- Navigation passes correct parameters
- Real-time updates work

**Dependencies:** Task 3.4

---

### Task 4.8: Duty Management
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Add duty status field to StaffProfile
- [ ] Implement "Start Duty" / "End Duty" actions
- [ ] Record duty session timestamps
- [ ] Warn if ending duty with unresolved assigned incidents
- [ ] Display duty history in profile
- [ ] Allow Super Admin to view duty records

**Files to Modify:**
- `data/models/StaffProfile.kt`
- `data/repository/StaffRepository.kt`
- `ui/admin/AdminProfileScreen.kt`

**Acceptance Criteria:**
- Duty status persists across devices
- Timestamps recorded with server time
- Warning shown for unresolved incidents
- History retrievable

**Dependencies:** Phase 2 complete

---

## PHASE 5: SUPER ADMIN EXPANSION

**Goal:** Transform Super Admin into comprehensive management console

### Task 5.1: Redesign Super Admin Navigation
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Design navigation structure (tabs vs drawer vs hybrid)
- [ ] Create `SuperAdminMainScaffold.kt`
- [ ] Implement primary destinations:
  - [ ] Overview
  - [ ] Incidents
  - [ ] Personnel
  - [ ] Students
  - [ ] Management (with subdestinations)
  - [ ] Audit Logs
  - [ ] Reports
  - [ ] Profile
- [ ] Update routes in AppNavigation.kt
- [ ] Migrate existing SuperAdminDashboard content

**Files to Create/Modify:**
- Create: `ui/superadmin/SuperAdminMainScaffold.kt`
- Modify: `ui/dashboard/SuperAdminDashboard.kt`
- Modify: `ui/AppNavigation.kt`

**Acceptance Criteria:**
- All destinations navigable
- Consistent navigation UX
- Current content migrated
- No broken routes

**Dependencies:** None (can start early)

---

### Task 5.2: Super Admin Overview Dashboard
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 6 hours

**Subtasks:**
- [ ] Create `SuperAdminOverviewScreen.kt`
- [ ] Query and display real statistics:
  - [ ] Total registered students (count from users/)
  - [ ] Active student accounts (where accountStatus=active)
  - [ ] Total Guard personnel
  - [ ] Total Nurse personnel
  - [ ] Staff currently on duty
  - [ ] Active incidents (status not RESOLVED/CANCELLED)
  - [ ] Unacknowledged incidents
  - [ ] Responding incidents
  - [ ] Incidents resolved today
  - [ ] Pending PIN recovery requests
  - [ ] Current clinic availability
- [ ] Display cards that navigate to detail screens
- [ ] Add simple charts (incident trends, distribution)
- [ ] Implement loading skeletons
- [ ] Handle empty states
- [ ] Add pull-to-refresh

**Files to Create:**
- `ui/superadmin/SuperAdminOverviewScreen.kt`
- `ui/viewmodels/SuperAdminViewModel.kt`

**Acceptance Criteria:**
- All statistics reflect real database counts
- No hardcoded numbers
- Loading states shown
- Cards navigate to relevant screens
- Refresh updates data

**Dependencies:** Phase 2 complete

---

### Task 5.3: Personnel Management Module
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 8 hours

**Subtasks:**
- [ ] Create `SuperAdminPersonnelScreen.kt`
- [ ] Implement staff directory list
- [ ] Add search by name or employee ID
- [ ] Add filters (Guard/Nurse, Active/Suspended/Pending)
- [ ] Display staff profile details
- [ ] Implement actions:
  - [ ] Approve pending enrollment
  - [ ] Edit staff information
  - [ ] Suspend account
  - [ ] Reactivate account
  - [ ] Archive (soft delete)
  - [ ] View activity history
  - [ ] Revoke sessions
- [ ] Confirm destructive actions
- [ ] Log all actions in audit_logs

**Files to Create:**
- `ui/superadmin/SuperAdminPersonnelScreen.kt`
- `ui/superadmin/StaffDetailDialog.kt`

**Acceptance Criteria:**
- Directory displays all staff
- Search and filters work
- All actions update Firestore correctly
- Confirmations prevent accidents
- Audit logs created

**Dependencies:** Task 5.1, Phase 2

---

### Task 5.4: Station Management Module
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create `SuperAdminStationScreen.kt`
- [ ] Display Guard Station configuration
- [ ] Display Nurse Station configuration
- [ ] Show assigned personnel for each station
- [ ] Allow editing station details:
  - [ ] Display name
  - [ ] Contact information
  - [ ] Operating hours
  - [ ] Authorized devices
- [ ] Show current availability/readiness
- [ ] Log configuration changes

**Files to Create:**
- `ui/superadmin/SuperAdminStationScreen.kt`

**Acceptance Criteria:**
- Both stations manageable
- Configuration updates persist
- Assigned personnel list accurate
- Changes logged

**Dependencies:** Task 5.3

---

### Task 5.5: PIN Recovery Management
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Review existing PIN reset functionality
- [ ] Display pending requests list
- [ ] Display completed requests (approved/rejected)
- [ ] Show request details (staff name, employee ID, date)
- [ ] Implement approval workflow:
  - [ ] Generate new temporary PIN or allow staff to set new PIN
  - [ ] Update pinHash in staff_profiles
  - [ ] Revoke existing session
  - [ ] Mark request as completed
  - [ ] Notify staff (if notification system ready)
- [ ] Implement rejection workflow
- [ ] Prevent duplicate pending requests
- [ ] Log all actions

**Files to Modify:**
- Existing PIN reset screens
- `data/repository/AdminRepository.kt`

**Acceptance Criteria:**
- Pending requests displayed
- Approval generates secure new PIN
- Old sessions revoked
- Duplicate requests prevented
- Audit trail complete

**Dependencies:** Task 5.3

---

### Task 5.6: Device & Session Management
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create `SuperAdminSessionsScreen.kt`
- [ ] Display active sessions for all staff
- [ ] Show: staff name, device ID/label, session creation, last activity
- [ ] Implement session revocation
- [ ] Implement "resolve stuck device lock" action
- [ ] Confirm before revocation
- [ ] Log all session actions

**Files to Create:**
- `ui/superadmin/SuperAdminSessionsScreen.kt`

**Acceptance Criteria:**
- All active sessions visible
- Revocation forces reauthentication
- Stuck locks resolvable
- Actions logged

**Dependencies:** Task 5.3

---

### Task 5.7: Campus-Wide Incident Oversight
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 5 hours

**Subtasks:**
- [ ] Create `SuperAdminIncidentsScreen.kt`
- [ ] Display all incidents (not filtered by station)
- [ ] Add filters: status, date range, floor, assigned station
- [ ] Implement search by incident ID or student name
- [ ] Add sorting (date, status, priority)
- [ ] Implement pagination
- [ ] Show incident detail with full timeline
- [ ] Allow reassignment (with confirmation)
- [ ] Do NOT allow rewriting clinical notes
- [ ] Show linked conversation

**Files to Create:**
- `ui/superadmin/SuperAdminIncidentsScreen.kt`

**Acceptance Criteria:**
- All incidents visible (oversight role)
- Filters and search work
- Reassignment updates correctly
- Timeline preserved
- Cannot silently alter history

**Dependencies:** Task 5.1, Phase 3

---

### Task 5.8: Student Account Management
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 5 hours

**Subtasks:**
- [ ] Create `SuperAdminStudentsScreen.kt`
- [ ] Display student directory
- [ ] Implement search by name or student number
- [ ] Add filters (campus, academic level, account status)
- [ ] Display student details (academic info only by default)
- [ ] Implement actions:
  - [ ] Verify enrollment (if verification process exists)
  - [ ] Suspend account
  - [ ] Reactivate account
  - [ ] View correction requests
  - [ ] View deletion requests
- [ ] Do NOT allow retrieving passwords
- [ ] Do NOT show unrestricted medical info
- [ ] Log sensitive actions

**Files to Create:**
- `ui/superadmin/SuperAdminStudentsScreen.kt`

**Acceptance Criteria:**
- Student directory functional
- Search and filters work
- Actions update user documents
- Medical info not exposed without specific authorization
- Audit logs created

**Dependencies:** Task 5.1, Phase 2

---

### Task 5.9: Audit Logs Module
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create `SuperAdminAuditLogsScreen.kt`
- [ ] Display audit log entries
- [ ] Add filters: event type, actor role, date range, outcome
- [ ] Implement search by actor name or target resource
- [ ] Display log details (timestamp, actor, action, outcome, metadata)
- [ ] Implement pagination
- [ ] Do NOT allow modification or deletion of audit logs
- [ ] Add export functionality (CSV) where feasible

**Files to Create:**
- `ui/superadmin/SuperAdminAuditLogsScreen.kt`

**Acceptance Criteria:**
- All audit logs visible
- Filters work correctly
- Logs are read-only
- Pagination handles large datasets
- Export works (or documented as future feature)

**Dependencies:** Task 5.1, Phase 2

---

### Task 5.10: Archived Activity Module
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Create `SuperAdminArchivedActivityScreen.kt`
- [ ] Query incidents where archived=true or createdAt > 180 days ago
- [ ] Display archived incidents with filters
- [ ] Show full incident details and timeline
- [ ] Allow viewing linked conversations (if archived)
- [ ] Implement pagination

**Files to Create:**
- `ui/superadmin/SuperAdminArchivedActivityScreen.kt`

**Acceptance Criteria:**
- Archived incidents retrievable
- Filters work
- Full history preserved
- Pagination works

**Dependencies:** Task 5.7

---

### Task 5.11: Reports & Analytics Module
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 6 hours

**Subtasks:**
- [ ] Create `SuperAdminReportsScreen.kt`
- [ ] Implement report generation:
  - [ ] Daily incident summary
  - [ ] Weekly summary
  - [ ] Monthly summary
  - [ ] Incident category distribution
  - [ ] Average acknowledgment time
  - [ ] Average response time
  - [ ] Resolution time analysis
  - [ ] Incidents by floor
  - [ ] Station workload comparison
  - [ ] Staff response activity
- [ ] Calculate metrics from actual timestamps
- [ ] Handle incomplete data gracefully
- [ ] Display charts (bar, line, pie)
- [ ] Add date range selector
- [ ] Implement export (CSV or PDF) where feasible

**Files to Create:**
- `ui/superadmin/SuperAdminReportsScreen.kt`
- `ui/viewmodels/ReportsViewModel.kt`
- `data/repository/ReportsRepository.kt`

**Acceptance Criteria:**
- All metrics calculated from real data
- Charts display correctly
- Date ranges work
- Export functional (or documented)
- Performance acceptable

**Dependencies:** Task 5.1, Phase 3

---

### Task 5.12: Emergency Directory Management
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Create `SuperAdminEmergencyDirectoryScreen.kt`
- [ ] Allow editing:
  - [ ] Campus clinic number
  - [ ] Guard Station number
  - [ ] Campus emergency hotline
  - [ ] Hospital directory entries
  - [ ] Emergency service numbers (911, etc.)
- [ ] Add verification timestamps
- [ ] Record responsible administrator
- [ ] Sync changes to student/staff interfaces
- [ ] Warn against incorrect emergency numbers

**Files to Create:**
- `ui/superadmin/SuperAdminEmergencyDirectoryScreen.kt`

**Acceptance Criteria:**
- All emergency contacts editable
- Changes persist and propagate
- Verification timestamps recorded
- Warnings for critical changes

**Dependencies:** Task 5.1

---

### Task 5.13: Campus Configuration Module
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create `SuperAdminCampusConfigScreen.kt`
- [ ] Allow configuring:
  - [ ] Campus name
  - [ ] Campus ID
  - [ ] Building floors list
  - [ ] Room/location categories
  - [ ] Incident categories
  - [ ] Clinic operating hours
  - [ ] Station operating hours
  - [ ] Retention period (default 180 days)
  - [ ] Application announcements
- [ ] Store in `campus_config` or `app_settings` collection
- [ ] Centralize access via ConfigRepository
- [ ] Sync changes across app

**Files to Create:**
- `ui/superadmin/SuperAdminCampusConfigScreen.kt`
- `data/repository/ConfigRepository.kt`

**Acceptance Criteria:**
- All settings configurable
- Changes persist
- Other screens use centralized config
- No hardcoded campus values remain

**Dependencies:** Task 5.1

---

## PHASE 6: STUDENT EXPERIENCE COMPLETION

**Goal:** Polish student features, connect shortcuts, improve usability

### Task 6.1: Complete Student Home Dashboard
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Review existing HomeScreen.kt
- [ ] Add personalized greeting with student name
- [ ] Display campus name
- [ ] Show clinic availability indicator (from Firestore)
- [ ] Ensure SOS button is prominent
- [ ] Add emergency messaging shortcut (navigate to EmergencyChatScreen)
- [ ] Add warning signs shortcut
- [ ] Add first-aid shortcut
- [ ] Add student lookup shortcut (fix empty onClick if needed)
- [ ] Add hospital directory shortcut
- [ ] Add speed dial shortcut
- [ ] Display active incident status card (if student has active incident)
- [ ] Show recent emergency activity preview
- [ ] Add emergency disclaimer

**Files to Modify:**
- `ui/home/HomeScreen.kt`
- `ui/main/MainAppScaffold.kt`

**Acceptance Criteria:**
- All shortcuts navigate correctly
- Clinic status updates in real-time
- Active incident card shows current status
- Empty state when no active incident
- Disclaimer visible

**Dependencies:** Phase 3 complete

---

### Task 6.2: Integrate Warning Signs Assessment
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Check if WarningSignsScreen exists in warning-signs branch
- [ ] If exists: integrate into current branch
- [ ] If not: create WarningSignsScreen with 11 emergency conditions
- [ ] Implement searchable condition directory
- [ ] Add plain-language descriptions
- [ ] Add symptom checklists
- [ ] Display appropriate emergency advisories (not diagnosis)
- [ ] Link to relevant first-aid modules
- [ ] Show clinic availability
- [ ] Add emergency messaging shortcut
- [ ] Add emergency calling shortcut
- [ ] Add campus floor selector
- [ ] Add navigation route
- [ ] Connect from HomeScreen

**Files to Create/Modify:**
- Potentially: `ui/warningsigns/WarningSignsScreen.kt`
- `ui/AppNavigation.kt`
- `ui/home/HomeScreen.kt`

**Acceptance Criteria:**
- All 11 conditions documented
- Search works
- Advisories clear (no false diagnosis)
- Links to first-aid work
- Clinic status displayed
- Floor selector functional

**Dependencies:** Task 6.1

---

### Task 6.3: Integrate Interactive Hospital Maps
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 5 hours

**Subtasks:**
- [ ] Check interactive-osm-hospital-maps branch
- [ ] Review OpenStreetMap implementation
- [ ] Integrate into HospitalsScreen
- [ ] Ensure osmdroid dependency present
- [ ] Display campus marker
- [ ] Display hospital markers
- [ ] Draw route polylines
- [ ] Implement pinch-zoom
- [ ] Add recenter control
- [ ] Provide external navigation handoff (Google Maps intent)
- [ ] Handle loading and connectivity states
- [ ] Add OpenStreetMap attribution

**Files to Modify:**
- `ui/hospitals/HospitalsScreen.kt`
- `app/build.gradle.kts` (if osmdroid missing)

**Acceptance Criteria:**
- Interactive map displays correctly
- Routes shown from campus to hospitals
- Zoom and pan work
- Recenter returns to campus
- Google Maps handoff works
- Attribution present

**Dependencies:** None (can be done independently)

---

### Task 6.4: Complete Student Profile Management
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Review existing profile screens
- [ ] Implement profile edit functionality
- [ ] Allow editing: name, contact, academic info, medical profile
- [ ] Implement emergency contact management (add/edit/remove)
- [ ] Add validation for all fields
- [ ] Show saving indicators
- [ ] Show success/error feedback
- [ ] Sync changes across devices

**Files to Modify:**
- Student profile screens
- `data/repository/StudentRepository.kt`

**Acceptance Criteria:**
- All editable fields work
- Validation prevents invalid data
- Changes persist
- Success feedback shown
- Errors handled gracefully

**Dependencies:** Phase 2

---

### Task 6.5: Complete Student Account Settings
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Create student settings screen
- [ ] Implement change password
- [ ] Add trusted device list
- [ ] Add active sessions view (if multi-device)
- [ ] Add notification preferences
- [ ] Add language selector (English/Tagalog)
- [ ] Add theme selector (Light/Dark/System)
- [ ] Add text size adjustment
- [ ] Add privacy information link
- [ ] Add terms and conditions link
- [ ] Add contact support
- [ ] Add sign out

**Files to Create:**
- `ui/student/StudentSettingsScreen.kt`

**Acceptance Criteria:**
- All settings functional
- Password change requires reauthentication
- Preferences persist
- Sign out clears session

**Dependencies:** None (can be done independently)

---

### Task 6.6: Student Look-Up Permissions
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Review student lookup implementation
- [ ] Ensure students see limited info (identity + emergency contact)
- [ ] Ensure medical info NOT exposed to other students
- [ ] Ensure Firestore rules enforce this
- [ ] Test unauthorized access attempts

**Files to Modify:**
- `ui/lookup/LookupScreen.kt`
- `firestore.rules`

**Acceptance Criteria:**
- Students can search other students
- Medical info not visible
- Firestore rules tested and enforced

**Dependencies:** Phase 2

---

## PHASE 7: UI/UX POLISH & CONSISTENCY

**Goal:** Design system, loading/error/empty states, accessibility, localization

### Task 7.1: Create Design System
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 6 hours

**Subtasks:**
- [ ] Create `ui/theme/Spacing.kt` (consistent spacing values)
- [ ] Create `ui/theme/Shapes.kt` (consistent corner radii)
- [ ] Review `ui/theme/Color.kt` (ensure contrast in Light/Dark)
- [ ] Review `ui/theme/Typography.kt` (consistent text styles)
- [ ] Create reusable component library:
  - [ ] MedKitCard
  - [ ] MedKitButton (review existing)
  - [ ] MedKitTextField (review existing)
  - [ ] MedKitTopAppBar
  - [ ] StatusChip
  - [ ] IncidentCard
  - [ ] EmptyState
  - [ ] LoadingIndicator
  - [ ] ErrorDisplay
- [ ] Document design system in `ui/theme/README.md`

**Files to Create/Modify:**
- `ui/theme/Spacing.kt`
- `ui/theme/Shapes.kt`
- `ui/components/` (various reusable components)
- `ui/theme/README.md`

**Acceptance Criteria:**
- Consistent spacing throughout app
- Reusable components documented
- Light and Dark mode both tested
- Contrast meets WCAG AA minimums

**Dependencies:** None (can start early)

---

### Task 7.2: Implement Loading/Error/Empty States
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Review all screens for missing states
- [ ] Implement LoadingScreen composable
- [ ] Implement ErrorScreen composable with retry
- [ ] Implement EmptyState composable
- [ ] Update all ViewModels to emit UiState
- [ ] Update all screens to handle UiState variants
- [ ] Test all error scenarios

**Files to Create/Modify:**
- `ui/components/UiStateHandler.kt`
- `ui/components/LoadingScreen.kt`
- `ui/components/ErrorScreen.kt`
- `ui/components/EmptyState.kt`
- All ViewModel files
- All screen files

**Acceptance Criteria:**
- Every screen has loading state
- Every screen has error state with retry
- Every list has empty state
- No silent failures

**Dependencies:** Task 7.1

---

### Task 7.3: Complete English/Tagalog Localization
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 6 hours

**Subtasks:**
- [ ] Audit all hardcoded strings
- [ ] Move strings to `res/values/strings.xml`
- [ ] Create `res/values-fil/strings.xml`
- [ ] Translate all strings to Tagalog
- [ ] Update all composables to use stringResource()
- [ ] Test language switching
- [ ] Ensure text fits in both languages
- [ ] Review first-aid content (already has English/Tagalog)

**Files to Modify:**
- `res/values/strings.xml`
- Create: `res/values-fil/strings.xml`
- All composable files with hardcoded strings

**Acceptance Criteria:**
- Zero hardcoded user-facing strings
- Complete Tagalog translations
- Language switch works
- Text fits in UI for both languages

**Dependencies:** None (can be done independently)

---

### Task 7.4: Accessibility Improvements
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 4 hours

**Subtasks:**
- [ ] Add contentDescription to all icons
- [ ] Add semantics to all interactive elements
- [ ] Test with TalkBack screen reader
- [ ] Ensure minimum touch target sizes (48dp)
- [ ] Review color contrast (WCAG AA)
- [ ] Add accessibility labels to form fields
- [ ] Review emergency flashing (reduce intensity if needed)
- [ ] Ensure text-to-speech controls are accessible

**Files to Modify:**
- All composable files

**Acceptance Criteria:**
- TalkBack can navigate entire app
- All buttons have descriptions
- Touch targets meet minimum size
- Contrast meets WCAG AA
- Flashing respects accessibility

**Dependencies:** Task 7.1

---

### Task 7.5: Responsive Layout & Screen Sizes
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Test on different screen sizes (phone, tablet)
- [ ] Ensure text scales with user preference
- [ ] Fix any layout overflow issues
- [ ] Ensure keyboard doesn't overlap input fields
- [ ] Test landscape orientation
- [ ] Add adaptive layouts where appropriate

**Files to Modify:**
- Screens with layout issues

**Acceptance Criteria:**
- App works on small phones (5-inch)
- App works on tablets (10-inch)
- Text scaling works up to 200%
- Keyboard doesn't cover inputs
- Landscape orientation acceptable

**Dependencies:** Task 7.1

---

### Task 7.6: Remove Placeholder Functionality
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Search for empty onClick handlers
- [ ] Search for TODO comments
- [ ] Remove or implement placeholder features
- [ ] Remove fake/hardcoded statistics
- [ ] Remove decorative non-functional buttons

**Files to Modify:**
- Various files with placeholders

**Acceptance Criteria:**
- Zero empty onClick handlers
- All TODO comments addressed or removed
- No fake statistics displayed
- Every button does something meaningful

**Dependencies:** Previous phases

---

## PHASE 8: TESTING & VERIFICATION

**Goal:** Comprehensive testing, bug fixes, final verification

### Task 8.1: Build Verification
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 1 hour

**Subtasks:**
- [ ] Run `./gradlew clean`
- [ ] Run `./gradlew build --no-daemon`
- [ ] Fix any compilation errors
- [ ] Ensure no warnings for critical issues
- [ ] Generate debug APK
- [ ] Install on physical device

**Acceptance Criteria:**
- Build succeeds without errors
- APK generated successfully
- App installs on device

**Dependencies:** All previous tasks

---

### Task 8.2: Firestore Security Rules Testing
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Set up Firebase Emulator Suite
- [ ] Write test cases for each rule
- [ ] Test unauthorized access attempts
- [ ] Test Guard medical access denial
- [ ] Test Nurse medical access authorization
- [ ] Test Super Admin oversight permissions
- [ ] Fix rule violations
- [ ] Deploy rules to dev Firebase project

**Acceptance Criteria:**
- All security rules tested
- Unauthorized access blocked
- Authorized access permitted
- Rules deployed

**Dependencies:** Task 2.4

---

### Task 8.3: Student Workflow Testing
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Test Cases:**
- [ ] Register new student account
- [ ] Verify email OTP
- [ ] Complete profile setup
- [ ] Navigate to home dashboard
- [ ] Browse first-aid modules
- [ ] Use text-to-speech
- [ ] Check warning signs
- [ ] View hospital directory
- [ ] View interactive map
- [ ] Search for another student
- [ ] Activate SOS (test mode)
- [ ] Cancel SOS
- [ ] Submit real SOS
- [ ] Receive status update
- [ ] Send emergency message
- [ ] Receive staff reply
- [ ] Edit profile
- [ ] Change settings
- [ ] Sign out

**Acceptance Criteria:**
- All workflows complete successfully
- No crashes
- Data persists correctly

**Dependencies:** Phases 1-7 complete

---

### Task 8.4: Guard Workflow Testing
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Test Cases:**
- [ ] Login to Guard Station
- [ ] Select staff profile
- [ ] Enter PIN
- [ ] Navigate to home dashboard
- [ ] See new incident notification
- [ ] Acknowledge incident
- [ ] Accept assignment
- [ ] Update status (responding, on-scene)
- [ ] Add operational note
- [ ] Send message to student
- [ ] Look up student (verify limited access)
- [ ] Mark incident resolved
- [ ] Start/end duty
- [ ] Switch profile
- [ ] Sign out

**Acceptance Criteria:**
- All workflows work correctly
- Cannot access medical info
- Notifications received
- Status updates propagate

**Dependencies:** Phases 1-7 complete

---

### Task 8.5: Nurse Workflow Testing
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Test Cases:**
- [ ] Login to Nurse Station
- [ ] Select staff profile
- [ ] Set clinic availability
- [ ] See new medical incident
- [ ] Acknowledge incident
- [ ] Look up student medical info
- [ ] Send message to student
- [ ] Add clinical note
- [ ] Record hospital referral
- [ ] Mark incident resolved
- [ ] Review activity feed
- [ ] Switch profile
- [ ] Sign out

**Acceptance Criteria:**
- All workflows work
- Medical access authorized
- Clinic status syncs
- Documentation persists

**Dependencies:** Phases 1-7 complete

---

### Task 8.6: Super Admin Workflow Testing
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 3 hours

**Test Cases:**
- [ ] Login to Super Admin
- [ ] View Overview dashboard (verify real stats)
- [ ] View all incidents
- [ ] Reassign incident
- [ ] Approve staff enrollment
- [ ] Suspend staff account
- [ ] Reactivate staff account
- [ ] Approve PIN reset
- [ ] Revoke staff session
- [ ] View student accounts
- [ ] Suspend student account
- [ ] View audit logs
- [ ] Generate reports
- [ ] Update emergency directory
- [ ] Update campus config
- [ ] Sign out

**Acceptance Criteria:**
- All features functional
- Real data displayed
- Actions persist
- Audit logs created

**Dependencies:** Phases 1-7 complete

---

### Task 8.7: Multi-Device Emergency Workflow
⬜ **Status:** Not Started  
**Priority:** Critical  
**Estimated Effort:** 2 hours

**Test Scenario:**
- [ ] Device A: Student signs in
- [ ] Device B: Guard signs in
- [ ] Device C: Nurse signs in
- [ ] Device D: Super Admin signs in
- [ ] Device A: Student activates SOS
- [ ] Devices B & C: Verify notifications received
- [ ] Device B: Guard acknowledges incident
- [ ] Device A: Verify acknowledgment shown
- [ ] Device B: Guard accepts assignment
- [ ] Device A: Verify assignment shown
- [ ] Device A: Student sends message
- [ ] Device B: Guard receives message
- [ ] Device B: Guard replies
- [ ] Device A: Student receives reply
- [ ] Device C: Nurse updates clinic status
- [ ] Device A: Verify clinic status updated
- [ ] Device B: Guard marks resolved
- [ ] Device D: Super Admin views incident
- [ ] All devices: Verify timeline accurate

**Acceptance Criteria:**
- Real-time updates work across devices
- Notifications delivered
- Status changes propagate
- Timeline accurate on all devices

**Dependencies:** Tasks 8.3-8.6

---

### Task 8.8: Offline Behavior Testing
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 1 hour

**Test Cases:**
- [ ] Disconnect from internet
- [ ] Browse first-aid modules (should work)
- [ ] View hospital directory (should show cached)
- [ ] Attempt to send SOS (should queue or show error)
- [ ] Attempt to send message (should queue)
- [ ] Reconnect internet
- [ ] Verify queued actions submitted
- [ ] Verify real-time updates resume

**Acceptance Criteria:**
- Offline indicator shown
- Reference content accessible
- Queued actions submitted on reconnect
- No crashes

**Dependencies:** Previous testing tasks

---

### Task 8.9: Error Scenario Testing
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 2 hours

**Test Cases:**
- [ ] Invalid login credentials
- [ ] Expired OTP
- [ ] Incorrect staff PIN
- [ ] PIN lockout (5 wrong attempts)
- [ ] Session expired
- [ ] Firestore permission denied
- [ ] Network timeout
- [ ] Duplicate SOS submission
- [ ] Device already claimed (staff session)
- [ ] Missing Firestore fields (legacy documents)

**Acceptance Criteria:**
- All errors handled gracefully
- User-friendly error messages shown
- Retry options work
- No app crashes

**Dependencies:** Previous testing tasks

---

### Task 8.10: Bug Fixes
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** Variable (reserve 8 hours)

**Process:**
- [ ] Document all bugs found during testing
- [ ] Prioritize by severity
- [ ] Fix critical bugs first
- [ ] Retest fixed bugs
- [ ] Document known limitations

**Acceptance Criteria:**
- All critical bugs fixed
- High-priority bugs addressed
- Known limitations documented

**Dependencies:** Tasks 8.1-8.9

---

## PHASE 9: DOCUMENTATION & DELIVERABLES

**Goal:** Final documentation, demo data, deployment guide

### Task 9.1: Update README.md
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Update feature list to match actual implementation
- [ ] Remove claims for unimplemented features
- [ ] Add accurate setup instructions
- [ ] Document Firebase configuration requirements
- [ ] Document build and install process
- [ ] Add known limitations section
- [ ] Add demo account credentials section
- [ ] Add screenshots

**Acceptance Criteria:**
- README accurately reflects application
- Setup instructions are complete
- Demo credentials documented

**Dependencies:** Phase 8 complete

---

### Task 9.2: Database Documentation
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Document Firestore collection structure
- [ ] Document all document models
- [ ] Document field definitions
- [ ] Document security rules rationale
- [ ] Document required indexes
- [ ] Document migration process
- [ ] Create entity relationship diagram

**File to Create:**
- `.kiro/docs/DATABASE-SCHEMA.md`

**Acceptance Criteria:**
- Complete schema documentation
- All collections documented
- Rules explained
- Indexes listed

**Dependencies:** Phase 2 complete

---

### Task 9.3: Role Permission Documentation
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 1 hour

**Subtasks:**
- [ ] Document complete permission matrix
- [ ] Document authorization enforcement points
- [ ] Document role assignment process
- [ ] Document session management rules

**File to Create:**
- `.kiro/docs/ROLE-PERMISSIONS.md`

**Acceptance Criteria:**
- Permission matrix complete
- All roles documented
- Enforcement explained

**Dependencies:** Phases 2-5 complete

---

### Task 9.4: Emergency Workflow Documentation
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Document complete SOS workflow
- [ ] Document incident lifecycle
- [ ] Document notification flow
- [ ] Document messaging workflow
- [ ] Create workflow diagrams

**File to Create:**
- `.kiro/docs/EMERGENCY-WORKFLOWS.md`

**Acceptance Criteria:**
- Complete workflow documentation
- Diagrams illustrate flows
- All states documented

**Dependencies:** Phase 3 complete

---

### Task 9.5: Testing Report
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Document all test cases executed
- [ ] Document pass/fail results
- [ ] Document bugs found and fixed
- [ ] Document manual tests still required
- [ ] Document security rule test results
- [ ] Document known limitations

**File to Create:**
- `.kiro/docs/TESTING-REPORT.md`

**Acceptance Criteria:**
- All tests documented
- Results recorded
- Limitations clear

**Dependencies:** Phase 8 complete

---

### Task 9.6: Create Demo Data
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 3 hours

**Subtasks:**
- [ ] Create fictional student accounts (5-10)
- [ ] Create Guard staff profiles (2-3)
- [ ] Create Nurse staff profiles (2-3)
- [ ] Create Super Admin account
- [ ] Create historical incidents (10-20)
- [ ] Create sample conversations
- [ ] Create sample audit logs
- [ ] Create sample PIN reset requests
- [ ] Label all as DEMO data
- [ ] Document demo account credentials

**Files to Create:**
- `scripts/seed_demo_data.kt` or manual data creation guide

**Acceptance Criteria:**
- Demo data realistic but fictional
- Clearly labeled as demo
- Credentials documented
- Cannot trigger real emergency services

**Dependencies:** Phase 8 complete

---

### Task 9.7: Deployment Guide
⬜ **Status:** Not Started  
**Priority:** High  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] Document Firebase project setup
- [ ] Document google-services.json placement
- [ ] Document EmailJS configuration
- [ ] Document Firestore security rules deployment
- [ ] Document composite index creation
- [ ] Document FCM setup (if used)
- [ ] Document demo vs production environment differences
- [ ] Document remaining manual configuration steps

**File to Create:**
- `.kiro/docs/DEPLOYMENT-GUIDE.md`

**Acceptance Criteria:**
- Complete setup instructions
- All prerequisites documented
- Configuration steps clear
- Production considerations noted

**Dependencies:** Phases 1-8 complete

---

### Task 9.8: Change Summary
⬜ **Status:** Not Started  
**Priority:** Medium  
**Estimated Effort:** 2 hours

**Subtasks:**
- [ ] List all files created
- [ ] List all files modified
- [ ] List all files removed (if any)
- [ ] Summarize features completed
- [ ] Summarize issues corrected
- [ ] Summarize architecture changes
- [ ] Summarize security improvements
- [ ] Summarize UI/UX improvements

**File to Create:**
- `.kiro/docs/CHANGE-SUMMARY.md`

**Acceptance Criteria:**
- Complete change list
- All modifications documented
- Summary is accurate

**Dependencies:** All phases complete

---

## SUMMARY

**Total Tasks:** 100+  
**Estimated Total Effort:** 200+ hours  
**Critical Path:** Phases 1 → 2 → 3 → 4 → 5 → 6 → 7 → 8 → 9

**Next Steps:**
1. ✅ Requirements document created
2. ✅ Technical design created
3. ✅ Implementation tasks defined
4. ⏭️ Begin Phase 1: Repository Stabilization & Audit

**Risk Areas:**
- Firebase configuration access (may require credentials)
- EmailJS configuration (may require API keys)
- Notification implementation complexity
- Time required for comprehensive testing
- Potential for scope creep

**Mitigation:**
- Document all missing configuration requirements
- Implement as much as possible locally
- Create stubs for unavailable external services
- Prioritize critical features first
- Maintain focus on capstone demo requirements

---

**Document Status:** APPROVED FOR IMPLEMENTATION  
**Ready to Begin:** Phase 1 - Repository Stabilization & Audit
