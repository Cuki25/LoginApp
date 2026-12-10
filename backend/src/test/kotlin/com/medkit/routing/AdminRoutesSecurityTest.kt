package com.medkit.routing

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Security tests for Admin routes
 * 
 * These tests verify that unauthorized operations are properly rejected.
 */
class AdminRoutesSecurityTest {
    
    @Test
    fun `bootstrap endpoint rejects when not enabled`() = testApplication {
        // Clear environment variables to simulate production
        System.clearProperty("BOOTSTRAP_ENABLED")
        System.clearProperty("BOOTSTRAP_SECRET")
        
        val response = client.post("/admin/bootstrap") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"test@example.com","secret":"any_secret"}""")
        }
        
        assertEquals(HttpStatusCode.Forbidden, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("disabled"), "Should indicate bootstrap is disabled")
    }
    
    @Test
    fun `bootstrap endpoint rejects when secret not configured`() = testApplication {
        // Enable bootstrap but don't set secret
        System.setProperty("BOOTSTRAP_ENABLED", "true")
        System.clearProperty("BOOTSTRAP_SECRET")
        
        val response = client.post("/admin/bootstrap") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"test@example.com","secret":"any_secret"}""")
        }
        
        assertEquals(HttpStatusCode.Forbidden, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("not configured"), "Should indicate secret not configured")
        
        System.clearProperty("BOOTSTRAP_ENABLED")
    }
    
    @Test
    fun `bootstrap endpoint rejects invalid secret`() = testApplication {
        // Enable bootstrap with valid secret
        System.setProperty("BOOTSTRAP_ENABLED", "true")
        System.setProperty("BOOTSTRAP_SECRET", "correct_secret")
        
        val response = client.post("/admin/bootstrap") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"test@example.com","secret":"wrong_secret"}""")
        }
        
        assertEquals(HttpStatusCode.Forbidden, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("Invalid bootstrap secret"), "Should reject invalid secret")
        
        System.clearProperty("BOOTSTRAP_ENABLED")
        System.clearProperty("BOOTSTRAP_SECRET")
    }
    
    @Test
    fun `admin role assignment requires authentication`() = testApplication {
        val response = client.post("/admin/users/test_uid/role") {
            contentType(ContentType.Application.Json)
            setBody("""{"role":"SUPER_ADMIN"}""")
        }
        
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }
    
    @Test
    fun `admin user activation requires authentication`() = testApplication {
        val response = client.post("/admin/users/test_uid/activate")
        
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }
    
    @Test
    fun `admin user suspension requires authentication`() = testApplication {
        val response = client.post("/admin/users/test_uid/suspend") {
            contentType(ContentType.Application.Json)
            setBody("""{"reason":"test"}""")
        }
        
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }
}
