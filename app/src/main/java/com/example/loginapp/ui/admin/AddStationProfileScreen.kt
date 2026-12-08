package com.example.loginapp.ui.admin

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStationProfileScreen(
    stationType: String,
    onProfileCreated: (profileId: String, name: String, sessionToken: String, employeeId: String, dob: String, gender: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()
    val collectionName = if (stationType == "GUARD") "guard_profiles" else "nurse_profiles"
    
    var fullName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var employeeId by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    
    var showGenderMenu by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    val genderOptions = listOf("Male", "Female", "Prefer not to say")
    
    fun validatePhilippineNumber(number: String): Boolean {
        return when {
            number.startsWith("09") && number.length == 11 && number.all { it.isDigit() } -> true
            number.startsWith("+639") && number.length == 13 && number.substring(1).all { it.isDigit() } -> true
            else -> false
        }
    }
    
    fun validateForm(): Boolean {
        return when {
            fullName.isBlank() -> {
                errorMessage = "Full Name is required"
                false
            }
            dateOfBirth.isBlank() -> {
                errorMessage = "Date of Birth is required"
                false
            }
            employeeId.isBlank() -> {
                errorMessage = "Employee/Staff ID Number is required"
                false
            }
            employeeId.any { !it.isDigit() } -> {
                errorMessage = "Employee/Staff ID must contain only digits"
                false
            }
            gender.isBlank() -> {
                errorMessage = "Gender is required"
                false
            }
            contactNumber.isBlank() -> {
                errorMessage = "Contact Number is required"
                false
            }
            !validatePhilippineNumber(contactNumber) -> {
                errorMessage = "Contact number must be a valid Philippine mobile number (09XXXXXXXXX or +639XXXXXXXXX)"
                false
            }
            pin.length != 4 -> {
                errorMessage = "PIN must be exactly 4 digits"
                false
            }
            confirmPin != pin -> {
                errorMessage = "PINs do not match"
                false
            }
            else -> {
                errorMessage = ""
                true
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
                errorMessage = ""
            },
            calendar.get(Calendar.YEAR) - 25,
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
    
    fun createProfile() {
        if (!validateForm()) return
        
        isLoading = true
        scope.launch {
            try {
                val pinHash = hashPin(pin)
                val sessionToken = UUID.randomUUID().toString()
                
                val profileData = hashMapOf(
                    "fullName" to fullName.trim(),
                    "dateOfBirth" to dateOfBirth,
                    "staffIdNumber" to employeeId.trim(),
                    "gender" to gender,
                    "contactNumber" to contactNumber.trim(),
                    "pinHash" to pinHash,
                    "failedAttempts" to 0,
                    "lockoutCycleCount" to 0,
                    "lockoutUntil" to 0L,
                    "pinResetRequested" to false,
                    "createdAt" to System.currentTimeMillis()
                )
                
                val docRef = firestore.collection(collectionName).add(profileData).await()
                
                onProfileCreated(
                    docRef.id,
                    fullName.trim(),
                    sessionToken,
                    employeeId.trim(),
                    dateOfBirth,
                    gender,
                    contactNumber.trim()
                )
            } catch (e: Exception) {
                errorMessage = "Failed to create profile: ${e.message}"
                isLoading = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add ${if (stationType == "GUARD") "Guard" else "Nurse"} Profile") },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, "Back")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                "Create New Profile",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                "Please fill in all required information",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(Modifier.height(24.dp))
            
            // Full Name
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMessage = "" },
                label = { Text("Full Name *") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(Modifier.height(12.dp))
            
            // Date of Birth
            OutlinedTextField(
                value = dateOfBirth,
                onValueChange = {},
                label = { Text("Date of Birth (MM/DD/YYYY) *") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker() }) {
                        Icon(Icons.Default.CalendarMonth, "Pick Date")
                    }
                },
                readOnly = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                enabled = false
            )
            
            Spacer(Modifier.height(12.dp))
            
            // Employee/Staff ID Number
            OutlinedTextField(
                value = employeeId,
                onValueChange = { 
                    if (it.all { char -> char.isDigit() }) {
                        employeeId = it
                        errorMessage = ""
                    }
                },
                label = { Text("Employee / Staff ID Number *") },
                leadingIcon = { Icon(Icons.Default.Badge, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(Modifier.height(12.dp))
            
            // Gender Dropdown
            ExposedDropdownMenuBox(
                expanded = showGenderMenu,
                onExpandedChange = { showGenderMenu = it }
            ) {
                OutlinedTextField(
                    value = gender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender *") },
                    leadingIcon = { Icon(Icons.Default.Wc, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGenderMenu) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors()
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
                                errorMessage = ""
                            }
                        )
                    }
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            // Contact Details
            OutlinedTextField(
                value = contactNumber,
                onValueChange = { 
                    contactNumber = it
                    errorMessage = ""
                },
                label = { Text("Contact Number *") },
                leadingIcon = { Icon(Icons.Default.Phone, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                supportingText = {
                    Text(
                        "09XXXXXXXXX or +639XXXXXXXXX",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(Modifier.height(12.dp))
            
            // Enter 4-Digit PIN
            OutlinedTextField(
                value = pin,
                onValueChange = { 
                    if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                        pin = it
                        errorMessage = ""
                    }
                },
                label = { Text("Enter 4-Digit PIN *") },
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(Modifier.height(12.dp))
            
            // Re-enter 4-Digit PIN
            OutlinedTextField(
                value = confirmPin,
                onValueChange = { 
                    if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                        confirmPin = it
                        errorMessage = ""
                    }
                },
                label = { Text("Re-enter 4-Digit PIN for Confirmation *") },
                leadingIcon = { Icon(Icons.Default.LockReset, null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                isError = confirmPin.isNotEmpty() && confirmPin != pin,
                supportingText = if (confirmPin.isNotEmpty() && confirmPin != pin) {
                    { Text("PINs do not match", color = MaterialTheme.colorScheme.error) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            
            if (errorMessage.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            Button(
                onClick = { createProfile() },
                enabled = !isLoading && fullName.isNotBlank() && dateOfBirth.isNotBlank() && 
                         employeeId.isNotBlank() && gender.isNotBlank() && 
                         contactNumber.isNotBlank() && pin.length == 4 && confirmPin.length == 4,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Create Account", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun hashPin(pin: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}
