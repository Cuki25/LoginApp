package com.example.loginapp.data.models

/**
 * Canonical incident status values used throughout MedKit.
 * 
 * Lifecycle:
 * PENDING → ACKNOWLEDGED → ASSIGNED → RESPONDING → ON_SCENE → RESOLVED
 *                                          ↓
 *                                     CANCELLED
 */
enum class IncidentStatus {
    /** Incident created, awaiting staff acknowledgment */
    PENDING,
    
    /** Staff has seen the incident but not yet assigned */
    ACKNOWLEDGED,
    
    /** Specific responder has been assigned */
    ASSIGNED,
    
    /** Responder is en route to location */
    RESPONDING,
    
    /** Responder has arrived at scene */
    ON_SCENE,
    
    /** Incident completed and documented */
    RESOLVED,
    
    /** Incident cancelled by reporter or staff */
    CANCELLED;
    
    companion object {
        /**
         * Parse status from string, handling legacy "ACTIVE" status
         */
        fun fromString(value: String?): IncidentStatus {
            return when (value?.uppercase()) {
                "ACTIVE" -> PENDING // Legacy compatibility
                "PENDING" -> PENDING
                "ACKNOWLEDGED" -> ACKNOWLEDGED
                "ASSIGNED" -> ASSIGNED
                "RESPONDING" -> RESPONDING
                "ON_SCENE" -> ON_SCENE
                "RESOLVED" -> RESOLVED
                "CANCELLED" -> CANCELLED
                else -> PENDING
            }
        }
        
        /**
         * Check if transition from one status to another is valid
         */
        fun isValidTransition(from: IncidentStatus, to: IncidentStatus): Boolean {
            return when (from) {
                PENDING -> to in setOf(ACKNOWLEDGED, CANCELLED)
                ACKNOWLEDGED -> to in setOf(ASSIGNED, CANCELLED)
                ASSIGNED -> to in setOf(RESPONDING, CANCELLED)
                RESPONDING -> to in setOf(ON_SCENE, CANCELLED)
                ON_SCENE -> to in setOf(RESOLVED, CANCELLED)
                RESOLVED -> false // Cannot transition from resolved
                CANCELLED -> false // Cannot transition from cancelled
            }
        }
        
        /**
         * Get user-friendly display name
         */
        fun displayName(status: IncidentStatus, language: String = "en"): String {
            return when (language.lowercase()) {
                "fil", "tl" -> when (status) {
                    PENDING -> "Naghihintay"
                    ACKNOWLEDGED -> "Nakita"
                    ASSIGNED -> "Itinalaga"
                    RESPONDING -> "Paparating"
                    ON_SCENE -> "Nakarating"
                    RESOLVED -> "Natapos"
                    CANCELLED -> "Kinansela"
                }
                else -> when (status) {
                    PENDING -> "Pending"
                    ACKNOWLEDGED -> "Acknowledged"
                    ASSIGNED -> "Assigned"
                    RESPONDING -> "Responding"
                    ON_SCENE -> "On Scene"
                    RESOLVED -> "Resolved"
                    CANCELLED -> "Cancelled"
                }
            }
        }
    }
}
