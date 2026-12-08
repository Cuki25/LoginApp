package com.example.loginapp.ui.admin

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.example.loginapp.ui.theme.FieldShape
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class StudentLookupResult(
    val uid: String = "",
    val name: String = "",
    val studentNumber: String = "",
    val academicLevel: String = "",
    val courseOrStrand: String = "",
    val sectionNumber: String = "",
    val age: Int = 0,
    val religion: String = "",
    val bloodType: String = "",
    val allergies: String = "",
    val conditions: String = "",
    val ecName: String = "",
    val ecPhone: String = ""
)

@Composable
fun AdminLookupScreen(
    session: SessionManager,
    userRole: String,
    onMessageStudent: (String) -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    
    var searchMode by remember { mutableStateOf(0) } // 0 = by ID, 1 = by name
    var query by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<StudentLookupResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val staffName = session.getActiveStaffName()
    val staffEmployeeId = session.getActiveStaffEmployeeId()
    
    fun performSearch() {
        if (query.isBlank()) return
        isLoading = true
        errorMessage = null
        searchResult = null
        
        scope.launch {
            try {
                val snapshot = firestore.collection("users").get().await()
                val normalizedQuery = query.trim().replace(Regex("[\\s-]"), "").uppercase()
                
                val doc = snapshot.documents.firstOrNull { doc ->
                    if (searchMode == 0) {
                        val studentNum = doc.getString("student_number") ?: doc.getString("studentNumber") ?: ""
                        studentNum.contains(query, ignoreCase = true) ||
                        studentNum.replace(Regex("[\\s-]"), "").uppercase().contains(normalizedQuery)
                    } else {
                        val fullName = doc.getString("fullName") ?: doc.getString("full_name") ?: ""
                        fullName.contains(query, ignoreCase = true)
                    }
                }
                
                if (doc != null) {
                    searchResult = StudentLookupResult(
                        uid = doc.id,
                        name = doc.getString("fullName") ?: doc.getString("full_name") ?: "Unknown",
                        studentNumber = doc.getString("student_number") ?: doc.getString("studentNumber") ?: "",
                        academicLevel = doc.getString("academicLevel") ?: doc.getString("academic_level") ?: "",
                        courseOrStrand = doc.getString("courseOrStrand") ?: doc.getString("course_or_strand") ?: "",
                        sectionNumber = doc.getString("sectionNumber") ?: doc.getString("section_number") ?: "",
                        age = calculateAge(doc.getString("dateOfBirth") ?: doc.getString("date_of_birth") ?: ""),
                        religion = doc.getString("religion") ?: "",
                        bloodType = doc.getString("bloodType") ?: doc.getString("blood_type") ?: "",
                        allergies = doc.getString("allergies") ?: "",
                        conditions = doc.getString("medicalConditions") ?: doc.getString("conditions") ?: "",
                        ecName = doc.getString("emergencyContactName") ?: "",
                        ecPhone = doc.getString("emergencyContactPhone") ?: ""
                    )
                    
                    // Log to audit
                    firestore.collection("audit_logs").add(
                        mapOf(
                            "action" to "STUDENT_LOOKUP",
                            "performedBy" to staffName,
                            "employeeId" to staffEmployeeId,
                            "targetStudentId" to searchResult!!.studentNumber,
                            "targetStudentName" to searchResult!!.name,
                            "timestamp" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    errorMessage = "No student found"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Tab Row
        TabRow(
            selectedTabIndex = searchMode,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = searchMode == 0,
                onClick = { searchMode = 0; query = ""; searchResult = null }
            ) {
                Text(
                    "By Student ID",
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp
                )
            }
            Tab(
                selected = searchMode == 1,
                onClick = { searchMode = 1; query = ""; searchResult = null }
            ) {
                Text(
                    "By Name",
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Search Field
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(if (searchMode == 0) "Enter Student ID..." else "Enter full name...")
            },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            shape = FieldShape,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // Search Button
        Button(
            onClick = { performSearch() },
            enabled = !isLoading && query.isNotBlank(),
            shape = FieldShape,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Search Student", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Results
        when {
            errorMessage != null -> {
                Text(
                    errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
            searchResult != null -> {
                StudentResultCard(
                    student = searchResult!!,
                    userRole = userRole,
                    onMessageStudent = { onMessageStudent(searchResult!!.uid) }
                )
            }
        }
    }
}

@Composable
private fun StudentResultCard(
    student: StudentLookupResult,
    userRole: String,
    onMessageStudent: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Text(
                        student.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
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
                        student.studentNumber,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            InfoRow("Academic Level", student.academicLevel)
            InfoRow("Course/Strand & Section", "${student.courseOrStrand} - ${student.sectionNumber}")
            InfoRow("Age", student.age.toString())
            InfoRow("Religion", student.religion)
            
            // Clinical data (Nurse only)
            if (userRole == "NURSE") {
                Spacer(Modifier.height(8.dp))
                Text(
                    "CLINICAL INFORMATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                InfoRow("Blood Type", student.bloodType)
                InfoRow("Allergies", student.allergies)
                InfoRow("Medical Conditions", student.conditions)
            }
            
            Spacer(Modifier.height(8.dp))
            Text(
                "EMERGENCY CONTACT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            InfoRow("Contact Name", student.ecName)
            InfoRow("Contact Phone", student.ecPhone)

            // Message button (Nurse only)
            if (userRole == "NURSE") {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onMessageStudent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Message, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Message Student")
                }
            }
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
            value.ifBlank { "Not specified" },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun calculateAge(dobString: String): Int {
    return try {
        val dob = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(dobString) ?: return 0
        val dobCal = java.util.Calendar.getInstance().apply { time = dob }
        val today = java.util.Calendar.getInstance()
        
        var age = today.get(java.util.Calendar.YEAR) - dobCal.get(java.util.Calendar.YEAR)
        if (today.get(java.util.Calendar.DAY_OF_YEAR) < dobCal.get(java.util.Calendar.DAY_OF_YEAR)) {
            age--
        }
        age
    } catch (e: Exception) {
        0
    }
}
