package com.example.loginapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeviceUnknown
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.AuthSuccessData
import com.example.loginapp.ui.components.BrandMark
import com.example.loginapp.ui.components.MedKitButton
import com.example.loginapp.ui.theme.*

/**
 * OTP verification screen used for two distinct flows:
 *
 * 1. [isNewDeviceLogin] = false (default) — sign-up registration.
 *    Header shows the standard "Verify your email" UI.
 *
 * 2. [isNewDeviceLogin] = true — login from a new/unrecognised device.
 *    Header shows a blue security-alert banner explaining why the code was sent.
 *    On success, [onNewDeviceVerified] is called instead of [onVerified];
 *    the ViewModel then calls [AuthViewModel.trustDeviceAndFinishLogin].
 */
@Composable
fun OtpVerificationScreen(
    viewModel:          AuthViewModel,
    email:              String,
    password:           String,
    studentNumber:      String       = "",
    isNewDeviceLogin:   Boolean      = false,
    onVerified:         (AuthSuccessData) -> Unit,
    onNewDeviceVerified: () -> Unit  = {},
    onResend:           () -> Unit
) {
    val uiState    by viewModel.uiState.collectAsState()
    val lang        = LocalAppLanguage.current
    val clipboard   = LocalClipboardManager.current

    var code by remember { mutableStateOf("") }

    fun handlePastedCode(newCode: String) {
        val digits = newCode.filter { it.isDigit() }.take(6)
        code = digits
        viewModel.clearError()
        if (digits.length == 6) {
            viewModel.verifyOtp(email, digits)
        }
    }

    // Registration path: OTP verified → call completeRegistration
    LaunchedEffect(uiState.otpVerified) {
        if (uiState.otpVerified && !isNewDeviceLogin) {
            viewModel.completeRegistration(email, password, studentNumber)
        }
        if (uiState.otpVerified && isNewDeviceLogin) {
            onNewDeviceVerified()
        }
    }

    // Both paths: authSuccess → navigate away
    LaunchedEffect(uiState.authSuccess) {
        uiState.authSuccess?.let { data ->
            viewModel.clearAuthSuccess()
            onVerified(data)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandMark(modifier = Modifier.align(Alignment.Start))

        Spacer(Modifier.height(28.dp))

        if (isNewDeviceLogin) {
            // ── New-device security banner ────────────────────────────────────
            Card(
                colors   = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape    = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier          = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Filled.PhonelinkLock,
                        contentDescription = null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp).padding(top = 2.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            NewDeviceS.banner(lang),
                            fontSize   = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            NewDeviceS.subtitle(lang),
                            fontSize   = 13.sp,
                            color      = MaterialTheme.colorScheme.onPrimaryContainer,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                NewDeviceS.otpTitle(lang),
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onBackground,
                textAlign  = TextAlign.Center
            )
        } else {
            // ── Standard sign-up header ───────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    Icons.Filled.Email,
                    contentDescription = null,
                    tint     = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                S.otpTitle(lang),
                fontSize   = 26.sp,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onBackground,
                textAlign  = TextAlign.Center
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            S.otpSentTo(lang),
            style     = MaterialTheme.typography.bodyMedium,
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            email,
            fontSize   = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color      = MaterialTheme.colorScheme.primary,
            textAlign  = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        // ── 6-cell OTP input ──────────────────────────────────────────────────
        OtpInputRow(
            code         = code,
            onCodeChange = { newCode ->
                if (newCode.length > 1) {
                    // Pasted multiple digits from Gmail/clipboard
                    handlePastedCode(newCode)
                } else if (newCode.length <= 6 && newCode.all { it.isDigit() }) {
                    code = newCode
                    viewModel.clearError()
                }
            }
        )

        Spacer(Modifier.height(10.dp))

        // ── Paste Code button ─────────────────────────────────────────────────
        OutlinedButton(
            onClick = {
                clipboard.getText()?.text?.let { pastedText ->
                    handlePastedCode(pastedText)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(10.dp),
            border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Icon(Icons.Filled.ContentPaste, null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Paste Code", color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        // ── Error ─────────────────────────────────────────────────────────────
        uiState.errorMessage?.let { msg ->
            Spacer(Modifier.height(12.dp))
            Text(
                msg,
                color     = MaterialTheme.colorScheme.error,
                fontSize  = 13.sp,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(28.dp))

        MedKitButton(
            text        = S.otpVerify(lang),
            loadingText = S.otpVerifying(lang),
            loading     = uiState.isLoading,
            enabled     = code.length == 6,
            onClick     = { viewModel.verifyOtp(email, code) }
        )

        Spacer(Modifier.height(16.dp))

        // ── Spam/hint note ────────────────────────────────────────────────────
        Text(
            S.otpSpam(lang),
            style     = MaterialTheme.typography.bodySmall,
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier  = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(4.dp))

        // ── Resend ────────────────────────────────────────────────────────────
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier              = Modifier.fillMaxWidth()
        ) {
            Text(
                S.otpResend(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick        = onResend,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    S.otpResendBtn(lang),
                    color      = MaterialTheme.colorScheme.primary,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ── 6-cell OTP row ────────────────────────────────────────────────────────────

@Composable
private fun OtpInputRow(code: String, onCodeChange: (String) -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        BasicTextField(
            value           = code,
            onValueChange   = onCodeChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            cursorBrush     = SolidColor(Color.Transparent),
            decorationBox   = { _ ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier              = Modifier.fillMaxWidth()
                ) {
                    repeat(6) { idx ->
                        Box(modifier = Modifier.weight(1f)) {
                            OtpCell(char = code.getOrNull(idx), isFocused = idx == code.length)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun OtpCell(char: Char?, isFocused: Boolean) {
    val borderColor = when {
        isFocused    -> MaterialTheme.colorScheme.primary
        char != null -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else         -> MaterialTheme.colorScheme.outline
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier         = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (isFocused) 2.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
    ) {
        Text(
            text       = char?.toString() ?: "",
            fontSize   = 22.sp,
            fontWeight = FontWeight.Bold,
            color      = MaterialTheme.colorScheme.onSurface,
            textAlign  = TextAlign.Center
        )
    }
}
