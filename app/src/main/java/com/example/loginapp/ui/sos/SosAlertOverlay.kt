package com.example.loginapp.ui.sos

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.loginapp.data.SessionManager
import com.example.loginapp.ui.theme.AppLanguage
import com.example.loginapp.ui.theme.FieldShape
import com.example.loginapp.ui.theme.SosS
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

private val SosRed   = Color(0xFFE53935)
private val SosWhite = Color(0xFFFFFFFF)

@Composable
fun SosAlertOverlay(
    session:  SessionManager,
    lang:     AppLanguage,
    onStop:   () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()

    val currentUid = session.getUserId() ?: ""
    val studentNumber = session.getStudentNumber()
    
    // Flashing background — toggle every 600ms
    var flashToggle by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(600)
            flashToggle = !flashToggle
        }
    }
    val flashBg by animateColorAsState(
        targetValue   = if (flashToggle) SosRed else Color(0xFF8B0000),
        animationSpec = tween(500),
        label         = "flashBg"
    )

    val fullName   = session.getFullName().ifBlank { session.getEmail() ?: "—" }
    val campus     = session.getCampus().ifBlank { "STI College Global City" }
    val bloodType  = session.getBloodType().ifBlank { SosS.alertNone(lang) }
    val allergies  = session.getAllergies().ifBlank { SosS.alertNone(lang) }
    val conditions = session.getConditions().ifBlank { SosS.alertNone(lang) }
    val ecName     = session.getEcName().ifBlank { "—" }
    val ecPhone    = session.getEcPhone()
    
    // Get academic info
    val academicLevel = session.getAcademicLevel()
    val courseOrStrand = session.getCourseOrStrand()
    val sectionNumber = session.getSectionNumber()
    val religion = session.getReligion()
    val dateOfBirth = session.getDateOfBirth()
    val age = if (dateOfBirth.isNotBlank()) calculateAgeFromDob(dateOfBirth) else 0

    // Query recent floor from emergency_messages (5 minutes)
    var recentFloor by remember { mutableStateOf<String?>(null) }
    var recentMessage by remember { mutableStateOf<String?>(null) }
    var alertDocId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // Query emergency_messages sent within last 5 minutes
                val fiveMinutesAgo = System.currentTimeMillis() - 300_000L
                val snapshot = firestore.collection("emergency_messages")
                    .whereEqualTo("senderUid", currentUid)
                    .whereGreaterThanOrEqualTo("timestamp", fiveMinutesAgo)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .await()
                
                if (!snapshot.isEmpty) {
                    val doc = snapshot.documents.first()
                    recentFloor = doc.getString("floorTag")
                    recentMessage = doc.getString("text")
                }
                
                // Create SOS alert document
                val alertData = hashMapOf(
                    "studentUid" to currentUid,
                    "fullName" to fullName,
                    "studentNumber" to studentNumber,
                    "academicLevel" to academicLevel,
                    "courseOrStrand" to courseOrStrand,
                    "sectionNumber" to sectionNumber,
                    "age" to age,
                    "religion" to religion,
                    "bloodType" to bloodType,
                    "allergies" to allergies,
                    "medicalConditions" to conditions,
                    "emergencyContactName" to ecName,
                    "emergencyContactPhone" to ecPhone,
                    "recentFloor" to recentFloor,
                    "recentMessage" to recentMessage,
                    "status" to "ACTIVE",
                    "responderName" to null,
                    "triageNotes" to "",
                    "timestamp" to System.currentTimeMillis()
                )
                
                val alertDoc = firestore.collection("sos_alerts").add(alertData).await()
                alertDocId = alertDoc.id
            } catch (e: Exception) {
                // Silent fail - alert still shows locally
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            // When overlay closes, mark alert as RESOLVED if it exists
            alertDocId?.let { docId ->
                firestore.collection("sos_alerts").document(docId)
                    .update("status", "RESOLVED")
            }
        }
    }

    fun dial(number: String) {
        val clean = number.replace(Regex("[^0-9+]"), "")
        if (clean.isNotBlank())
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress      = false,
            dismissOnClickOutside   = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(flashBg)
        ) {
            Column(
                modifier            = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))

                // ── Header ────────────────────────────────────────────────────
                Icon(Icons.Filled.Campaign, null, tint = SosWhite,
                    modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    SosS.alertHeader(lang),
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = SosWhite,
                    textAlign  = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Spacer(Modifier.height(20.dp))

                // ── Medical ID card ───────────────────────────────────────────
                Card(
                    colors   = CardDefaults.cardColors(containerColor = Color.White),
                    shape    = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(SosS.alertMedicalId(lang), fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, color = SosRed, letterSpacing = 0.5.sp)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFEEEEEE))

                        MedRow(SosS.alertName(lang),       fullName)
                        MedRow(SosS.alertCampus(lang),     campus)
                        MedRow(SosS.alertBlood(lang),      bloodType)
                        MedRow(SosS.alertAllergies(lang),  allergies)
                        MedRow(SosS.alertConditions(lang), conditions)
                        
                        // Show floor only if detected within 5 minutes
                        if (recentFloor != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = Color(0xFFFFEBEE),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.LocationOn, null, 
                                        tint = SosRed, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("📍 Reported Floor: $recentFloor",
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                        color = SosRed)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── Call buttons ──────────────────────────────────────────────
                if (ecPhone.isNotBlank()) {
                    Button(
                        onClick  = { dial(ecPhone) },
                        shape    = FieldShape,
                        colors   = ButtonDefaults.buttonColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.Phone, null, tint = SosRed,
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${SosS.alertCallContact(lang)}: $ecName",
                            color = SosRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Button(
                    onClick  = { dial("911") },
                    shape    = FieldShape,
                    colors   = ButtonDefaults.buttonColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, null, tint = SosRed,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(SosS.alertCall911(lang),
                        color = SosRed, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(24.dp))

                // ── Stop button ───────────────────────────────────────────────
                Button(
                    onClick  = {
                        SosSirenManager.stopSiren(context)
                        onStop()
                    },
                    shape    = FieldShape,
                    colors   = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Filled.VolumeOff, null, tint = SosWhite,
                        modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(SosS.alertStop(lang),
                        color = SosWhite, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MedRow(label: String, value: String) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            color = Color(0xFF555555), modifier = Modifier.width(100.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            color = Color(0xFF111111))
    }
}

private fun calculateAgeFromDob(dobString: String): Int {
    return try {
        val dob = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dobString) ?: return 0
        val dobCal = Calendar.getInstance().apply { time = dob }
        val today = Calendar.getInstance()
        
        var age = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < dobCal.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        age
    } catch (e: Exception) {
        0
    }
}
