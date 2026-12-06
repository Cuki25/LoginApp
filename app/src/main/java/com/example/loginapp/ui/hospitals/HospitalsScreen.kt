package com.example.loginapp.ui.hospitals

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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.home.DisclaimerRow
import com.example.loginapp.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

// -- Geographic waypoint for route mapping -------------------------------------

data class GeoWaypoint(
    val lat: Double,
    val lon: Double,
    val label: String = ""
)

data class RouteStep(
    val instruction:  String,
    val distanceText: String
)

data class Landmark(
    val name: String,
    val emoji: String = "??"
)

data class HospitalRouteMap(
    val distance:          String,
    val estimatedTime:     String,
    val primaryRouteName:  String,
    val latitude:          Double,
    val longitude:         Double,
    val waypoints:         List<GeoWaypoint>,
    val steps:             List<RouteStep>,
    val landmarks:         List<Landmark>,
    val directionUrl:      String
)

data class Hospital(
    val name:     String,
    val city:     String,
    val address:  String,
    val contact:  String,
    val hours:    String,
    val services: List<String>,
    val mapsUrl:  String,
    val routeMap: HospitalRouteMap? = null
)

// -- STI College Global City origin point --------------------------------------
private val STI_ORIGIN = GeoWaypoint(14.55235, 121.0560769, "STI College BGC")

// -- Accurate hospital directory with GPS waypoints & landmarks ----------------

