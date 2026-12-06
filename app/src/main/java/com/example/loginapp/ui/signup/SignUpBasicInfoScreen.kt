package com.example.loginapp.ui.signup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.data.SignUpDraft
import com.example.loginapp.ui.components.LabeledDropdown
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SignUpBasicInfoScreen(
    onContinue: () -> Unit
) {
    var birthdayMillis  by remember { mutableStateOf(SignUpDraft.birthdayMillis) }
    var bloodType       by remember { mutableStateOf(SignUpDraft.bloodType.ifBlank { "Unknown" }) }
    var religion        by remember { mutableStateOf(SignUpDraft.religion) }
    
    // Multi-chip allergies & conditions
    val selectedAllergies = remember { mutableStateListOf<String>().apply { addAll(SignUpDraft.allergies.split(",").map { it.trim() }.filter { it.isNotBlank() }) } }
    val selectedConditions = remember { mutableStateListOf<String>().apply { addAll(SignUpDraft.conditions) } }
    var customAllergy by remember { mutableStateOf("") }
    var customCondition by remember { mutableStateOf("") }

    // Emergency contact
    var ecName          by remember { mutableStateOf("") }
    var ecRelationship  by remember { mutableStateOf("") }
    var ecPhone         by remember { mutableStateOf("") }

    var showDatePicker  by remember { mutableStateOf(false) }
    var formError       by remember { mutableStateOf<String?>(null) }

    val bloodOptions = listOf("Unknown","A+","A-","B+","B-","AB+","AB-","O+","O-")
    val presetReligions = listOf("Roman Catholic", "Islam", "Iglesia ni Cristo", "Born Again Christian", "Protestant", "Buddhist", "Hindu", "Other", "Prefer not to say")
    val presetAllergies = listOf("Peanuts", "Seafood", "Penicillin", "NSAIDs", "Pollen", "Dust", "Latex")
    val presetConditions = listOf("Asthma", "Hypertension", "Diabetes", "Heart Condition", "Epilepsy", "G6PD Deficiency")

    val dateText = birthdayMillis?.let {
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(it))
    } ?: ""

    fun calculateAge(dobMillis: Long?): Int {
        if (dobMillis == null) return 0
        val dob = Calendar.getInstance().apply { timeInMillis = dobMillis }
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) age--
        return age
    }

    fun save() {
        SignUpDraft.birthdayMillis = birthdayMillis
        birthdayMillis?.let {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            SignUpDraft.dateOfBirth = sdf.format(Date(it))
        }
        SignUpDraft.bloodType      = bloodType
        SignUpDraft.religion       = religion
        SignUpDraft.allergies      = selectedAllergies.joinToString(", ")
        SignUpDraft.conditions     = selectedConditions.toList()
        onContinue()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Your health profile", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Step 2 — Medical & emergency contact info",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(24.dp))

        // ── Birthday ──────────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value         = dateText,
                onValueChange = {},
                readOnly      = true,
                label         = { Text("Birthday") },
                leadingIcon   = { Icon(Icons.Filled.Cake, null) },
                placeholder   = { Text("Select your birth date") },
                modifier      = Modifier.fillMaxWidth()
            )
            Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
        }

        Spacer(Modifier.height(12.dp))

        // ── Blood Type ────────────────────────────────────────────────────────
        LabeledDropdown(
            label     = "Blood Type",
            options   = bloodOptions,
            selected  = bloodType,
            onSelected = { bloodType = it; formError = null },
            modifier  = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // ── Religion ──────────────────────────────────────────────────────────
        LabeledDropdown(
            label     = "Religion",
            options   = presetReligions,
            selected  = religion.ifBlank { "Roman Catholic" },
            onSelected = { religion = it; formError = null },
            modifier  = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        // ── Allergies (chip-based) ────────────────────────────────────────────
        Text("Known allergies", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        
        // Preset chips
        androidx.compose.foundation.layout.FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presetAllergies.forEach { allergy ->
                val isSelected = selectedAllergies.contains(allergy)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedAllergies.remove(allergy)
                        else selectedAllergies.add(allergy)
                    },
                    label = { Text(allergy, fontSize = 12.sp) }
                )
            }
        }
        
        // Selected chips (removable)
        if (selectedAllergies.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedAllergies.forEach { allergy ->
                    AssistChip(
                        onClick = { selectedAllergies.remove(allergy) },
                        label = { Text(allergy, fontSize = 12.sp) },
                        trailingIcon = { Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }
        
        // Custom allergy input
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = customAllergy,
                onValueChange = { customAllergy = it },
                placeholder = { Text("Add custom allergy", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (customAllergy.isNotBlank() && customAllergy.trim() !in selectedAllergies) {
                        selectedAllergies.add(customAllergy.trim())
                        customAllergy = ""
                    }
                }
            ) {
                Icon(Icons.Filled.Add, "Add allergy", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Conditions (chip-based) ───────────────────────────────────────────
        Text("Known illnesses / conditions", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        
        // Preset chips
        androidx.compose.foundation.layout.FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presetConditions.forEach { condition ->
                val isSelected = selectedConditions.contains(condition)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedConditions.remove(condition)
                        else selectedConditions.add(condition)
                    },
                    label = { Text(condition, fontSize = 12.sp) }
                )
            }
        }
        
        // Selected chips (removable)
        if (selectedConditions.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedConditions.forEach { condition ->
                    AssistChip(
                        onClick = { selectedConditions.remove(condition) },
                        label = { Text(condition, fontSize = 12.sp) },
                        trailingIcon = { Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }
        
        // Custom condition input
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = customCondition,
                onValueChange = { customCondition = it },
                placeholder = { Text("Add custom condition", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (customCondition.isNotBlank() && customCondition.trim() !in selectedConditions) {
                        selectedConditions.add(customCondition.trim())
                        customCondition = ""
                    }
                }
            ) {
                Icon(Icons.Filled.Add, "Add condition", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("Emergency contact", style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value         = ecName,
            onValueChange = { ecName = it },
            label         = { Text("Full name") },
            leadingIcon   = { Icon(Icons.Filled.Person, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value         = ecRelationship,
            onValueChange = { ecRelationship = it },
            label         = { Text("Relationship (e.g. Mother, Father)") },
            leadingIcon   = { Icon(Icons.Filled.People, null) },
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value           = ecPhone,
            onValueChange   = { ecPhone = it },
            label           = { Text("Phone number") },
            leadingIcon     = { Icon(Icons.Filled.Phone, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier        = Modifier.fillMaxWidth()
        )

        if (formError != null) {
            Spacer(Modifier.height(8.dp))
            Text(formError!!, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(28.dp))

        Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) {
            Text("Save & continue")
        }

        Spacer(Modifier.height(10.dp))

        TextButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Skip for now")
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showDatePicker) {
        val today = java.time.LocalDate.now()
        val todayMillis = java.time.ZonedDateTime.of(today, java.time.LocalTime.MAX, java.time.ZoneId.systemDefault())
            .toInstant().toEpochMilli()
        
        val state = rememberDatePickerState(
            initialSelectedDateMillis = birthdayMillis,
            yearRange = 1920..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayMillis
                }
                override fun isSelectableYear(year: Int): Boolean {
                    return year <= today.year
                }
            }
        )
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    birthdayMillis = state.selectedDateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = state) }
    }
}
