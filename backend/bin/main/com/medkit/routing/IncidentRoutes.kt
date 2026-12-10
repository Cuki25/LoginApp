package com.medkit.routing

import com.google.cloud.firestore.FieldValue
import com.google.cloud.firestore.Firestore
import com.google.firebase.auth.FirebaseAuth
import com.medkit.firebase.FirebaseProvider
import com.medkit.models.ErrorResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * Incident management routes - trusted backend operations for Firestore security
 */
fun Route.incidentRoutes() {
    route("/incidents") {
        
        // ── POST /incidents ───────────────────────────────────────────────────
        // Create incident with trusted backend validation
        post {
            try {
                // Get Firebase ID token from Authorization header
                val authHeader = call.request.headers["Authorization"]
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Missing or invalid authorization"))
                    return@post
                }
                
                val idToken = authHeader.substring(7)
                val decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken)
                val userUid = decodedToken.uid
                val userEmail = decodedToken.email ?: ""
                
                // Parse request body
                val body = call.receive<CreateIncidentRequest>()
                
                // Generate incident ID with sequence
                val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                val sequenceNumber = getNextSequenceNumber(FirebaseProvider.firestore, date)
                val incidentId = "INC-$date-${sequenceNumber.toString().padStart(3, '0')}"
                
                // Determine assigned station
                val assignedStation = if (body.incidentCategory.contains("MEDICAL", ignoreCase = true)) {
                    "NURSE"
                } else {
                    "GUARD"
                }
                
                // Create incident document
                val incidentData = mapOf(
                    "incidentId" to incidentId,
                    "status" to "PENDING",
                    "reporterUid" to userUid,
                    "reporterEmail" to userEmail,
                    "reporterType" to "STUDENT",
                    "reporterName" to body.reporterName,
                    "reporterStudentNumber" to body.reporterStudentNumber,
                    "isBystanderReport" to body.isBystanderReport,
                    "incidentCategory" to body.incidentCategory,
                    "campus" to body.campus,
                    "reportedFloor" to body.reportedFloor,
                    "roomNumber" to body.roomNumber,
                    "locationDescription" to body.locationDescription,
                    "additionalNotes" to body.additionalNotes,
                    "assignedStation" to assignedStation,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "schemaVersion" to 2,
                    "archived" to false
                )
                
                val firestore = FirebaseProvider.firestore
                firestore.collection("incidents").document(incidentId).set(incidentData).get()
                
                // Create initial timeline event
                val eventId = UUID.randomUUID().toString()
                val eventData = mapOf(
                    "eventId" to eventId,
                    "eventType" to "INCIDENT_CREATED",
                    "performedBy" to userUid,
                    "performedByName" to body.reporterName,
                    "performedByRole" to "STUDENT",
                    "timestamp" to FieldValue.serverTimestamp(),
                    "notes" to "Incident created"
                )
                
                firestore.collection("incidents").document(incidentId)
                    .collection("events").document(eventId).set(eventData).get()
                
                call.respond(HttpStatusCode.Created, mapOf("incidentId" to incidentId))
                
            } catch (e: Exception) {
                call.application.environment.log.error("Failed to create incident", e)
                call.respond(HttpStatusCode.InternalServerError, 
                    ErrorResponse("Failed to create incident: ${e.message}"))
            }
        }
        
        // ── POST /incidents/{incidentId}/events ────────────────────────────────
        // Add timeline event (trusted backend only)
        post("/{incidentId}/events") {
            try {
                val authHeader = call.request.headers["Authorization"]
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Missing or invalid authorization"))
                    return@post
                }
                
                val idToken = authHeader.substring(7)
                val decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken)
                
                val incidentId = call.parameters["incidentId"] ?: run {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing incident ID"))
                    return@post
                }
                
                val body = call.receive<CreateEventRequest>()
                
                val eventId = UUID.randomUUID().toString()
                val eventData = mapOf(
                    "eventId" to eventId,
                    "eventType" to body.eventType,
                    "fromStatus" to body.fromStatus,
                    "toStatus" to body.toStatus,
                    "performedBy" to body.performedBy,
                    "performedByName" to body.performedByName,
                    "performedByRole" to body.performedByRole,
                    "timestamp" to FieldValue.serverTimestamp(),
                    "notes" to body.notes
                )
                
                FirebaseProvider.firestore.collection("incidents").document(incidentId)
                    .collection("events").document(eventId).set(eventData).get()
                
                call.respond(HttpStatusCode.Created, mapOf("eventId" to eventId))
                
            } catch (e: Exception) {
                call.application.environment.log.error("Failed to create event", e)
                call.respond(HttpStatusCode.InternalServerError, 
                    ErrorResponse("Failed to create event: ${e.message}"))
            }
        }
    }
}

private suspend fun getNextSequenceNumber(firestore: Firestore, date: String): Int {
    val snapshot = firestore.collection("incidents")
        .whereGreaterThanOrEqualTo("incidentId", "INC-$date-000")
        .whereLessThan("incidentId", "INC-$date-999")
        .orderBy("incidentId", com.google.cloud.firestore.Query.Direction.DESCENDING)
        .limit(1)
        .get()
        .get()
    
    return if (snapshot.isEmpty) {
        1
    } else {
        val lastId = snapshot.documents[0].id
        val lastSeq = lastId.substringAfterLast("-").toIntOrNull() ?: 0
        lastSeq + 1
    }
}

// Request models
data class CreateIncidentRequest(
    val reporterName: String,
    val reporterStudentNumber: String,
    val campus: String,
    val reportedFloor: String,
    val roomNumber: String = "",
    val locationDescription: String = "",
    val additionalNotes: String = "",
    val isBystanderReport: Boolean = false,
    val incidentCategory: String = "MEDICAL_EMERGENCY"
)

data class CreateEventRequest(
    val eventType: String,
    val fromStatus: String = "",
    val toStatus: String = "",
    val performedBy: String,
    val performedByName: String,
    val performedByRole: String,
    val notes: String = ""
)
