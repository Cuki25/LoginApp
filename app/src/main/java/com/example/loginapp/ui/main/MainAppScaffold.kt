package com.example.loginapp.ui.main

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Menu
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
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.DisposableEffect
import java.util.Locale
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.loginapp.data.AppPreferences
import com.example.loginapp.ui.firstaid.FirstAidListScreen
import com.example.loginapp.ui.firstaid.FirstAidModuleScreen
import com.example.loginapp.ui.home.HomeScreen
import com.example.loginapp.ui.hospitals.HospitalsScreen
import com.example.loginapp.ui.lookup.LookupScreen
import com.example.loginapp.ui.profile.ProfileScreen
import com.example.loginapp.ui.speeddial.SpeedDialScreen
import com.example.loginapp.ui.symptoms.CheckSymptomsScreen
import com.example.loginapp.ui.theme.*

// â”€â”€ Exact highlight color â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

private val NavHighlight = Color(0xFF7FD295)

// â”€â”€ Tab definition â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

private data class NavTab(
    val route:        String,
    val labelEn:      String,
    val labelTl:      String,
    val filledIcon:   ImageVector,
    val outlinedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab("home",      "Home",      "Tahanan",     Icons.Filled.Home,            Icons.Outlined.Home),
    NavTab("firstaid",  "First Aid", "Unang Lunas", Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices),
    NavTab("hospitals", "Hospitals", "Ospital",     Icons.Filled.LocalHospital,   Icons.Outlined.LocalHospital),
    NavTab("dial",      "Dial",      "Tumawag",     Icons.Filled.Phone,           Icons.Outlined.Phone),
    NavTab("lookup",    "Look-up",   "Hanapin",     Icons.Filled.Search,          Icons.Outlined.Search),
    NavTab("profile",   "Profile",   "Profil",      Icons.Filled.Person,          Icons.Outlined.Person)
)

// Screen titles shown in the uniform top bar
private fun screenTitle(route: String?, lang: AppLanguage): String = when (route) {
    "home"      -> if (lang == AppLanguage.TAGALOG) "MedKit" else "MedKit"
    "firstaid"  -> if (lang == AppLanguage.TAGALOG) "Gabay sa Unang Lunas" else "First-Aid Guides"
    "hospitals" -> if (lang == AppLanguage.TAGALOG) "Mga Ospital" else "Hospitals"
    "dial"      -> if (lang == AppLanguage.TAGALOG) "Mabilis Tumawag" else "Speed-Dial"
    "lookup"    -> if (lang == AppLanguage.TAGALOG) "Emergency Look-up" else "Emergency Look-up"
    "profile"   -> if (lang == AppLanguage.TAGALOG) "Profil" else "Profile"
    else        -> "MedKit"
}

private const val ROUTE_SYMPTOMS = "symptoms"
private const val ROUTE_MODULE   = "module/{moduleId}"
private const val ROUTE_WARNING_SIGNS = "warning_signs"
private fun moduleRoute(id: String) = "module/$id"

