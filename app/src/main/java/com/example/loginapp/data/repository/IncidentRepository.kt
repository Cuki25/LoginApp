package com.example.loginapp.data.repository

import com.example.loginapp.data.models.*
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.UUID

/**
 * Repository for incident management operations
 */
class IncidentRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val httpClient: OkHttpClient = OkHttpClient()
) {
    companion object {
        private const val BACKEND_URL = "https://medkit-backend.onrender.com"
        private const val COLLECTION_INCIDENTS = "incidents"
        private const val COLLECTION_EVENTS = "events"
        private const val COLLECTION_NOTES = "notes"
        private const val ARCHIVE_THRESHOLD_DAYS = 180
    }
    
    /**
     * Get Firebase ID token for authenticated backend requests
     */
    private suspend fun getIdToken(): String? {
        return try {
            auth.currentUser?.getIdToken(false)?.await()?.token
        } catch (e: Exception) {
            null
        }
    }
    
    // ════════════════════════════════════════════════════════════════════════
    // CREATE
    // ════════════════════════════════════════════════════════════════════════
    
    /**
     * Create new incident via trusted backend API
     */
    suspend fun createIncident(
        reporterUid: String,
        reporterName: String,
        reporterStudentNumber: String,
        campus: String,
        reportedFloor: String,
        roomNumber: String = "",
        locationDescription: String = "",
        additionalNotes: String = "",
        isBystanderReport: Boolean = false,
        incidentCategory: String = "MEDICAL_EMERGENCY"
    ): Result<String> {
        return try {
            val idToken = getIdToken() ?: return Result.failure(Exception("Authentication required"))
            
            val json = JSONObject().apply {
                put("reporterName", reporterName)
                put("reporterStudentNumber", reporterStudentNumber)
                put("campus", campus)
                put("reportedFloor", reportedFloor)
                put("roomNumber", roomNumber)
                put("locationDescription", locationDescription)
                put("additionalNotes", additionalNotes)
                put("isBystanderReport", isBystanderReport)
                put("incidentCategory", incidentCategory)
            }
            
            val requestBody = json.toString()
                .toRequestBody("application/json".toMediaType())
            
            val request = Request.Builder()
                .url("$BACKEND_URL/incidents")
                .post(requestBody)
                .header("Authorization", "Bearer $idToken")
                .build()
            
            val response = httpClient.newCall(request).execute()
            
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBody)
                val incidentId = responseJson.getString("incidentId")
                Result.success(incidentId)
            } else {
                Result.failure(Exception("Backend error: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get next sequence number for incident ID generation (fallback for local use)
     * @deprecated Use backend API for incident creation
     */
    @Deprecated("Use backend API", ReplaceWith("createIncident()"))
    private suspend fun getNextSequenceNumber(date: String): Int {
        val today = firestore.collection(COLLECTION_INCIDENTS)
            .whereGreaterThanOrEqualTo("incidentId", "INC-$date-000")
            .whereLessThan("incidentId", "INC-$date-999")
            .orderBy("incidentId", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .await()
        
        return if (today.isEmpty) {
            1
        } else {
            val lastId = today.documents[0].id
            val lastSeq = lastId.substringAfterLast("-").toIntOrNull() ?: 0
            lastSeq + 1
        }
    }
    
    // ════════════════════════════════════════════════════════════════════════
    // READ
    // ════════════════════════════════════════════════════════════════════════
    
    /**
     * Get incident by ID
     */
    suspend fun getIncident(incidentId: String): Result<Incident?> {
        return try {
            val doc = firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .get()
                .await()
            
            Result.success(Incident.fromDocument(doc))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Observe incident real-time updates
     */
    fun observeIncident(incidentId: String): Flow<Incident?> = callbackFlow {
        val listener = firestore.collection(COLLECTION_INCIDENTS)
            .document(incidentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                trySend(snapshot?.let { Incident.fromDocument(it) })
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Get active incidents for student
     */
    suspend fun getStudentActiveIncidents(studentUid: String): Result<List<Incident>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_INCIDENTS)
                .whereEqualTo("reporterUid", studentUid)
                .whereIn("status", listOf(
                    IncidentStatus.PENDING.name,
                    IncidentStatus.ACKNOWLEDGED.name,
                    IncidentStatus.ASSIGNED.name,
                    IncidentStatus.RESPONDING.name,
                    IncidentStatus.ON_SCENE.name
                ))
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val incidents = snapshot.documents.mapNotNull { Incident.fromDocument(it) }
            Result.success(incidents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get incidents by status for station
     */
    suspend fun getIncidentsByStatus(
        status: IncidentStatus,
        stationType: String? = null,
        limit: Int = 20
    ): Result<List<Incident>> {
        return try {
            var query = firestore.collection(COLLECTION_INCIDENTS)
                .whereEqualTo("status", status.name)
            
            if (stationType != null) {
                query = query.whereEqualTo("assignedStation", stationType)
            }
            
            val snapshot = query
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            
            val incidents = snapshot.documents.mapNotNull { Incident.fromDocument(it) }
            Result.success(incidents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get assigned incidents for staff member
     */
    suspend fun getAssignedIncidents(staffProfileId: String): Result<List<Incident>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_INCIDENTS)
                .whereEqualTo("assignedStaffProfileId", staffProfileId)
                .whereIn("status", listOf(
                    IncidentStatus.ASSIGNED.name,
                    IncidentStatus.RESPONDING.name,
                    IncidentStatus.ON_SCENE.name
                ))
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val incidents = snapshot.documents.mapNotNull { Incident.fromDocument(it) }
            Result.success(incidents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Observe all active incidents (for Guard/Nurse dashboard)
     */
    fun observeActiveIncidents(stationType: String? = null): Flow<List<Incident>> = callbackFlow {
        var query = firestore.collection(COLLECTION_INCIDENTS)
            .whereIn("status", listOf(
                IncidentStatus.PENDING.name,
                IncidentStatus.ACKNOWLEDGED.name,
                IncidentStatus.ASSIGNED.name,
                IncidentStatus.RESPONDING.name,
                IncidentStatus.ON_SCENE.name
            ))
        
        if (stationType != null) {
            query = query.whereEqualTo("assignedStation", stationType)
        }
        
        val listener = query
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val incidents = snapshot?.documents
                    ?.mapNotNull { Incident.fromDocument(it) }
                    ?: emptyList()
                
                trySend(incidents)
            }
        
        awaitClose { listener.remove() }
    }
    
    // ════════════════════════════════════════════════════════════════════════
    // UPDATE
    // ════════════════════════════════════════════════════════════════════════
    
    /**
     * Update incident status with validation
     */
    suspend fun updateStatus(
        incidentId: String,
        newStatus: IncidentStatus,
        performedBy: String,
        performedByName: String,
        performedByRole: String,
        notes: String = ""
    ): Result<Unit> {
        return try {
            // Get current incident
            val doc = firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .get()
                .await()
            
            val incident = Incident.fromDocument(doc)
                ?: return Result.failure(Exception("Incident not found"))
            
            val currentStatus = incident.getStatusEnum()
            
            // Validate transition
            if (!IncidentStatus.isValidTransition(currentStatus, newStatus)) {
                return Result.failure(Exception(
                    "Invalid status transition: ${currentStatus.name} -> ${newStatus.name}"
                ))
            }
            
            // Prepare updates
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name
            )
            
            // Add appropriate timestamp
            when (newStatus) {
                IncidentStatus.ACKNOWLEDGED -> updates["acknowledgedAt"] = FieldValue.serverTimestamp()
                IncidentStatus.ASSIGNED -> updates["assignedAt"] = FieldValue.serverTimestamp()
                IncidentStatus.RESPONDING -> updates["respondingAt"] = FieldValue.serverTimestamp()
                IncidentStatus.ON_SCENE -> updates["arrivedAt"] = FieldValue.serverTimestamp()
                IncidentStatus.RESOLVED -> updates["resolvedAt"] = FieldValue.serverTimestamp()
                else -> {}
            }
            
            // Update incident
            firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .update(updates)
                .await()
            
            // Add timeline event
            addEvent(
                incidentId = incidentId,
                eventType = "STATUS_CHANGE",
                fromStatus = currentStatus.name,
                toStatus = newStatus.name,
                performedBy = performedBy,
                performedByName = performedByName,
                performedByRole = performedByRole,
                notes = notes
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Assign incident to staff member
     */
    suspend fun assignIncident(
        incidentId: String,
        staffProfileId: String,
        staffName: String,
        performedBy: String,
        performedByName: String,
        performedByRole: String
    ): Result<Unit> {
        return try {
            val updates = mapOf(
                "status" to IncidentStatus.ASSIGNED.name,
                "assignedStaffProfileId" to staffProfileId,
                "assignedStaffName" to staffName,
                "assignedAt" to FieldValue.serverTimestamp()
            )
            
            firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .update(updates)
                .await()
            
            // Add timeline event
            addEvent(
                incidentId = incidentId,
                eventType = "INCIDENT_ASSIGNED",
                toStatus = IncidentStatus.ASSIGNED.name,
                performedBy = performedBy,
                performedByName = performedByName,
                performedByRole = performedByRole,
                notes = "Assigned to $staffName"
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Acknowledge incident (staff confirms they've seen it)
     */
    suspend fun acknowledgeIncident(
        incidentId: String,
        acknowledgedBy: String,
        acknowledgedByName: String,
        acknowledgedByRole: String
    ): Result<Unit> {
        return try {
            val updates = mapOf(
                "status" to IncidentStatus.ACKNOWLEDGED.name,
                "acknowledgedAt" to FieldValue.serverTimestamp(),
                "acknowledgedBy" to acknowledgedBy,
                "acknowledgedByName" to acknowledgedByName
            )
            
            firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .update(updates)
                .await()
            
            // Add timeline event
            addEvent(
                incidentId = incidentId,
                eventType = "INCIDENT_ACKNOWLEDGED",
                toStatus = IncidentStatus.ACKNOWLEDGED.name,
                performedBy = acknowledgedBy,
                performedByName = acknowledgedByName,
                performedByRole = acknowledgedByRole,
                notes = "Incident acknowledged"
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Escalate incident
     */
    suspend fun escalateIncident(
        incidentId: String,
        escalatedTo: String,
        escalationReason: String,
        performedBy: String,
        performedByName: String,
        performedByRole: String
    ): Result<Unit> {
        return try {
            val updates = mapOf(
                "escalatedAt" to FieldValue.serverTimestamp(),
                "escalatedTo" to escalatedTo,
                "escalationReason" to escalationReason
            )
            
            firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .update(updates)
                .await()
            
            // Add timeline event
            addEvent(
                incidentId = incidentId,
                eventType = "INCIDENT_ESCALATED",
                performedBy = performedBy,
                performedByName = performedByName,
                performedByRole = performedByRole,
                notes = "Escalated to $escalatedTo: $escalationReason"
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Resolve incident with documentation
     */
    suspend fun resolveIncident(
        incidentId: String,
        resolutionCategory: String,
        resolutionNotes: String,
        referredToHospital: Boolean,
        hospitalName: String = "",
        performedBy: String,
        performedByName: String,
        performedByRole: String
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to IncidentStatus.RESOLVED.name,
                "resolvedAt" to FieldValue.serverTimestamp(),
                "resolutionCategory" to resolutionCategory,
                "resolutionNotes" to resolutionNotes,
                "referredToHospital" to referredToHospital
            )
            
            if (referredToHospital && hospitalName.isNotBlank()) {
                updates["hospitalName"] = hospitalName
            }
            
            firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .update(updates)
                .await()
            
            // Add timeline event
            addEvent(
                incidentId = incidentId,
                eventType = "INCIDENT_RESOLVED",
                toStatus = IncidentStatus.RESOLVED.name,
                performedBy = performedBy,
                performedByName = performedByName,
                performedByRole = performedByRole,
                notes = resolutionNotes
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cancel incident
     */
    suspend fun cancelIncident(
        incidentId: String,
        cancelledBy: String,
        cancelledByName: String,
        cancelledByRole: String,
        reason: String = ""
    ): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .update(mapOf(
                    "status" to IncidentStatus.CANCELLED.name,
                    "resolvedAt" to FieldValue.serverTimestamp()
                ))
                .await()
            
            // Add timeline event
            addEvent(
                incidentId = incidentId,
                eventType = "INCIDENT_CANCELLED",
                toStatus = IncidentStatus.CANCELLED.name,
                performedBy = cancelledBy,
                performedByName = cancelledByName,
                performedByRole = cancelledByRole,
                notes = reason
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ════════════════════════════════════════════════════════════════════════
    // TIMELINE EVENTS
    // ════════════════════════════════════════════════════════════════════════
    
    /**
     * Add event to incident timeline via trusted backend API
     */
    private suspend fun addEvent(
        incidentId: String,
        eventType: String,
        fromStatus: String = "",
        toStatus: String = "",
        performedBy: String,
        performedByName: String,
        performedByRole: String,
        notes: String = ""
    ): Result<Unit> {
        return try {
            val idToken = getIdToken() ?: return Result.failure(Exception("Authentication required"))
            
            val json = JSONObject().apply {
                put("eventType", eventType)
                put("fromStatus", fromStatus)
                put("toStatus", toStatus)
                put("performedBy", performedBy)
                put("performedByName", performedByName)
                put("performedByRole", performedByRole)
                put("notes", notes)
            }
            
            val requestBody = json.toString()
                .toRequestBody("application/json".toMediaType())
            
            val request = Request.Builder()
                .url("$BACKEND_URL/incidents/$incidentId/events")
                .post(requestBody)
                .header("Authorization", "Bearer $idToken")
                .build()
            
            val response = httpClient.newCall(request).execute()
            
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Backend error: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get incident timeline events
     */
    suspend fun getIncidentEvents(incidentId: String): Result<List<IncidentEvent>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_INCIDENTS)
                .document(incidentId)
                .collection(COLLECTION_EVENTS)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .await()
            
            val events = snapshot.documents.mapNotNull { doc ->
                doc.toObject(IncidentEvent::class.java)
            }
            
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ════════════════════════════════════════════════════════════════════════
    // STATISTICS
    // ════════════════════════════════════════════════════════════════════════
    
    /**
     * Get incident count by status
     */
    suspend fun getIncidentCountByStatus(status: IncidentStatus): Result<Int> {
        return try {
            val snapshot = firestore.collection(COLLECTION_INCIDENTS)
                .whereEqualTo("status", status.name)
                .get()
                .await()
            
            Result.success(snapshot.size())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
