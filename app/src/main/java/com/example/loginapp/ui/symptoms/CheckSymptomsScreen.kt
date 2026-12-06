package com.example.loginapp.ui.symptoms

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.ui.home.DisclaimerRow
import com.example.loginapp.ui.theme.*

data class BeFastCheck(
    val id: String,
    val letterEn: String,
    val labelEn: String,
    val questionEn: String,
    val letterTl: String,
    val labelTl: String,
    val questionTl: String
)

private val beFastChecks = listOf(
    BeFastCheck(
        id = "balance",
        letterEn = "B",
        labelEn = "Balance",
        questionEn = "Sudden loss of balance, severe dizziness, or loss of coordination?",
        letterTl = "B",
        labelTl = "Balanse",
        questionTl = "Biglaan nawala ang balanse, matinding pagkahilo, o kawalan ng koordinasyon?"
    ),
    BeFastCheck(
        id = "eyes",
        letterEn = "E",
        labelEn = "Eyes",
        questionEn = "Sudden blurred, double, or lost vision in one or both eyes?",
        letterTl = "E",
        labelTl = "Mata",
        questionTl = "Biglaan malabo, dobleng paningin, o nawalan ng paningin sa isa o dalawang mata?"
    ),
    BeFastCheck(
        id = "face",
        letterEn = "F",
        labelEn = "Face Drooping",
        questionEn = "Does one side of the face droop or feel numb when smiling?",
        letterTl = "F",
        labelTl = "Mukha",
        questionTl = "Lumalaylay ba ang isang bahagi ng mukha o manhid kapag ngumingiti?"
    ),
    BeFastCheck(
        id = "arm",
        letterEn = "A",
        labelEn = "Arm Weakness",
        questionEn = "Is one arm weak or numb, or does it drift downward when raised?",
        letterTl = "A",
        labelTl = "Braso",
        questionTl = "Mahina o manhid ba ang isang braso, o bumababa kapag itinaas?"
    ),
    BeFastCheck(
        id = "speech",
        letterEn = "S",
        labelEn = "Speech Difficulty",
        questionEn = "Is speech slurred, garbled, or hard to repeat accurately?",
        letterTl = "S",
        labelTl = "Pananalita",
        questionTl = "Bulol, gulo, o mahirap ulitin nang tama ang pananalita?"
    ),
    BeFastCheck(
        id = "time",
        letterEn = "T",
        labelEn = "Time to Act",
        questionEn = "Note the exact time symptoms started",
        letterTl = "T",
        labelTl = "Oras",
        questionTl = "Tandaan ang eksaktong oras na nagsimula ang mga sintomas"
    )
)

