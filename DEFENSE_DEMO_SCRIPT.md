# MedKit Capstone Defense Demo Script

**Date:** December 11, 2026  
**Duration:** 10-15 minutes  
**Devices Needed:** 3 (Student phone, Guard tablet, Nurse tablet)

---

## 🎯 Demo Objective

Demonstrate MedKit's complete emergency response workflow from student SOS submission through staff acknowledgment, assignment, response, and resolution.

---

## 📱 Pre-Demo Setup (5 minutes before)

### Device 1: Student Phone
1. Open MedKit app
2. Login with:
   - **Email**: student.test@sti.edu.ph
   - **Password**: TestPass123!
3. Navigate to Home screen
4. Verify profile is complete (medical info visible in SOS)
5. Keep screen on Home

### Device 2: Guard Tablet
1. Open MedKit app
2. Login with:
   - **Employee ID**: GRD-001
   - **PIN**: 1234
3. Navigate to Home screen
4. Keep on "Home" tab

### Device 3: Nurse Tablet
1. Open MedKit app
2. Login with:
   - **Employee ID**: NRS-001
   - **PIN**: 1234
3. Navigate to Home screen
4. Keep on "Home" tab

**Note:** Ensure all devices have stable internet connection and notifications enabled.

---

## 🎬 Demo Script

### PART 1: Student Emergency (2-3 minutes)

**Narrator:** "Let's demonstrate how a student reports a medical emergency using MedKit."

**Action on Student Phone:**
1. Point to the pulsing red "SOS EMERGENCY" button on home screen
2. Tap the SOS button
3. **Show countdown overlay**: "The student has a 5-second window to cancel in case of accidental activation"
4. Wait for countdown to complete
5. **Show SOS Alert Overlay** with medical ID card:
   - Point out student's name, blood type, allergies, medical conditions
   - Point out emergency contact information

**Key Point:** "Notice the student's critical medical information is immediately displayed for first responders."

**Action on Student Phone:**
6. Select "3rd Floor" from the floor dropdown
7. Type "Room 304" in the location field (optional)
8. Tap "SUBMIT EMERGENCY"
9. **Show success message** with incident reference number
   - "✓ Emergency Submitted"
   - "Ref: INC-20261211-001"
   - "Help is on the way. Stay where you are."

**Key Point:** "The incident is now in the system with a unique reference number."

---

### PART 2: Staff Reception (1-2 minutes)

**Narrator:** "The emergency is immediately received by campus staff."

**Action on Nurse Tablet:**
1. **Show incident appearing on home screen** in real-time
2. Navigate to "Activity" tab (or tap "View All")
3. **Show Incident Management Screen** with the new incident:
   - Incident ID: INC-20261211-001
   - Student name visible
   - Floor: 3rd Floor
   - Status: PENDING (yellow/orange)

**Key Point:** "Medical emergencies are automatically routed to the Nurse station."

**Action on Guard Tablet (Optional):**
- Show Guard dashboard (they can see it too for situational awareness)
- Both stations have visibility for coordination

---

### PART 3: Staff Response Workflow (3-4 minutes)

**Narrator:** "The nurse follows a structured response workflow."

**Step 1: Acknowledge**
**Action on Nurse Tablet:**
1. Tap the incident card to expand it
2. Tap "ACKNOWLEDGE" button
3. **Show status change to ACKNOWLEDGED** (blue)

**Action on Student Phone:**
4. **Show updated status on student home screen**:
   - "Staff has seen your emergency and is preparing to respond"

**Key Point:** "The student receives immediate confirmation that help is coming."

---

**Step 2: Assign**
**Action on Nurse Tablet:**
1. Tap "ASSIGN TO ME" button
2. **Show status change to ASSIGNED** (green)
3. Note: Nurse name now appears as assigned responder

**Action on Student Phone:**
4. **Show updated status**:
   - "A responder has been assigned: Nurse [Name]"

**Key Point:** "The student knows exactly who is responding to their emergency."

---

**Step 3: Start Response**
**Action on Nurse Tablet:**
1. Tap "START RESPONSE" button
2. **Show status change to RESPONDING** (pink/magenta)

**Action on Student Phone:**
3. **Show updated status**:
   - "Help is on the way! Stay where you are."

**Key Point:** "The student is reassured that the responder is actively en route."

---

**Step 4: Arrive On Scene**
**Action on Nurse Tablet:**
1. Tap "MARK ARRIVED" button
2. **Show status change to ON_SCENE** (light blue)

