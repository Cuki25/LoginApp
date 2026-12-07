package com.example.loginapp.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.components.MedKitButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NurseDashboard(email: String, staffName: String, onLogout: () -> Unit) {
    val firestore = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    
    var clinicAvailable by remember { mutableStateOf(false) }
    var updatedBy by remember { mutableStateOf("") }
    var messageCount by remember { mutableStateOf(0) }
    
    // Real-time clinic status listener
    LaunchedEffect(Unit) {
        firestore.collection("clinic_status").document("main")
            .addSnapshotListener { snap, _ ->
                clinicAvailable = snap?.getBoolean("isAvailable") ?: false
                updatedBy = snap?.getString("updatedBy") ?: ""
            }
        
        // Count unread emergency messages
        firestore.collection("emergency_messages")
            .whereEqualTo("recipientRole", "staff")
            .whereEqualTo("read", false)
            .addSnapshotListener { snapshot, _ ->
                messageCount = snapshot?.size() ?: 0
            }
    }
    
    fun toggleClinicStatus() {
        firestore.collection("clinic_status").document("main")
            .set(mapOf(
                "isAvailable" to !clinicAvailable,
                "updatedBy" to staffName,
                "updatedAt" to System.currentTimeMillis()
            ), SetOptions.merge())
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text("Clinic Dashboard", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(6.dp))
        Text(staffName, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(email, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Role: Campus Nurse", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        
        Spacer(Modifier.height(24.dp))
        
        // Clinic Status Toggle Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (clinicAvailable) Color(0xFF1E7D4F) else Color(0xFFE57373)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().clickable { toggleClinicStatus() }
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.LocalHospital, null, 
                    tint = Color.White, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Clinic Status", 
                        fontSize = 14.sp, 
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (clinicAvailable) "✓ Available" else "✗ Unavailable",
                        fontSize = 24.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = Color.White
                    )
                    if (updatedBy.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Updated by $updatedBy", 
                            fontSize = 11.sp, 
                            color = Color.White.copy(alpha = 0.8f))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TAP TO", 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = Color.White,
                        textAlign = TextAlign.Center)
                    Text("TOGGLE", 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = Color.White,
                        textAlign = TextAlign.Center)
                }
            }
        }
        
        Spacer(Modifier.height(20.dp))
        
        // Emergency Messages Summary
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (messageCount > 0) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Chat, 
                    null,
                    tint = if (messageCount > 0) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Emergency Messages", 
                        fontSize = 15.sp, 
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = if (messageCount > 0) "$messageCount unread message${if (messageCount > 1) "s" else ""}"
                               else "No new messages",
                        fontSize = 13.sp,
                        color = if (messageCount > 0) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Filled.ArrowForward, null, 
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        Text(
            "Shared clinic status is visible to all nurse accounts. Incoming messages, medical logs, and student health records will appear here.",
            fontSize = 13.sp, 
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, 
            lineHeight = 20.sp
        )
        
        Spacer(Modifier.height(32.dp))
        
        MedKitButton(text = "Log out", onClick = onLogout)
    }
}