@Composable
fun CheckSymptomsScreen(
    onBack:         () -> Unit,
    onModuleResult: (moduleId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val lang = remember { AppLanguage.ENGLISH } // TODO: get from AppPreferences if needed
    
    var responses by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var timeNoted by remember { mutableStateOf("") }
    
    val hasAnyYes = responses.values.any { it }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 8.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, 
                    tint = MaterialTheme.colorScheme.onPrimary)
            }
            Text(
                if (lang == AppLanguage.TAGALOG) "Suriin kung may Stroke" else "Check for Stroke",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // BE-FAST Protocol Header
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        if (lang == AppLanguage.TAGALOG) "Protokol ng BE-FAST" else "BE-FAST Protocol",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (lang == AppLanguage.TAGALOG) 
                            "Sagutan ang mga sumusunod na tanong upang suriin kung may palatandaan ng stroke."
                        else
                            "Answer the following questions to check for signs of stroke.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // BE-FAST Checklist
            beFastChecks.forEach { check ->
                BeFastCheckCard(
                    check = check,
                    lang = lang,
                    response = responses[check.id],
                    onResponseChanged = { newResponse ->
                        responses = responses + (check.id to newResponse)
                    },
                    timeValue = if (check.id == "time") timeNoted else null,
                    onTimeChanged = if (check.id == "time") { 
                        { timeNoted = it }
                    } else null
                )
                Spacer(Modifier.height(12.dp))
            }

            // Result Card
            if (responses.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                
                if (hasAnyYes) {
                    // URGENT: Possible Stroke Detected
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFD32F2F)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (lang == AppLanguage.TAGALOG)
                                    "POSIBLENG MAY STROKE — KUMILOS AGAD"
                                else
                                    "POSSIBLE STROKE DETECTED — ACT FAST",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (lang == AppLanguage.TAGALOG)
                                    "?? HUWAG magbigay ng pagkain, inumin, o gamot\n? Tandaan ang oras na nagsimula ang mga sintomas\n?? Tumawag ng emergency NGAYON"
                                else
                                    "?? DO NOT give food, drink, or medication\n? Note the time symptoms began\n?? Call emergency services NOW",
                                fontSize = 14.sp,
                                color = Color.White,
                                lineHeight = 20.sp
                            )
                            
                            Spacer(Modifier.height(16.dp))
                            
                            // Emergency Action Buttons
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:911")
                                    }
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFFD32F2F)
                                ),
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Phone, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (lang == AppLanguage.TAGALOG) "Tumawag sa 911" else "Call 911",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            
                            Spacer(Modifier.height(8.dp))
                            
                            OutlinedButton(
                                onClick = { /* TODO: Trigger SOS Siren */ },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                ),
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Campaign, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (lang == AppLanguage.TAGALOG) "I-trigger ang SOS Siren" else "Trigger SOS Siren",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            
                            Spacer(Modifier.height(16.dp))
                            
                            Text(
                                if (lang == AppLanguage.TAGALOG)
                                    "Stroke-Capable na Ospital sa Malapit:"
                                else
                                    "Nearest Stroke-Capable Hospitals:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            
                            listOf(
                                "St. Luke's Medical Center - BGC",
                                "Makati Medical Center",
                                "Rizal Medical Center - Pasig"
                            ).forEach { hospital ->
                                Text(
                                    "• $hospital",
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                } else {
                    // All No: No immediate stroke signs
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (lang == AppLanguage.TAGALOG)
                                    "Walang Direktang Palatandaan ng Stroke"
                                else
                                    "No Immediate Stroke Signs Detected",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (lang == AppLanguage.TAGALOG)
                                    "Patuloy na bantayan ang kondisyon. Kung may lumitaw na sintomas, kumunsulta agad sa doktor."
                                else
                                    "Continue monitoring. If any symptoms develop, seek medical attention immediately.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            DisclaimerRow(
                if (lang == AppLanguage.TAGALOG)
                    "Ang BE-FAST screening ay hindi diagnosis. Para sa anumang medikal na emergency, tumawag sa 911."
                else
                    "BE-FAST screening is not a diagnosis. For any medical emergency, call 911."
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BeFastCheckCard(
    check: BeFastCheck,
    lang: AppLanguage,
    response: Boolean?,
    onResponseChanged: (Boolean) -> Unit,
    timeValue: String?,
    onTimeChanged: ((String) -> Unit)?
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Letter badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Text(
                        if (lang == AppLanguage.TAGALOG) check.letterTl else check.letterEn,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    if (lang == AppLanguage.TAGALOG) check.labelTl else check.labelEn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Spacer(Modifier.height(12.dp))
            
            Text(
                if (lang == AppLanguage.TAGALOG) check.questionTl else check.questionEn,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )
            
            Spacer(Modifier.height(12.dp))
            
            if (check.id == "time") {
                // Time input field
                OutlinedTextField(
                    value = timeValue ?: "",
                    onValueChange = { onTimeChanged?.invoke(it) },
                    placeholder = {
                        Text(
                            if (lang == AppLanguage.TAGALOG) "Halimbawa: 2:30 PM" else "Example: 2:30 PM",
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            } else {
                // Yes/No buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onResponseChanged(true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (response == true) Color(0xFFD32F2F) 
                                           else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (response == true) Color.White
                                         else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text(
                            if (lang == AppLanguage.TAGALOG) "Oo" else "Yes",
                            fontWeight = if (response == true) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    
                    Button(
                        onClick = { onResponseChanged(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (response == false) MaterialTheme.colorScheme.primary
                                           else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (response == false) MaterialTheme.colorScheme.onPrimary
                                         else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text(
                            if (lang == AppLanguage.TAGALOG) "Hindi" else "No",
                            fontWeight = if (response == false) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