// â”€â”€ Main scaffold â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
fun MainAppScaffold(
    email:    String,
    appPrefs: AppPreferences,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val currentBack   by navController.currentBackStackEntryAsState()
    val currentRoute  = currentBack?.destination?.route
    val showBottomBar = navTabs.any { it.route == currentRoute }

    var drawerOpen   by remember { mutableStateOf(false) }
    val langPref     by appPrefs.language.collectAsState()
    val lang         = if (langPref == "fil") AppLanguage.TAGALOG else AppLanguage.ENGLISH

    val selectedIndex = navTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    var prevIndex     by remember { mutableIntStateOf(0) }

    // 150ms tween pill offset (no bounce)
    val tabCount  = navTabs.size
    val pillOffset by animateFloatAsState(
        targetValue   = selectedIndex.toFloat(),
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label         = "pillOffset"
    )

    CompositionLocalProvider(LocalAppLanguage provides lang) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    if (showBottomBar) {
                        UniformTopBar(
                            title      = screenTitle(currentRoute, lang),
                            onMenuClick = { drawerOpen = true }
                        )
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        MedKitBottomBar(
                            tabs          = navTabs,
                            selectedIndex = selectedIndex,
                            pillOffset    = pillOffset,
                            lang          = lang,
                            onTabSelected = { tab, idx ->
                                if (currentRoute != tab.route) {
                                    prevIndex = selectedIndex
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState    = true
                                    }
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                // â”€â”€ TASK 4: 0ms switching â€” NavHost with NO AnimatedContent â”€â”€
                NavHost(
                    navController    = navController,
                    startDestination = "home",
                    enterTransition  = { EnterTransition.None },
                    exitTransition   = { ExitTransition.None },
                    modifier         = Modifier.padding(innerPadding)
                ) {
                    composable("home") {
                        HomeScreen(
                            email           = email,
                            lang            = lang,
                            onCheckSymptoms = { navController.navigate(ROUTE_SYMPTOMS) },
                            onFirstAid      = { prevIndex = 0; navController.navigate("firstaid") },
                            onHospitals     = { prevIndex = 0; navController.navigate("hospitals") },
                            onDial          = { prevIndex = 0; navController.navigate("dial") },
                            onNavigateTo    = { r ->
                                val base = r.substringBefore('/')
                                when {
                                    r.startsWith("module/") -> navController.navigate(r)
                                    navTabs.any { it.route == base } -> navController.navigate(base) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true; restoreState = true
                                    }
                                    else -> navController.navigate(base)
                                }
                            }
                        )
                    }
                    composable("firstaid") {
                        FirstAidListScreen(
                            lang = lang, 
                            onModuleClick = { id -> navController.navigate(moduleRoute(id)) },
                            onWarningSignsClick = { navController.navigate("warning_signs") }
                        )
                    }
                    composable("hospitals") { HospitalsScreen() }
                    composable("dial")      { SpeedDialScreen() }
                    composable("lookup")    { LookupScreen() }
                    composable("profile")   {
                        ProfileScreen(email = email, appPrefs = appPrefs, onLogout = onLogout)
                    }
                    composable(ROUTE_SYMPTOMS) {
                        CheckSymptomsScreen(
                            onBack = { navController.popBackStack() },
                            onModuleResult = { id ->
                                navController.navigate(moduleRoute(id)) {
                                    popUpTo(ROUTE_SYMPTOMS) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable(
                        route     = ROUTE_MODULE,
                        arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                    ) { back ->
                        val moduleId = back.arguments?.getString("moduleId") ?: "bleeding"
                        FirstAidModuleScreen(
                            moduleId    = moduleId,
                            lang        = lang,
                            onBack      = { navController.popBackStack() },
                            onDial      = { navController.navigate("dial") },
                            onHospitals = { navController.navigate("hospitals") }
                        )
                    }
                    composable(ROUTE_WARNING_SIGNS) {
                        com.example.loginapp.ui.warningsigns.WarningSignsScreen(
                            lang = lang,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }

            // â”€â”€ Drawer scrim â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            AnimatedVisibility(
                visible  = drawerOpen,
                enter    = fadeIn(tween(200)),
                exit     = fadeOut(tween(200))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable(
                            indication        = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { drawerOpen = false }
                )
            }

            // â”€â”€ Right-side slide-over drawer â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            AnimatedVisibility(
                visible  = drawerOpen,
                enter    = slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it },
                exit     = slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                SlideOverDrawer(
                    appPrefs  = appPrefs,
                    lang      = lang,
                    onDismiss = { drawerOpen = false },
                    onLogout  = { drawerOpen = false; onLogout() }
                )
            }
        }
    }
}

// â”€â”€ Uniform slim top bar (52dp, surface color, 1dp bottom border) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun UniformTopBar(title: String, onMenuClick: () -> Unit) {
    Surface(
        color          = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier       = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(52.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontSize   = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.onSurface,
                    modifier   = Modifier.weight(1f)
                )
                IconButton(onClick = onMenuClick) {
                    Icon(
                        Icons.Rounded.Menu,
                        contentDescription = "Menu",
                        tint               = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            HorizontalDivider(
                color     = MaterialTheme.colorScheme.outlineVariant,
                thickness = 1.dp
            )
        }
    }
}

// â”€â”€ Bottom nav bar with #7FD295 highlight + radial glow â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun MedKitBottomBar(
    tabs:          List<NavTab>,
    selectedIndex: Int,
    pillOffset:    Float,
    lang:          AppLanguage,
    onTabSelected: (NavTab, Int) -> Unit
) {
    Surface(
        color          = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
        modifier       = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp)
            ) {
                val tabWidth = maxWidth / tabs.size

                // Sliding pill â€” position derived from animated float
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
                    modifier              = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        val selected = idx == selectedIndex
                        val label    = if (lang == AppLanguage.TAGALOG) tab.labelTl else tab.labelEn
                        
                        // Light mode: dark green icons; Dark mode: keep light green highlight
                        val isDarkMode = androidx.compose.foundation.isSystemInDarkTheme()
                        val selectedIconColor = if (isDarkMode) NavHighlight else Color(0xFF1D7D4F)
                        val unselectedIconColor = Color(0xFF1D7D4F).copy(alpha = 0.65f)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier         = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    indication        = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { onTabSelected(tab, idx) }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector        = if (selected) tab.filledIcon else tab.outlinedIcon,
                                    contentDescription = label,
                                    tint               = if (selected) selectedIconColor else unselectedIconColor,
                                    modifier           = Modifier
                                        .size(22.dp)
                                        .then(
                                            if (selected && isDarkMode) Modifier.drawBehind {
                                                drawCircle(
                                                    brush  = Brush.radialGradient(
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
                                    label,
                                    fontSize   = 9.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color      = if (selected) selectedIconColor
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

// â”€â”€ Right-side drawer â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun SlideOverDrawer(
    appPrefs:  AppPreferences,
    lang:      AppLanguage,
    onDismiss: () -> Unit,
    onLogout:  () -> Unit
) {
    val darkMode  by appPrefs.darkMode.collectAsState()
    val readAloud by appPrefs.readAloud.collectAsState()
    val language  by appPrefs.language.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showSettings     by remember { mutableStateOf(false) }
    var showAbout        by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title   = { Text(S.drawerLogoutConfirmTitle(lang)) },
            text    = { Text(S.drawerLogoutConfirmBody(lang)) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text(S.drawerLogoutConfirmYes(lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(S.drawerCancel(lang)) }
            }
        )
    }
    if (showSettings) SettingsSheet(appPrefs = appPrefs, lang = lang, onDismiss = { showSettings = false })
    if (showAbout)    AboutDialog(lang = lang, onDismiss = { showAbout = false })

    Surface(
        modifier        = Modifier.fillMaxHeight().fillMaxWidth(0.72f),
        color           = MaterialTheme.colorScheme.surface,
        tonalElevation  = 8.dp,
        shadowElevation = 16.dp,
        shape           = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(vertical = 16.dp)
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(S.drawerMenu(lang), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))

            DrawerSectionLabel(S.drawerLanguage(lang))
            Row(
                modifier              = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = language == "en",  onClick = { appPrefs.setLanguage("en") },
                    label = { Text("English") })
                FilterChip(selected = language == "fil", onClick = { appPrefs.setLanguage("fil") },
                    label = { Text("Filipino") })
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))

            DrawerToggleRow(Icons.Filled.DarkMode, S.drawerDarkMode(lang), S.drawerDarkSub(lang),
                darkMode) { appPrefs.setDarkMode(it) }
            Spacer(Modifier.height(4.dp))
            DrawerToggleRow(Icons.Filled.RecordVoiceOver, S.drawerReadAloud(lang),
                S.drawerReadSub(lang), readAloud) { appPrefs.setReadAloud(it) }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))

            DrawerActionRow(Icons.Filled.Settings, S.drawerSettings(lang)) { showSettings = true }
            DrawerActionRow(Icons.Filled.Info, S.drawerAbout(lang)) { showAbout = true }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))

            DrawerActionRow(Icons.AutoMirrored.Filled.Logout, S.drawerLogout(lang),
                tint = MaterialTheme.colorScheme.error) { showLogoutDialog = true }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// â”€â”€ Settings sheet â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(appPrefs: AppPreferences, lang: AppLanguage, onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val ttsRate    by appPrefs.ttsRate.collectAsState()
    val dialConfirm by appPrefs.dialConfirm.collectAsState()
    val textScale  by appPrefs.textScale.collectAsState()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        val tts = remember {
            TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    // TTS initialized
                }
            }
        }
        DisposableEffect(Unit) {
            onDispose { tts.stop(); tts.shutdown() }
        }
        
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(S.settTitle(lang), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(16.dp))

            Text(S.settTtsRate(lang), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("0.8", "1.0", "1.2").forEach { rate ->
                    FilterChip(selected = ttsRate == rate, onClick = { appPrefs.setTtsRate(rate) },
                        label = { Text("${rate}x") })
                }
                OutlinedButton(onClick = {
                    val rate = ttsRate.toFloatOrNull() ?: 1.0f
                    tts.setSpeechRate(rate)
                    tts.language = if (lang == AppLanguage.TAGALOG) Locale("fil", "PH") else Locale.US
                    val sampleText = if (lang == AppLanguage.TAGALOG)
                        "Ito ay halimbawa ng bilis ng boses ng MedKit."
                    else
                        "This is a sample of the MedKit voice playback speed."
                    tts.speak(sampleText, TextToSpeech.QUEUE_FLUSH, null, "tts_test")
                }, modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) { Text(S.settTest(lang), fontSize = 11.sp) }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(S.settDialConfirm(lang), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(S.settDialConfirmSub(lang), fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = dialConfirm, onCheckedChange = { appPrefs.setDialConfirm(it) })
            }

            Spacer(Modifier.height(16.dp))
            Text(S.settTextSize(lang), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = textScale == "standard",
                    onClick = { appPrefs.updateFontScale("standard") },
                    label   = { Text(S.settStandard(lang)) })
                FilterChip(selected = textScale == "large",
                    onClick = { appPrefs.updateFontScale("large") },
                    label   = { Text(S.settLarge(lang)) })
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(S.settCloudSync(lang), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(S.settCloudStatus(lang), fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = {}) { Text(S.settSyncNow(lang), fontSize = 12.sp) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// â”€â”€ About dialog â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun AboutDialog(lang: AppLanguage, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(S.drawerAbout(lang)) },
        text  = {
            Column {
                Text(S.aboutVersion(lang), fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Text(S.aboutBody(lang), fontSize = 13.sp, lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                Text(S.aboutDisclaimer(lang), fontSize = 12.sp, lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(S.drawerCancel(lang).replace("Kanselahin","OK").replace("Cancel","OK")) }
        }
    )
}

// â”€â”€ Shared drawer row composables â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(text, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.5.sp)
}

@Composable
private fun DrawerToggleRow(
    icon:     ImageVector,
    title:    String,
    subtitle: String,
    checked:  Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier          = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title,    fontSize = 14.sp, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
    }
}

@Composable
private fun DrawerActionRow(
    icon:    ImageVector,
    title:   String,
    tint:    Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = tint)
    }
}




