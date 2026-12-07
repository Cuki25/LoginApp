package com.example.loginapp.ui.profile

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.AppPreferences
import com.example.loginapp.data.SessionManager
import com.example.loginapp.ui.components.MedKitButton
import com.example.loginapp.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    email:    String,
    appPrefs: AppPreferences,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val session = remember { SessionManager(context) }
    val scope   = rememberCoroutineScope()
    
    // Load from session and Firestore
    var fullName   by remember { mutableStateOf(session.getFullName()) }
    var studentNo  by remember { mutableStateOf(session.getStudentNumber()) }
    var bloodType  by remember { mutableStateOf(session.getBloodType().ifBlank { "Unknown" }) }
    
    // Load from Firestore on init
    LaunchedEffect(Unit) {
        val uid = session.getUserId()
        if (!uid.isNullOrBlank()) {
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener { snap ->
                    fullName = snap.getString("fullName") ?: snap.getString("full_name") ?: session.getFullName()
                    studentNo = snap.getString("student_number") ?: snap.getString("studentNumber") ?: session.getStudentNumber()
                    bloodType = snap.getString("bloodType") ?: snap.getString("blood_type") ?: session.getBloodType()
                }
        }
    }
    
    // Multi-chip allergies & conditions
    val selectedAllergies = remember { mutableStateListOf<String>().apply { 
        addAll(session.getAllergies().split(",").map { it.trim() }.filter { it.isNotBlank() }) 
    } }
    val selectedConditions = remember { mutableStateListOf<String>().apply { 
        addAll(session.getConditions().split(",").map { it.trim() }.filter { it.isNotBlank() }) 
    } }
    var customAllergy by remember { mutableStateOf("") }
    var customCondition by remember { mutableStateOf("") }
    
    var ecName  by remember { mutableStateOf(session.getEcName()) }
    var ecPhone by remember { mutableStateOf(session.getEcPhone()) }

    val darkMode  by appPrefs.darkMode.collectAsState()
    val readAloud by appPrefs.readAloud.collectAsState()

    val bloodOptions = listOf("Unknown","O+","O-","A+","A-","B+","B-","AB+","AB-")
    val presetAllergies = listOf("Peanuts", "Seafood", "Penicillin", "NSAIDs", "Pollen", "Dust", "Latex")
    val presetConditions = listOf("Asthma", "Hypertension", "Diabetes", "Heart Condition", "Epilepsy", "G6PD Deficiency")
    
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHost = remember { SnackbarHostState() }
    
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHost.showSnackbar(it)
            snackbarMessage = null
        }
    }

    fun saveAccountDetails() {
        session.saveSosProfile(
            ecName = ecName,
            ecPhone = ecPhone,
            bloodType = bloodType,
            fullName = fullName,
            allergies = selectedAllergies.joinToString(", "),
            conditions = selectedConditions.joinToString(", ")
        )
        
        // Also update student number in session
        val uid = session.getUserId()
        if (!uid.isNullOrBlank()) {
            session.saveSession(
                token = uid,
                email = session.getEmail() ?: "",
                userId = uid,
                studentNumber = studentNo.trim(),
                campus = session.getCampus()
            )
            
            // Mirror to Firestore with BOTH field names for compatibility
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .set(mapOf(
                    "fullName" to fullName.trim(),
                    "fullNameLower" to fullName.trim().lowercase(),
                    "full_name" to fullName.trim(),
                    "student_number" to studentNo.trim(),
                    "studentNumber" to studentNo.trim(),
                    "studentNumberNormalized" to studentNo.trim().uppercase().replace(Regex("[\\s-]"), "")
                ), SetOptions.merge())
        }
        snackbarMessage = "Account details saved"
    }

    fun saveMedicalProfile() {
        session.saveSosProfile(
            ecName = ecName,
            ecPhone = ecPhone,
            bloodType = bloodType,
            fullName = fullName,
            allergies = selectedAllergies.joinToString(", "),
            conditions = selectedConditions.joinToString(", ")
        )
        
        // Mirror to Firestore (encrypted)
        val uid = session.getUserId()
        if (!uid.isNullOrBlank()) {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .set(mapOf(
                    "blood_type" to bloodType,
                    "allergies" to selectedAllergies.joinToString(", "),
                    "medicalConditions" to selectedConditions.joinToString(", "),
                    "emergencyContactName" to ecName,
                    "emergencyContactPhone" to ecPhone
                ), SetOptions.merge())
        }
        snackbarMessage = "Medical profile saved"
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // ── Header ────────────────────────────────────────────────────────
            Column(
                modifier            = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text     = fullName.firstOrNull()?.uppercase() ?: email.firstOrNull()?.uppercase() ?: "?",
                        fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        color    = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(email, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
                Text("STI College Global City", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // ── Account details ───────────────────────────────────────────
                SectionLabel("Account details")

                OutlinedTextField(
                    value         = fullName,
                    onValueChange = { fullName = it },
                    label         = { Text("Full name") },
                    singleLine    = true,
                    shape         = FieldShape,
                    colors        = profileFieldColors(),
                    modifier      = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value         = studentNo,
                    onValueChange = { studentNo = it },
                    label         = { Text("Student number") },
                    singleLine    = true,
                    shape         = FieldShape,
                    colors        = profileFieldColors(),
                    modifier      = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value         = email,
                    onValueChange = {},
                    label         = { Text("Email address") },
                    readOnly      = true,
                    singleLine    = true,
                    supportingText = { Text("Your email is your login and can't be changed here.",
                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    shape         = FieldShape,
                    colors        = profileFieldColors(),
                    modifier      = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                MedKitButton(text = "Save account details", onClick = { saveAccountDetails() })

                Spacer(Modifier.height(24.dp))

                // ── Medical information ───────────────────────────────────────
                SectionLabel("Medical information")
                Text(
                    "Your emergency medical profile is saved to your account.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))

                var btExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded         = btExpanded,
                    onExpandedChange = { btExpanded = it },
                    modifier         = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value          = bloodType,
                        onValueChange  = {},
                        readOnly       = true,
                        label          = { Text("Blood type") },
                        trailingIcon   = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = btExpanded) },
                        shape          = FieldShape,
                        colors         = profileFieldColors(),
                        modifier       = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = btExpanded, onDismissRequest = { btExpanded = false }) {
                        bloodOptions.forEach { opt ->
                            DropdownMenuItem(
                                text    = { Text(opt, color = MaterialTheme.colorScheme.onSurface) },
                                onClick = { bloodType = opt; btExpanded = false }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                
                // ── Allergies (chip-based) ────────────────────────────────────
                Text("Known allergies", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetAllergies.forEach { allergy ->
                        val isSelected = selectedAllergies.contains(allergy)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedAllergies.remove(allergy)
                                else selectedAllergies.add(allergy)
                            },
                            label = { Text(allergy, fontSize = 12.sp) }
                        )
                    }
                }
                
                if (selectedAllergies.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedAllergies.forEach { allergy ->
                            AssistChip(
                                onClick = { selectedAllergies.remove(allergy) },
                                label = { Text(allergy, fontSize = 12.sp) },
                                trailingIcon = { Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
                
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customAllergy,
                        onValueChange = { customAllergy = it },
                        placeholder = { Text("Add custom allergy", fontSize = 12.sp) },
                        singleLine = true,
                        shape = FieldShape,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (customAllergy.isNotBlank() && customAllergy.trim() !in selectedAllergies) {
                                selectedAllergies.add(customAllergy.trim())
                                customAllergy = ""
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Add, "Add", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(Modifier.height(12.dp))
                
                // ── Conditions (chip-based) ───────────────────────────────────
                Text("Known illnesses / conditions", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetConditions.forEach { condition ->
                        val isSelected = selectedConditions.contains(condition)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedConditions.remove(condition)
                                else selectedConditions.add(condition)
                            },
                            label = { Text(condition, fontSize = 12.sp) }
                        )
                    }
                }
                
                if (selectedConditions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedConditions.forEach { condition ->
                            AssistChip(
                                onClick = { selectedConditions.remove(condition) },
                                label = { Text(condition, fontSize = 12.sp) },
                                trailingIcon = { Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
                
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customCondition,
                        onValueChange = { customCondition = it },
                        placeholder = { Text("Add custom condition", fontSize = 12.sp) },
                        singleLine = true,
                        shape = FieldShape,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (customCondition.isNotBlank() && customCondition.trim() !in selectedConditions) {
                                selectedConditions.add(customCondition.trim())
                                customCondition = ""
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Add, "Add", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                // Emergency contact
                OutlinedTextField(
                    value = ecName,
                    onValueChange = { ecName = it },
                    label = { Text("Emergency contact name") },
                    singleLine = true,
                    shape = FieldShape,
                    colors = profileFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ecPhone,
                    onValueChange = { ecPhone = com.example.loginapp.util.Validation.filterPhoneInput(it) },
                    label = { Text("Emergency contact phone") },
                    placeholder = { Text("+639171234567 or 9171234567") },
                    singleLine = true,
                    isError = com.example.loginapp.util.Validation.phoneError(ecPhone) != null && ecPhone.isNotBlank(),
                    supportingText = {
                        com.example.loginapp.util.Validation.phoneError(ecPhone)?.let { err ->
                            if (ecPhone.isNotBlank()) Text(err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                    },
                    shape = FieldShape,
                    colors = profileFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(Modifier.height(10.dp))
                MedKitButton(text = "Save medical profile", onClick = { saveMedicalProfile() })

                Spacer(Modifier.height(24.dp))

                // ── Preferences ───────────────────────────────────────────────
                SectionLabel("Preferences")

                PreferenceRow(
                    icon     = Icons.Filled.DarkMode,
                    title    = "Dark mode",
                    subtitle = "Forest green dark theme",
                    checked  = darkMode,
                    onToggle = { appPrefs.setDarkMode(it) }
                )
                Spacer(Modifier.height(8.dp))
                PreferenceRow(
                    icon     = Icons.Filled.RecordVoiceOver,
                    title    = "Read steps aloud",
                    subtitle = "Auto-advance TTS on first-aid steps",
                    checked  = readAloud,
                    onToggle = { appPrefs.setReadAloud(it) }
                )

                Spacer(Modifier.height(24.dp))

                // ── Account actions ───────────────────────────────────────────
                SectionLabel("Account")

                Button(
                    onClick  = onLogout,
                    shape    = FieldShape,
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Log out", fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onError) }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick  = {},
                    shape    = FieldShape,
                    border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Delete account", color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.5.sp)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun PreferenceRow(
    icon:     androidx.compose.ui.graphics.vector.ImageVector,
    title:    String,
    subtitle: String,
    checked:  Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape  = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier          = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked         = checked,
                onCheckedChange = onToggle,
                colors          = SwitchDefaults.colors(
                    checkedThumbColor  = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor  = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    focusedContainerColor   = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedBorderColor    = MaterialTheme.colorScheme.outline,
    focusedBorderColor      = MaterialTheme.colorScheme.primary
)
