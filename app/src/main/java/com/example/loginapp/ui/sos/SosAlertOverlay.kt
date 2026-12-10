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
import com.example.loginapp.data.repository.IncidentRepository
import com.example.loginapp.ui.components.EditableDropdown
import com.example.loginapp.ui.theme.AppLanguage
import com.example.loginapp.ui.theme.FieldShape
import com.example.loginapp.ui.theme.SosS
import kotlinx.coroutines.launch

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
    val incidentRepo = remember { IncidentRepository() }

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

    // Floor and location selection
    var selectedFloor by remember { mutableStateOf("") }
    var locationDescription by remember { mutableStateOf("") }
    
    // Submission state
    var isSubmitting by remember { mutableStateOf(false) }
    var submissionError by remember { mutableStateOf<String?>(null) }
    var incidentReferenceNumber by remember { mutableStateOf<String?>(null) }
    var submissionSuccess by remember { mutableStateOf(false) }

    fun submitIncident() {
        if (selectedFloor.isBlank()) {
            submissionError = "Please select your floor"
            return
        }
        
        isSubmitting = true
        submissionError = null
        
        scope.launch {
            val result = incidentRepo.createIncident(
                reporterUid = currentUid,
                reporterName = fullName,
                reporterStudentNumber = studentNumber,
                campus = campus,
                reportedFloor = selectedFloor,
                roomNumber = "",
                locationDescription = locationDescription.ifBlank { 
                    "Blood Type: $bloodType | Allergies: $allergies | Conditions: $conditions"
                },
                additionalNotes = "EC: $ecName ($ecPhone)",
                isBystanderReport = false,
                incidentCategory = "MEDICAL_EMERGENCY"
            )
            
            isSubmitting = false
            
            result.onSuccess { refNumber ->
                incidentReferenceNumber = refNumber
                submissionSuccess = true
            }.onFailure { error ->
                submissionError = error.message ?: "Failed to submit incident"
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
                        
                        // Show submission status
                        if (submissionSuccess && incidentReferenceNumber != null) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.CheckCircle, null, 
                                            tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("✓ Emergency Submitted",
                                            fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2E7D32))
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("Ref: $incidentReferenceNumber",
                                        fontSize = 11.sp, fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1B5E20))
                                    Text("Help is on the way. Stay where you are.",
                                        fontSize = 11.sp, color = Color(0xFF2E7D32))
                                }
                            }
                        }
                        
                        // Show floor selector if not yet submitted
                        if (!submissionSuccess) {
                            Spacer(Modifier.height(12.dp))
                            Text("📍 Your Location", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = SosRed)
                            Spacer(Modifier.height(6.dp))
                            
                            EditableDropdown(
                                label = "Select Floor*",
                                options = listOf("Ground Floor", "2nd Floor", "3rd Floor", "4th Floor", 
                                    "5th Floor", "6th Floor", "7th Floor", "8th Floor", "Rooftop"),
                                value = selectedFloor,
                                onValueChange = { selectedFloor = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = locationDescription,
                                onValueChange = { locationDescription = it },
                                label = { Text("Room/Area (Optional)", fontSize = 12.sp) },
                                placeholder = { Text("e.g., Room 304, Cafeteria", fontSize = 11.sp) },
                                shape = FieldShape,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            if (submissionError != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    submissionError ?: "",
                                    fontSize = 11.sp,
                                    color = Color.Red,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { submitIncident() },
                                enabled = !isSubmitting && selectedFloor.isNotBlank(),
                                shape = FieldShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Filled.Send, null, tint = Color.White,
                                        modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("SUBMIT EMERGENCY",
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
