package com.example.loginapp.ui.hospitals

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.home.DisclaimerRow
import com.example.loginapp.ui.theme.*

private val cities = listOf("All", "Taguig City", "Makati City", "Pateros", "Pasig City")

val allHospitals: List<HospitalInfo> = hospitalsWithCoordinates

// -- Screen --------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalsScreen() {
    val context          = LocalContext.current
    var query            by remember { mutableStateOf("") }
    var selectedCity     by remember { mutableStateOf("All") }
    var selectedHospital by remember { mutableStateOf<HospitalInfo?>(null) }

    val results = remember(query, selectedCity) {
        hospitalsWithCoordinates.filter { h ->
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
        // -- Search bar --------------------------------------------------------
        OutlinedTextField(
            value         = query,
            onValueChange = { query = it },
            placeholder   = { Text("Search facilities...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
                DisclaimerRow("Six curated facilities near STI Global City. Tap a card for interactive route map with real GPS waypoints. Always call 911 for life-threatening emergencies.")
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
                onOpenMaps = { openMaps(h.directionUrl) },
                onCall    = { dial(h.contact) }
            )
        }
    }
}

@Composable
private fun HospitalCard(hospital: HospitalInfo, onRoute: () -> Unit, onCall: () -> Unit) {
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
                Spacer(Modifier.width(10.dp))
                Text("• ${hospital.distance}",
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.primary)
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
    hospital:    HospitalInfo,
    onClose:     () -> Unit,
    onOpenMaps:  () -> Unit,
    onCall:      () -> Unit
) {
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

        // ═══ INTERACTIVE OPENSTREETMAP WIDGET ════════════════════════════════
        Card(
            shape    = RoundedCornerShape(18.dp),
            colors   = CardDefaults.cardColors(containerColor = primary.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("INTERACTIVE ROUTE MAP", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = primary, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                
                // Replace static canvas with live OpenStreetMap
                OsmRouteMap(
                    hospital = hospital,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier              = Modifier.fillMaxWidth()
                ) {
                    Text("📍 STI Global City", fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, color = primary)
                    Text("🏥 ${hospital.name.take(25)}…", fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, color = onSurface)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier              = Modifier.fillMaxWidth()
        ) {
            RouteChip("Distance",  hospital.distance,      Modifier.weight(1f))
            RouteChip("Est. Time", hospital.estimatedTime, Modifier.weight(1.5f))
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
                Text("Primary Route: ${hospital.primaryRouteName}",
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primary)
            }
        }

        Spacer(Modifier.height(18.dp))

        Text("Turn-by-Turn Directions", fontSize = 14.sp,
            fontWeight = FontWeight.Bold, color = onSurface)
        Spacer(Modifier.height(10.dp))

        // Basic turn-by-turn instructions (can be enhanced with RouteStep data model)
        val steps = listOf(
            "Head from STI College Global City" to "Start",
            "Follow ${hospital.primaryRouteName}" to "${hospital.distance}",
            "Arrive at ${hospital.name}" to hospital.estimatedTime
        )

        steps.forEachIndexed { index, (instruction, detail) ->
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
                    Text(instruction, fontSize = 13.sp, color = onSurface, lineHeight = 18.sp)
                    Text(detail, fontSize = 11.sp,
                        color = primary, fontWeight = FontWeight.Medium)
                }
            }
            if (index < steps.lastIndex) {
                HorizontalDivider(
                    color    = onSurfaceVariant.copy(alpha = 0.2f),
                    modifier = Modifier.padding(start = 36.dp, top = 2.dp, bottom = 2.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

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
