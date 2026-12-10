package com.example.loginapp.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.example.loginapp.data.models.Incident
import com.example.loginapp.data.models.IncidentStatus
import com.example.loginapp.data.repository.IncidentRepository
import com.example.loginapp.ui.sos.SosAlertOverlay
import com.example.loginapp.ui.sos.SosCountdownOverlay
import com.example.loginapp.ui.sos.SosSirenManager
import com.example.loginapp.ui.sos.SosTutorialDialog
import com.example.loginapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

private val SosRed = Color(0xFFE53935)

@Composable
fun HomeScreen(
    email:           String = "",
    lang:            AppLanguage = AppLanguage.ENGLISH,
    onCheckSymptoms: () -> Unit,
    onFirstAid:      () -> Unit,
    onHospitals:     () -> Unit,
    onDial:          () -> Unit,
    onNavigateTo:    (route: String) -> Unit = {}
) {
    val context   = LocalContext.current
    val session   = remember { SessionManager(context) }

    val firstName = session.getFullName().ifBlank { email.substringBefore('@') }
        .split(" ").firstOrNull()?.replaceFirstChar { it.uppercase() }
        ?: (if (lang == AppLanguage.TAGALOG) "ka" else "there")
    val dateLabel = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()).uppercase()

    // Observe active incidents for the student
    val incidentRepo = remember { IncidentRepository() }
    val currentUid = session.getUserId() ?: ""
    var activeIncident by remember { mutableStateOf<Incident?>(null) }
    
    LaunchedEffect(currentUid) {
        if (currentUid.isNotBlank()) {
            incidentRepo.observeActiveIncidents(stationType = null)
                .collect { incidents ->
                    activeIncident = incidents.firstOrNull { it.reporterUid == currentUid }
                }
        }
    }

    var searchQuery   by remember { mutableStateOf("") }
    var searchFocused by remember { mutableStateOf(false) }
    val searchResults = remember(searchQuery) { searchGlobal(searchQuery) }

    // SOS flow state
    var sosSetUp      by remember { mutableStateOf(session.isSosSetUp()) }
    var showTutorial  by remember { mutableStateOf(false) }
    var showCountdown by remember { mutableStateOf(false) }
    var showAlert     by remember { mutableStateOf(false) }

    // Pulsing glow animation for SOS button
    val infiniteTransition = rememberInfiniteTransition(label = "sosGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue  = 0.25f,
        targetValue   = 0.70f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label         = "glowAlpha"
    )

    // ── Overlays ──────────────────────────────────────────────────────────────
    if (showTutorial) {
        SosTutorialDialog(
            session  = session,
            lang     = lang,
            onDismiss = { showTutorial = false },
            onActivated = {
                showTutorial = false
                sosSetUp = true
            }
        )
    }

    if (showCountdown) {
        SosCountdownOverlay(
            lang        = lang,
            onCancelled = { showCountdown = false },
            onTimerDone = {
                showCountdown = false
                SosSirenManager.startSiren(context)
                showAlert = true
            }
        )
    }

    if (showAlert) {
        SosAlertOverlay(
            session = session,
            lang    = lang,
            onStop  = {
                SosSirenManager.stopSiren(context)
                showAlert = false
            }
        )
    }

    // ── Main content ──────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Search bar
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value         = searchQuery,
                    onValueChange = { searchQuery = it; searchFocused = true },
                    placeholder   = {
                        Text(S.homeSearchPlaceholder(lang),
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    },
                    leadingIcon  = { Icon(Icons.Filled.Search, null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = if (searchQuery.isNotBlank()) {{
                        IconButton(onClick = { searchQuery = ""; searchFocused = false }) {
                            Icon(Icons.Filled.Close, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }} else null,
                    singleLine   = true,
                    shape        = FieldShape,
                    colors       = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor   = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor    = MaterialTheme.colorScheme.outline,
                        focusedBorderColor      = MaterialTheme.colorScheme.primary
                    ),
                    modifier     = Modifier.fillMaxWidth()
                )
            }

            // Search results dropdown
            AnimatedVisibility(visible = searchFocused && searchResults.isNotEmpty(),
                enter = fadeIn(), exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape  = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        searchResults.forEach { result ->
                            Row(
                                modifier          = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchQuery = ""; searchFocused = false
                                        when {
                                            result.route.startsWith("firstaid_module/") ->
                                                onNavigateTo("module/${result.route.removePrefix("firstaid_module/")}")
                                            result.route == "settings" -> onNavigateTo("profile")
                                            else -> onNavigateTo(result.route)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(result.icon, fontSize = 18.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(result.title, fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface)
                                    if (result.subtitle.isNotBlank())
                                        Text(result.subtitle, fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1)
                                }
                                Icon(Icons.Filled.ChevronRight, null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp))
                            }
                            if (searchResults.last() != result)
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant,
                                    thickness = 0.5.dp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {

                // ── Greeting card with SOS button ──────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF2E7D5B), Color(0xFF1E5C43))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Column {
                        Text(dateLabel, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.75f), letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(S.homeGreeting(lang, firstName),
                            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(2.dp))
                        Text(S.homeSubtitle(lang),
                            fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f), lineHeight = 16.sp)
                        Spacer(Modifier.height(14.dp))

                        // ── Pulsing SOS / Set-up SOS button ───────────────────
                        Button(
                            onClick = {
                                if (!sosSetUp) showTutorial = true
                                else showCountdown = true
                            },
                            shape    = FieldShape,
                            colors   = ButtonDefaults.buttonColors(containerColor = SosRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .drawBehind {
                                    drawCircle(
                                        brush  = Brush.radialGradient(
                                            colors = listOf(
                                                SosRed.copy(alpha = glowAlpha),
                                                Color.Transparent
                                            ),
                                            radius = size.width * 0.7f
                                        ),
                                        radius = size.width * 0.7f,
                                        center = center
                                    )
                                }
                        ) {
                            Icon(
                                imageVector = if (sosSetUp) Icons.Filled.Campaign else Icons.Filled.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (sosSetUp) SosS.sosButton(lang) else SosS.sosSetUp(lang),
                                color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── Active Incident Status Card ────────────────────────────────
                if (activeIncident != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when (activeIncident?.getStatusEnum()) {
                                IncidentStatus.PENDING -> Color(0xFFFFF3CD)
                                IncidentStatus.ACKNOWLEDGED -> Color(0xFFE3F2FD)
                                IncidentStatus.ASSIGNED, IncidentStatus.RESPONDING -> Color(0xFFE8F5E9)
                                IncidentStatus.ON_SCENE -> Color(0xFFE1F5FE)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                        shape = CardShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (activeIncident?.getStatusEnum()) {
                                            IncidentStatus.PENDING -> Icons.Filled.HourglassEmpty
                                            IncidentStatus.ACKNOWLEDGED -> Icons.Filled.Visibility
                                            IncidentStatus.ASSIGNED -> Icons.Filled.AssignmentInd
                                            IncidentStatus.RESPONDING -> Icons.Filled.DirectionsRun
                                            IncidentStatus.ON_SCENE -> Icons.Filled.LocationOn
                                            else -> Icons.Filled.Info
                                        },
                                        contentDescription = null,
                                        tint = when (activeIncident?.getStatusEnum()) {
                                            IncidentStatus.PENDING -> Color(0xFF856404)
                                            IncidentStatus.ACKNOWLEDGED -> Color(0xFF1565C0)
                                            IncidentStatus.ASSIGNED, IncidentStatus.RESPONDING -> Color(0xFF2E7D32)
                                            IncidentStatus.ON_SCENE -> Color(0xFF01579B)
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Emergency Status",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF333333)
                                    )
                                }
                                Surface(
                                    color = when (activeIncident?.getStatusEnum()) {
                                        IncidentStatus.PENDING -> Color(0xFFFFE082)
                                        IncidentStatus.ACKNOWLEDGED -> Color(0xFFBBDEFB)
                                        IncidentStatus.ASSIGNED, IncidentStatus.RESPONDING -> Color(0xFFA5D6A7)
                                        IncidentStatus.ON_SCENE -> Color(0xFF81D4FA)
                                        else -> Color(0xFFE0E0E0)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        IncidentStatus.displayName(
                                            activeIncident?.getStatusEnum() ?: IncidentStatus.PENDING,
                                            if (lang == AppLanguage.TAGALOG) "fil" else "en"
                                        ),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            
                            Spacer(Modifier.height(8.dp))
                            
                            Text(
                                "Ref: ${activeIncident?.incidentId ?: "—"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF666666)
                            )
                            
                            if (activeIncident?.reportedFloor?.isNotBlank() == true) {
                                Text(
                                    "📍 ${activeIncident?.reportedFloor}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF666666)
                                )
                            }
                            
                            when (activeIncident?.getStatusEnum()) {
                                IncidentStatus.PENDING -> Text(
                                    "Your emergency has been reported. Campus staff will respond shortly.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF856404),
                                    lineHeight = 15.sp
                                )
                                IncidentStatus.ACKNOWLEDGED -> Text(
                                    "Staff has seen your emergency and is preparing to respond.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF1565C0),
                                    lineHeight = 15.sp
                                )
                                IncidentStatus.ASSIGNED -> Text(
                                    "A responder has been assigned: ${activeIncident?.assignedStaffName ?: "Campus staff"}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32),
                                    lineHeight = 15.sp
                                )
                                IncidentStatus.RESPONDING -> Text(
                                    "Help is on the way! Stay where you are.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 15.sp
                                )
                                IncidentStatus.ON_SCENE -> Text(
                                    "Responder has arrived at your location.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF01579B),
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 15.sp
                                )
                                else -> {}
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(16.dp))
                }

                Text(S.homeQuickAccess(lang), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                Spacer(Modifier.height(10.dp))

                // ── 5 quick-access tiles in a 2-row responsive grid ───────────
                // Row 1: Check Symptoms, First-Aid, Hospitals
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickTile(S.homeCheckSymptoms(lang), Icons.Filled.MonitorHeart, onCheckSymptoms, Modifier.weight(1f))
                    QuickTile(S.homeFirstAidTile(lang),  Icons.Filled.MedicalServices, onFirstAid,  Modifier.weight(1f))
                    QuickTile(S.homeHospitalsTile(lang), Icons.Filled.LocalHospital,   onHospitals, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                // Row 2: Look-up, Speed-Dial (centred in a 2-col row)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickTile(S.homeLookupTile(lang), Icons.Filled.Search, {}, Modifier.weight(1f))
                    QuickTile(S.homeDialTile(lang),   Icons.Filled.Phone,  onDial, Modifier.weight(1f))
                    // empty spacer to match 3-col width
                    Spacer(Modifier.weight(1f))
                }

                Spacer(Modifier.height(18.dp))

                Text(S.homeNearbyTitle(lang), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(10.dp))

                NearbyFacilityCard("St. Luke's Medical Center — Global City",
                    "Rizal Drive corner 32nd St & 5th Ave, BGC, Taguig", "Open 24/7")
                Spacer(Modifier.height(8.dp))
                NearbyFacilityCard("Medical Center of Taguig City, Inc.",
                    "Levi Mariano Avenue, Brgy. Ususan, Taguig City", "Open 24 hours, 7 days a week")

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick  = onHospitals,
                    modifier = Modifier.fillMaxWidth(),
                    shape    = FieldShape,
                    border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(S.homeViewAll(lang), color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                }

                Spacer(Modifier.height(16.dp))
                DisclaimerRow(S.homeDisclaimer(lang))
                Spacer(Modifier.height(16.dp))
            }
        }

        // Scrim to dismiss search
        if (searchFocused && searchQuery.isNotBlank()) {
            Box(modifier = Modifier.fillMaxSize().clickable(
                indication = null,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            ) { searchFocused = false })
        }
    }
}

@Composable
private fun QuickTile(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Card(
        modifier  = modifier.clickable(onClick = onClick),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape     = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier.size(36.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(5.dp))
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun NearbyFacilityCard(name: String, detail: String, hours: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.LocalHospital, null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp).padding(top = 2.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(detail, fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                Spacer(Modifier.height(4.dp))
                Surface(color = Color(0xFF1E7D4F), shape = RoundedCornerShape(20.dp)) {
                    Text(hours, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun DisclaimerRow(text: String) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
        .background(Color(0xFFFFF3CD)).padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Filled.Warning, null, tint = Color(0xFF856404),
            modifier = Modifier.size(16.dp).padding(top = 2.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 11.sp, color = Color(0xFF856404), lineHeight = 16.sp)
    }
}
