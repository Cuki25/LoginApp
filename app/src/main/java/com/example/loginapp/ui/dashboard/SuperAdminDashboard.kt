package com.example.loginapp.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.components.MedKitButton
import com.example.loginapp.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

data class PinResetRequest(
    val requestId: String = "",
    val profileId: String = "",
    val staffName: String = "",
    val employeeId: String = "",
    val stationType: String = "",
    val timestamp: Long = 0L,
    val status: String = "PENDING"
)

/** Role: "super_admin" — system-wide management with PIN reset capabilities. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboard(email: String, onLogout: () -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    
    var resetRequests by remember { mutableStateOf<List<PinResetRequest>>(emptyList()) }
    var selectedRequest by remember { mutableStateOf<PinResetRequest?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    
    // Load PIN reset requests
    LaunchedEffect(Unit) {
        firestore.collection("pin_reset_requests")
            .whereEqualTo("status", "PENDING")
            .addSnapshotListener { snapshot, _ ->
                resetRequests = snapshot?.documents?.mapNotNull { doc ->
                    PinResetRequest(
                        requestId = doc.id,
                        profileId = doc.getString("profileId") ?: "",
                        staffName = doc.getString("staffName") ?: "",
                        employeeId = doc.getString("employeeId") ?: "",
                        stationType = doc.getString("stationType") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        status = doc.getString("status") ?: "PENDING"
                    )
                } ?: emptyList()
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Super Admin Dashboard", fontWeight = FontWeight.Bold) },
                actions = {
                    if (resetRequests.isNotEmpty()) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(resetRequests.size.toString())
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, "Log out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Overview") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("PIN Resets")
                            if (resetRequests.isNotEmpty()) {
                                Spacer(Modifier.width(8.dp))
                                Badge { Text(resetRequests.size.toString()) }
                            }
                        }
                    }
                )
            }
            
            when (selectedTab) {
                0 -> OverviewTab(email)
                1 -> PinResetTab(
                    requests = resetRequests,
                    onResetPin = { request ->
                        selectedRequest = request
                        showResetDialog = true
                    }
                )
            }
        }
    }

    // PIN Reset Dialog
    if (showResetDialog && selectedRequest != null) {
        PinResetDialog(
            request = selectedRequest!!,
            onConfirm = { newPin ->
                scope.launch {
                    try {
                        val collectionName = if (selectedRequest!!.stationType == "GUARD") 
                            "guard_profiles" else "nurse_profiles"
                        val pinHash = hashPin(newPin)
                        
                        // Update profile with new PIN and clear lockout
                        firestore.collection(collectionName)
                            .document(selectedRequest!!.profileId)
                            .update(
                                mapOf(
                                    "pinHash" to pinHash,
                                    "failedAttempts" to 0,
                                    "lockoutCycleCount" to 0,
                                    "lockoutUntil" to 0L,
                                    "pinResetRequested" to false
                                )
                            ).await()
                        
                        // Mark request as completed
                        firestore.collection("pin_reset_requests")
                            .document(selectedRequest!!.requestId)
                            .update("status", "COMPLETED")
                            .await()
                        
                        showResetDialog = false
                        selectedRequest = null
                    } catch (e: Exception) {
                        // Handle error silently for now
                    }
                }
            },
            onDismiss = {
                showResetDialog = false
                selectedRequest = null
            }
        )
    }
}

@Composable
private fun OverviewTab(email: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedKitBackground)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.ManageAccounts, contentDescription = null,
            tint = MedKitEmergencyRed, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("Super Admin Dashboard", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MedKitInkMain)
        Spacer(Modifier.height(6.dp))
        Text(email, fontSize = 13.sp, color = MedKitInkSoft, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text("Role: Super Admin", fontSize = 12.sp, color = MedKitEmergencyRed)
        Spacer(Modifier.height(32.dp))
        Text(
            "Welcome to the Super Admin Dashboard.\nManage staff PIN resets, view system logs, and configure campus settings.",
            fontSize = 13.sp, color = MedKitInkSoft, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PinResetTab(
    requests: List<PinResetRequest>,
    onResetPin: (PinResetRequest) -> Unit
) {
    if (requests.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.CheckCircle,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "No pending PIN reset requests",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(requests) { request ->
                PinResetRequestCard(
                    request = request,
                    onReset = { onResetPin(request) }
                )
            }
        }
    }
}

@Composable
private fun PinResetRequestCard(
    request: PinResetRequest,
    onReset: () -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.US)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        request.staffName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Employee ID: ${request.employeeId}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Station: ${request.stationType}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        dateFormat.format(Date(request.timestamp)),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Badge(
                    containerColor = MaterialTheme.colorScheme.tertiary
                ) {
                    Text("PENDING")
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Button(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LockReset, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Reset PIN")
            }
        }
    }
}

@Composable
private fun PinResetDialog(
    request: PinResetRequest,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.LockReset, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Reset PIN for ${request.staffName}") },
        text = {
            Column {
                Text(
                    "Employee ID: ${request.employeeId}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Station: ${request.stationType}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = newPin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                            newPin = it
                            errorMessage = ""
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
                        if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                            confirmPin = it
                            errorMessage = ""
                        }
                    },
                    label = { Text("Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = confirmPin.isNotEmpty() && confirmPin != newPin,
                    supportingText = if (confirmPin.isNotEmpty() && confirmPin != newPin) {
                        { Text("PINs do not match", color = MaterialTheme.colorScheme.error) }
                    } else null,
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        newPin.length != 4 -> errorMessage = "PIN must be exactly 4 digits"
                        newPin != confirmPin -> errorMessage = "PINs do not match"
                        else -> onConfirm(newPin)
                    }
                },
                enabled = newPin.length == 4 && confirmPin.length == 4
            ) {
                Text("Reset PIN")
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

