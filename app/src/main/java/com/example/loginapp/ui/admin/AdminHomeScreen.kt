package com.example.loginapp.ui.admin

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.example.loginapp.data.models.Incident
import com.example.loginapp.data.models.IncidentStatus
import com.example.loginapp.data.repository.IncidentRepository
import com.example.loginapp.ui.hospitals.allHospitals
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminHomeScreen(
    session: SessionManager,
    staffName: String,
    staffEmployeeId: String,
    userRole: String,
    onNavigateToActivity: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()
    val incidentRepo = remember { IncidentRepository() }
    
    var clinicAvailable by remember { mutableStateOf(false) }
    var updatedBy by remember { mutableStateOf("") }
    var recentIncident by remember { mutableStateOf<Incident?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    // Observe active incidents for this station
    LaunchedEffect(userRole) {
        incidentRepo.observeActiveIncidents(stationType = userRole).collect { incidents ->
            recentIncident = incidents.firstOrNull()
        }
    }
    
    // Clinic status listener (Nurse only)
    LaunchedEffect(Unit) {
        if (userRole == "NURSE") {
            firestore.collection("clinic_status").document("main")
                .addSnapshotListener { snap, _ ->
                    clinicAvailable = snap?.getBoolean("isAvailable") ?: false
                    updatedBy = snap?.getString("updatedBy") ?: ""
                }
        }
    }
    
    fun toggleClinicStatus() {
        scope.launch {
            firestore.collection("clinic_status").document("main")
                .set(
                    mapOf(
                        "isAvailable" to !clinicAvailable,
                        "updatedBy" to staffName,
                        "updatedAt" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                )
        }
    }
    
    fun dial(number: String) {
        val clean = number.replace(Regex("[^0-9+]"), "")
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Personalized Greeting Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (userRole == "NURSE") Icons.Filled.LocalHospital else Icons.Filled.Security,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "Hello, ${if (userRole == "NURSE") "Nurse" else "Guard"} $staffName",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "ID: $staffEmployeeId",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Clinic Status Toggle (Nurse only)
        if (userRole == "NURSE") {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (clinicAvailable) Color(0xFF1E7D4F) else Color(0xFFE57373)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { toggleClinicStatus() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocalHospital,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Clinic Status",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            if (clinicAvailable) "✓ Available" else "✗ Unavailable",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (updatedBy.isNotBlank()) {
                            Text(
                                "By $updatedBy",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Text(
                        "TAP TO\nTOGGLE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Most Recent Incident Card
        if (recentIncident != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (recentIncident?.getStatusEnum()) {
                        IncidentStatus.PENDING -> Color(0xFFFFF3E0)
                        IncidentStatus.ACKNOWLEDGED -> Color(0xFFE3F2FD)
                        else -> MaterialTheme.colorScheme.surface
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToActivity() }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Latest Incident",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(onClick = onNavigateToActivity) {
                            Text("View All", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Filled.Warning,
                            null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                recentIncident?.incidentId ?: "—",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Student: ${recentIncident?.reporterName ?: "Unknown"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (recentIncident?.reportedFloor?.isNotBlank() == true) {
                                Text(
                                    "Floor: ${recentIncident?.reportedFloor}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                IncidentStatus.displayName(
                                    recentIncident?.getStatusEnum() ?: IncidentStatus.PENDING,
                                    "en"
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = when (recentIncident?.getStatusEnum()) {
                                    IncidentStatus.PENDING -> Color(0xFFF57C00)
                                    IncidentStatus.ACKNOWLEDGED -> Color(0xFF1976D2)
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Emergency & Quick Actions
        Text(
            "Emergency & Quick Actions",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(12.dp))

        // Speed Dial 911 Button
        Button(
            onClick = { dial("911") },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD32F2F)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(Icons.Filled.Phone, null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                "SPEED DIAL 911",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        // Quick Student Lookup
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Quick student look-up...", fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Filled.Search, null)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // Nearest Health Facilities
        Text(
            "Nearest Health Facilities",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(12.dp))

        allHospitals.take(3).forEach { hospital ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocalHospital,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            hospital.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            hospital.routeMap?.distance ?: "N/A",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { dial(hospital.contact) }) {
                        Icon(
                            Icons.Filled.Phone,
                            null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("hh:mm a • MMM dd", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
