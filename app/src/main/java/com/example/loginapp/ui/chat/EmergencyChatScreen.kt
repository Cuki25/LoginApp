package com.example.loginapp.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

data class EmergencyMessage(
    val messageId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderStudentNumber: String = "",
    val senderLevel: String = "",
    val senderCourseOrStrand: String = "",
    val senderSection: String = "",
    val senderAge: Int = 0,
    val senderReligion: String = "",
    val isBystanderReport: Boolean = false,
    val text: String = "",
    val floorTag: String? = null,
    val senderRole: String = "STUDENT",
    val targetThreadUid: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyChatScreen(
    session: SessionManager,
    onNavigateBack: () -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    val currentUid = session.getUserId() ?: ""
    val currentEmail = session.getEmail() ?: ""
    val fullName = session.getFullName().ifBlank { currentEmail.substringBefore('@') }
    val studentNumber = session.getStudentNumber()
    val academicLevel = session.getAcademicLevel()
    val courseOrStrand = session.getCourseOrStrand()
    val sectionNumber = session.getSectionNumber()
    val religion = session.getReligion()
    val dateOfBirth = session.getDateOfBirth()
    val age = if (dateOfBirth.isNotBlank()) calculateAgeFromDob(dateOfBirth) else 0
    val userRole = session.getRole().uppercase()
    
    var messages by remember { mutableStateOf<List<EmergencyMessage>>(emptyList()) }
    var messageText by remember { mutableStateOf("") }
    var isBystanderReport by remember { mutableStateOf(false) }
    var showFloorPicker by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    
    val listState = rememberLazyListState()

    // Real-time listener for messages
    LaunchedEffect(currentUid) {
        firestore.collection("emergency_messages")
            .whereEqualTo("targetThreadUid", currentUid)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                messages = snapshot?.documents?.mapNotNull { doc ->
                    EmergencyMessage(
                        messageId = doc.id,
                        senderUid = doc.getString("senderUid") ?: "",
                        senderName = doc.getString("senderName") ?: "",
                        senderStudentNumber = doc.getString("senderStudentNumber") ?: "",
                        senderLevel = doc.getString("senderLevel") ?: "",
                        senderCourseOrStrand = doc.getString("senderCourseOrStrand") ?: "",
                        senderSection = doc.getString("senderSection") ?: "",
                        senderAge = (doc.getLong("senderAge") ?: 0).toInt(),
                        senderReligion = doc.getString("senderReligion") ?: "",
                        isBystanderReport = doc.getBoolean("isBystanderReport") ?: false,
                        text = doc.getString("text") ?: "",
                        floorTag = doc.getString("floorTag"),
                        senderRole = doc.getString("senderRole") ?: "STUDENT",
                        targetThreadUid = doc.getString("targetThreadUid") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                } ?: emptyList()
                
                // Auto-scroll to bottom when new message arrives
                scope.launch {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.size - 1)
                    }
                }
            }
    }

    suspend fun sendMessage(text: String, floorTag: String? = null) {
        if (text.isBlank()) return
        isLoading = true
        
        val message = hashMapOf(
            "senderUid" to currentUid,
            "senderName" to fullName,
            "senderStudentNumber" to studentNumber,
            "senderLevel" to academicLevel,
            "senderCourseOrStrand" to courseOrStrand,
            "senderSection" to sectionNumber,
            "senderAge" to age,
            "senderReligion" to religion,
            "isBystanderReport" to isBystanderReport,
            "text" to text,
            "floorTag" to floorTag,
            "senderRole" to userRole,
            "targetThreadUid" to currentUid,
            "timestamp" to System.currentTimeMillis()
        )
        
        try {
            firestore.collection("emergency_messages").add(message).await()
            messageText = ""
            isBystanderReport = false
        } catch (e: Exception) {
            snackbarHostState.showSnackbar("Failed to send message: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Emergency Messages", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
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
        ) {
            // Bystander report toggle
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = isBystanderReport,
                        onClick = { isBystanderReport = !isBystanderReport },
                        label = { Text("Reporting for someone else", fontSize = 12.sp) },
                        leadingIcon = if (isBystanderReport) {
                            { Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.Chat,
                                null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "No messages yet",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Send a message to reach Security & Clinic staff",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                items(messages) { message ->
                    MessageBubble(message, currentUid)
                }
            }

            // Input area
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Floor button
                        IconButton(
                            onClick = { showFloorPicker = true },
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        ) {
                            Icon(
                                Icons.Filled.LocationOn,
                                "Select floor",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Message input
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("Type your emergency message...", fontSize = 14.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            enabled = !isLoading
                        )

                        // Send button
                        IconButton(
                            onClick = {
                                scope.launch { sendMessage(messageText) }
                            },
                            enabled = messageText.isNotBlank() && !isLoading,
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (messageText.isNotBlank()) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Filled.Send,
                                "Send",
                                tint = if (messageText.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Floor picker modal
    if (showFloorPicker) {
        AlertDialog(
            onDismissRequest = { showFloorPicker = false },
            title = { Text("Select Floor") },
            text = {
                Column {
                    val floors = listOf(
                        "Basement", "1st Floor", "2nd Floor", "3rd Floor",
                        "4th Floor", "5th Floor", "6th Floor", "7th Floor", "8th Floor"
                    )
                    floors.forEach { floor ->
                        TextButton(
                            onClick = {
                                scope.launch {
                                    sendMessage("📍 Urgent Location: $floor", floorTag = floor)
                                    showFloorPicker = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(floor, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFloorPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MessageBubble(message: EmergencyMessage, currentUid: String) {
    val isCurrentUser = message.senderUid == currentUid
    val alignment = if (isCurrentUser) Alignment.End else Alignment.Start
    val bubbleColor = if (isCurrentUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else when (message.senderRole) {
        "GUARD" -> Color(0xFFE3F2FD)  // Light blue for guard
        "NURSE" -> Color(0xFFF3E5F5)  // Light purple for nurse
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isCurrentUser) 16.dp else 4.dp,
                bottomEnd = if (isCurrentUser) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Sender info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        message.senderName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (message.senderRole != "STUDENT") {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = when (message.senderRole) {
                                "GUARD" -> Color(0xFF1976D2)
                                "NURSE" -> Color(0xFF7B1FA2)
                                else -> MaterialTheme.colorScheme.primary
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                message.senderRole,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                
                if (message.isBystanderReport) {
                    Text(
                        "⚠ Reporting for someone else",
                        fontSize = 10.sp,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(Modifier.height(4.dp))
                
                // Message text
                if (message.floorTag != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocationOn,
                            null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFD32F2F)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            message.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F)
                        )
                    }
                } else {
                    Text(
                        message.text,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                Spacer(Modifier.height(4.dp))
                
                // Timestamp
                Text(
                    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