private val hospitals = listOf(
    Hospital(
        name     = "St. Luke's Medical Center — Global City",
        city     = "Taguig City",
        address  = "5th Ave corner 32nd Street, Bonifacio Global City, Taguig",
        contact  = "(02) 8789 7700",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Trauma care", "Intensive care", "Laboratory"),
        mapsUrl  = "https://maps.app.goo.gl/T9JuaXzySAs9xCZd6",
        routeMap = HospitalRouteMap(
            distance         = "1.1 km",
            estimatedTime    = "4–6 mins drive (~13 mins walk)",
            primaryRouteName = "via University Pkwy & 32nd Street",
            latitude         = 14.5550704,
            longitude        = 121.0482642,
            waypoints = listOf(
                GeoWaypoint(14.55235, 121.0560769, "STI"),
                GeoWaypoint(14.5536, 121.0545, "Univ Pkwy"),
                GeoWaypoint(14.5543, 121.0520, "32nd & 9th"),
                GeoWaypoint(14.5548, 121.0495, "32nd & 7th"),
                GeoWaypoint(14.5550704, 121.0482642, "St Luke's")
            ),
            landmarks = listOf(
                Landmark("STI Academic Center BGC", "??"),
                Landmark("Track 30th / Bonifacio High Street North", "??"),
                Landmark("Burgos Circle / Rizal Drive", "?"),
                Landmark("St. Luke's BGC Main Entrance", "??")
            ),
            steps = listOf(
                RouteStep("Head northwest on University Parkway", "250 m"),
                RouteStep("Turn right onto 32nd Street", "400 m"),
                RouteStep("Cross 9th Ave and 7th Ave, continue on 32nd St", "350 m"),
                RouteStep("Arrive at 5th Avenue corner 32nd St — St. Luke's on right", "Arrival")
            ),
            directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/St.+Luke's+Medical+Center+-+BGC,+5th+Ave,+Taguig,+1634+Metro+Manila/@14.5539764,121.0496675,17z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8f6d97d4a9b:0x185dbfb0e8c281cd!2m2!1d121.0482642!2d14.5550704?entry=ttu"
        )
    ),
    Hospital(
        name     = "Medical Center of Taguig City, Inc.",
        city     = "Taguig City",
        address  = "Pedro Cayetano Boulevard, Ususan, Taguig",
        contact  = "(02) 8888 6284",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Laboratory", "Pharmacy"),
        mapsUrl  = "https://maps.app.goo.gl/LhbxPF34JDoVrq8d9",
        routeMap = HospitalRouteMap(
            distance         = "3.4 km",
            estimatedTime    = "10–14 mins drive",
            primaryRouteName = "via C-5 Road Southbound",
            latitude         = 14.5308767,
            longitude        = 121.0653207,
            waypoints = listOf(
                GeoWaypoint(14.55235, 121.0560769, "STI"),
                GeoWaypoint(14.5485, 121.0575, "C-5 Entry"),
                GeoWaypoint(14.5420, 121.0610, "C-5 South"),
                GeoWaypoint(14.5350, 121.0640, "Levi Mariano"),
                GeoWaypoint(14.5308767, 121.0653207, "MCT")
            ),
            landmarks = listOf(
                Landmark("Market! Market! / SM Aura C-5 Flyover", "??"),
                Landmark("Diego Silang / BCDA", "???"),
                Landmark("Ususan Bridge", "??"),
                Landmark("Taguig City Hall / Vista Mall Taguig", "???")
            ),
            steps = listOf(
                RouteStep("Exit University Parkway onto C-5 Road (Carlos P. Garcia Ave) Southbound", "1.2 km"),
                RouteStep("Take exit onto Levi B. Mariano Ave / Pedro Cayetano Boulevard", "1.5 km"),
                RouteStep("Continue on Pedro Cayetano Blvd toward Ususan", "700 m"),
                RouteStep("Arrive at Medical Center of Taguig City, Inc.", "Arrival")
            ),
            directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Medical+Center+of+Taguig+City,+Inc.,+Pedro+Cayetano+Boulevard,+Taguig,+1630+Metro+Manila/@14.5397575,121.0527442,15.5z/data=!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8bbbca9cbf7:0xf5b24ae818c532d8!2m2!1d121.0653207!2d14.5308767?entry=ttu"
        )
    ),
    Hospital(
        name     = "Makati Life Medical Center",
        city     = "Makati City",
        address  = "Metropolitan Avenue corner Malugay St, Makati",
        contact  = "(02) 8888 2020",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Imaging", "Pharmacy"),
        mapsUrl  = "https://maps.app.goo.gl/s3fUa3TZk4tE84Mw7",
        routeMap = HospitalRouteMap(
            distance         = "5.2 km",
            estimatedTime    = "15–22 mins drive",
            primaryRouteName = "via Kalayaan Ave & Sen. Gil Puyat Ave",
            latitude         = 14.5634889,
            longitude        = 121.0174936,
            waypoints = listOf(
                GeoWaypoint(14.55235, 121.0560769, "STI"),
                GeoWaypoint(14.5545, 121.0480, "Kalayaan"),
                GeoWaypoint(14.5560, 121.0380, "EDSA Flyover"),
                GeoWaypoint(14.5600, 121.0280, "Buendia"),
                GeoWaypoint(14.5620, 121.0200, "Ayala Ave"),
                GeoWaypoint(14.5634889, 121.0174936, "Makati Life")
            ),
            landmarks = listOf(
                Landmark("Uptown Bonifacio", "???"),
                Landmark("Kalayaan Flyover / EDSA", "???"),
                Landmark("Buendia MRT / RCBC Plaza", "??"),
                Landmark("Makati Central Post Office", "??")
            ),
            steps = listOf(
                RouteStep("Head west on University Parkway, continue onto Kalayaan Avenue", "1.8 km"),
                RouteStep("Cross Kalayaan Flyover over EDSA onto Sen. Gil Puyat Ave (Buendia)", "1.5 km"),
                RouteStep("Turn right onto Ayala Ave / Malugay St", "1.2 km"),
                RouteStep("Turn left onto Metropolitan Avenue corner Malugay St", "700 m"),
                RouteStep("Arrive at Makati Life Medical Center", "Arrival")
            ),
            directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Makati+Life+Medical+Center,+Metropolitan+Avenue+and,+Malugay,+Makati+City,+1209+Metro+Manila/@14.5541981,121.0312569,15z/data=!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c9a72735b741:0x5f8de0844b334e94!2m2!1d121.0174936!2d14.5634889?entry=ttu"
        )
    ),
    Hospital(
        name     = "Allied Care Experts (ACE) Medical Center — Pateros",
        city     = "Pateros",
        address  = "884 P. Herrera Street, Brgy. Aguho, Pateros",
        contact  = "(02) 8706 9395",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Laboratory"),
        mapsUrl  = "https://maps.app.goo.gl/MtaVP7swfeZKRNLx5",
        routeMap = HospitalRouteMap(
            distance         = "2.1 km",
            estimatedTime    = "7–10 mins drive",
            primaryRouteName = "via J.P. Rizal Extension",
            latitude         = 14.5440787,
            longitude        = 121.0652003,
            waypoints = listOf(
                GeoWaypoint(14.55235, 121.0560769, "STI"),
                GeoWaypoint(14.5495, 121.0590, "C-5 Cross"),
                GeoWaypoint(14.5470, 121.0620, "J.P. Rizal"),
                GeoWaypoint(14.5450, 121.0640, "M. Almeda"),
                GeoWaypoint(14.5440787, 121.0652003, "ACE Pateros")
            ),
            landmarks = listOf(
                Landmark("C-5 / East Rembo Overpass", "???"),
                Landmark("Comembo Elementary School", "??"),
                Landmark("Pateros Boundary Arch", "???"),
                Landmark("San Roque Parish Pateros", "?")
            ),
            steps = listOf(
                RouteStep("Head east from University Parkway across C-5 Road onto J.P. Rizal Extension", "900 m"),
                RouteStep("Continue onto M. Almeda Street (East Rembo / Comembo)", "700 m"),
                RouteStep("Turn onto P. Herrera Street, Pateros", "500 m"),
                RouteStep("Arrive at ACE Medical Center — Pateros", "Arrival")
            ),
            directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Allied+Care+Experts+(ACE)+Medical+Center+-+Pateros,+884+P.+Herrera,+St,+Pateros,+Metro+Manila/@14.5492874,121.0567957,16z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8911d56dea9:0x73d9b095c0210c40!2m2!1d121.0652003!2d14.5440787?entry=ttu"
        )
    ),
    Hospital(
        name     = "Ospital ng Makati",
        city     = "Makati City",
        address  = "Sampaguita St corner Apitong St, Pembo, Makati",
        contact  = "(02) 8882 6316",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Maternity", "Pharmacy"),
        mapsUrl  = "https://maps.app.goo.gl/WXVoojgWi3ZgZgRF8",
        routeMap = HospitalRouteMap(
            distance         = "1.5 km",
            estimatedTime    = "5–8 mins drive",
            primaryRouteName = "via C-5 Service Road",
            latitude         = 14.5465072,
            longitude        = 121.0617567,
            waypoints = listOf(
                GeoWaypoint(14.55235, 121.0560769, "STI"),
                GeoWaypoint(14.5500, 121.0585, "Univ Pkwy E"),
                GeoWaypoint(14.5480, 121.0605, "C-5 Service"),
                GeoWaypoint(14.5465072, 121.0617567, "Ospital Makati")
            ),
            landmarks = listOf(
                Landmark("C-5 Staff House / Pembo Footbridge", "??"),
                Landmark("Pembo Barangay Hall", "???"),
                Landmark("Sampaguita St Medical Complex", "??")
            ),
            steps = listOf(
                RouteStep("Head east on University Parkway", "600 m"),
                RouteStep("Turn right onto C-5 Service Road / J.P. Rizal Extension", "500 m"),
                RouteStep("Turn onto Sampaguita Street (Pembo / Rizal border, Taguig)", "400 m"),
                RouteStep("Arrive at Ospital ng Makati", "Arrival")
            ),
            directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Ospital+ng+Makati,+Sampaguita+St,+Taguig,+1218+Metro+Manila/@14.546835,121.0527991,16z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8948318d7fd:0x9eccc6180e550315!2m2!1d121.0617567!2d14.5465072?entry=ttu"
        )
    ),
    Hospital(
        name     = "Rizal Medical Center",
        city     = "Pasig City",
        address  = "Pasig Blvd, Pasig City",
        contact  = "(02) 8865 8400",
        hours    = "Open 24/7",
        services = listOf("Emergency room", "Trauma care", "Outpatient care", "Laboratory"),
        mapsUrl  = "https://maps.app.goo.gl/vtZteTpuCHY2efeAA",
        routeMap = HospitalRouteMap(
            distance         = "3.2 km",
            estimatedTime    = "10–15 mins drive",
            primaryRouteName = "via C-5 Road Northbound",
            latitude         = 14.5632873,
            longitude        = 121.0660398,
            waypoints = listOf(
                GeoWaypoint(14.55235, 121.0560769, "STI"),
                GeoWaypoint(14.5560, 121.0580, "C-5 North Entry"),
                GeoWaypoint(14.5600, 121.0620, "C-5 / Kalayaan"),
                GeoWaypoint(14.5625, 121.0650, "Bagong Ilog Bridge"),
                GeoWaypoint(14.5632873, 121.0660398, "Rizal Med")
            ),
            landmarks = listOf(
                Landmark("PhilPlans / Kalayaan C-5 Intersection", "??"),
                Landmark("Bagong Ilog Flyover / Pasig River", "??"),
                Landmark("Bagong Ilog Elementary School", "??"),
                Landmark("Rizal Medical Center Main Gate", "??")
            ),
            steps = listOf(
                RouteStep("Head north on University Parkway, merge onto C-5 Road Northbound", "1.5 km"),
                RouteStep("Cross Bagong Ilog Bridge over the Pasig River", "1.0 km"),
                RouteStep("Exit onto Pasig Boulevard", "500 m"),
                RouteStep("Arrive at Rizal Medical Center on Pasig Blvd", "Arrival")
            ),
            directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Rizal+Medical+Center,+Pasig+Blvd,+Pasig,+1600+Metro+Manila/@14.55969,121.0506866,15z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c864ef31dd67:0x4a6a4e6897fd2ebf!2m2!1d121.0660398!2d14.5632873?entry=ttu"
        )
    ),
)

