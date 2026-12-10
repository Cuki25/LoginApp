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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.loginapp.data.repository.StaffProfileSummary
import kotlinx.coroutines.launch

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
    
    val viewModel: StaffViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    
    var showAddScreen by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var selectedProfile by remember { mutableStateOf<StaffProfileSummary?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Load profiles from backend
    LaunchedEffect(stationType) {
        viewModel.loadProfiles()
    }
    
    // Show errors
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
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
                
                // Show loading state
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                
                // Existing Profile Cards
                items(uiState.profiles) { profile ->
                    val isPending = profile.accountStatus == "SUSPENDED" || !profile.hasPIN
                    
                    OutlinedCard(
                        onClick = {
                            if (profile.accountStatus == "SUSPENDED") {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Profile suspended. Contact Super Admin.")
                                }
                            } else if (!profile.hasPIN) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("PIN not set for this profile.")
                                }
                            } else {
                                selectedProfile = profile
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
                                tint = when {
                                    profile.accountStatus == "SUSPENDED" -> MaterialTheme.colorScheme.error
                                    !profile.hasPIN -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                profile.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                maxLines = 2
                            )
                            Text(
                                profile.employeeId,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (profile.accountStatus == "SUSPENDED") {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "SUSPENDED",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Medium
                                )
                            } else if (!profile.hasPIN) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "PIN Not Set",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Medium
                                )
                            } else if (profile.isActiveSession) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Active",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // PIN Verification Dialog - Server-Side Authentication
    if (showPinDialog && selectedProfile != null) {
        PinVerificationDialog(
            profile = selectedProfile!!,
            stationType = stationType,
            deviceId = deviceId,
            viewModel = viewModel,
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

/**
 * PIN Verification Dialog - Server-Side Authentication
 * 
 * SECURITY:
 * - PIN sent to backend for verification (never verified client-side)
 * - Progressive lockout enforced server-side
 * - Session token issued by backend
 * - Lockout timing controlled by server
 */
@Composable
private fun PinVerificationDialog(
    profile: StaffProfileSummary,
    stationType: String,
    deviceId: String,
    viewModel: StaffViewModel,
    onSuccess: (profileId: String, name: String, sessionToken: String, employeeId: String, dob: String, gender: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var showForgotPin by remember { mutableStateOf(false) }
    var resetRequestSent by remember { mutableStateOf(false) }
    
    fun handlePinSubmit() {
        if (enteredPin.length != 4) {
            errorMessage = "PIN must be 4 digits"
            return
        }
        
        viewModel.authenticateWithPIN(
            profileId = profile.profileId,
            pin = enteredPin,
            deviceId = deviceId,
            onSuccess = { sessionToken, name, employeeId, stationType ->
                // Success - profile data should come from backend
                // For now, using placeholder data until backend returns full profile
                onSuccess(
                    profile.profileId,
                    name,
                    sessionToken,
                    employeeId,
                    "", // dob - TODO: Get from backend
                    "", // gender - TODO: Get from backend
                    ""  // phone - TODO: Get from backend
                )
            },
            onError = { error ->
                errorMessage = error
                enteredPin = ""
            }
        )
    }
    
    fun handleForgotPin() {
        scope.launch {
            viewModel.requestPINReset(
                profileId = profile.profileId,
                reason = "Forgot PIN - requested via staff station",
                onSuccess = { message ->
                    resetRequestSent = true
                    showForgotPin = true
                },
                onError = { error ->
                    errorMessage = error
                }
            )
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                if (profile.accountStatus == "SUSPENDED") Icons.Default.Lock else Icons.Default.LockOpen,
                null,
                tint = if (profile.accountStatus == "SUSPENDED") 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.primary
            )
        },
        title = { 
            Text(
                if (profile.accountStatus == "SUSPENDED") "Profile Suspended" 
                else "Enter your PIN"
            ) 
        },
        text = {
            Column {
                if (resetRequestSent) {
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
                    Text("Welcome, ${profile.name}")
                    
                    if (profile.accountStatus == "SUSPENDED") {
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
                                    "This profile has been suspended.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    "Contact Super Admin",
                                    fontSize = 14.sp,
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
                            enabled = !uiState.isAuthenticating,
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
                        
                        if (uiState.isAuthenticating) {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        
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
        },
        confirmButton = {
            if (resetRequestSent) {
                TextButton(onClick = onDismiss) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            } else if (profile.accountStatus != "SUSPENDED") {
                Button(
                    onClick = { handlePinSubmit() },
                    enabled = enteredPin.length == 4 && !uiState.isAuthenticating
                ) {
                    Text("Unlock")
                }
            }
        },
        dismissButton = {
            if (!resetRequestSent) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
