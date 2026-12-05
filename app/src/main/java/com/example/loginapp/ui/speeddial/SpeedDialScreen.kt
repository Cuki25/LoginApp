package com.example.loginapp.ui.speeddial

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SessionManager
import com.example.loginapp.ui.sos.SosAlertOverlay
import com.example.loginapp.ui.sos.SosCountdownOverlay
import com.example.loginapp.ui.sos.SosSirenManager
import com.example.loginapp.ui.sos.SosTutorialDialog
import com.example.loginapp.ui.theme.*

data class DialEntry(val label: String, val number: String)

private val emergencyServices = listOf(
    DialEntry("911 — National Emergency", "911"),
    DialEntry("Red Cross PH", "143"),
    DialEntry("NDRRMC Emergency", "911")
)

private val campusLines = listOf(
    DialEntry("STI Campus Clinic",    "(02)8632-5423"),
    DialEntry("STI Security Office",  "(02)8632-5000"),
    DialEntry("STI Main Reception",   "(02)8632-5100")
)

private val SosRed = Color(0xFFE53935)

@Composable
fun SpeedDialScreen() {
    val context  = LocalContext.current
    val session  = remember { SessionManager(context) }
    val lang     = LocalAppLanguage.current

    var sosSetUp      by remember { mutableStateOf(session.isSosSetUp()) }
    var showTutorial  by remember { mutableStateOf(false) }
    var showCountdown by remember { mutableStateOf(false) }
    var showAlert     by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "sosGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue  = 0.20f,
        targetValue   = 0.60f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label         = "glowAlpha"
    )

    if (showTutorial) {
        SosTutorialDialog(session = session, lang = lang,
            onDismiss   = { showTutorial = false },
            onActivated = { showTutorial = false; sosSetUp = true }
        )
    }
    if (showCountdown) {
        SosCountdownOverlay(lang = lang,
            onCancelled = { showCountdown = false },
            onTimerDone = { showCountdown = false; SosSirenManager.startSiren(context); showAlert = true }
        )
    }
    if (showAlert) {
        SosAlertOverlay(session = session, lang = lang,
            onStop = { SosSirenManager.stopSiren(context); showAlert = false }
        )
    }

    fun dial(number: String) {
        val clean = number.replace(Regex("[^0-9+]"), "")
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ── SOS hero card ─────────────────────────────────────────────────
            Card(
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape    = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (sosSetUp) SosS.sosButton(lang) else SosS.sosSetUp(lang),
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color      = SosRed
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(SosS.sosTagline(lang), fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { if (!sosSetUp) showTutorial = true else showCountdown = true },
                        shape   = FieldShape,
                        colors  = ButtonDefaults.buttonColors(containerColor = SosRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .drawBehind {
                                drawCircle(
                                    brush  = Brush.radialGradient(
                                        colors = listOf(SosRed.copy(alpha = glowAlpha), Color.Transparent),
                                        radius = size.width * 0.6f
                                    ),
                                    radius = size.width * 0.6f,
                                    center = center
                                )
                            }
                    ) {
                        Icon(
                            if (sosSetUp) Icons.Filled.Campaign else Icons.Filled.Shield,
                            null, tint = Color.White, modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (sosSetUp) SosS.sosButton(lang) else SosS.sosSetUp(lang),
                            color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel(S.dialEmergency(lang))
            emergencyServices.forEach { entry ->
                DialButton(entry) { dial(entry.number) }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))
            SectionLabel(S.dialCampus(lang))
            campusLines.forEach { entry ->
                DialButton(entry) { dial(entry.number) }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))
            SectionLabel(S.dialMyContacts(lang))

            Card(
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape    = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(Modifier.padding(16.dp)) {
                    Text(S.dialNoContacts(lang),
                        fontSize = 13.sp,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.5.sp)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun DialButton(entry: DialEntry, onClick: () -> Unit) {
    Button(
        onClick  = onClick,
        shape    = FieldShape,
        colors   = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor   = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        Icon(Icons.Filled.Phone, null,
            tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text("${entry.label}  ${entry.number}",
            fontWeight = FontWeight.Medium, fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onPrimary)
    }
}