private val cities = listOf("All", "Taguig City", "Makati City", "Pateros", "Pasig City")

val allHospitals: List<Hospital> = hospitals

// -- Screen --------------------------------------------------------------------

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
        // -- Header ------------------------------------------------------------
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
                "Tap any hospital card to view the accurate route from STI Global City with landmarks.",
                fontSize = 12.sp,
                color    = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }

        // -- Search bar --------------------------------------------------------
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

        // -- City filter chips -------------------------------------------------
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
                    onRoute  = { selectedHospital = h },
                    onCall   = { dial(h.contact) }
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                DisclaimerRow("Six curated facilities near STI Global City. Tap a card for accurate route details with landmarks. Always call 911 for life-threatening emergencies.")
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // -- Route detail bottom sheet ---------------------------------------------
    selectedHospital?.let { h ->
        ModalBottomSheet(
            onDismissRequest = { selectedHospital = null },
            containerColor   = MaterialTheme.colorScheme.surface,
            dragHandle       = { BottomSheetDefaults.DragHandle() }
        ) {
            HospitalRouteDetailContent(
                hospital  = h,
                onClose   = { selectedHospital = null },
                onOpenMaps = { h.routeMap?.directionUrl?.let { openMaps(it) } ?: openMaps(h.mapsUrl) },
                onCall    = { dial(h.contact) }
            )
        }
    }
}

