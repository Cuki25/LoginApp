package com.medkit.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.medkit.config.AppConfig
import com.medkit.auth.firebaseAuth
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.http.*
import io.ktor.server.response.*

/**
 * Security configuration for MedKit API
 * 
 * Provides two authentication mechanisms:
 * 1. firebase-auth: Firebase ID token verification (TRUSTED mechanism for role-based authorization)
 * 2. jwt-auth: Legacy local JWT (deprecated, for backward compatibility only)
 */
fun Application.configureSecurity() {
    authentication {
        // ═══════════════════════════════════════════════════════════════════
        // FIREBASE ID TOKEN AUTHENTICATION (TRUSTED)
        // ═══════════════════════════════════════════════════════════════════
        // This is the SECURE mechanism that verifies Firebase ID tokens
        // using Firebase Admin SDK. Custom claims are cryptographically signed
        // and cannot be forged by clients.
        //
        // All admin and privileged routes should use "firebase-auth"
        firebaseAuth("firebase-auth")
        
        // ═══════════════════════════════════════════════════════════════════
        // LEGACY JWT AUTHENTICATION (DEPRECATED)
        // ═══════════════════════════════════════════════════════════════════
        // This is the OLD mechanism using locally-signed HMAC256 tokens.
        // It does NOT verify Firebase identity or custom claims.
        //
        // Keep for backward compatibility with existing student endpoints,
        // but migrate to firebase-auth for all new protected routes.
        jwt("jwt-auth") {
            realm = "MedKit API"
            verifier(
                JWT.require(Algorithm.HMAC256(AppConfig.jwtSecret))
                    .withIssuer(AppConfig.jwtIssuer)
                    .withAudience(AppConfig.jwtAudience)
                    .build()
            )
            validate { credential ->
                // Subject must be a non-blank user id
                val subject = credential.payload.subject
                if (!subject.isNullOrBlank()) JWTPrincipal(credential.payload) else null
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Token is invalid or expired.")
                )
            }
        }
    }
}
