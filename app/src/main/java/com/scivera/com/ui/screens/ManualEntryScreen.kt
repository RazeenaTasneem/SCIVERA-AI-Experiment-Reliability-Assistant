package com.scivera.com.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.scivera.com.data.model.ExperimentItem
import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ManualMeasurement
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntryScreen(
    experiment: ExperimentItem,
    session: ExperimentSession?,
    onSessionUpdated: (ExperimentSession) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Initialize measurements list and observation notes list from active session
    val measurements = remember { mutableStateOf(session?.manualMeasurements ?: emptyList()) }
    val observations = remember { mutableStateOf(session?.observations ?: emptyList()) }

    // Helper to commit session changes immutably
    fun commitSession(newMeas: List<ManualMeasurement>, newObs: List<String>) {
        session?.let { current ->
            val updated = current.copy(
                manualMeasurements = newMeas,
                observations = newObs
            )
            onSessionUpdated(updated)
        }
    }

    // Input fields state for measurement
    var parameterName by remember { mutableStateOf("") }
    var parameterValue by remember { mutableStateOf("") }
    var parameterUnit by remember { mutableStateOf("") }
    var editingMeasurementId by remember { mutableStateOf<String?>(null) }

    // Input field state for observation
    var observationText by remember { mutableStateOf("") }
    var editingObservationIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Manual Measurements & Observations") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Details"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Header Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = experiment.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Record numerical parameter measurements and qualitative observations during your experiment.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Section 1: Add / Update Measurement
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (editingMeasurementId != null) "Edit Numerical Measurement" else "Add Numerical Measurement",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = parameterName,
                            onValueChange = { parameterName = it },
                            label = { Text("Parameter Name (e.g. Time, Temp)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = parameterValue,
                                onValueChange = { parameterValue = it },
                                label = { Text("Value") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = parameterUnit,
                                onValueChange = { parameterUnit = it },
                                label = { Text("Unit (e.g. s, °C)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (editingMeasurementId != null) {
                                OutlinedButton(
                                    onClick = {
                                        editingMeasurementId = null
                                        parameterName = ""
                                        parameterValue = ""
                                        parameterUnit = ""
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Edit cancelled.")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel")
                                }
                            }

                            Button(
                                onClick = {
                                    val trimmedName = parameterName.trim()
                                    val valDouble = parameterValue.trim().toDoubleOrNull()
                                    val trimmedUnit = parameterUnit.trim()

                                    if (trimmedName.isEmpty() || valDouble == null || trimmedUnit.isEmpty()) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Please enter a valid parameter name, numeric value, and unit.")
                                        }
                                    } else {
                                        val editId = editingMeasurementId
                                        val updatedList = if (editId != null) {
                                            measurements.value.map { meas ->
                                                if (meas.id == editId) {
                                                    meas.copy(
                                                        parameterName = trimmedName,
                                                        value = valDouble,
                                                        unit = trimmedUnit
                                                    )
                                                } else meas
                                            }.also { editingMeasurementId = null }
                                        } else {
                                            val newMeas = ManualMeasurement(
                                                parameterName = trimmedName,
                                                value = valDouble,
                                                unit = trimmedUnit
                                            )
                                            measurements.value + newMeas
                                        }

                                        measurements.value = updatedList
                                        commitSession(updatedList, observations.value)

                                        parameterName = ""
                                        parameterValue = ""
                                        parameterUnit = ""
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (editId != null) "Measurement updated successfully." else "Measurement added successfully."
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (editingMeasurementId != null) "Update Measurement" else "Add Measurement")
                            }
                        }
                    }
                }
            }

            // Section 2: Added Measurements List
            if (measurements.value.isNotEmpty()) {
                item {
                    Text(
                        text = "Recorded Measurements (${measurements.value.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                items(measurements.value, key = { it.id }) { meas ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meas.parameterName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Value: ${meas.value} ${meas.unit}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    editingMeasurementId = meas.id
                                    parameterName = meas.parameterName
                                    parameterValue = meas.value.toString()
                                    parameterUnit = meas.unit
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Editing measurement...")
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Measurement",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    if (editingMeasurementId == meas.id) {
                                        editingMeasurementId = null
                                        parameterName = ""
                                        parameterValue = ""
                                        parameterUnit = ""
                                    }
                                    val updatedList = measurements.value.filter { it.id != meas.id }
                                    measurements.value = updatedList
                                    commitSession(updatedList, observations.value)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Measurement removed.")
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove Measurement",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Add / Update Observation / Notes
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (editingObservationIndex != null) "Edit Qualitative Observation" else "Add Qualitative Observation",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = observationText,
                            onValueChange = { observationText = it },
                            label = { Text("Observation Note (e.g. solution turned pink)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (editingObservationIndex != null) {
                                OutlinedButton(
                                    onClick = {
                                        editingObservationIndex = null
                                        observationText = ""
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Edit cancelled.")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel")
                                }
                            }

                            Button(
                                onClick = {
                                    val trimmedObs = observationText.trim()
                                    if (trimmedObs.isBlank()) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Please enter a non-empty observation note.")
                                        }
                                    } else {
                                        val editIdx = editingObservationIndex
                                        val updatedObs = if (editIdx != null && editIdx in observations.value.indices) {
                                            observations.value.mapIndexed { index, s ->
                                                if (index == editIdx) trimmedObs else s
                                            }.also { editingObservationIndex = null }
                                        } else {
                                            observations.value + trimmedObs
                                        }

                                        observations.value = updatedObs
                                        commitSession(measurements.value, updatedObs)

                                        observationText = ""
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (editIdx != null) "Observation updated successfully." else "Observation added successfully."
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (editingObservationIndex != null) "Update Observation" else "Add Observation")
                            }
                        }
                    }
                }
            }

            // Section 4: Added Observations List
            if (observations.value.isNotEmpty()) {
                item {
                    Text(
                        text = "Recorded Observations (${observations.value.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                itemsIndexed(observations.value) { index, obs ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• $obs",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            Row {
                                IconButton(onClick = {
                                    editingObservationIndex = index
                                    observationText = obs
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Editing observation...")
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Observation",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    if (editingObservationIndex == index) {
                                        editingObservationIndex = null
                                        observationText = ""
                                    } else if (editingObservationIndex != null && editingObservationIndex!! > index) {
                                        editingObservationIndex = editingObservationIndex!! - 1
                                    }
                                    val updatedObs = observations.value.filterIndexed { i, _ -> i != index }
                                    observations.value = updatedObs
                                    commitSession(measurements.value, updatedObs)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Observation removed.")
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove Observation",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