@Composable
private fun HospitalCard(hospital: Hospital, onRoute: () -> Unit, onCall: () -> Unit) {
    Card(
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape    = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onRoute)
    ) {
        Column(Modifier.padding(16.dp)) {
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

            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.LocationOn, null,
                    tint     = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp).padding(top = 2.dp))
                Spacer(Modifier.width(4.dp))
                Text(hospital.address, fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
            }

            Spacer(Modifier.height(4.dp))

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
            Card(
                shape    = RoundedCornerShape(14.dp),
                colors   = CardDefaults.cardColors(containerColor = primary.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("ACCURATE ROUTE MAP", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        color = primary, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    GeographicRouteCanvas(waypoints = routeMap.waypoints, primary = primary, onSurface = onSurface)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier              = Modifier.fillMaxWidth()
                    ) {
                        Text("?? STI Global City", fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, color = primary)
                        Text("?? ${hospital.name.take(25)}…", fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, color = onSurface)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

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

            Text("Turn-by-Turn Route & Landmarks", fontSize = 14.sp,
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

            Spacer(Modifier.height(16.dp))

            Text("Landmarks Along Route", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = onSurface)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                routeMap.landmarks.forEach { landmark ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(landmark.emoji, fontSize = 14.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(landmark.name, fontSize = 12.sp, color = onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }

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
            Text("Open Route in Google Maps", fontWeight = FontWeight.Bold,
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

// -- Geographic route canvas with accurate waypoint plotting -------------------

@Composable
private fun GeographicRouteCanvas(waypoints: List<GeoWaypoint>, primary: Color, onSurface: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        val w = size.width
        val h = size.height

        if (waypoints.size < 2) return@Canvas

        // Calculate geographic bounds
        val minLat = waypoints.minOf { it.lat }
        val maxLat = waypoints.maxOf { it.lat }
        val minLon = waypoints.minOf { it.lon }
        val maxLon = waypoints.maxOf { it.lon }

        val latRange = maxLat - minLat
        val lonRange = maxLon - minLon

        // Add padding (15% margin)
        val padding = 0.15f
        val effectiveW = w * (1 - 2 * padding)
        val effectiveH = h * (1 - 2 * padding)

        // Convert GPS to canvas coordinates
        fun gpsToCanvas(lat: Double, lon: Double): Offset {
            val x = ((lon - minLon) / lonRange * effectiveW + w * padding).toFloat()
            val y = (h - ((lat - minLat) / latRange * effectiveH + h * padding)).toFloat()
            return Offset(x, y)
        }

        // Background grid (representing street grid)
        val gridColor = primary.copy(alpha = 0.08f)
        for (i in 1..6) {
            drawLine(gridColor, Offset(0f, h * i / 7), Offset(w, h * i / 7), strokeWidth = 1.5f)
            drawLine(gridColor, Offset(w * i / 7, 0f), Offset(w * i / 7, h), strokeWidth = 1.5f)
        }

        // Convert waypoints to canvas coordinates
        val canvasPoints = waypoints.map { gpsToCanvas(it.lat, it.lon) }

        // Draw route path
        val path = Path()
        path.moveTo(canvasPoints[0].x, canvasPoints[0].y)
        for (i in 1 until canvasPoints.size) {
            path.lineTo(canvasPoints[i].x, canvasPoints[i].y)
        }

        // Outer glow
        drawPath(path, color = primary.copy(alpha = 0.25f), style = Stroke(width = 12f))

        // Main route line (dashed)
        drawPath(
            path  = path,
            color = primary,
            style = Stroke(
                width      = 6f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 12f), 0f)
            )
        )

        // Draw waypoint markers
        canvasPoints.forEachIndexed { index, point ->
            when (index) {
                0 -> {
                    // Origin (STI) - Green marker
                    drawCircle(color = Color(0xFF1E7D4F), radius = 14f, center = point)
                    drawCircle(color = Color.White, radius = 7f, center = point)
                }
                canvasPoints.lastIndex -> {
                    // Destination (Hospital) - Red hospital marker
                    drawCircle(color = Color.Red, radius = 15f, center = point)
                    drawCircle(color = Color.White, radius = 8f, center = point)
                    drawCircle(color = Color.Red, radius = 3f, center = point)
                }
                else -> {
                    // Intermediate waypoint - small dot
                    drawCircle(color = primary, radius = 6f, center = point)
                    drawCircle(color = Color.White, radius = 2.5f, center = point)
                }
            }
        }
    }
}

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