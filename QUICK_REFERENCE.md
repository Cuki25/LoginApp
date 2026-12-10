# MedKit SOS System - Quick Reference

## 🔑 Test Credentials

### Student
```
Email: student.test@sti.edu.ph
Password: TestPass123!
```

### Guard
```
Employee ID: GRD-001
PIN: 1234
```

### Nurse
```
Employee ID: NRS-001
PIN: 1234
```

---

## 🔄 Status Workflow

```
PENDING
  ↓ (Acknowledge)
ACKNOWLEDGED
  ↓ (Assign to Self)
ASSIGNED
  ↓ (Start Response)
RESPONDING
  ↓ (Mark Arrived)
ON_SCENE
  ↓ (Resolve + Notes)
RESOLVED
```

---

## 📡 System URLs

**Backend API**: https://medkit-backend.onrender.com  
**Health Check**: https://medkit-backend.onrender.com/health  
**Create Incident**: POST /incidents  
**Add Event**: POST /incidents/{id}/events

---

## 🚨 Key Features

✅ 5-second cancel window  
✅ Floor selection mandatory  
✅ Real-time status updates  
✅ Medical info protected  
✅ Incident reference numbers  
✅ Timeline event logging  
✅ Station-based routing  
✅ Backend validation

---

## 🏗️ Architecture

```
Student App → Backend API → Firestore
                    ↓
            (Validation & Auth)
                    ↓
        Staff Apps ← Real-time Listeners
```

---

## 📊 Build Status

**Android App**: ✅ Compiles successfully  
**Backend**: ✅ Deployed and running  
**Commit**: 61177a8 on feature/complete-system-integration

---

## 🛠️ Quick Commands

**Build Android**:
```bash
cd c:\Projects\medkit3
.\gradlew.bat assembleDebug
```

**Check Backend Health**:
```bash
curl https://medkit-backend.onrender.com/health
```

**APK Location**:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## ⚠️ Pre-Demo Checklist

- [ ] All devices charged
- [ ] Internet connection verified
- [ ] No active incidents from previous tests
- [ ] Backend health check passes
- [ ] All accounts logged in
- [ ] Notifications enabled

---

**Last Updated**: December 10, 2026  
**Ready for Defense**: ✅ YES
