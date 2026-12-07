package com.example.loginapp.ui.warningsigns

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.loginapp.data.SessionManager
import com.example.loginapp.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarningSignsScreen(
    lang: AppLanguage,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val session = remember { SessionManager(context) }
    var query by remember { mutableStateOf("") }
    var selectedEmergency by remember { mutableStateOf<MedicalEmergency?>(null) }
    var showFloorPicker by remember { mutableStateOf(false) }
    var pendingAlertData by remember { mutableStateOf<Triple<String, List<String>, Boolean>?>(null) }
    
    val title = if (lang == AppLanguage.TAGALOG) "Suriin ang mga Palatandaan ng Panganib" else "Check for Warning Signs"
    val searchPlaceholder = if (lang == AppLanguage.TAGALOG) "Maghanap ng kondisyon o sintomas…" else "Search conditions or symptoms…"
    val noResultsText = if (lang == AppLanguage.TAGALOG) "Walang nahanap na kondisyon." else "No conditions found."

    val filteredEmergencies = remember(query, lang) {
        if (query.isBlank()) {
            medicalEmergencies
        } else {
            medicalEmergencies.filter { it.matchesQuery(query, lang) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (selectedEmergency != null) selectedEmergency = null 
                        else onNavigateBack() 
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (selectedEmergency == null) {
            // List view
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
            ) {
                // Search bar
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(searchPlaceholder, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = FieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )

                if (filteredEmergencies.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                        Text(noResultsText, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        filteredEmergencies.forEach { emergency ->
                            EmergencyCard(
                                emergency = emergency,
                                lang = lang,
                                onClick = { selectedEmergency = emergency }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        } else {
            // Detail view
            EmergencyDetailView(
                emergency = selectedEmergency!!,
                lang = lang,
                session = session,
                onAlertSent = { conditionName, checkedSigns, sendSms ->
                    pendingAlertData = Triple(conditionName, checkedSigns, sendSms)
                    showFloorPicker = true
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }

    // Floor picker bottom sheet
    if (showFloorPicker && pendingAlertData != null) {
        val (conditionName, checkedSigns, sendSms) = pendingAlertData!!
        FloorPickerSheet(
            lang = lang,
            session = session,
            conditionName = conditionName,
            checkedSigns = checkedSigns,
            sendSms = sendSms,
            onDismiss = { showFloorPicker = false; pendingAlertData = null }
        )
    }
}

@Composable
private fun EmergencyCard(
    emergency: MedicalEmergency,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Warning,
                null,
                tint = Color(0xFFE53935),
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    emergency.getName(lang),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    emergency.getDescription(lang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmergencyDetailView(
    emergency: MedicalEmergency,
    lang: AppLanguage,
    session: SessionManager,
    onAlertSent: (String, List<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val checkedSigns = remember { mutableStateMapOf<Int, Boolean>() }
    var sendSmsToEmergencyContact by remember { 
        mutableStateOf(session.getEcPhone().isNotBlank()) 
    }
    var smsPermissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED)
    }
    
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        smsPermissionGranted = granted
    }

    val warningSigns = emergency.getWarningSigns(lang)
    val alertButtonText = if (lang == AppLanguage.TAGALOG) "Alertuhan ang Emergency Contacts" else "Alert Emergency Contacts"
    val dial911Text = if (lang == AppLanguage.TAGALOG) "Tumawag ng 911 Ngayon" else "Dial 911 Now"
    val advisoryText = if (lang == AppLanguage.TAGALOG) 
        "Pinakamainam na tumatawag na sa 911 at naabisuhan na ang clinic ng campus bago ipagpatuloy ang pagsuri sa mga sintomas—mas mabuting sigurado kaysa magsisi, at mas mabuting mas maaga kaysa mahuli."
    else
        "It is best to already have 911 dialing and the campus clinic alerted before proceeding with checking the symptoms—better safe than sorry, and better sooner than later."
    val smsToggleText = if (lang == AppLanguage.TAGALOG) 
        "Magpadala rin ng SMS alert sa emergency contact"
    else
        "Also send SMS alert to saved Emergency Contact"

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Emergency name and icon
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Warning,
                null,
                tint = Color(0xFFE53935),
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                emergency.getName(lang),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(Modifier.height(12.dp))

        // Description
        Text(
            emergency.getDescription(lang),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )

        Spacer(Modifier.height(20.dp))

        // Warning signs header
        Text(
            if (lang == AppLanguage.TAGALOG) "Mga Palatandaan ng Panganib:" else "Warning Signs:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Text(
            if (lang == AppLanguage.TAGALOG) 
                "Lagyan ng check ang lahat ng nararanasan o nakikita mo:"
            else
                "Check all that the person is experiencing or you observe:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(10.dp))

        // Checkboxes for warning signs
        warningSigns.forEachIndexed { index, sign ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        checkedSigns[index] = !(checkedSigns[index] ?: false) 
                    }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = checkedSigns[index] ?: false,
                    onCheckedChange = { checkedSigns[index] = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary
                    )
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    sign,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Alert button
        Button(
            onClick = {
                val selectedSigns = warningSigns.filterIndexed { idx, _ -> checkedSigns[idx] == true }
                onAlertSent(emergency.getName(lang), selectedSigns, sendSmsToEmergencyContact)
            },
            shape = FieldShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.NotificationImportant, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(alertButtonText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        // SMS toggle
        if (session.getEcPhone().isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { sendSmsToEmergencyContact = !sendSmsToEmergencyContact }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = sendSmsToEmergencyContact,
                    onCheckedChange = { sendSmsToEmergencyContact = it }
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    smsToggleText,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Advisory callout
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF9C4)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Info,
                        null,
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (lang == AppLanguage.TAGALOG) "Mahalagang Paalala" else "Important Advisory",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    advisoryText,
                    fontSize = 12.sp,
                    color = Color(0xFF5D4037),
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"))
                        context.startActivity(intent)
                    },
                    shape = FieldShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFD32F2F)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD32F2F)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Phone, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(dial911Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FloorPickerSheet(
    lang: AppLanguage,
    session: SessionManager,
    conditionName: String,
    checkedSigns: List<String>,
    sendSms: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val floors = listOf("Basement", "1st Floor", "2nd Floor", "3rd Floor", "4th Floor", "5th Floor", "6th Floor", "7th Floor", "8th Floor")
    
    val title = if (lang == AppLanguage.TAGALOG) "Nasaan ka sa campus?" else "Where are you on campus?"
    val subtitle = if (lang == AppLanguage.TAGALOG) 
        "Piliin ang sahig/floor para mapadali ang paghahanap sa iyo"
    else
        "Select the floor to help responders find you quickly"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))

            floors.forEach { floor ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            sendEmergencyAlert(
                                context, session, conditionName, checkedSigns, floor, sendSms
                            )
                            onDismiss()
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            floor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun sendEmergencyAlert(
    context: android.content.Context,
    session: SessionManager,
    conditionName: String,
    checkedSigns: List<String>,
    floor: String,
    sendSms: Boolean
) {
    val db = FirebaseFirestore.getInstance()
    val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    
    val alertData = hashMapOf(
        "studentId" to session.getUserId(),
        "fullName" to session.getFullName(),
        "studentNumber" to session.getStudentNumber(),
        "academicLevel" to session.getAcademicLevel(),
        "courseOrStrand" to session.getCourseOrStrand(),
        "sectionNumber" to session.getSectionNumber(),
        "age" to calculateAge(session.getDateOfBirth()),
        "religion" to session.getReligion(),
        "bloodType" to session.getBloodType(),
        "allergies" to session.getAllergies(),
        "medicalConditions" to session.getConditions(),
        "eventType" to "Warning Signs Alert",
        "conditionName" to conditionName,
        "checkedSigns" to checkedSigns,
        "floor" to floor,
        "timestamp" to timestamp,
        "status" to "active"
    )

    // Write to sos_alerts
    db.collection("sos_alerts").add(alertData)

    // Write to emergency_messages for Guard/Nurse dashboards
    val messageData = hashMapOf(
        "senderId" to session.getUserId(),
        "senderName" to session.getFullName(),
        "senderRole" to "user",
        "recipientRole" to "staff",
        "message" to "⚠️ WARNING SIGNS ALERT: $conditionName detected\n📍 Location: $floor\n${checkedSigns.joinToString("\n• ", "• ")}",
        "timestamp" to timestamp,
        "read" to false
    )
    db.collection("emergency_messages").add(messageData)

    // Send SMS if enabled
    if (sendSms && session.getEcPhone().isNotBlank()) {
        sendEmergencySms(context, session, conditionName, checkedSigns, floor)
    }
}

private fun sendEmergencySms(
    context: android.content.Context,
    session: SessionManager,
    conditionName: String,
    checkedSigns: List<String>,
    floor: String
) {
    val phoneNumber = session.getEcPhone()
    val studentName = session.getFullName()
    val studentNumber = session.getStudentNumber()
    
    val signsText = if (checkedSigns.isEmpty()) "multiple warning signs" else checkedSigns.take(2).joinToString(", ")
    val message = "MEDKIT EMERGENCY ALERT: $studentName ($studentNumber) at STI College Global City reported warning signs of $conditionName ($signsText) on $floor. Please contact them or the school clinic immediately."

    try {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
        } else {
            // Fallback to SMS intent
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phoneNumber")
                putExtra("sms_body", message)
            }
            context.startActivity(intent)
        }
    } catch (e: Exception) {
        // Fallback to SMS intent on any error
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phoneNumber")
            putExtra("sms_body", message)
        }
        context.startActivity(intent)
    }
}

private fun calculateAge(dateOfBirth: String): Int {
    if (dateOfBirth.isBlank()) return 0
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val birthDate = sdf.parse(dateOfBirth) ?: return 0
        val today = Calendar.getInstance()
        val birth = Calendar.getInstance().apply { time = birthDate }
        var age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) age--
        age
    } catch (e: Exception) {
        0
    }
}
