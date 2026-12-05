package com.example.loginapp.ui.sos

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.loginapp.data.SessionManager
import com.example.loginapp.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private val SosRed = Color(0xFFE53935)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SosTutorialDialog(
    session:   SessionManager,
    lang:      AppLanguage,
    onDismiss: () -> Unit,
    onActivated: () -> Unit
) {
    val context    = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope      = rememberCoroutineScope()

    // Slide-4 editable fields pre-filled from session
    var ecName    by remember { mutableStateOf(session.getEcName()) }
    var ecPhone   by remember { mutableStateOf(session.getEcPhone()) }
    var bloodType by remember { mutableStateOf(session.getBloodType().ifBlank { "Unknown" }) }

    Dialog(
        onDismissRequest = onDismiss,
        properties       = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            color    = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // ── Skip button ───────────────────────────────────────────────
                Row(
                    modifier          = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(SosS.slideSkip(lang),
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // ── Pager ─────────────────────────────────────────────────────
                HorizontalPager(
                    state    = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    SlidePage(
                        page      = page,
                        lang      = lang,
                        ecName    = ecName,    onEcNameChange    = { ecName = it },
                        ecPhone   = ecPhone,   onEcPhoneChange   = { ecPhone = it },
                        bloodType = bloodType, onBloodTypeChange = { bloodType = it }
                    )
                }

                // ── Page dots ─────────────────────────────────────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (idx == pagerState.currentPage) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == pagerState.currentPage) SosRed
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                // ── Navigation buttons ────────────────────────────────────────
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick  = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                            shape    = FieldShape,
                            modifier = Modifier.weight(1f)
                        ) { Text(SosS.slideBack(lang)) }
                    }

                    if (pagerState.currentPage < 3) {
                        Button(
                            onClick  = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                            shape    = FieldShape,
                            colors   = ButtonDefaults.buttonColors(containerColor = SosRed),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(SosS.slideNext(lang), color = Color.White, fontWeight = FontWeight.SemiBold) }
                    } else {
                        Button(
                            onClick = {
                                // Save profile
                                session.saveSosProfile(ecName, ecPhone, bloodType)
                                session.setSosSetUp(true)
                                // Mirror to Firestore if logged in
                                val uid = session.getUserId()
                                if (!uid.isNullOrBlank()) {
                                    FirebaseFirestore.getInstance()
                                        .collection("users").document(uid)
                                        .update(mapOf(
                                            "emergency_contact_name"  to ecName,
                                            "emergency_contact_phone" to ecPhone,
                                            "blood_type"              to bloodType
                                        ))
                                }
                                onActivated()
                            },
                            shape    = FieldShape,
                            colors   = ButtonDefaults.buttonColors(containerColor = SosRed),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Shield, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(SosS.slideActivate(lang), color = Color.White,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlidePage(
    page:              Int,
    lang:              AppLanguage,
    ecName:            String, onEcNameChange:    (String) -> Unit,
    ecPhone:           String, onEcPhoneChange:   (String) -> Unit,
    bloodType:         String, onBloodTypeChange: (String) -> Unit
) {
    val context = LocalContext.current
    val resName = "sos_slide_${page + 1}"
    val resId   = context.resources.getIdentifier(resName, "drawable", context.packageName)

    val (title, body) = when (page) {
        0 -> SosS.slide1Title(lang) to SosS.slide1Body(lang)
        1 -> SosS.slide2Title(lang) to SosS.slide2Body(lang)
        2 -> SosS.slide3Title(lang) to SosS.slide3Body(lang)
        else -> SosS.slide4Title(lang) to SosS.slide4Body(lang)
    }

    Column(
        modifier            = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Illustration card ─────────────────────────────────────────────────
        Box(
            modifier         = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (resId != 0) {
                androidx.compose.foundation.Image(
                    painter            = painterResource(id = resId),
                    contentDescription = "SOS tutorial slide ${page + 1}",
                    contentScale       = ContentScale.Fit,
                    modifier           = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.AddPhotoAlternate, null,
                        tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(6.dp))
                    Text("Add image: $resName.png", fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Slide number badge ────────────────────────────────────────────────
        Surface(color = SosRed.copy(alpha = 0.12f), shape = RoundedCornerShape(20.dp)) {
            Text("${page + 1} / 4",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SosRed)
        }

        Spacer(Modifier.height(10.dp))

        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(body, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, lineHeight = 20.sp)

        // ── Slide 4: editable quick-fields ────────────────────────────────────
        if (page == 3) {
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value         = ecName,
                onValueChange = onEcNameChange,
                label         = { Text(SosS.ecName(lang)) },
                leadingIcon   = { Icon(Icons.Filled.Person, null) },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value           = ecPhone,
                onValueChange   = onEcPhoneChange,
                label           = { Text(SosS.ecPhone(lang)) },
                leadingIcon     = { Icon(Icons.Filled.Phone, null) },
                singleLine      = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier        = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            // Blood type dropdown
            val bloodOptions = listOf("Unknown","A+","A-","B+","B-","AB+","AB-","O+","O-")
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded         = expanded,
                onExpandedChange = { expanded = it },
                modifier         = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value         = bloodType,
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text(SosS.bloodType(lang)) },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier      = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    bloodOptions.forEach { opt ->
                        DropdownMenuItem(
                            text    = { Text(opt) },
                            onClick = { onBloodTypeChange(opt); expanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
