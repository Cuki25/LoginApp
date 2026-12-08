package com.example.loginapp.ui.admin

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProfileScreen(
    session: SessionManager,
    onLogout: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    
    val profileId = session.getActiveStaffProfileId()
    val stationType = session.getActiveStaffStationType()
    val collectionName = if (stationType == "GUARD") "guard_profiles" else "nurse_profiles"
    
    var fullName by remember { mutableStateOf(session.getActiveStaffName()) }
    var employeeId by remember { mutableStateOf(session.getActiveStaffEmployeeId()) }
    var dateOfBirth by remember { mutableStateOf(session.getActiveStaffDOB()) }
    var gender by remember { mutableStateOf(session.getActiveStaffGender()) }
    var contactNumber by remember { mutableStateOf(session.getActiveStaffPhone()) }
    
    var showGenderMenu by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }
    
    val genderOptions = listOf("Male", "Female", "Prefer not to say")
    
    fun validatePhilippineNumber(number: String): Boolean {
        return when {
            number.startsWith("09") && number.length == 11 && number.all { it.isDigit() } -> true
            number.startsWith("+639") && number.length == 13 && number.substring(1).all { it.isDigit() } -> true
            else -> false
        }
    }
    
    fun saveProfile() {
        if (!validatePhilippineNumber(contactNumber)) {
            saveMessage = "Invalid contact number format"
            return
        }
        
        isSaving = true
        scope.launch {
            try {
                firestore.collection(collectionName).document(profileId)
                    .update(
                        mapOf(
                            "fullName" to fullName,
                            "staffIdNumber" to employeeId,
                            "dateOfBirth" to dateOfBirth,
                            "gender" to gender,
                            "contactNumber" to contactNumber
                        )
                    ).await()
                
                // Update session
                session.saveActiveStaffProfile(
                    profileId = profileId,
                    name = fullName,
                    sessionToken = session.getActiveStaffSessionToken(),
                    employeeId = employeeId,
                    dob = dateOfBirth,
                    gender = gender,
                    phone = contactNumber,
                    stationType = stationType
                )
                
                saveMessage = "Profile updated successfully"
            } catch (e: Exception) {
                saveMessage = "Error: ${e.message}"
            } finally {
                isSaving = false
            }
        }
    }
    
    fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
                dateOfBirth = dateFormat.format(selectedDate.time)
            },
            calendar.get(Calendar.YEAR) - 25,
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Profile Header
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    if (stationType == "NURSE") Icons.Filled.LocalHospital else Icons.Filled.Security,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    fullName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    if (stationType == "NURSE") "Campus Nurse" else "Security Guard",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Personal Information",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(12.dp))

        // Full Name
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Filled.Person, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // Employee ID
        OutlinedTextField(
            value = employeeId,
            onValueChange = {
                if (it.all { char -> char.isDigit() }) employeeId = it
            },
            label = { Text("Employee / Staff ID") },
            leadingIcon = { Icon(Icons.Filled.Badge, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // Date of Birth
        OutlinedTextField(
            value = dateOfBirth,
            onValueChange = {},
            label = { Text("Date of Birth") },
            leadingIcon = { Icon(Icons.Filled.CalendarToday, null) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker() }) {
                    Icon(Icons.Filled.CalendarMonth, "Pick Date")
                }
            },
            readOnly = true,
            singleLine = true,
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // Gender
        ExposedDropdownMenuBox(
            expanded = showGenderMenu,
            onExpandedChange = { showGenderMenu = it }
        ) {
            OutlinedTextField(
                value = gender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Gender") },
                leadingIcon = { Icon(Icons.Filled.Wc, null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGenderMenu) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = showGenderMenu,
                onDismissRequest = { showGenderMenu = false }
            ) {
                genderOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            gender = option
                            showGenderMenu = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Contact Number
        OutlinedTextField(
            value = contactNumber,
            onValueChange = { contactNumber = it },
            label = { Text("Contact Number") },
            leadingIcon = { Icon(Icons.Filled.Phone, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            supportingText = { Text("09XXXXXXXXX or +639XXXXXXXXX", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (saveMessage != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                saveMessage!!,
                fontSize = 13.sp,
                color = if (saveMessage!!.contains("successfully")) 
                    MaterialTheme.colorScheme.primary 
                else MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { saveProfile() },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Save Changes")
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Security",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = { showPinDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Lock, null)
            Spacer(Modifier.width(8.dp))
            Text("Change PIN")
        }

        Spacer(Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = onSwitchProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.SwapHoriz, null)
            Spacer(Modifier.width(8.dp))
            Text("Switch Profile")
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { showLogoutDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Log Out")
        }

        Spacer(Modifier.height(16.dp))
    }

    // PIN Dialog
    if (showPinDialog) {
        ChangePinDialog(
            profileId = profileId,
            collectionName = collectionName,
            onDismiss = { showPinDialog = false }
        )
    }

    // Logout Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out") },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                Button(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Log Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ChangePinDialog(
    profileId: String,
    collectionName: String,
    onDismiss: () -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var isChanging by remember { mutableStateOf(false) }
    
    fun changePin() {
        when {
            newPin.length != 4 -> errorMsg = "PIN must be 4 digits"
            newPin != confirmPin -> errorMsg = "PINs do not match"
            else -> {
                isChanging = true
                scope.launch {
                    try {
                        val pinHash = hashPin(newPin)
                        firestore.collection(collectionName).document(profileId)
                            .update("pinHash", pinHash)
                            .await()
                        onDismiss()
                    } catch (e: Exception) {
                        errorMsg = "Error: ${e.message}"
                        isChanging = false
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change PIN") },
        text = {
            Column {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            newPin = it
                            errorMsg = ""
                        }
                    },
                    label = { Text("New 4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            confirmPin = it
                            errorMsg = ""
                        }
                    },
                    label = { Text("Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = confirmPin.isNotEmpty() && confirmPin != newPin,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { changePin() },
                enabled = !isChanging && newPin.length == 4 && confirmPin.length == 4
            ) {
                if (isChanging) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Change PIN")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun hashPin(pin: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}
