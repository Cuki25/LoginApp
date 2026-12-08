package com.example.loginapp.ui.admin

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.loginapp.data.SessionManager

private val NavHighlight = Color(0xFF7FD295)

private data class AdminNavTab(
    val route:        String,
    val label:        String,
    val filledIcon:   ImageVector,
    val outlinedIcon: ImageVector
)

private val adminNavTabs = listOf(
    AdminNavTab("admin_home",      "Home",     Icons.Filled.Home,          Icons.Outlined.Home),
    AdminNavTab("admin_hospitals", "Hospitals", Icons.Filled.LocalHospital, Icons.Outlined.LocalHospital),
    AdminNavTab("admin_activity",  "Activity",  Icons.Filled.Assignment,    Icons.Outlined.Assignment),
    AdminNavTab("admin_dial",      "Dial",      Icons.Filled.Phone,         Icons.Outlined.Phone),
    AdminNavTab("admin_lookup",    "Look-up",   Icons.Filled.Search,        Icons.Outlined.Search),
    AdminNavTab("admin_profile",   "Profile",   Icons.Filled.Person,        Icons.Outlined.Person)
)

@Composable
fun AdminMainScaffold(
    session: SessionManager,
    onLogout: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    val navController = rememberNavController()
    val currentBack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBack?.destination?.route
    
    val staffName = session.getActiveStaffName()
    val staffEmployeeId = session.getActiveStaffEmployeeId()
    val staffStationType = session.getActiveStaffStationType()
    val userRole = session.getRole().uppercase() // "NURSE" or "GUARD"
    
    val selectedIndex = adminNavTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    
    val pillOffset by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "adminPillOffset"
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            AdminTopBar(title = getScreenTitle(currentRoute))
        },
        bottomBar = {
            AdminBottomBar(
                tabs = adminNavTabs,
                selectedIndex = selectedIndex,
                pillOffset = pillOffset,
                onTabSelected = { tab ->
                    if (currentRoute != tab.route) {
                        navController.navigate(tab.route) {
                            popUpTo("admin_home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "admin_home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("admin_home") {
                AdminHomeScreen(
                    session = session,
                    staffName = staffName,
                    staffEmployeeId = staffEmployeeId,
                    userRole = userRole,
                    onNavigateToActivity = { navController.navigate("admin_activity") }
                )
            }
            composable("admin_hospitals") {
                com.example.loginapp.ui.hospitals.HospitalsScreen()
            }
            composable("admin_activity") {
                AdminActivityScreen(
                    session = session,
                    userRole = userRole,
                    onNavigateToMessages = { navController.navigate("admin_messages") }
                )
            }
            composable("admin_messages") {
                AdminMessagesScreen(
                    session = session,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("admin_dial") {
                com.example.loginapp.ui.speeddial.SpeedDialScreen()
            }
            composable("admin_lookup") {
                AdminLookupScreen(
                    session = session,
                    userRole = userRole,
                    onMessageStudent = { studentUid ->
                        // Navigate to messages with student UID
                        navController.navigate("admin_messages")
                    }
                )
            }
            composable("admin_profile") {
                AdminProfileScreen(
                    session = session,
                    onLogout = onLogout,
                    onSwitchProfile = onSwitchProfile
                )
            }
        }
    }
}

private fun getScreenTitle(route: String?): String = when (route) {
    "admin_home" -> "Dashboard"
    "admin_hospitals" -> "Hospitals"
    "admin_activity" -> "Activity Log"
    "admin_messages" -> "Messages"
    "admin_dial" -> "Speed-Dial"
    "admin_lookup" -> "Student Look-up"
    "admin_profile" -> "Profile"
    else -> "Dashboard"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminTopBar(title: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(52.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 1.dp
            )
        }
    }
}

@Composable
private fun AdminBottomBar(
    tabs: List<AdminNavTab>,
    selectedIndex: Int,
    pillOffset: Float,
    onTabSelected: (AdminNavTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 0.5.dp
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp)
            ) {
                val tabWidth = maxWidth / tabs.size

                // Sliding pill
                Box(
                    modifier = Modifier
                        .width(tabWidth)
                        .height(36.dp)
                        .align(Alignment.CenterStart)
                        .offset(x = tabWidth * pillOffset)
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NavHighlight.copy(alpha = 0.20f))
                        .border(1.dp, NavHighlight, RoundedCornerShape(18.dp))
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        val selected = idx == selectedIndex
                        val isDarkMode = isSystemInDarkTheme()
                        val selectedIconColor = if (isDarkMode) NavHighlight else Color(0xFF1D7D4F)
                        val unselectedIconColor = Color(0xFF1D7D4F).copy(alpha = 0.65f)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { onTabSelected(tab) }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                                    contentDescription = tab.label,
                                    tint = if (selected) selectedIconColor else unselectedIconColor,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .then(
                                            if (selected && isDarkMode) Modifier.drawBehind {
                                                drawCircle(
                                                    brush = Brush.radialGradient(
                                                        colors = listOf(
                                                            NavHighlight.copy(alpha = 0.70f),
                                                            Color.Transparent
                                                        ),
                                                        radius = 36f
                                                    ),
                                                    radius = 36f,
                                                    center = center
                                                )
                                            } else Modifier
                                        )
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    tab.label,
                                    fontSize = 9.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) selectedIconColor
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
