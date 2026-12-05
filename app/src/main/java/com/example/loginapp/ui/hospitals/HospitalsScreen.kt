package com.example.loginapp.ui.hospitals

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.home.DisclaimerRow
import com.example.loginapp.ui.theme.*

// ── Route data model (from teammate's branch) ─────────────────────────────────

data class RouteStep(
    val instruction:  String,
    val distanceText: String
)

data class HospitalRouteMap(
    val distance:          String,
    val estimatedTime:     String,
    val primaryRouteName:  String,
    val latitude:          Double,
    val longitude:         Double,
    val steps:             List<RouteStep>
)

// ── My hospital data model — augmented with optional routeMap ─────────────────

data class Hospital(
    val name:     String,
    val city:     String,
    val address:  String,
    val contact:  String,
    val hours:    String,
    val services: List<String>,
    val mapsUrl:  String,
    /** Hardcoded step-by-step route from STI College Global City (teammate feature). */
    val routeMap: HospitalRouteMap? = null
)

// ── Hardcoded hospital directory with exact Maps URLs + route data ─────────────

private val hospitals = listOf(
    Hospital(
        name     = "St. Luke's Medical Center — Global City",
        city     = "Taguig City",
        address  = "Rizal Drive corner 32nd Street and 5th Avenue, Bonifacio Global City, Taguig City",
        contact  = "(02) 8789 7700",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Trauma care", "Intensive care", "Laboratory"),
        mapsUrl  = "https://maps.app.goo.gl/T9JuaXzySAs9xCZd6",
        routeMap = HospitalRouteMap(
            distance         = "1.2 km",
            estimatedTime    = "4–6 mins drive (12 mins walk)",
            primaryRouteName = "via 32nd Street",
            latitude         = 14.5552,
            longitude        = 121.0483,
            steps = listOf(
                RouteStep("Head West on 32nd St from STI College Global City gate", "400 m"),
                RouteStep("Pass 11th Ave intersection and continue straight on 32nd St", "500 m"),
                RouteStep("Turn Left onto 5th Ave", "300 m"),
                RouteStep("Destination St. Luke's Medical Center BGC will be on the right", "Arrival")
            )
        )
    ),
    Hospital(
        name     = "Medical Center of Taguig City, Inc.",
        city     = "Taguig City",
        address  = "Levi Mariano Avenue, Barangay Ususan, Taguig City",
        contact  = "(02) 8888 6284",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Laboratory", "Pharmacy"),
        mapsUrl  = "https://maps.app.goo.gl/LhbxPF34JDoVrq8d9",
        routeMap = HospitalRouteMap(
            distance         = "4.5 km",
            estimatedTime    = "12–18 mins",
            primaryRouteName = "via C-5 Road & Levi Mariano Ave",
            latitude         = 14.5186,
            longitude        = 121.0545,
            steps = listOf(
                RouteStep("From STI Global City, head East on 32nd St toward C-5 Road", "1.1 km"),
                RouteStep("Turn Right onto C-5 Road (Southbound)", "1.8 km"),
                RouteStep("Take the exit toward Levi Mariano Ave and turn Left", "900 m"),
                RouteStep("Turn Right onto Gen. Santos Ave entering Ususan", "700 m"),
                RouteStep("Destination Medical Center of Taguig City will be on your right", "Arrival")
            )
        )
    ),
    Hospital(
        name     = "Makati Life Medical Center",
        city     = "Makati City",
        address  = "Metropolitan Avenue and Malugay, Makati City, 1209 Metro Manila",
        contact  = "(02) 8888 2020",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Imaging", "Pharmacy"),
        mapsUrl  = "https://maps.app.goo.gl/s3fUa3TZk4tE84Mw7",
        routeMap = HospitalRouteMap(
            distance         = "5.8 km",
            estimatedTime    = "15–25 mins",
            primaryRouteName = "via Kalayaan Flyover & Metropolitan Ave",
            latitude         = 14.5612,
            longitude        = 121.0163,
            steps = listOf(
                RouteStep("Head West on 32nd St toward Kalayaan Flyover ramp", "1.5 km"),
                RouteStep("Merge onto Kalayaan Flyover toward Sen. Gil Puyat Ave", "1.8 km"),
                RouteStep("Continue straight crossing EDSA and merge onto Metropolitan Ave", "2.0 km"),
                RouteStep("Continue on Metropolitan Ave past Malugay St intersection", "500 m"),
                RouteStep("Destination Makati Life Medical Center on the right", "Arrival")
            )
        )
    ),
    Hospital(
        name     = "Ospital ng Makati",
        city     = "Makati City",
        address  = "Sampaguita Street corner Apitong Street, Barangay Pembo, Makati City",
        contact  = "(02) 8882 6316",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Maternity", "Pharmacy"),
        mapsUrl  = "https://maps.app.goo.gl/WXVoojgWi3ZgZgRF8",
        routeMap = HospitalRouteMap(
            distance         = "5.2 km",
            estimatedTime    = "14–22 mins",
            primaryRouteName = "via C-5 Road & Pembo",
            latitude         = 14.5385,
            longitude        = 121.0556,
            steps = listOf(
                RouteStep("Head East on 32nd St toward C-5 Road", "1.0 km"),
                RouteStep("Turn Right onto C-5 Road (Southbound)", "1.5 km"),
                RouteStep("Take the exit toward Pembo / Makati area", "1.2 km"),
                RouteStep("Turn Left onto Sampaguita St; continue to Apitong St intersection", "1.5 km"),
                RouteStep("Destination Ospital ng Makati on the right", "Arrival")
            )
        )
    ),
    Hospital(
        name     = "Allied Care Experts (ACE) Medical Center — Pateros",
        city     = "Pateros",
        address  = "884 P. Herrera Street, Brgy. Aguho, Pateros, Metro Manila",
        contact  = "(02) 8706 9395",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Laboratory"),
        mapsUrl  = "https://maps.app.goo.gl/MtaVP7swfeZKRNLx5",
        routeMap = HospitalRouteMap(
            distance         = "3.8 km",
            estimatedTime    = "10–16 mins",
            primaryRouteName = "via C-5 Road & Pateros Main Road",
            latitude         = 14.5451,
            longitude        = 121.0668,
            steps = listOf(
                RouteStep("Head East on 32nd St and merge onto C-5 Road", "1.5 km"),
                RouteStep("Continue on C-5 Northbound toward Pateros", "1.3 km"),
                RouteStep("Take the Pateros exit and turn Left onto Pateros Main Road", "600 m"),
                RouteStep("Turn Right onto P. Herrera St; ACE Medical Center on the left", "400 m")
            )
        )
    ),
    Hospital(
        name     = "Rizal Medical Center",
        city     = "Pasig City",
        address  = "425 Pasig Blvd, Pasig, Philippines, 1600",
        contact  = "(02) 8865 8400",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Trauma care", "Outpatient care", "Laboratory"),
        mapsUrl  = "https://maps.app.goo.gl/vtZteTpuCHY2efeAA",
        routeMap = HospitalRouteMap(
            distance         = "7.2 km",
            estimatedTime    = "18–28 mins",
            primaryRouteName = "via C-5 Road & Pasig Blvd",
            latitude         = 14.5726,
            longitude        = 121.0773,
            steps = listOf(
                RouteStep("Head East on 32nd St and merge onto C-5 Road Northbound", "2.0 km"),
                RouteStep("Continue on C-5 past Libis area toward Pasig", "2.5 km"),
                RouteStep("Take the Pasig Blvd exit and turn Left", "1.5 km"),
                RouteStep("Continue on Pasig Blvd; Rizal Medical Center on the right", "1.2 km")
            )
        )
    ),
)

