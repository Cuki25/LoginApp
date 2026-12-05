package com.example.loginapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.AuthSuccessData
import com.example.loginapp.ui.components.BrandMark
import com.example.loginapp.ui.components.MedKitButton
import com.example.loginapp.ui.components.MedKitOutlineButton
import com.example.loginapp.ui.components.MedKitTextField
import com.example.loginapp.ui.theme.*

@Composable
fun LoginScreen(
    viewModel:            AuthViewModel,
    onLoginSuccess:       (AuthSuccessData) -> Unit,
    onNavigateToRegister: () -> Unit,
    onOAuthGoogle:        () -> Unit,
    onOAuthMicrosoft:     () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lang     = LocalAppLanguage.current

    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError      by remember { mutableStateOf<String?>(null) }
    var passwordError   by remember { mutableStateOf<String?>(null) }

    // Forgot-password dialog state
    var showResetDialog by remember { mutableStateOf(false) }

    // Navigate on successful login
    LaunchedEffect(uiState.authSuccess) {
        uiState.authSuccess?.let { data ->
            viewModel.clearAuthSuccess()
            onLoginSuccess(data)
        }
    }

    fun validate(): Boolean {
        emailError    = if (email.isBlank() || !email.contains('@'))
            S.loginForgot(lang).let { "Enter a valid email address." } else null
        passwordError = if (password.length < 8) "Password must be at least 8 characters." else null
        return emailError == null && passwordError == null
    }

    // ── Forgot-password dialog ────────────────────────────────────────────────
    if (showResetDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            lang         = lang,
            uiState      = uiState,
            onSend       = { e -> viewModel.sendPasswordReset(e) },
            onDismiss    = { showResetDialog = false; viewModel.clearResetState() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandMark(modifier = Modifier.align(Alignment.Start))

        Spacer(Modifier.height(36.dp))

        Text(S.loginTitle(lang), fontSize = 26.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(6.dp))
        Text(S.loginSubtitle(lang), style = MaterialTheme.typography.bodyMedium,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start))

        Spacer(Modifier.height(28.dp))

        MedKitTextField(
            value           = email,
            onValueChange   = { email = it; emailError = null; viewModel.clearError() },
            label           = S.loginEmail(lang),
            leadingIcon     = { Icon(Icons.Filled.Email, null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            errorMessage    = emailError,
            modifier        = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        MedKitTextField(
            value           = password,
            onValueChange   = { password = it; passwordError = null; viewModel.clearError() },
            label           = S.loginPassword(lang),
            leadingIcon     = { Icon(Icons.Filled.Lock, null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon    = {
                val icon = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None
                                   else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            errorMessage    = passwordError,
            modifier        = Modifier.fillMaxWidth()
        )

        // ── Forgot password link (directly beneath password field) ────────────
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { showResetDialog = true }) {
                Text(ForgotS.link(lang),
                    color      = MaterialTheme.colorScheme.primary,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Medium)
            }
        }

        // ── Server-level error ────────────────────────────────────────────────
        uiState.errorMessage?.let { msg ->
            Spacer(Modifier.height(4.dp))
            Text(msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(16.dp))

        MedKitButton(
            text        = S.loginButton(lang),
            loadingText = "Signing in…",
            loading     = uiState.isLoading,
            onClick     = { if (validate()) viewModel.login(email, password) }
        )

        Spacer(Modifier.height(14.dp))

        MedKitOutlineButton(
            text    = S.loginDemo(lang),
            onClick = {
                email = "demo@taguig.edu.ph"; password = "demo1234"
                emailError = null; passwordError = null; viewModel.clearError()
            }
        )

        Spacer(Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
            Text("  or continue with  ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        }

        Spacer(Modifier.height(14.dp))

        MedKitOutlineButton(
            text           = "Continue with Google",
            onClick        = onOAuthGoogle,
            leadingContent = {
                Text("G", fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            }
        )

        Spacer(Modifier.height(10.dp))

        MedKitOutlineButton(
            text           = "Continue with Microsoft",
            onClick        = onOAuthMicrosoft,
            leadingContent = {
                Text("M", fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
            }
        )

        Spacer(Modifier.height(28.dp))

        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier              = Modifier.fillMaxWidth()
        ) {
            Text(S.loginNoAccount(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(
                onClick        = onNavigateToRegister,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Text(S.loginRegisterNow(lang),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ── Forgot-password dialog ────────────────────────────────────────────────────

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    lang:         AppLanguage,
    uiState:      AuthUiState,
    onSend:       (String) -> Unit,
    onDismiss:    () -> Unit
) {
    var email by remember { mutableStateOf(initialEmail.trim()) }

    AlertDialog(
        onDismissRequest = { if (!uiState.resetLoading) onDismiss() },
        title = {
            Text(ForgotS.dialogTitle(lang), fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                when {
                    // ── Success state ─────────────────────────────────────────
                    uiState.resetSentTo != null -> {
                        Icon(Icons.Filled.MarkEmailRead, null,
                            tint     = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp).align(Alignment.CenterHorizontally))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            ForgotS.successMsg(lang, uiState.resetSentTo),
                            fontSize   = 14.sp,
                            lineHeight = 20.sp,
                            color      = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // ── Input state ───────────────────────────────────────────
                    else -> {
                        Text(ForgotS.dialogBody(lang),
                            fontSize = 13.sp,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value         = email,
                            onValueChange = { email = it },
                            label         = { Text(ForgotS.emailLabel(lang)) },
                            leadingIcon   = { Icon(Icons.Filled.Email, null) },
                            singleLine    = true,
                            isError       = uiState.resetError != null,
                            supportingText = uiState.resetError?.let { err ->
                                { Text(err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                            },
                            modifier      = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                uiState.resetSentTo != null -> {
                    // After success, only show "Back to Login"
                    TextButton(onClick = onDismiss) {
                        Text(ForgotS.backToLogin(lang),
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                uiState.resetLoading -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                }
                else -> {
                    TextButton(onClick = { onSend(email) }) {
                        Text(ForgotS.sendButton(lang),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        dismissButton = {
            if (uiState.resetSentTo == null && !uiState.resetLoading) {
                TextButton(onClick = onDismiss) {
                    Text(ForgotS.cancel(lang),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    )
}
