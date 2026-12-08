package com.example.loginapp.ui.admin

import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.*

data class StaffProfile(
    val profileId: String = "",
    val fullName: String = "",
    val staffIdNumber: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val contactNumber: String = "",
    val pinHash: String = "",
    val failedAttempts: Int = 0,
    val lockoutCycleCount: Int = 0,
    val lockoutUntil: Long = 0L,
    val pinResetRequested: Boolean = false,
    val activeDeviceId: String? = null,
    val sessionToken: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationProfilePickerScreen(
    stationType: String, // "GUARD" or "NURSE"
    onProfileSelected: (profileId: String, name: String, sessionToken: String, employeeId: String, dob: String, gender: String, phone: String, stationType: String) -> Unit
) {
    val context = LocalContext.current
    val deviceId = remember {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
    
    val firestore = FirebaseFirestore.getInstance()
    val collectionName = if (stationType == "GUARD") "guard_profiles" else "nurse_profiles"
    
    var profiles by remember { mutableStateOf<List<StaffProfile>>(emptyList()) }
    var showAddScreen by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var selectedProfile by remember { mutableStateOf<StaffProfile?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Load profiles
    LaunchedEffect(collectionName) {
        firestore.collection(collectionName)
            .addSnapshotListener { snapshot, _ ->
                profiles = snapshot?.documents?.mapNotNull { doc ->
                    StaffProfile(
                        profileId = doc.id,
                        fullName = doc.getString("fullName") ?: "",
                        staffIdNumber = doc.getString("staffIdNumber") ?: "",
                        dateOfBirth = doc.getString("dateOfBirth") ?: "",
                        gender = doc.getString("gender") ?: "",
                        contactNumber = doc.getString("contactNumber") ?: "",
                        pinHash = doc.getString("pinHash") ?: "",
                        failedAttempts = (doc.getLong("failedAttempts") ?: 0L).toInt(),
                        lockoutCycleCount = (doc.getLong("lockoutCycleCount") ?: 0L).toInt(),
                        lockoutUntil = doc.getLong("lockoutUntil") ?: 0L,
                        pinResetRequested = doc.getBoolean("pinResetRequested") ?: false,
                        activeDeviceId = doc.getString("activeDeviceId"),
                        sessionToken = doc.getString("sessionToken"),
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()
            }
    }

    if (showAddScreen) {
        AddStationProfileScreen(
            stationType = stationType,
            onProfileCreated = { profileId, name, sessionToken, employeeId, dob, gender, phone ->
                showAddScreen = false
                onProfileSelected(profileId, name, sessionToken, employeeId, dob, gender, phone, stationType)
            },
            onDismiss = { showAddScreen = false }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Who's on Duty?", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                if (stationType == "GUARD") "Guard Station" else "Nurse Station",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(Modifier.height(4.dp))
            
            Text(
                "Select your profile to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(Modifier.height(16.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Add Profile Card
                item {
                    OutlinedCard(
                        onClick = { showAddScreen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "+ Add Profile",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                // Existing Profile Cards
                items(profiles) { profile ->
                    OutlinedCard(
                        onClick = {
                            selectedProfile = profile
                            showPinDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = if (profile.pinResetRequested) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                profile.fullName,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                maxLines = 2
                            )
                            Text(
                                profile.staffIdNumber,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (profile.pinResetRequested) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "PIN Reset Pending",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // PIN Verification Dialog with Progressive Lockout
    if (showPinDialog && selectedProfile != null) {
        PinVerificationDialog(
            profile = selectedProfile!!,
            stationType = stationType,
            collectionName = collectionName,
            deviceId = deviceId,
            onSuccess = { profileId, name, sessionToken, employeeId, dob, gender, phone ->
                showPinDialog = false
                onProfileSelected(profileId, name, sessionToken, employeeId, dob, gender, phone, stationType)
            },
            onDismiss = { 
                showPinDialog = false
                selectedProfile = null
            }
        )
    }
}

private fun hashPin(pin: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

@Composable
private fun PinVerificationDialog(
    profile: StaffProfile,
    stationType: String,
    collectionName: String,
    deviceId: String,
    onSuccess: (profileId: String, name: String, sessionToken: String, employeeId: String, dob: String, gender: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()
    
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLocked by remember { mutableStateOf(profile.lockoutUntil > System.currentTimeMillis()) }
    var remainingTime by remember { mutableStateOf(0L) }
    var showForgotPin by remember { mutableStateOf(false) }
    
    // Live countdown timer
    LaunchedEffect(profile.lockoutUntil) {
        if (profile.lockoutUntil > System.currentTimeMillis()) {
            isLocked = true
            while (System.currentTimeMillis() < profile.lockoutUntil) {
                remainingTime = profile.lockoutUntil - System.currentTimeMillis()
                delay(1000)
            }
            isLocked = false
        }
    }
    
    fun formatTime(millis: Long): String {
        val seconds = millis / 1000
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }
    
    fun handlePinSubmit() {
        if (enteredPin.length != 4) {
            errorMessage = "PIN must be 4 digits"
            return
        }
        
        scope.launch {
            try {
                val enteredHash = hashPin(enteredPin)
                if (enteredHash == profile.pinHash) {
                    // Correct PIN - reset lockout and create session
                    val sessionToken = UUID.randomUUID().toString()
                    firestore.collection(collectionName)
                        .document(profile.profileId)
                        .update(
                            mapOf(
                                "failedAttempts" to 0,
                                "lockoutCycleCount" to 0,
                                "lockoutUntil" to 0L,
                                "activeDeviceId" to deviceId,
                                "sessionToken" to sessionToken
                            )
                        ).await()
                    
                    onSuccess(
                        profile.profileId,
                        profile.fullName,
                        sessionToken,
                        profile.staffIdNumber,
                        profile.dateOfBirth,
                        profile.gender,
                        profile.contactNumber
                    )
                } else {
                    // Wrong PIN - increment failed attempts
                    val newFailedAttempts = profile.failedAttempts + 1
                    
                    if (newFailedAttempts >= 5) {
                        // 5th wrong attempt - trigger lockout
                        val newCycleCount = profile.lockoutCycleCount + 1
                        val lockoutDuration = if (newCycleCount == 1) {
                            30_000L // 30 seconds for first lockout
                        } else {
                            (newCycleCount - 1) * 30 * 60_000L // 30 min increments after
                        }
                        val lockoutUntil = System.currentTimeMillis() + lockoutDuration
                        
                        firestore.collection(collectionName)
                            .document(profile.profileId)
                            .update(
                                mapOf(
                                    "failedAttempts" to 0,
                                    "lockoutCycleCount" to newCycleCount,
                                    "lockoutUntil" to lockoutUntil
                                )
                            ).await()
                        
                        isLocked = true
                        remainingTime = lockoutDuration
                        errorMessage = "Profile locked. Try again in ${formatTime(lockoutDuration)}"
                        enteredPin = ""
                    } else {
                        // Still have attempts remaining
                        firestore.collection(collectionName)
                            .document(profile.profileId)
                            .update("failedAttempts", newFailedAttempts)
                            .await()
                        
                        val attemptsLeft = 5 - newFailedAttempts
                        errorMessage = "Incorrect PIN. $attemptsLeft attempts remaining."
                        enteredPin = ""
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            }
        }
    }
    
    fun handleForgotPin() {
        scope.launch {
            try {
                // Create PIN reset request
                val requestData = hashMapOf(
                    "profileId" to profile.profileId,
                    "staffName" to profile.fullName,
                    "employeeId" to profile.staffIdNumber,
                    "stationType" to stationType,
                    "timestamp" to System.currentTimeMillis(),
                    "status" to "PENDING"
                )
                firestore.collection("pin_reset_requests").add(requestData).await()
                
                // Mark profile as requesting reset
                firestore.collection(collectionName)
                    .document(profile.profileId)
                    .update("pinResetRequested", true)
                    .await()
                
                showForgotPin = true
            } catch (e: Exception) {
                errorMessage = "Failed to submit reset request: ${e.message}"
            }
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                null,
                tint = if (isLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        },
        title = { 
            Text(if (isLocked) "Profile Locked" else "Enter your PIN") 
        },
        text = {
            Column {
                if (showForgotPin) {
                    Icon(
                        Icons.Default.CheckCircle,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp).align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "PIN reset request sent to the Super Admin Dashboard.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text("Welcome, ${profile.fullName}")
                    
                    if (isLocked) {
                        Spacer(Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Profile locked. Try again in",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    formatTime(remainingTime),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = enteredPin,
                            onValueChange = { 
                                if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                                    enteredPin = it
                                    errorMessage = ""
                                }
                            },
                            label = { Text("4-Digit PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            enabled = !isLocked,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        if (errorMessage.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                        
                        if (!isLocked) {
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = { handleForgotPin() },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Text(
                                    "Forgot PIN?",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (showForgotPin) {
                TextButton(onClick = onDismiss) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            } else if (!isLocked) {
                Button(
                    onClick = { handlePinSubmit() },
                    enabled = enteredPin.length == 4
                ) {
                    Text("Unlock")
                }
            }
        },
        dismissButton = {
            if (!showForgotPin) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