private val cities = listOf("All", "Taguig City", "Makati City", "Pateros", "Pasig City")

/** Exposed for the global search index. */
val allHospitals: List<Hospital> = hospitals

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalsScreen() {
    val context          = LocalContext.current
    var query            by remember { mutableStateOf("") }
    var selectedCity     by remember { mutableStateOf("All") }
    var selectedHospital by remember { mutableStateOf<Hospital?>(null) }

    val results = remember(query, selectedCity) {
        hospitals.filter { h ->
            (selectedCity == "All" || h.city == selectedCity) &&
            (query.isBlank() ||
                h.name.contains(query, ignoreCase = true) ||
                h.address.contains(query, ignoreCase = true))
        }
    }

    fun openMaps(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun dial(number: String) {
        val clean = number.replace(Regex("[^0-9+]"), "")
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .fillMaxWidth()
        ) {
            Text("Health facilities", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                "Tap any hospital card to view the step-by-step route from STI Global City.",
                fontSize = 12.sp,
                color    = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }

        // ── Search bar ────────────────────────────────────────────────────────
        OutlinedTextField(
            value         = query,
            onValueChange = { query = it },
            placeholder   = { Text("Search facilities…", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            leadingIcon   = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            singleLine    = true,
            shape         = FieldShape,
            colors        = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor   = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor    = MaterialTheme.colorScheme.outline,
                focusedBorderColor      = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        // ── City filter chips ─────────────────────────────────────────────────
        Row(
            modifier              = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cities.forEach { city ->
                FilterChip(
                    selected = selectedCity == city,
                    onClick  = { selectedCity = city },
                    label    = { Text(city, fontSize = 12.sp) },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor   = MaterialTheme.colorScheme.primary,
                        selectedLabelColor       = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        if (results.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                Text("No hospitals match your search.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }

        LazyColumn(
            contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(results) { h ->
                HospitalCard(
                    hospital = h,
                    onRoute  = { selectedHospital = h },   // open route sheet
                    onCall   = { dial(h.contact) }
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                DisclaimerRow("Six curated facilities. Tap a card for route details. Always call 911 for life-threatening emergencies.")
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ── Route detail bottom sheet ─────────────────────────────────────────────
    selectedHospital?.let { h ->
        ModalBottomSheet(
            onDismissRequest = { selectedHospital = null },
            containerColor   = MaterialTheme.colorScheme.surface,
            dragHandle       = { BottomSheetDefaults.DragHandle() }
        ) {
            HospitalRouteDetailContent(
                hospital  = h,
                onClose   = { selectedHospital = null },
                onOpenMaps = { openMaps(h.mapsUrl) },
                onCall    = { dial(h.contact) }
            )
        }
    }
}

// ── Hospital card ─────────────────────────────────────────────────────────────

@Composable
private fun HospitalCard(hospital: Hospital, onRoute: () -> Unit, onCall: () -> Unit) {
    Card(
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape    = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onRoute)
    ) {
        Column(Modifier.padding(16.dp)) {
            // Name + 24/7 badge
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.LocalHospital, null,
                    tint     = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp))
                Spacer(Modifier.width(6.dp))
                Text(hospital.name, fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f))
                Spacer(Modifier.width(6.dp))
                Surface(color = Color(0xFF1E7D4F), shape = RoundedCornerShape(20.dp)) {
                    Text(hospital.hours,
                        modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize   = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }

            Spacer(Modifier.height(6.dp))

            // Address
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.LocationOn, null,
                    tint     = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp).padding(top = 2.dp))
                Spacer(Modifier.width(4.dp))
                Text(hospital.address, fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
            }

            Spacer(Modifier.height(4.dp))

            // Contact + distance badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Phone, null,
                    tint     = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(hospital.contact, fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                hospital.routeMap?.let { rm ->
                    Spacer(Modifier.width(10.dp))
                    Text("• ${rm.distance}",
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Service chips
            Row(
                modifier              = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                hospital.services.forEach { svc ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(svc,
                            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize   = 10.sp,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick  = onRoute,
                    shape    = FieldShape,
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Icon(Icons.Filled.Map, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Route map", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimary)
                }
                OutlinedButton(
                    onClick  = onCall,
                    shape    = FieldShape,
                    border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Icon(Icons.Filled.Phone, null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Call", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// ── Route detail sheet (from teammate's branch, re-themed) ───────────────────

@Composable
private fun HospitalRouteDetailContent(
    hospital:    Hospital,
    onClose:     () -> Unit,
    onOpenMaps:  () -> Unit,
    onCall:      () -> Unit
) {
    val routeMap = hospital.routeMap
    val primary  = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Navigation, null, tint = primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(hospital.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = onSurface)
                Text("Route from STI College Global City", fontSize = 12.sp, color = onSurfaceVariant)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, "Close", tint = onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(14.dp))

        if (routeMap != null) {
            // ── Canvas route map visualization ────────────────────────────────
            Card(
                shape    = RoundedCornerShape(14.dp),
                colors   = CardDefaults.cardColors(containerColor = primary.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("ROUTE MAP", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        color = primary, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    RouteMapCanvas(primary = primary, inkMain = onSurface)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier              = Modifier.fillMaxWidth()
                    ) {
                        Text("🎓 STI Global City", fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, color = primary)
                        Text("🏥 ${hospital.name.take(22)}…", fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, color = onSurface)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Summary chips ─────────────────────────────────────────────────
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier              = Modifier.fillMaxWidth()
            ) {
                RouteChip("Distance",  routeMap.distance,      Modifier.weight(1f))
                RouteChip("Est. Time", routeMap.estimatedTime, Modifier.weight(1.5f))
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                color    = primary.copy(alpha = 0.1f),
                shape    = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier          = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Directions, null, tint = primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Primary Route: ${routeMap.primaryRouteName}",
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primary)
                }
            }

            Spacer(Modifier.height(18.dp))

            // ── Step-by-step directions ───────────────────────────────────────
            Text("Step-by-step directions", fontSize = 14.sp,
                fontWeight = FontWeight.Bold, color = onSurface)
            Spacer(Modifier.height(10.dp))

            routeMap.steps.forEachIndexed { index, step ->
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(primary)
                    ) {
                        Text("${index + 1}", color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(step.instruction, fontSize = 13.sp, color = onSurface, lineHeight = 18.sp)
                        Text(step.distanceText, fontSize = 11.sp,
                            color = primary, fontWeight = FontWeight.Medium)
                    }
                }
                if (index < routeMap.steps.lastIndex) {
                    HorizontalDivider(
                        color    = onSurfaceVariant.copy(alpha = 0.2f),
                        modifier = Modifier.padding(start = 36.dp, top = 2.dp, bottom = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // ── Action buttons ────────────────────────────────────────────────────
        Button(
            onClick  = onOpenMaps,
            colors   = ButtonDefaults.buttonColors(containerColor = primary),
            shape    = FieldShape,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Filled.Map, null,
                tint     = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open in Google Maps", fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary)
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick  = onCall,
            shape    = FieldShape,
            border   = androidx.compose.foundation.BorderStroke(1.dp, primary),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Filled.Call, null, tint = primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Call ${hospital.contact}", color = primary, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ── Route map canvas (from teammate's branch) ─────────────────────────────────

@Composable
private fun RouteMapCanvas(primary: Color, inkMain: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        val w = size.width
        val h = size.height

        // Background grid lines (simulating map streets)
        val gridColor = primary.copy(alpha = 0.12f)
        for (i in 1..4) {
            drawLine(gridColor, Offset(0f, h * i / 5), Offset(w, h * i / 5), strokeWidth = 1.5f)
            drawLine(gridColor, Offset(w * i / 5, 0f), Offset(w * i / 5, h), strokeWidth = 1.5f)
        }

        // Curved route path
        val path = Path().apply {
            moveTo(30f, h * 0.7f)
            cubicTo(
                w * 0.3f, h * 0.2f,
                w * 0.6f, h * 0.9f,
                w - 30f, h * 0.3f
            )
        }

        // Outer glow
        drawPath(path, color = primary.copy(alpha = 0.25f), style = Stroke(width = 10f))

        // Dashed route line
        drawPath(
            path  = path,
            color = primary,
            style = Stroke(
                width      = 5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
            )
        )

        // Origin node — STI Global City
        val start = Offset(30f, h * 0.7f)
        drawCircle(color = primary, radius = 12f, center = start)
        drawCircle(color = Color.White, radius = 6f, center = start)

        // Destination node — Hospital
        val end = Offset(w - 30f, h * 0.3f)
        drawCircle(color = inkMain,    radius = 14f, center = end)
        drawCircle(color = Color.Red,  radius = 8f,  center = end)
        drawCircle(color = Color.White, radius = 3f, center = end)
    }
}

// ── Route summary chip ────────────────────────────────────────────────────────

@Composable
private fun RouteChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color          = MaterialTheme.colorScheme.surface,
        shape          = RoundedCornerShape(10.dp),
        tonalElevation = 2.dp,
        modifier       = modifier
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
