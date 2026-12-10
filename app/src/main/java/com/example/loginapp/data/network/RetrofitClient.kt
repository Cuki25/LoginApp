package com.example.loginapp.data.network

import android.content.Context
import com.example.loginapp.FirebaseAuthManager
import com.example.loginapp.data.SessionManager
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Singleton Retrofit instance pointed at the Render-hosted Ktor backend.
 *
 * The 60-second timeouts give Render's free tier enough time to wake from
 * its cold-sleep before the request is abandoned.
 * 
 * SECURITY: Automatically injects Firebase ID tokens into Authorization headers
 * for authenticated backend requests.
 */
object RetrofitClient {

    private const val BASE_URL = "https://medkit-backend.onrender.com/"
    
    private var sessionManager: SessionManager? = null
    
    /**
     * Initialize RetrofitClient with application context for Firebase token injection
     * 
     * Call this from Application.onCreate() or MainActivity.onCreate()
     */
    fun init(context: Context) {
        sessionManager = SessionManager(context)
    }

    /**
     * Firebase Auth Token Interceptor
     * 
     * Automatically retrieves and injects Firebase ID token into requests.
     * Token is refreshed if expired or approaching expiration.
     * 
     * SECURITY:
     * - Firebase SDK handles token caching and automatic refresh
     * - Tokens are valid for 1 hour
     * - SDK automatically refreshes expired tokens
     * - forceRefresh=false uses cached token if still valid
     */
    private class FirebaseAuthInterceptor(private val sessionManager: SessionManager?) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val originalRequest = chain.request()
            
            // Skip token injection if sessionManager not initialized
            if (sessionManager == null) {
                return chain.proceed(originalRequest)
            }
            
            // Skip token injection for auth endpoints (login/register don't need tokens)
            val path = originalRequest.url.encodedPath
            if (path.contains("/auth/") || path.contains("/register") || path.contains("/login")) {
                return chain.proceed(originalRequest)
            }
            
            // Get fresh Firebase ID token
            // Firebase SDK automatically handles:
            // - Token caching
            // - Expiration detection
            // - Automatic refresh when expired
            // - Custom claims updates
            val idToken = runBlocking {
                getFirebaseIdTokenSync(forceRefresh = false)
            }
            
            // If we got a token, inject it into Authorization header
            if (idToken != null) {
                val requestWithAuth = originalRequest.newBuilder()
                    .header("Authorization", "Bearer $idToken")
                    .build()
                
                // Make the request
                val response = chain.proceed(requestWithAuth)
                
                // If we get 401 Unauthorized, try once more with fresh token
                // This handles the edge case where token expired between retrieval and request
                if (response.code == 401) {
                    response.close()
                    
                    // Get a fresh token with force refresh
                    val freshToken = runBlocking {
                        getFirebaseIdTokenSync(forceRefresh = true)
                    }
                    
                    if (freshToken != null) {
                        val retryRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer $freshToken")
                            .build()
                        return chain.proceed(retryRequest)
                    }
                }
                
                return response
            } else {
                // No token available - proceed without auth
                // Backend will reject if endpoint requires authentication
                return chain.proceed(originalRequest)
            }
        }
        
        private suspend fun getFirebaseIdTokenSync(forceRefresh: Boolean): String? = 
            suspendCancellableCoroutine { continuation ->
                FirebaseAuthManager.getIdToken(
                    forceRefresh = forceRefresh,
                    onSuccess = { token ->
                        // Save to session for reference
                        sessionManager?.saveFirebaseIdToken(token)
                        if (continuation.isActive) {
                            continuation.resume(token)
                        }
                    },
                    onError = { error ->
                        println("[RetrofitClient] Failed to get Firebase ID token: $error")
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
                )
            }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // SECURITY: HEADERS level logs request/response headers and metadata
        // but NOT sensitive body content (tokens, PINs, medical data)
        // Use BODY level ONLY in isolated development with synthetic data
        level = HttpLoggingInterceptor.Level.HEADERS
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(FirebaseAuthInterceptor(sessionManager))
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
}