**Action on Student Phone:**
3. **Show updated status**:
   - "Responder has arrived at your location"

**Key Point:** "Real-time updates keep the student informed throughout the response."

---

**Step 5: Resolve**
**Action on Nurse Tablet:**
1. Tap "RESOLVE INCIDENT" button
2. **Show resolution dialog**
3. Enter notes: "Student treated for minor injury. Stable and cleared to resume classes."
4. Tap "RESOLVE"
5. **Show incident disappear from active feed**

**Action on Student Phone:**
6. **Show incident disappear from home screen**
7. Status returns to normal home view

**Key Point:** "The incident is documented and closed, completing the emergency response cycle."

---

## 🗣️ Q&A Preparation

### Expected Questions & Answers

**Q: What happens if the student accidentally triggers SOS?**  
**A:** There's a 5-second countdown with a prominent "CANCEL" button. If they don't cancel, they can also stop the local siren and close the overlay without submitting. The remote incident is only created when they explicitly press "SUBMIT EMERGENCY" after selecting their floor.

**Q: How is medical information protected?**  
**A:** We use Firebase Security Rules that restrict access based on roles. Only the student can see their own full profile. During an active emergency, relevant medical information is included in the incident so responders have critical details, but historical medical data is not broadly accessible.

**Q: What if both a Guard and Nurse try to respond to the same incident?**  
**A:** Medical emergencies are automatically assigned to the NURSE station. Guards can see them for situational awareness, but the workflow is handled by medical staff. For security emergencies, the routing would be to GUARD.

**Q: How do you prevent system abuse (false alarms)?**  
**A:** 
1. The countdown gives time to cancel accidents
2. All incidents are logged with timestamps and user identity for audit
3. Repeated false alarms would be visible in the incident history
4. The system is designed for trust in an educational environment with accountability

**Q: What happens if the network connection is lost?**  
**A:** 
- Student: If submission fails, they see an error message and can retry. The local siren still plays.
- Staff: Firestore has offline persistence, so they can see previously loaded incidents. When connection resumes, real-time updates sync automatically.

**Q: Can a student cancel an incident after submitting?**  
**A:** Yes, students can cancel their own active incidents if the status is still PENDING or ACKNOWLEDGED (before staff commits to response). This is handled through the security rules.

**Q: How scalable is this system?**  
**A:** 
- Backend handles incident ID generation with atomic sequence logic (no race conditions)
- Firestore scales horizontally automatically
- Real-time listeners are efficient (only active incidents are observed)
- The backend API can be load-balanced across multiple instances

**Q: What's your tech stack?**  
**A:**
- **Frontend**: Kotlin + Jetpack Compose (Android)
- **Backend**: Kotlin + Ktor (REST API)
- **Database**: PostgreSQL (user accounts) + Firestore (real-time incidents)
- **Authentication**: Firebase Auth with custom claims for role-based access
- **Deployment**: Render (backend), mobile APK distribution

---

## ⏱️ Timing Breakdown

- **Setup**: 2 minutes (login to all devices)
- **Student SOS Submission**: 2-3 minutes
- **Staff Reception**: 1-2 minutes
- **Response Workflow**: 3-4 minutes
- **Q&A**: 3-5 minutes
- **Total**: ~12-15 minutes

---

## ✅ Success Checklist

Before defense, verify:
- [ ] All 3 devices logged in and on correct screens
- [ ] Student profile has medical information populated
- [ ] Internet connection is stable on all devices
- [ ] Backend server is running (https://medkit-backend.onrender.com/health returns "OK")
- [ ] No existing active incidents for test student
- [ ] Screen recording ready (optional backup)

---

## 🎓 Closing Statement

**Suggested closing:**

"MedKit demonstrates a complete, real-world emergency response system that prioritizes speed, clarity, and security. We've built a scalable architecture with trusted backend operations, real-time synchronization, and role-based access control. The system respects medical privacy while ensuring first responders have the critical information they need to save lives.

Thank you for your time. We're happy to answer any questions or demonstrate specific features in more detail."

---

## 📸 Backup Plan

If live demo fails:
1. Use screen recording of successful workflow
2. Walk through static screenshots in CAPSTONE_SOS_IMPLEMENTATION.md
3. Demonstrate backend API with Postman/cURL
4. Show Firestore console with incident documents

---

**Good luck with your defense! 🎓🚑**
