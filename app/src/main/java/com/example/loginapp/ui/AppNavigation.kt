package com.example.loginapp.ui

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.loginapp.data.AppPreferences
import com.example.loginapp.data.RoleConfig
import com.example.loginapp.data.SessionManager
import com.example.loginapp.data.SignUpDraft
import com.example.loginapp.ui.admin.StaffViewModel
import com.example.loginapp.ui.admin.StationProfilePickerScreen
import com.example.loginapp.ui.auth.AuthViewModel
import com.example.loginapp.ui.auth.LoginScreen
import com.example.loginapp.ui.auth.OtpVerificationScreen
import com.example.loginapp.ui.auth.RegisterScreen
import com.example.loginapp.ui.dashboard.AdminDashboard
import com.example.loginapp.ui.dashboard.GuardDashboard
import com.example.loginapp.ui.dashboard.NurseDashboard
import com.example.loginapp.ui.dashboard.SuperAdminDashboard
import com.example.loginapp.ui.dashboard.UserDashboard
import com.example.loginapp.ui.main.MainAppScaffold
import com.example.loginapp.ui.signup.AcademicLevelScreen
import com.example.loginapp.ui.signup.ContactInfoScreen
import com.example.loginapp.ui.signup.MedicalProfileScreen
import com.example.loginapp.ui.signup.SignUpBasicInfoScreen

object Routes {
    const val LOGIN              = "login"
    const val REGISTER           = "register"
    const val OTP_VERIFY         = "otp_verify/{email}"
    const val NEW_DEVICE_OTP     = "new_device_otp/{email}"

    fun otpVerify(email: String)      = "otp_verify/${Uri.encode(email)}"
    fun newDeviceOtp(email: String)   = "new_device_otp/${Uri.encode(email)}"

    const val USER_DASHBOARD        = "user_dashboard"
    const val ADMIN_DASHBOARD       = "admin_dashboard"
    const val SUPER_ADMIN_DASHBOARD = "super_admin_dashboard"

    // Sign-up flow
    const val SIGNUP_ACADEMIC_LEVEL = "signup/academic_level"
    const val SIGNUP_BASIC    = "signup/basic"
    const val SIGNUP_MEDICAL  = "signup/medical"
    const val SIGNUP_CONTACTS = "signup/contacts"

    // Station staff profile picker (Guard / Nurse)
    const val STATION_PROFILE_PICKER = "station_profile_picker/{stationType}"
    fun stationProfilePicker(stationType: String) = "station_profile_picker/$stationType"

    // Guard & Nurse dashboards
    const val GUARD_DASHBOARD = "guard_dashboard"
    const val NURSE_DASHBOARD = "nurse_dashboard"

    // Emergency Chat
    const val EMERGENCY_CHAT = "emergency_chat"

    fun dashboardFor(role: String): String = when (role) {
        "admin"       -> ADMIN_DASHBOARD
        "super_admin" -> SUPER_ADMIN_DASHBOARD
        "guard"       -> GUARD_DASHBOARD
        "nurse"       -> NURSE_DASHBOARD
        else          -> USER_DASHBOARD
    }
}

