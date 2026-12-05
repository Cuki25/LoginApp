package com.example.loginapp.data

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

/**
 * Sends a 6-digit OTP via EmailJS and verifies it in-app.
 *
 * Two dedicated templates:
 *  - [SIGNUP_TEMPLATE_ID]     ("template_x4unq1l") — sign-up / registration
 *  - [NEW_DEVICE_TEMPLATE_ID] ("template_plesyph")  — new-device login security alert
 *
 * Verification is done in-app against the in-memory [PendingOtp] with a
 * 5-minute expiry. No server round-trip needed.
 */
object EmailJsOtpService {

    private const val EMAILJS_URL          = "https://api.emailjs.com/api/v1.0/email/send"
    private const val SERVICE_ID           = "service_kbnevnc"
    private const val SIGNUP_TEMPLATE_ID   = "template_x4unq1l"
    private const val NEW_DEVICE_TEMPLATE_ID = "template_plesyph"
    private const val PUBLIC_KEY           = "HEAMGg8t_t4plErfT"
    private const val EXPIRY_MS            = 5 * 60 * 1_000L   // 5 minutes

    // ── In-memory OTP store ───────────────────────────────────────────────────

    private data class PendingOtp(
        val email:    String,
        val code:     String,
        val issuedAt: Long = System.currentTimeMillis()
    )
    private var pending: PendingOtp? = null

    // ── Public send functions ─────────────────────────────────────────────────

    /**
     * Registration OTP — uses [SIGNUP_TEMPLATE_ID].
     * Template params: to_email, to_name, otp_code, app_name.
     */
    suspend fun sendSignUpOtp(toEmail: String, toName: String = ""): OtpSendResult =
        send(
            toEmail    = toEmail,
            templateId = SIGNUP_TEMPLATE_ID,
            extraParams = mapOf(
                "to_name"  to toName.ifBlank { toEmail.substringBefore('@') },
                "app_name" to "MedKit"
            )
        )

    /**
     * New-device login security OTP — uses [NEW_DEVICE_TEMPLATE_ID].
     * Template params: to_email, to_name, otp_code, device_info, app_name.
     */
    suspend fun sendNewDeviceOtp(toEmail: String, toName: String = ""): OtpSendResult =
        send(
            toEmail    = toEmail,
            templateId = NEW_DEVICE_TEMPLATE_ID,
            extraParams = mapOf(
                "to_name"     to toName.ifBlank { toEmail.substringBefore('@') },
                "device_info" to "${Build.MANUFACTURER} ${Build.MODEL}",
                "app_name"    to "MedKit"
            )
        )

    /**
     * Legacy alias used by [AuthViewModel.sendOtp] (registration path).
     * Delegates to [sendSignUpOtp].
     */
    suspend fun sendOtp(toEmail: String, toName: String = ""): OtpSendResult =
        sendSignUpOtp(toEmail, toName)

    // ── Core send ─────────────────────────────────────────────────────────────

    private suspend fun send(
        toEmail:     String,
        templateId:  String,
        extraParams: Map<String, String>
    ): OtpSendResult = withContext(Dispatchers.IO) {
        val code = String.format("%06d", SecureRandom().nextInt(1_000_000))
        pending  = PendingOtp(email = toEmail.trim().lowercase(), code = code)

        // Always visible in Logcat / Render logs for testing
        println("[EmailJS OTP] [$templateId] $toEmail -> $code")

        val templateParams = JSONObject().apply {
            put("to_email", toEmail)
            put("otp_code", code)
            extraParams.forEach { (k, v) -> put(k, v) }
        }

        val body = JSONObject().apply {
            put("service_id",     SERVICE_ID)
            put("template_id",    templateId)
            put("user_id",        PUBLIC_KEY)
            put("template_params", templateParams)
        }.toString()

        return@withContext try {
            val conn = (URL(EMAILJS_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput      = true
                connectTimeout = 15_000
                readTimeout    = 15_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("origin", "http://localhost")
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val status = conn.responseCode
            if (status in 200..299) {
                OtpSendResult.Success(code)
            } else {
                val err = runCatching {
                    conn.errorStream?.bufferedReader()?.readText() ?: "HTTP $status"
                }.getOrDefault("HTTP $status")
                OtpSendResult.Failure("EmailJS error ($status): $err")
            }
        } catch (e: Exception) {
            OtpSendResult.Failure("Could not send verification email: ${e.message}")
        }
    }

    // ── Verify ────────────────────────────────────────────────────────────────

    fun verify(email: String, code: String): OtpVerifyResult {
        val p = pending ?: return OtpVerifyResult.InvalidOrExpired
        if (p.email != email.trim().lowercase()) return OtpVerifyResult.InvalidOrExpired
        if (System.currentTimeMillis() - p.issuedAt > EXPIRY_MS) {
            pending = null
            return OtpVerifyResult.InvalidOrExpired
        }
        if (p.code != code.trim()) return OtpVerifyResult.InvalidOrExpired
        pending = null
        return OtpVerifyResult.Success
    }

    fun clearPending() { pending = null }

    // ── Result types ──────────────────────────────────────────────────────────

    sealed interface OtpSendResult {
        data class Success(val code: String) : OtpSendResult
        data class Failure(val message: String) : OtpSendResult
    }

    enum class OtpVerifyResult { Success, InvalidOrExpired }
}
