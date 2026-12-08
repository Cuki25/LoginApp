package com.example.loginapp.ui.signup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.EmergencyContact
import com.example.loginapp.data.SignUpDraft

/** Mutable UI model for one contact block. */
private class ContactState(name: String = "", number: String = "", address: String = "") {
    var name by mutableStateOf(name)
    var number by mutableStateOf(number)
    var address by mutableStateOf(address)

    fun toModel() = EmergencyContact(name.trim(), number.trim(), address.trim())
    fun isNotEmpty() = name.isNotBlank() || number.isNotBlank() || address.isNotBlank()
}

@Composable
fun ContactInfoScreen(
    onFinish: () -> Unit,
    onSkip: () -> Unit
) {
    val mother = remember {
        ContactState(SignUpDraft.mother.name, SignUpDraft.mother.number, SignUpDraft.mother.address)
    }
    val father = remember {
        ContactState(SignUpDraft.father.name, SignUpDraft.father.number, SignUpDraft.father.address)
    }
    val extras = remember {
        mutableStateListOf<ContactState>().apply {
            SignUpDraft.extraContacts.forEach { add(ContactState(it.name, it.number, it.address)) }
        }
    }

    var termsAccepted by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    fun persist() {
        SignUpDraft.mother = mother.toModel()
        SignUpDraft.father = father.toModel()
        SignUpDraft.extraContacts = extras.filter { it.isNotEmpty() }.map { it.toModel() }
        SignUpDraft.termsAccepted = termsAccepted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Contact information", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Emergency contacts. You can skip and add these later.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(24.dp))

        ContactBlock(title = "Mother's Info", state = mother)

        Spacer(Modifier.height(16.dp))

        ContactBlock(title = "Father's Info", state = father)

        extras.forEachIndexed { index, contact ->
            Spacer(Modifier.height(16.dp))
            ContactBlock(
                title = "Emergency Contact ${index + 1}",
                state = contact,
                onRemove = { extras.removeAt(index) }
            )
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = { extras.add(ContactState()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add more emergency contact")
        }

        Spacer(Modifier.height(24.dp))

        // ── Terms & Conditions ────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        buildAnnotatedString {
                            append("I have read and agree to the ")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) {
                                append("MedKit Terms & Conditions")
                            }
                        },
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Nabasa ko at sumasang-ayon ako sa mga Tuntunin at Kundisyon ng MedKit",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = { showTermsDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Read Terms & Conditions", fontSize = 13.sp)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { persist(); onFinish() },
            enabled = termsAccepted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Finish")
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
            Text("Skip for now")
        }
        Spacer(Modifier.height(24.dp))
    }

    // ── Terms & Conditions Dialog ─────────────────────────────────────────────
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = {
                Text("MedKit Terms & Conditions", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("1. Searchable Campus Directory Consent\n")
                        }
                        append("By creating a MedKit account, you agree that your Full Name and Student Number will be indexed and searchable by authorized STI College – Global City app users during emergencies.\n\n")

                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("2. Role-Based Information Visibility\n")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append("Students & Campus Bystanders: ")
                        }
                        append("When another student or bystander searches your name or student number, they can view general emergency identification details—specifically your Full Name, Age, and Emergency Contact Name & Phone Numbers (which they can directly dial from their device to notify your guardians).\n\n")
                        
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append("Campus Guards: ")
                        }
                        append("Authorized security personnel can view your identification, academic details (Academic Level, Course/Strand, Section), and emergency contacts to coordinate campus response, while your clinical medical records remain hidden.\n\n")
                        
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append("Campus Nurses: ")
                        }
                        append("Authorized clinic nurses can view all inputted information—including your Blood Type, Allergies, and Medical Conditions—alongside your identification and emergency contacts for medical triage. All nurse lookups are recorded in an audit log.\n\n")

                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("3. Data Privacy & Retention (RA 10173)\n")
                        }
                        append("Your personal and medical records are encrypted and used solely for campus health and emergency assistance at STI College – Global City. Emergency alerts and messages are retained for 6 months before archiving.\n\n")

                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("4. Accuracy of Self-Reported Information\n")
                        }
                        append("You are responsible for ensuring your emergency contact numbers and medical information are accurate and up to date.\n\n")

                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("5. Emergency Disclaimer & Good-Faith Use\n")
                        }
                        append("MedKit supports campus first-aid and dispatch but does not replace professional medical care or calling 911 in life-threatening emergencies. Submitting false SOS alerts or misusing campus emergency messaging is subject to school disciplinary policies.\n\n")

                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                            append("Tagalog Translation:\n\n")
                        }

                        append("1. Pagpapahintulot sa Searchable Campus Directory: Sa paggawa ng MedKit account, sumasang-ayon ka na ang iyong Buong Pangalan at Student Number ay magiging searchable ng mga awtorisadong user ng STI College – Global City app sa mga emergency.\n\n")

                        append("2. Role-Based Information Visibility: Nakikita ng mga estudyante at campus bystanders ang iyong pangalan, edad, at emergency contact. Ang campus guards ay nakakakita ng iyong academic details at emergency contacts. Ang campus nurses ay nakakakita ng lahat ng medical information kasama ang blood type, allergies, at medical conditions para sa medical triage.\n\n")

                        append("3. Data Privacy & Retention (RA 10173): Ang iyong personal at medical records ay naka-encrypt at ginagamit lamang para sa campus health at emergency assistance. Ang emergency alerts at messages ay nakaimbak ng 6 na buwan bago i-archive.\n\n")

                        append("4. Accuracy ng Self-Reported Information: Ikaw ay responsable na siguraduhin na ang iyong emergency contact numbers at medical information ay tama at updated.\n\n")

                        append("5. Emergency Disclaimer & Good-Faith Use: Ang MedKit ay tumutulong sa campus first-aid at dispatch pero hindi kapalit ng professional medical care o pagtawag sa 911 sa mga life-threatening emergencies. Ang pagpapadala ng maling SOS alerts o pag-abuse ng campus emergency messaging ay saklaw ng school disciplinary policies.")
                    }, fontSize = 12.sp, lineHeight = 17.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false; termsAccepted = true }) {
                    Text("I Accept")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ContactBlock(
    title: String,
    state: ContactState,
    onRemove: (() -> Unit)? = null
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (onRemove != null) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove contact")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = state.name,
                onValueChange = { state.name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.number,
                onValueChange = { state.number = com.example.loginapp.util.Validation.filterPhoneInput(it) },
                label = { Text("Number") },
                singleLine = true,
                placeholder = { Text("+639171234567 or 9171234567") },
                isError = com.example.loginapp.util.Validation.phoneError(state.number) != null && state.number.isNotBlank(),
                supportingText = {
                    com.example.loginapp.util.Validation.phoneError(state.number)?.let { err ->
                        if (state.number.isNotBlank()) Text(err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.address,
                onValueChange = { state.address = it },
                label = { Text("Address") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
