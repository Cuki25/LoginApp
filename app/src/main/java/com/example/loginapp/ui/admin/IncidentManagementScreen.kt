package com.example.loginapp.ui.admin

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.example.loginapp.data.models.Incident
import com.example.loginapp.data.models.IncidentStatus
import com.example.loginapp.data.repository.IncidentRepository
import kotlinx.coroutines.launch

@Composable
fun IncidentManagementScreen(
    session: SessionManager,
    staffName: String,
    staffProfileId: String,
    userRole: String
) {
    val scope = rememberCoroutineScope()
    val incidentRepo = remember { IncidentRepository() }
    
    var activeIncidents by remember { mutableStateOf<List<Incident>>(emptyList()) }
    var selectedIncident by remember { mutableStateOf<Incident?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Observe active incidents
    LaunchedEffect(userRole) {
        incidentRepo.observeActiveIncidents(stationType = userRole).collect { incidents ->
            activeIncidents = incidents
        }
    }
    
    fun acknowledgeIncident(incident: Incident) {
        scope.launch {
            isLoading = true
            errorMessage = null
            
            val result = incidentRepo.acknowledgeIncident(
                incidentId = incident.incidentId,
                acknowledgedBy = staffProfileId,
                acknowledgedByName = staffName,
                acknowledgedByRole = userRole
            )
            
            isLoading = false
            result.onFailure { error ->
                errorMessage = error.message
            }
        }
    }
    
    fun assignToSelf(incident: Incident) {
        scope.launch {
            isLoading = true
            errorMessage = null
            
            val result = incidentRepo.assignIncident(
                incidentId = incident.incidentId,
                staffProfileId = staffProfileId,
                staffName = staffName,
                performedBy = staffProfileId,
                performedByName = staffName,
                performedByRole = userRole
            )
            
            isLoading = false
            result.onFailure { error ->
                errorMessage = error.message
            }
        }
    }
    
    fun updateStatus(incident: Incident, newStatus: IncidentStatus) {
        scope.launch {
            isLoading = true
            errorMessage = null
            
            val result = incidentRepo.updateStatus(
                incidentId = incident.incidentId,
                newStatus = newStatus,
                performedBy = staffProfileId,
                performedByName = staffName,
                performedByRole = userRole
            )
            
            isLoading = false
            result.onFailure { error ->
                errorMessage = error.message
            }
        }
    }
    
    fun resolveIncident(incident: Incident, resolutionNotes: String) {
        scope.launch {
            isLoading = true
            errorMessage = null
            
            val result = incidentRepo.resolveIncident(
                incidentId = incident.incidentId,
                resolutionCategory = "RESOLVED_ON_SITE",
                resolutionNotes = resolutionNotes,
                referredToHospital = false,
                hospitalName = "",
                performedBy = staffProfileId,
                performedByName = staffName,
                performedByRole = userRole
            )
            
            isLoading = false
            result.onSuccess {
                selectedIncident = null
            }
            result.onFailure { error ->
                errorMessage = error.message
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "Active Incidents",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(Modifier.height(4.dp))
        
        Text(
            "${activeIncidents.size} pending response",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(Modifier.height(12.dp))
        
        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    errorMessage ?: "",
                    fontSize = 12.sp,
                    color = Color.Red,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeIncidents) { incident ->
                IncidentCard(
                    incident = incident,
                    isSelected = selectedIncident?.incidentId == incident.incidentId,
                    onClick = { selectedIncident = if (selectedIncident?.incidentId == incident.incidentId) null else incident },
                    onAcknowledge = { acknowledgeIncident(incident) },
                    onAssign = { assignToSelf(incident) },
                    onUpdateStatus = { status -> updateStatus(incident, status) },
                    onResolve = { notes -> resolveIncident(incident, notes) }
                )
            }
        }
    }
}

@Composable
private fun IncidentCard(
    incident: Incident,
    isSelected: Boolean,
    onClick: () -> Unit,
    onAcknowledge: () -> Unit,
    onAssign: () -> Unit,
    onUpdateStatus: (IncidentStatus) -> Unit,
    onResolve: (String) -> Unit
) {
    var showResolveDialog by remember { mutableStateOf(false) }
    var resolutionNotes by remember { mutableStateOf("") }
    
    val status = incident.getStatusEnum()
    
    Card(
        colors = CardDefaults.cardColors(
            containerColor = when (status) {
                IncidentStatus.PENDING -> Color(0xFFFFF3E0)
                IncidentStatus.ACKNOWLEDGED -> Color(0xFFE3F2FD)
                IncidentStatus.ASSIGNED -> Color(0xFFE8F5E9)
                IncidentStatus.RESPONDING -> Color(0xFFFCE4EC)
                IncidentStatus.ON_SCENE -> Color(0xFFE1F5FE)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Warning,
                        null,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            incident.incidentId,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            incident.reporterName,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Surface(
                    color = when (status) {
                        IncidentStatus.PENDING -> Color(0xFFFFE082)
                        IncidentStatus.ACKNOWLEDGED -> Color(0xFFBBDEFB)
                        IncidentStatus.ASSIGNED -> Color(0xFFA5D6A7)
                        IncidentStatus.RESPONDING -> Color(0xFFF8BBD0)
                        IncidentStatus.ON_SCENE -> Color(0xFF81D4FA)
                        else -> Color(0xFFE0E0E0)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        IncidentStatus.displayName(status, "en"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(Modifier.height(8.dp))
            
            if (incident.reportedFloor.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null,
                        tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        incident.reportedFloor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            
            if (incident.locationDescription.isNotBlank()) {
                Text(
                    incident.locationDescription,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            
            if (isSelected) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                
                // Action buttons based on status
                when (status) {
                    IncidentStatus.PENDING -> {
                        Button(
                            onClick = onAcknowledge,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                        ) {
                            Icon(Icons.Filled.Visibility, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("ACKNOWLEDGE", fontSize = 13.sp)
                        }
                    }
                    IncidentStatus.ACKNOWLEDGED -> {
                        Button(
                            onClick = onAssign,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                        ) {
                            Icon(Icons.Filled.AssignmentInd, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("ASSIGN TO ME", fontSize = 13.sp)
                        }
                    }
                    IncidentStatus.ASSIGNED -> {
                        Button(
                            onClick = { onUpdateStatus(IncidentStatus.RESPONDING) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                        ) {
                            Icon(Icons.Filled.DirectionsRun, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("START RESPONSE", fontSize = 13.sp)
                        }
                    }
                    IncidentStatus.RESPONDING -> {
                        Button(
                            onClick = { onUpdateStatus(IncidentStatus.ON_SCENE) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                        ) {
                            Icon(Icons.Filled.LocationOn, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("MARK ARRIVED", fontSize = 13.sp)
                        }
                    }
                    IncidentStatus.ON_SCENE -> {
                        Button(
                            onClick = { showResolveDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("RESOLVE INCIDENT", fontSize = 13.sp)
                        }
                    }
                    else -> {}
                }
            }
        }
    }
    
    // Resolve Dialog
    if (showResolveDialog) {
        AlertDialog(
            onDismissRequest = { showResolveDialog = false },
            title = { Text("Resolve Incident") },
            text = {
                Column {
                    Text("Add resolution notes:")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = resolutionNotes,
                        onValueChange = { resolutionNotes = it },
                        placeholder = { Text("e.g., Student treated and stable") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResolve(resolutionNotes.ifBlank { "Incident resolved" })
                        showResolveDialog = false
                        resolutionNotes = ""
                    }
                ) {
                    Text("RESOLVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResolveDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}
