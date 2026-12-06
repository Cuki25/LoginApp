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
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.*

data class StaffProfile(
    val profileId: String = "",
    val fullName: String = "",
    val staffIdNumber: String = "",
    val pinHash: String = "",
    val activeDeviceId: String? = null,
    val sessionToken: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationProfilePickerScreen(
    stationType: String, // "GUARD" or "NURSE"
    onProfileSelected: (profileId: String, name: String, sessionToken: String) -> Unit
) {
    val context = LocalContext.current
    val deviceId = remember {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
    
    val firestore = FirebaseFirestore.getInstance()
    val collectionName = if (stationType == "GUARD") "guard_profiles" else "nurse_profiles"
    
    var profiles by remember { mutableStateOf<List<StaffProfile>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showSwitchDialog by remember { mutableStateOf(false) }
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
                        pinHash = doc.getString("pinHash") ?: "",
                        activeDeviceId = doc.getString("activeDeviceId"),
                        sessionToken = doc.getString("sessionToken"),
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()
            }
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
                "Select your profile to continue",
                style = MaterialTheme.typography.titleMedium,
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
                        onClick = { showAddDialog = true },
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
                                "Add Profile",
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
                            if (profile.activeDeviceId != null && profile.activeDeviceId != deviceId) {
                                showSwitchDialog = true
                            } else {
                                showPinDialog = true
                            }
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
                                tint = MaterialTheme.colorScheme.onSurface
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
                            if (profile.activeDeviceId != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Active on a device",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Profile Dialog
    if (showAddDialog) {
        var fullName by remember { mutableStateOf("") }
        var idNumber by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add ${if (stationType == "GUARD") "Guard" else "Nurse"} Profile") },
            text = {
                Column {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMsg = "" },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = idNumber,
                        onValueChange = { idNumber = it; errorMsg = "" },
                        label = { Text("Staff ID Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) { pin = it; errorMsg = "" } },
                        label = { Text("4-Digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) { confirmPin = it; errorMsg = "" } },
                        label = { Text("Confirm PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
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
                    onClick = {
                        when {
                            fullName.isBlank() -> errorMsg = "Full name is required"
                            idNumber.isBlank() -> errorMsg = "Staff ID is required"
                            pin.length != 4 -> errorMsg = "PIN must be exactly 4 digits"
                            pin != confirmPin -> errorMsg = "PINs do not match"
                            else -> {
                                scope.launch {
                                    try {
                                        val pinHash = hashPin(pin)
                                        val newProfile = hashMapOf(
                                            "fullName" to fullName.trim(),
                                            "staffIdNumber" to idNumber.trim(),
                                            "pinHash" to pinHash,
                                            "activeDeviceId" to null,
                                            "sessionToken" to null,
                                            "createdAt" to System.currentTimeMillis()
                                        )
                                        firestore.collection(collectionName).add(newProfile).await()
                                        showAddDialog = false
                                        snackbarHostState.showSnackbar("Profile added successfully")
                                    } catch (e: Exception) {
                                        errorMsg = "Failed to add profile: ${e.message}"
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Device Switch Confirmation Dialog
    if (showSwitchDialog && selectedProfile != null) {
        AlertDialog(
            onDismissRequest = { showSwitchDialog = false; selectedProfile = null },
            icon = { Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Switch Device?") },
            text = {
                Text("You are currently logged in to a different device. Are you sure you want to switch to this device?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSwitchDialog = false
                        showPinDialog = true
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSwitchDialog = false
                        selectedProfile = null
                    }
                ) {
                    Text("No")
                }
            }
        )
    }

    // PIN Verification Dialog
    if (showPinDialog && selectedProfile != null) {
        var enteredPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPinDialog = false; selectedProfile = null },
            title = { Text("Enter your PIN") },
            text = {
                Column {
                    Text("Welcome, ${selectedProfile!!.fullName}")
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = { 
                            if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                                enteredPin = it
                                pinError = ""
                            }
                        },
                        label = { Text("4-Digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(pinError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (enteredPin.length != 4) {
                            pinError = "PIN must be 4 digits"
                            return@Button
                        }
                        
                        scope.launch {
                            try {
                                val enteredHash = hashPin(enteredPin)
                                if (enteredHash == selectedProfile!!.pinHash) {
                                    // PIN correct - generate new session
                                    val newSessionToken = UUID.randomUUID().toString()
                                    firestore.collection(collectionName)
                                        .document(selectedProfile!!.profileId)
                                        .update(
                                            mapOf(
                                                "activeDeviceId" to deviceId,
                                                "sessionToken" to newSessionToken
                                            )
                                        ).await()
                                    
                                    showPinDialog = false
                                    onProfileSelected(
                                        selectedProfile!!.profileId,
                                        selectedProfile!!.fullName,
                                        newSessionToken
                                    )
                                } else {
                                    pinError = "Incorrect PIN"
                                }
                            } catch (e: Exception) {
                                pinError = "Error: ${e.message}"
                            }
                        }
                    }
                ) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPinDialog = false
                        selectedProfile = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun hashPin(pin: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}
