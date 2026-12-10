package com.medkit.routing

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Single entry-point for all routes, called from [com.medkit.Application.module].
 * Add new route groups here as the API grows.
 */
fun Application.configureRouting() {
    routing {
        // Render (and any load-balancer) calls this to decide if the instance is live.
        get("/health") {
            call.respondText("OK", ContentType.Text.Plain, HttpStatusCode.OK)
        }

        authRoutes()            // POST /auth/register, POST /auth/login
        otpRoutes()             // POST /auth/send-otp, POST /auth/verify-otp
        oauthRoutes()           // GET  /auth/google,   GET  /auth/microsoft (+ callbacks)
        adminRoutes()           // POST /admin/users/{uid}/role (Firebase Admin operations)
        staffAuthRoutes()       // POST /staff/authenticate, /staff/validate-session, /staff/release-session
        staffManagementRoutes() // GET  /staff/profiles, POST /staff/request-pin-reset, POST /admin/staff/profiles
        incidentRoutes()        // POST /incidents, POST /incidents/{id}/events
    }
}
