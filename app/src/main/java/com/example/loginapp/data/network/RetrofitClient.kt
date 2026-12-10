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
     * Token is refreshed if expired.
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
            
            // Get fresh Firebase ID token (suspending call in blocking context)
            val idToken = runBlocking {
                getFirebaseIdTokenSync()
            }
            
            // If we got a token, inject it into Authorization header
            val requestWithAuth = if (idToken != null) {
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $idToken")
                    .build()
            } else {
                // No token available - proceed without auth
                // Backend will reject if endpoint requires authentication
                originalRequest
            }
            
            return chain.proceed(requestWithAuth)
        }
        
        private suspend fun getFirebaseIdTokenSync(): String? = suspendCancellableCoroutine { continuation ->
            FirebaseAuthManager.getIdToken(
                forceRefresh = false, // Use cached token if valid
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
        // BODY logs full request/response in Logcat — useful during development.
        level = HttpLoggingInterceptor.Level.BODY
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
