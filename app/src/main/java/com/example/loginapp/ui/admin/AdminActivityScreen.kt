package com.example.loginapp.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

data class ActivityItem(
    val id: String = "",
    val type: String = "", // "SOS" or "MESSAGE"
    val studentName: String = "",
    val studentNumber: String = "",
    val floor: String? = null,
    val text: String = "",
    val timestamp: Long = 0L,
    val status: String = "PENDING" // "PENDING", "RESPONDING", "RESOLVED"
)

@Composable
fun AdminActivityScreen(
    session: SessionManager,
    userRole: String,
    onNavigateToMessages: () -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    
    var activities by remember { mutableStateOf<List<ActivityItem>>(emptyList()) }
    var unreadMessageCount by remember { mutableStateOf(0) }
    var isAutoArchiving by remember { mutableStateOf(false) }
    
    val sixMonthsAgoMs = System.currentTimeMillis() - (180L * 24 * 60 * 60 * 1000)
    
    // Auto-archive old records on load
    LaunchedEffect(Unit) {
        isAutoArchiving = true
        try {
            // Auto-archive old SOS alerts
            val oldSosAlerts = firestore.collection("sos_alerts")
                .whereLessThan("timestamp", sixMonthsAgoMs)
                .get()
                .await()
            
            oldSosAlerts.documents.forEach { doc ->
                if (doc.getBoolean("archived") != true) {
                    doc.reference.update(
                        mapOf(
                            "archived" to true,
                            "archivedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            
            // Auto-archive old messages
            val oldMessages = firestore.collection("emergency_messages")
                .whereLessThan("timestamp", sixMonthsAgoMs)
                .get()
                .await()
            
            oldMessages.documents.forEach { doc ->
                if (doc.getBoolean("archived") != true) {
                    doc.reference.update(
                        mapOf(
                            "archived" to true,
                            "archivedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Handle error silently
        } finally {
            isAutoArchiving = false
        }
    }
    
    // Real-time activity listener
    LaunchedEffect(sixMonthsAgoMs) {
        // Listen to SOS alerts
        val sosListener = firestore.collection("sos_alerts")
            .whereGreaterThanOrEqualTo("timestamp", sixMonthsAgoMs)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val sosItems = snapshot?.documents?.mapNotNull { doc ->
                    if (doc.getBoolean("archived") == true) return@mapNotNull null
                    ActivityItem(
                        id = doc.id,
                        type = "SOS",
                        studentName = doc.getString("studentName") ?: "Unknown",
                        studentNumber = doc.getString("studentNumber") ?: "",
                        floor = doc.getString("reportedFloor"),
                        text = "SOS Alert triggered",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        status = doc.getString("status") ?: "PENDING"
                    )
                } ?: emptyList()
                
                // Merge with messages
                scope.launch {
                    try {
                        val msgSnapshot = firestore.collection("emergency_messages")
                            .whereGreaterThanOrEqualTo("timestamp", sixMonthsAgoMs)
                            .orderBy("timestamp", Query.Direction.DESCENDING)
                            .get()
                            .await()
                        
                        val msgItems = msgSnapshot.documents.mapNotNull { doc ->
                            if (doc.getBoolean("archived") == true) return@mapNotNull null
                            ActivityItem(
                                id = doc.id,
                                type = "MESSAGE",
                                studentName = doc.getString("senderName") ?: "Unknown",
                                studentNumber = doc.getString("senderStudentNumber") ?: "",
                                floor = doc.getString("floorTag"),
                                text = doc.getString("text") ?: "",
                                timestamp = doc.getLong("timestamp") ?: 0L,
                                status = "PENDING"
                            )
                        }
                        
                        activities = (sosItems + msgItems).sortedByDescending { it.timestamp }
                    } catch (e: Exception) {
                        activities = sosItems
                    }
                }
            }
        
        // Count unread messages (Nurse only)
        if (userRole == "NURSE") {
            firestore.collection("emergency_messages")
                .whereEqualTo("read", false)
                .addSnapshotListener { snapshot, _ ->
                    unreadMessageCount = snapshot?.size() ?: 0
                }
        }
    }
    
    fun updateActivityStatus(activityId: String, newStatus: String) {
        scope.launch {
            try {
                firestore.collection("sos_alerts").document(activityId)
                    .update("status", newStatus)
                    .await()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Nurse Messages Button
        if (userRole == "NURSE") {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (unreadMessageCount > 0) 
                        MaterialTheme.colorScheme.errorContainer 
                    else MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(0.dp),
                onClick = onNavigateToMessages,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Chat,
                        null,
                        tint = if (unreadMessageCount > 0) 
                            MaterialTheme.colorScheme.error 
                        else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Messages",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (unreadMessageCount > 0) {
                            Text(
                                "$unreadMessageCount unread",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    if (unreadMessageCount > 0) {
                        Badge {
                            Text(unreadMessageCount.toString())
                        }
                    }
                    Icon(
                        Icons.Filled.ArrowForward,
                        null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        
        if (isAutoArchiving) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // Activity List
        if (activities.isEmpty() && !isAutoArchiving) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Assignment,
                        null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No recent activity",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Activity from the last 6 months will appear here",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activities) { activity ->
                    ActivityItemCard(
                        activity = activity,
                        onUpdateStatus = { newStatus ->
                            if (activity.type == "SOS") {
                                updateActivityStatus(activity.id, newStatus)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityItemCard(
    activity: ActivityItem,
    onUpdateStatus: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        if (activity.type == "SOS") Icons.Filled.Warning else Icons.Filled.Message,
                        null,
                        tint = if (activity.type == "SOS") Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            if (activity.type == "SOS") "SOS ALERT" else "Emergency Message",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activity.type == "SOS") Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            activity.studentName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (activity.studentNumber.isNotBlank()) {
                            Text(
                                "ID: ${activity.studentNumber}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (activity.floor != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    null,
                                    modifier = Modifier.size(14.dp),
                                    tint = Color(0xFFD32F2F)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    activity.floor!!,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFD32F2F)
                                )
                            }
                        }
                        if (activity.text.isNotBlank() && activity.type == "MESSAGE") {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                activity.text,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                Surface(
                    color = when (activity.status) {
                        "RESPONDING" -> Color(0xFFFF9800).copy(alpha = 0.2f)
                        "RESOLVED" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        activity.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (activity.status) {
                            "RESPONDING" -> Color(0xFFFF9800)
                            "RESOLVED" -> Color(0xFF4CAF50)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            
            Spacer(Modifier.height(8.dp))
            
            Text(
                formatFullTimestamp(activity.timestamp),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            if (activity.type == "SOS" && activity.status != "RESOLVED") {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activity.status == "PENDING") {
                        OutlinedButton(
                            onClick = { onUpdateStatus("RESPONDING") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Responding", fontSize = 12.sp)
                        }
                    }
                    Button(
                        onClick = { onUpdateStatus("RESOLVED") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (activity.status == "RESPONDING") "Mark Resolved" else "Resolve",
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatFullTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("hh:mm:ss a • MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
