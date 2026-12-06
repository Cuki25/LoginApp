package com.example.loginapp.ui.lookup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun LookupScreen() {
    var searchMode  by remember { mutableStateOf(0) }     // 0 = by ID, 1 = by name
    var query       by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<StudentResult?>(null) }
    var searched    by remember { mutableStateOf(false) }
    var isLoading   by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    val db = remember { FirebaseFirestore.getInstance() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .fillMaxWidth()
        ) {
            Text(
                "Emergency look-up",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Tab row
            TabRow(
                selectedTabIndex = searchMode,
                containerColor   = MaterialTheme.colorScheme.surface,
                contentColor     = MaterialTheme.colorScheme.primary,
                modifier         = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = searchMode == 0,
                    onClick = {
                        searchMode = 0
                        query = ""
                        searched = false
                        errorMessage = null
                    }
                ) {
                    Text(
                        "Search by Student ID",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (searchMode == 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Tab(
                    selected = searchMode == 1,
                    onClick = {
                        searchMode = 1
                        query = ""
                        searched = false
                        errorMessage = null
                    }
                ) {
                    Text(
                        "Search by name",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (searchMode == 1) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Search field with theme-aware colors for dark mode visibility
            OutlinedTextField(
                value         = query,
                onValueChange = { query = it },
                placeholder   = {
                    Text(
                        if (searchMode == 0) "Enter Student ID…" else "Enter full name…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon   = {
                    Icon(
                        if (searchMode == 0) Icons.Filled.Person else Icons.Filled.Search,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine    = true,
                shape         = FieldShape,
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedTextColor        = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor      = MaterialTheme.colorScheme.onSurface,
                    cursorColor             = MaterialTheme.colorScheme.primary,
                    focusedContainerColor   = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor      = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor    = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Search button with theme-aware colors
            Button(
                onClick = {
                    searched = true
                    isLoading = true
                    errorMessage = null
                    searchResult = null
                    
                    scope.launch {
                        try {
                            val snapshot = db.collection("users").get().await()
                            val result = searchFirestoreUsers(
                                snapshot = snapshot,
                                query = query,
                                byId = searchMode == 0
                            )
                            searchResult = result
                            isLoading = false
                        } catch (e: FirebaseFirestoreException) {
                            isLoading = false
                            errorMessage = when (e.code) {
                                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                                    "Permission denied. Firestore security rules must allow authenticated reads: allow read: if request.auth != null;"
                                else ->
                                    "Error searching: ${e.message}"
                            }
                        } catch (e: Exception) {
                            isLoading = false
                            errorMessage = "Network error: ${e.message}"
                        }
                    }
                },
                shape    = FieldShape,
                colors   = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                ),
                enabled  = !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "Search student",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            if (searched && !isLoading) {
                Spacer(Modifier.height(16.dp))
                
                when {
                    errorMessage != null -> {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                errorMessage!!,
                                modifier = Modifier.padding(16.dp),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    searchResult == null -> {
                        Text(
                            "No student found.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                    else -> {
                        StudentResultCard(searchResult!!)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StudentResultCard(student: StudentResult) {
    Card(
        colors   = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape    = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            // Avatar initials
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Text(
                        student.initials,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        student.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        student.studentId,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        student.campus,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))

            InfoRow("Blood type",  student.bloodType)
            InfoRow("Allergies",   student.allergies)
            InfoRow("Conditions",  student.conditions)
            InfoRow(
                "Emergency contact",
                "${student.contactName} — ${student.contactPhone}"
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Text(
            "$label: ",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            value,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// -- Firestore search logic ----------------------------------------------------

data class StudentResult(
    val name:          String,
    val initials:      String,
    val studentId:     String,
    val campus:        String,
    val bloodType:     String,
    val allergies:     String,
    val conditions:    String,
    val contactName:   String,
    val contactPhone:  String
)

private fun searchFirestoreUsers(
    snapshot: com.google.firebase.firestore.QuerySnapshot,
    query: String,
    byId: Boolean
): StudentResult? {
    if (query.isBlank()) return null
    
    val normalizedQuery = query.trim().replace(Regex("[\\s-]"), "").uppercase()
    
    for (doc in snapshot.documents) {
        val match = if (byId) {
            val studentNum = doc.getString("studentNumber") ?: ""
            val studentNumNorm = doc.getString("studentNumberNormalized") ?: ""
            studentNum.contains(query, ignoreCase = true) ||
            studentNumNorm.contains(normalizedQuery, ignoreCase = true)
        } else {
            val fullName = doc.getString("fullName") ?: ""
            val fullNameLower = doc.getString("fullNameLower") ?: ""
            fullName.contains(query, ignoreCase = true) ||
            fullNameLower.contains(query.trim().lowercase())
        }
        
        if (match) {
            val fullName = doc.getString("fullName") ?: "Unknown"
            val initials = fullName.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercase() }
                .take(2)
                .joinToString("")
                .ifBlank { "??" }
            
            return StudentResult(
                name         = fullName,
                initials     = initials,
                studentId    = doc.getString("studentNumber") ?: "N/A",
                campus       = doc.getString("campus") ?: "Unknown Campus",
                bloodType    = doc.getString("bloodType") ?: "Not specified",
                allergies    = doc.getString("allergies") ?: "None known",
                conditions   = doc.getString("medicalConditions") ?: "None known",
                contactName  = doc.getString("emergencyContactName") ?: "Not provided",
                contactPhone = doc.getString("emergencyContactPhone") ?: "Not provided"
            )
        }
    }
    
    return null
}