@Composable
fun AppNavigation(
    session:          SessionManager,
    appPrefs:         AppPreferences,
    startDestination: String,
    oauthDeepLinkUri: Uri? = null
) {
    val navController  = rememberNavController()
    val context        = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()
    val staffViewModel: StaffViewModel = viewModel()
    val uiState        by authViewModel.uiState.collectAsState()

    // When login detects a new device, navigate to the new-device OTP screen
    LaunchedEffect(uiState.needsDeviceVerification) {
        if (uiState.needsDeviceVerification && uiState.pendingEmail.isNotBlank()) {
            // Dispatch the security OTP before navigating
            authViewModel.sendNewDeviceOtp(uiState.pendingEmail)
            navController.navigate(Routes.newDeviceOtp(uiState.pendingEmail)) {
                launchSingleTop = true
            }
        }
    }

    if (oauthDeepLinkUri != null) {
        val token    = oauthDeepLinkUri.getQueryParameter("token")
        val email    = oauthDeepLinkUri.getQueryParameter("email")
        val userId   = oauthDeepLinkUri.getQueryParameter("userId") ?: ""
        val provider = oauthDeepLinkUri.getQueryParameter("provider") ?: "oauth"
        val role     = oauthDeepLinkUri.getQueryParameter("role")     ?: "user"
        if (!token.isNullOrBlank() && !email.isNullOrBlank()) {
            session.saveSession(token = token, email = email, userId = userId,
                provider = provider, role = role)
            navController.navigate(Routes.dashboardFor(role)) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // ── Login ─────────────────────────────────────────────────────────────
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel          = authViewModel,
                onLoginSuccess     = { data ->
                    val uiState = authViewModel.uiState.value
                    
                    // Check if station profile picker is needed (Guard/Nurse)
                    when {
                        uiState.needsStationProfilePicker -> {
                            val stationType = when (uiState.userRole) {
                                RoleConfig.UserRole.GUARD -> "GUARD"
                                RoleConfig.UserRole.NURSE -> "NURSE"
                                else -> "GUARD" // fallback
                            }
                            session.saveSession(
                                token  = data.token,
                                email  = data.email,
                                userId = data.userId,
                                role   = stationType.lowercase()
                            )
                            navController.navigate(Routes.stationProfilePicker(stationType)) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                        uiState.userRole == RoleConfig.UserRole.SUPER_ADMIN -> {
                            session.saveSession(
                                token  = data.token,
                                email  = data.email,
                                userId = data.userId,
                                role   = "super_admin"
                            )
                            navController.navigate(Routes.SUPER_ADMIN_DASHBOARD) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                        else -> {
                            // Student - normal dashboard
                            session.saveSession(
                                token  = data.token,
                                email  = data.email,
                                userId = data.userId,
                                role   = data.role
                            )
                            navController.navigate(Routes.dashboardFor(data.role)) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        // ── Station Profile Picker (Guard / Nurse) ────────────────────────────
        composable(
            route     = Routes.STATION_PROFILE_PICKER,
            arguments = listOf(navArgument("stationType") { type = NavType.StringType })
        ) { backStackEntry ->
            val stationType = backStackEntry.arguments?.getString("stationType") ?: "GUARD"
            StationProfilePickerScreen(
                stationType = stationType,
                onProfileSelected = { profileId, name, sessionToken, employeeId, dob, gender, phone, stationType ->
                    session.saveActiveStaffProfile(
                        profileId = profileId,
                        name = name,
                        sessionToken = sessionToken,
                        employeeId = employeeId,
                        dob = dob,
                        gender = gender,
                        phone = phone,
                        stationType = stationType
                    )
                    val role = stationType.lowercase()
                    navController.navigate(Routes.dashboardFor(role)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // ── Register ──────────────────────────────────────────────────────────
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel      = authViewModel,
                onOtpSent      = { email, password, studentNumber ->
                    SignUpDraft.email         = email
                    SignUpDraft.password      = password
                    SignUpDraft.studentNumber = studentNumber
                    navController.navigate(Routes.otpVerify(email))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Sign-up OTP ───────────────────────────────────────────────────────
        composable(
            route     = Routes.OTP_VERIFY,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { back ->
            val email         = Uri.decode(back.arguments?.getString("email").orEmpty())
            val password      = SignUpDraft.password
            val studentNumber = SignUpDraft.studentNumber

            OtpVerificationScreen(
                viewModel     = authViewModel,
                email         = email,
                password      = password,
                studentNumber = studentNumber,
                isNewDeviceLogin = false,
                onVerified    = { data ->
                    session.saveSession(
                        token  = data.token,
                        email  = data.email,
                        userId = data.userId,
                        role   = data.role
                    )
                    SignUpDraft.clear()
                    navController.navigate(Routes.SIGNUP_ACADEMIC_LEVEL) {
                        popUpTo(Routes.LOGIN) { inclusive = false }
                    }
                },
                onResend = { authViewModel.sendOtp(email) }
            )
        }

        // ── New-device security OTP ───────────────────────────────────────────
        composable(
            route     = Routes.NEW_DEVICE_OTP,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { back ->
            val email = Uri.decode(back.arguments?.getString("email").orEmpty())

            OtpVerificationScreen(
                viewModel        = authViewModel,
                email            = email,
                password         = "",           // not needed for device trust
                studentNumber    = "",
                isNewDeviceLogin = true,
                onVerified       = { data ->
                    // Reached via onNewDeviceVerified → trustDeviceAndFinishLogin → authSuccess
                    session.saveSession(
                        token  = data.token,
                        email  = data.email,
                        userId = data.userId,
                        role   = data.role
                    )
                    authViewModel.clearDeviceVerification()
                    navController.navigate(Routes.dashboardFor(data.role)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNewDeviceVerified = {
                    // OTP matched — trust device then finish login
                    authViewModel.trustDeviceAndFinishLogin()
                },
                onResend = { authViewModel.sendNewDeviceOtp(email) }
            )
        }

        // ── Post-registration profile steps ───────────────────────────────────
        composable(Routes.SIGNUP_ACADEMIC_LEVEL) {
            AcademicLevelScreen(
                onContinue = { navController.navigate(Routes.SIGNUP_BASIC) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SIGNUP_BASIC) {
            SignUpBasicInfoScreen(onContinue = { navController.navigate(Routes.SIGNUP_MEDICAL) })
        }
        composable(Routes.SIGNUP_MEDICAL) {
            MedicalProfileScreen(
                onContinue = { navController.navigate(Routes.SIGNUP_CONTACTS) },
                onSkip     = { navController.navigate(Routes.SIGNUP_CONTACTS) }
            )
        }
        composable(Routes.SIGNUP_CONTACTS) {
            ContactInfoScreen(
                onFinish = { finishProfileSetup(navController, session) },
                onSkip   = { finishProfileSetup(navController, session) }
            )
        }

        // ── Role-based dashboards ─────────────────────────────────────────────
        composable(Routes.USER_DASHBOARD) {
            MainAppScaffold(
                email    = session.getEmail().orEmpty(),
                appPrefs = appPrefs,
                onLogout = { logout(navController, session, appPrefs) }
            )
        }
        composable(Routes.ADMIN_DASHBOARD) {
            AdminDashboard(
                email    = session.getEmail().orEmpty(),
                onLogout = { logout(navController, session, appPrefs) }
            )
        }
        composable(Routes.SUPER_ADMIN_DASHBOARD) {
            SuperAdminDashboard(
                email    = session.getEmail().orEmpty(),
                onLogout = { logout(navController, session, appPrefs) }
            )
        }
        composable(Routes.GUARD_DASHBOARD) {
            // Validate staff session on dashboard entry
            val deviceId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )
            
            LaunchedEffect(Unit) {
                val profileId = session.getActiveStaffProfileId()
                val sessionToken = session.getActiveStaffSessionToken()
                
                if (profileId.isNotEmpty() && sessionToken.isNotEmpty()) {
                    staffViewModel.validateSession(
                        profileId = profileId,
                        sessionToken = sessionToken,
                        deviceId = deviceId,
                        onInvalid = {
                            session.clearActiveStaffProfile()
                            navController.navigate(Routes.stationProfilePicker("GUARD")) {
                                popUpTo(Routes.GUARD_DASHBOARD) { inclusive = true }
                            }
                        }
                    )
                }
            }
            
            com.example.loginapp.ui.admin.AdminMainScaffold(
                session = session,
                onLogout = { logout(navController, session, appPrefs) },
                onSwitchProfile = {
                    navController.navigate(Routes.stationProfilePicker("GUARD")) {
                        popUpTo(Routes.GUARD_DASHBOARD) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.NURSE_DASHBOARD) {
            // Validate staff session on dashboard entry
            val deviceId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )
            
            LaunchedEffect(Unit) {
                val profileId = session.getActiveStaffProfileId()
                val sessionToken = session.getActiveStaffSessionToken()
                
                if (profileId.isNotEmpty() && sessionToken.isNotEmpty()) {
                    staffViewModel.validateSession(
                        profileId = profileId,
                        sessionToken = sessionToken,
                        deviceId = deviceId,
                        onInvalid = {
                            session.clearActiveStaffProfile()
                            navController.navigate(Routes.stationProfilePicker("NURSE")) {
                                popUpTo(Routes.NURSE_DASHBOARD) { inclusive = true }
                            }
                        }
                    )
                }
            }
            
            com.example.loginapp.ui.admin.AdminMainScaffold(
                session = session,
                onLogout = { logout(navController, session, appPrefs) },
                onSwitchProfile = {
                    navController.navigate(Routes.stationProfilePicker("NURSE")) {
                        popUpTo(Routes.NURSE_DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        // ── Emergency Chat Screen ─────────────────────────────────────────────
        composable(Routes.EMERGENCY_CHAT) {
            com.example.loginapp.ui.chat.EmergencyChatScreen(
                session       = session,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

private fun openCustomTab(context: Context, url: String) {
    CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, Uri.parse(url))
}

private fun finishProfileSetup(navController: NavHostController, session: SessionManager) {
    SignUpDraft.clear()
    navController.navigate(Routes.dashboardFor(session.getRole())) {
        popUpTo(Routes.LOGIN) { inclusive = true }
    }
}

private fun logout(navController: NavHostController, session: SessionManager, appPrefs: AppPreferences) {
    appPrefs.setDarkMode(false)
    session.clearSession()
    SignUpDraft.clear()
    com.example.loginapp.FirebaseAuthManager.signOut()
    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
}
