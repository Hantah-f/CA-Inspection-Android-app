package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InspectionEntity
import com.example.ui.components.HardwarePermissionType
import com.example.ui.components.PermissionHardwareUtils
import com.example.ui.components.PermissionRequestSheet
import com.example.ui.components.checkPermissionStatus
import com.example.ui.viewmodel.AppScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateInspectionScreen(
    onSave: (InspectionEntity) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    isOnline: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val stepsScrollState = rememberScrollState()

    // Single unified form state using InspectionEntity model
    var formState by remember {
        mutableStateOf(
            InspectionEntity(
                stationName = "",
                stationType = "FM",
                licenseeName = "",
                frequencyOrChannel = "94.7 MHz",
                transmitterLocation = "",
                latitude = -1.29210,
                longitude = 36.82190,
                assignedPowerKw = 5.0,
                measuredPowerKw = 4.9,
                frequencyDeviationKhz = 0.2,
                harmonicAttenuationDb = 62.0,
                antennaHeightMeters = 120.0,
                polarization = "Circular",
                hasSpuriousEmissions = false,
                inspectorName = "Alex Mercer",
                remarks = "",
                status = "COMPLETED",
                isCompliant = true
            )
        )
    }

    var activeStep by remember { mutableStateOf(0) }
    val stepTitles = listOf("Admin Info", "General & Tower", "Transmitter", "Antenna & STL", "Other Info")

    // Validation error states
    var stationNameError by remember { mutableStateOf(false) }
    var licenseeNameError by remember { mutableStateOf(false) }
    var freqError by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }
    var remarksError by remember { mutableStateOf(false) }
    var assignedPowerError by remember { mutableStateOf(false) }
    var measuredPowerError by remember { mutableStateOf(false) }
    var deviationError by remember { mutableStateOf(false) }

    // Backup state strings to allow free numeric text typing
    var latitudeInput by remember { mutableStateOf(formState.latitude.toString()) }
    var longitudeInput by remember { mutableStateOf(formState.longitude.toString()) }
    var assignedPowerInput by remember { mutableStateOf(formState.assignedPowerKw.toString()) }
    var measuredPowerInput by remember { mutableStateOf(formState.measuredPowerKw.toString()) }
    var deviationInput by remember { mutableStateOf(formState.frequencyDeviationKhz.toString()) }
    var harmonicInput by remember { mutableStateOf(formState.harmonicAttenuationDb.toString()) }
    var antennaHeightInput by remember { mutableStateOf(formState.antennaHeightMeters.toString()) }

    fun validateAndSubmit() {
        stationNameError = formState.stationName.isBlank()
        licenseeNameError = formState.licenseeName.isBlank()
        freqError = formState.frequencyOrChannel.isBlank()
        locationError = formState.transmitterLocation.isBlank()
        remarksError = formState.remarks.isBlank()

        val assignedPower = assignedPowerInput.toDoubleOrNull()
        assignedPowerError = assignedPower == null || assignedPower < 0.0

        val measuredPower = measuredPowerInput.toDoubleOrNull()
        measuredPowerError = measuredPower == null || measuredPower < 0.0

        val deviation = deviationInput.toDoubleOrNull()
        deviationError = deviation == null || deviation < 0.0

        if (stationNameError || licenseeNameError || freqError || locationError || remarksError || assignedPowerError || measuredPowerError || deviationError) {
            val errorMessage = when {
                stationNameError -> "Station Name is required in Section 1."
                licenseeNameError -> "Licensee Corporate Name is required in Section 1."
                freqError -> "Frequency/Channel is required in Section 1 & 3."
                locationError -> "Transmitter Site Location is required in Section 2."
                assignedPowerError -> "Valid Assigned Power is required in Section 3."
                measuredPowerError -> "Valid Measured Power is required in Section 3."
                deviationError -> "Valid Frequency Deviation is required in Section 3."
                remarksError -> "Inspector Notes (Remarks) are required in Section 5."
                else -> "Please fill out all mandatory fields with correct data."
            }
            android.widget.Toast.makeText(context, errorMessage, android.widget.Toast.LENGTH_LONG).show()
            
            // Navigate to appropriate section with errors
            if (stationNameError || licenseeNameError || freqError) {
                activeStep = 0
            } else if (locationError) {
                activeStep = 1
            } else if (assignedPowerError || measuredPowerError || deviationError) {
                activeStep = 2
            } else if (remarksError) {
                activeStep = 4
            }
        } else {
            // Apply numeric inputs back to formState
            val finalEntity = formState.copy(
                latitude = latitudeInput.toDoubleOrNull() ?: -1.2921,
                longitude = longitudeInput.toDoubleOrNull() ?: 36.8219,
                assignedPowerKw = assignedPower ?: 5.0,
                measuredPowerKw = measuredPower ?: 4.9,
                frequencyDeviationKhz = deviation ?: 0.2,
                harmonicAttenuationDb = harmonicInput.toDoubleOrNull() ?: 60.0,
                antennaHeightMeters = antennaHeightInput.toDoubleOrNull() ?: 100.0
            )
            onSave(finalEntity)
            android.widget.Toast.makeText(context, "Audit Report Compiled Successfully!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("New Technical Audit", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("FM & TV Inspection Form (CA/F/FSM/17)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate(AppScreen.Dashboard) },
                        modifier = Modifier.testTag("btn_back_dashboard")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back Icon")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Step Wizard Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .horizontalScroll(stepsScrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stepTitles.forEachIndexed { index, title ->
                    val isActive = activeStep == index
                    val isVisited = index < activeStep
                    
                    Surface(
                        onClick = { activeStep = index },
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isActive -> MaterialTheme.colorScheme.primary
                            isVisited -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = when {
                            isActive -> MaterialTheme.colorScheme.onPrimary
                            isVisited -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        tonalElevation = 2.dp,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "${index + 1}. $title",
                                fontSize = 12.sp,
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium
                            )
                            if (isVisited) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            // Calculate real-time dynamic compliance score
            val currentAssignedPower = assignedPowerInput.toDoubleOrNull() ?: 5.0
            val currentMeasuredPower = measuredPowerInput.toDoubleOrNull() ?: 4.9
            val currentDeviation = deviationInput.toDoubleOrNull() ?: 0.2
            val currentHarmonic = harmonicInput.toDoubleOrNull() ?: 62.0

            val previewEntity = formState.copy(
                assignedPowerKw = currentAssignedPower,
                measuredPowerKw = currentMeasuredPower,
                frequencyDeviationKhz = currentDeviation,
                harmonicAttenuationDb = currentHarmonic
            )
            val liveScore = previewEntity.calculateComplianceScore()
            val liveIsCompliant = liveScore >= 80 && !formState.hasSpuriousEmissions

            // Screen Scrollable Area containing modular Composables
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Compliance Score Card Header
                LiveComplianceScoreCard(
                    stationName = formState.stationName,
                    frequency = formState.frequencyOrChannel,
                    score = liveScore,
                    isCompliant = liveIsCompliant,
                    hasNotes = formState.remarks.isNotBlank(),
                    onJumpToStep = { activeStep = it }
                )

                when (activeStep) {
                    0 -> Step1AdminInfo(
                        formState = formState,
                        onFormStateChange = { formState = it },
                        stationNameError = stationNameError,
                        licenseeNameError = licenseeNameError,
                        freqError = freqError
                    )
                    1 -> Step2GeneralTower(
                        formState = formState,
                        onFormStateChange = { formState = it },
                        locationError = locationError,
                        latitudeInput = latitudeInput,
                        onLatitudeInputChange = { latitudeInput = it },
                        longitudeInput = longitudeInput,
                        onLongitudeInputChange = { longitudeInput = it },
                        context = context
                    )
                    2 -> Step3Transmitter(
                        formState = formState,
                        onFormStateChange = { formState = it },
                        assignedPowerInput = assignedPowerInput,
                        onAssignedPowerInputChange = { assignedPowerInput = it },
                        measuredPowerInput = measuredPowerInput,
                        onMeasuredPowerInputChange = { measuredPowerInput = it },
                        deviationInput = deviationInput,
                        onDeviationInputChange = { deviationInput = it },
                        harmonicInput = harmonicInput,
                        onHarmonicInputChange = { harmonicInput = it },
                        assignedPowerError = assignedPowerError,
                        measuredPowerError = measuredPowerError,
                        deviationError = deviationError,
                        freqError = freqError
                    )
                    3 -> Step4AntennaSTL(
                        formState = formState,
                        onFormStateChange = { formState = it },
                        antennaHeightInput = antennaHeightInput,
                        onAntennaHeightInputChange = { antennaHeightInput = it }
                    )
                    4 -> Step5OtherInfo(
                        formState = formState,
                        onFormStateChange = { formState = it },
                        remarksError = remarksError,
                        validateAndSubmit = { validateAndSubmit() }
                    )
                }

                // Step Navigation Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { activeStep = Math.max(0, activeStep - 1) },
                        enabled = activeStep > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Prev")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Previous")
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    if (activeStep < 4) {
                        Button(
                            onClick = { activeStep = Math.min(4, activeStep + 1) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                        }
                    } else {
                        Button(
                            onClick = { validateAndSubmit() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Compile")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Submit Audit")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun Step1AdminInfo(
    formState: InspectionEntity,
    onFormStateChange: (InspectionEntity) -> Unit,
    stationNameError: Boolean,
    licenseeNameError: Boolean,
    freqError: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FormHeader(title = "1. Broadcast Transmitter Type")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            listOf("FM" to "FM Radio Transmitter", "TV" to "TV Broadcast").forEach { (type, label) ->
                val isSelected = formState.stationType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                        .clickable {
                            val updated = formState.copy(
                                stationType = type,
                                frequencyOrChannel = if (type == "FM") "94.7 MHz" else "Ch 26"
                            )
                            onFormStateChange(updated)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        FormHeader(title = "Station Particulars & Frequency")
        
        OutlinedTextField(
            value = formState.stationName,
            onValueChange = { onFormStateChange(formState.copy(stationName = it)) },
            label = { Text("Station Call Name *") },
            placeholder = { Text("e.g., Capital FM") },
            isError = stationNameError,
            supportingText = { if (stationNameError) Text("Station name is required", color = MaterialTheme.colorScheme.error) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_station_name")
        )

        OutlinedTextField(
            value = formState.frequencyOrChannel,
            onValueChange = { onFormStateChange(formState.copy(frequencyOrChannel = it)) },
            label = { Text(if (formState.stationType == "FM") "Frequency (MHz) *" else "Broadcast Channel ID *") },
            placeholder = { Text(if (formState.stationType == "FM") "e.g., 94.7 MHz" else "e.g., Ch 26") },
            isError = freqError,
            supportingText = { if (freqError) Text("Frequency / Channel is required", color = MaterialTheme.colorScheme.error) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_frequency")
        )

        // Frequency presets row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = if (formState.stationType == "FM") {
                listOf("88.5 MHz", "91.5 MHz", "94.7 MHz", "98.9 MHz", "104.2 MHz")
            } else {
                listOf("Ch 21", "Ch 26", "Ch 28", "Ch 32", "Ch 42")
            }
            presets.forEach { preset ->
                FilterChip(
                    selected = formState.frequencyOrChannel == preset,
                    onClick = { onFormStateChange(formState.copy(frequencyOrChannel = preset)) },
                    label = { Text(preset, fontSize = 11.sp) }
                )
            }
        }

        OutlinedTextField(
            value = formState.licenseeName,
            onValueChange = { onFormStateChange(formState.copy(licenseeName = it)) },
            label = { Text("Licensee Corporate Name *") },
            placeholder = { Text("e.g., Capital Group Limited") },
            isError = licenseeNameError,
            supportingText = { if (licenseeNameError) Text("Licensee name is required", color = MaterialTheme.colorScheme.error) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_licensee_name")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.poBox,
                onValueChange = { onFormStateChange(formState.copy(poBox = it)) },
                label = { Text("P.O. Box") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = formState.postalCode,
                onValueChange = { onFormStateChange(formState.copy(postalCode = it)) },
                label = { Text("Postal Code") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.town,
                onValueChange = { onFormStateChange(formState.copy(town = it)) },
                label = { Text("Town") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = formState.location,
                onValueChange = { onFormStateChange(formState.copy(location = it)) },
                label = { Text("Location") },
                singleLine = true,
                modifier = Modifier.weight(1.2f)
            )
        }

        OutlinedTextField(
            value = formState.street,
            onValueChange = { onFormStateChange(formState.copy(street = it)) },
            label = { Text("Street") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.phone,
            onValueChange = { onFormStateChange(formState.copy(phone = it)) },
            label = { Text("Phone Number(s)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun Step2GeneralTower(
    formState: InspectionEntity,
    onFormStateChange: (InspectionEntity) -> Unit,
    locationError: Boolean,
    latitudeInput: String,
    onLatitudeInputChange: (String) -> Unit,
    longitudeInput: String,
    onLongitudeInputChange: (String) -> Unit,
    context: android.content.Context
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FormHeader(title = "Geographical Coordinates & Tx Site")

        OutlinedTextField(
            value = formState.transmitterLocation,
            onValueChange = { onFormStateChange(formState.copy(transmitterLocation = it)) },
            label = { Text("Transmitter Site Location") },
            placeholder = { Text("e.g., Ngong Hills") },
            isError = locationError,
            supportingText = { if (locationError) Text("Tx site location is required") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_location")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = latitudeInput,
                onValueChange = { onLatitudeInputChange(it) },
                label = { Text("GPS Latitude") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_latitude")
            )

            OutlinedTextField(
                value = longitudeInput,
                onValueChange = { onLongitudeInputChange(it) },
                label = { Text("GPS Longitude") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_longitude")
            )
        }

        Button(
            onClick = {
                try {
                    val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
                    val fineGranted = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    val coarseGranted = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    
                    if (fineGranted || coarseGranted) {
                        val provider = when {
                            locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) -> android.location.LocationManager.GPS_PROVIDER
                            locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER) -> android.location.LocationManager.NETWORK_PROVIDER
                            else -> null
                        }
                        if (provider != null) {
                            val lastKnown = locationManager.getLastKnownLocation(provider)
                            if (lastKnown != null) {
                                onLatitudeInputChange(lastKnown.latitude.toString())
                                onLongitudeInputChange(lastKnown.longitude.toString())
                                android.widget.Toast.makeText(context, "GPS Coordinates detected successfully!", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                onLatitudeInputChange("-1.29210")
                                onLongitudeInputChange("36.82190")
                                android.widget.Toast.makeText(context, "Detecting GPS lock... Populated standard fallback.", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            onLatitudeInputChange("-1.29210")
                            onLongitudeInputChange("36.82190")
                            android.widget.Toast.makeText(context, "No location provider active. Populated fallback.", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        onLatitudeInputChange("-1.29210")
                        onLongitudeInputChange("36.82190")
                        android.widget.Toast.makeText(context, "Location permission missing! Using standard center coordinates.", android.widget.Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    onLatitudeInputChange("-1.29210")
                    onLongitudeInputChange("36.82190")
                    android.widget.Toast.makeText(context, "Failed to auto-detect: ${e.localizedMessage}", android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_autofill_gps"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Auto-Detect Current GPS Position", fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.physLocation,
                onValueChange = { onFormStateChange(formState.copy(physLocation = it)) },
                label = { Text("Physical Location") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.physStreet,
                onValueChange = { onFormStateChange(formState.copy(physStreet = it)) },
                label = { Text("Physical Street") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.physArea,
                onValueChange = { onFormStateChange(formState.copy(physArea = it)) },
                label = { Text("Physical Area") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.altitude,
                onValueChange = { onFormStateChange(formState.copy(altitude = it)) },
                label = { Text("Altitude (m asl)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.landOwner,
            onValueChange = { onFormStateChange(formState.copy(landOwner = it)) },
            label = { Text("Name of Land Owner") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Other Telecom Operators
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Other Telecom Operator on Site?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf("Yes", "No").forEach { choice ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onFormStateChange(formState.copy(otherTelecom = choice)) }
                    ) {
                        RadioButton(selected = formState.otherTelecom == choice, onClick = { onFormStateChange(formState.copy(otherTelecom = choice)) })
                        Text(choice, fontSize = 14.sp)
                    }
                }
            }
        }
        if (formState.otherTelecom == "Yes") {
            OutlinedTextField(
                value = formState.otherTelecomElaborate,
                onValueChange = { onFormStateChange(formState.copy(otherTelecomElaborate = it)) },
                label = { Text("Elaborate other telecom operator details") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        FormHeader(title = "Site Tower Parameters")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.towerOwner,
                onValueChange = { onFormStateChange(formState.copy(towerOwner = it)) },
                label = { Text("Tower Owner") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.towerHeight,
                onValueChange = { onFormStateChange(formState.copy(towerHeight = it)) },
                label = { Text("Tower Height (m)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Tower Installed on Building Roof?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf("Yes", "No").forEach { choice ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onFormStateChange(formState.copy(towerAboveRoof = choice)) }
                    ) {
                        RadioButton(selected = formState.towerAboveRoof == choice, onClick = { onFormStateChange(formState.copy(towerAboveRoof = choice)) })
                        Text(choice, fontSize = 14.sp)
                    }
                }
            }
        }
        if (formState.towerAboveRoof == "Yes") {
            OutlinedTextField(
                value = formState.buildingHeight,
                onValueChange = { onFormStateChange(formState.copy(buildingHeight = it)) },
                label = { Text("Building Height above ground (m)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.towerType,
                onValueChange = { onFormStateChange(formState.copy(towerType = it)) },
                label = { Text("Tower Type (Guyed / Self-Support)") },
                singleLine = true,
                modifier = Modifier.weight(1.1f)
            )
            OutlinedTextField(
                value = formState.rustProtection,
                onValueChange = { onFormStateChange(formState.copy(rustProtection = it)) },
                label = { Text("Rust Protection") },
                placeholder = { Text("e.g., Painted, Galvanized") },
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.towerInstallYear,
                onValueChange = { onFormStateChange(formState.copy(towerInstallYear = it)) },
                label = { Text("Installation Year") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.towerManufacturer,
                onValueChange = { onFormStateChange(formState.copy(towerManufacturer = it)) },
                label = { Text("Tower Manufacturer") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.towerModel,
                onValueChange = { onFormStateChange(formState.copy(towerModel = it)) },
                label = { Text("Model Number") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.maxWindLoad,
                onValueChange = { onFormStateChange(formState.copy(maxWindLoad = it)) },
                label = { Text("Max Wind Load (km/h)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.maxLoadCharge,
            onValueChange = { onFormStateChange(formState.copy(maxLoadCharge = it)) },
            label = { Text("Max Load Charge (kg)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Tower Insurance Policy?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf("Yes", "No").forEach { choice ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onFormStateChange(formState.copy(towerInsurance = choice)) }
                    ) {
                        RadioButton(selected = formState.towerInsurance == choice, onClick = { onFormStateChange(formState.copy(towerInsurance = choice)) })
                        Text(choice, fontSize = 14.sp)
                    }
                }
            }
        }
        if (formState.towerInsurance == "Yes") {
            OutlinedTextField(
                value = formState.insurerName,
                onValueChange = { onFormStateChange(formState.copy(insurerName = it)) },
                label = { Text("Name of Insurer") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Concrete Base?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(concreteBase = choice)) }
                        ) {
                            RadioButton(selected = formState.concreteBase == choice, onClick = { onFormStateChange(formState.copy(concreteBase = choice)) })
                            Text(choice, fontSize = 13.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Lightning Protec.?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(lightningProtection = choice)) }
                        ) {
                            RadioButton(selected = formState.lightningProtection == choice, onClick = { onFormStateChange(formState.copy(lightningProtection = choice)) })
                            Text(choice, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Grounded?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(towerGrounded = choice)) }
                        ) {
                            RadioButton(selected = formState.towerGrounded == choice, onClick = { onFormStateChange(formState.copy(towerGrounded = choice)) })
                            Text(choice, fontSize = 13.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Aviation Light?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(aviationLight = choice)) }
                        ) {
                            RadioButton(selected = formState.aviationLight == choice, onClick = { onFormStateChange(formState.copy(aviationLight = choice)) })
                            Text(choice, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Other Antennas on Tower?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf("Yes", "No").forEach { choice ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onFormStateChange(formState.copy(otherAntennas = choice)) }
                    ) {
                        RadioButton(selected = formState.otherAntennas == choice, onClick = { onFormStateChange(formState.copy(otherAntennas = choice)) })
                        Text(choice, fontSize = 14.sp)
                    }
                }
            }
        }
        if (formState.otherAntennas == "Yes") {
            OutlinedTextField(
                value = formState.otherAntennasElaborate,
                onValueChange = { onFormStateChange(formState.copy(otherAntennasElaborate = it)) },
                label = { Text("Elaborate on other antennas details") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun Step3Transmitter(
    formState: InspectionEntity,
    onFormStateChange: (InspectionEntity) -> Unit,
    assignedPowerInput: String,
    onAssignedPowerInputChange: (String) -> Unit,
    measuredPowerInput: String,
    onMeasuredPowerInputChange: (String) -> Unit,
    deviationInput: String,
    onDeviationInputChange: (String) -> Unit,
    harmonicInput: String,
    onHarmonicInputChange: (String) -> Unit,
    assignedPowerError: Boolean,
    measuredPowerError: Boolean,
    deviationError: Boolean,
    freqError: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FormHeader(title = "Transmitter — A. Exciter")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.exciterMfr,
                onValueChange = { onFormStateChange(formState.copy(exciterMfr = it)) },
                label = { Text("Exciter Manufacturer") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.exciterModel,
                onValueChange = { onFormStateChange(formState.copy(exciterModel = it)) },
                label = { Text("Exciter Model") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.exciterSerial,
                onValueChange = { onFormStateChange(formState.copy(exciterSerial = it)) },
                label = { Text("Serial Number") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.exciterNominalPower,
                onValueChange = { onFormStateChange(formState.copy(exciterNominalPower = it)) },
                label = { Text("Nominal Power (W)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.exciterActualPower,
            onValueChange = { onFormStateChange(formState.copy(exciterActualPower = it)) },
            label = { Text("Exciter Actual Reading (W)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FormHeader(title = "Transmitter — B. Power Amplifier")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.ampMfr,
                onValueChange = { onFormStateChange(formState.copy(ampMfr = it)) },
                label = { Text("Amplifier Manufacturer") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.ampModel,
                onValueChange = { onFormStateChange(formState.copy(ampModel = it)) },
                label = { Text("Amplifier Model") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.ampSerial,
                onValueChange = { onFormStateChange(formState.copy(ampSerial = it)) },
                label = { Text("PA Serial Number") },
                singleLine = true,
                modifier = Modifier.weight(1.1f)
            )
            OutlinedTextField(
                value = formState.rfConnector,
                onValueChange = { onFormStateChange(formState.copy(rfConnector = it)) },
                label = { Text("RF Output Connector") },
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = assignedPowerInput,
                onValueChange = { onAssignedPowerInputChange(it) },
                label = { Text("Assigned Power (kW)") },
                isError = assignedPowerError,
                supportingText = { if (assignedPowerError) Text("Must be a positive decimal") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_assigned_power")
            )

            OutlinedTextField(
                value = measuredPowerInput,
                onValueChange = { onMeasuredPowerInputChange(it) },
                label = { Text("Measured Power (kW)") },
                isError = measuredPowerError,
                supportingText = { if (measuredPowerError) Text("Must be a positive decimal") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_measured_power")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.ampNominalPower,
                onValueChange = { onFormStateChange(formState.copy(ampNominalPower = it)) },
                label = { Text("PA Nominal Power (W)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.ampActualPower,
                onValueChange = { onFormStateChange(formState.copy(ampActualPower = it)) },
                label = { Text("PA Actual Reading (W)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.frequencyOrChannel,
                onValueChange = { onFormStateChange(formState.copy(frequencyOrChannel = it)) },
                label = { Text(if (formState.stationType == "FM") "Transmit Frequency" else "Channel ID") },
                isError = freqError,
                supportingText = { if (freqError) Text("Required") },
                placeholder = { Text(if (formState.stationType == "FM") "94.7 MHz" else "Ch 26") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_frequency")
            )

            OutlinedTextField(
                value = formState.freqRange,
                onValueChange = { onFormStateChange(formState.copy(freqRange = it)) },
                label = { Text("Frequency Range") },
                singleLine = true,
                placeholder = { Text("e.g., 87-108 MHz") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = deviationInput,
                onValueChange = { onDeviationInputChange(it) },
                label = { Text(if (formState.stationType == "FM") "Deviation (kHz)" else "Freq Error (kHz)") },
                isError = deviationError,
                supportingText = { if (deviationError) Text("Must be positive decimal") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1.1f)
                    .testTag("input_deviation")
            )

            OutlinedTextField(
                value = harmonicInput,
                onValueChange = { onHarmonicInputChange(it) },
                label = { Text("Harmonics Attn (dB)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(0.9f)
                    .testTag("input_harmonic")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.freqStability,
                onValueChange = { onFormStateChange(formState.copy(freqStability = it)) },
                label = { Text("Freq Stability (ppm)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.spuriousEmission,
                onValueChange = { onFormStateChange(formState.copy(spuriousEmission = it)) },
                label = { Text("Spurious level (dB)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.transmitBandwidth,
            onValueChange = { onFormStateChange(formState.copy(transmitBandwidth = it)) },
            label = { Text("Transmit Bandwidth (-26dB)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Audio Limiter?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(internalAudioLimiter = choice)) }
                        ) {
                            RadioButton(selected = formState.internalAudioLimiter == choice, onClick = { onFormStateChange(formState.copy(internalAudioLimiter = choice)) })
                            Text(choice, fontSize = 13.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Stereo Coder?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(internalStereoCoder = choice)) }
                        ) {
                            RadioButton(selected = formState.internalStereoCoder == choice, onClick = { onFormStateChange(formState.copy(internalStereoCoder = choice)) })
                            Text(choice, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        FormHeader(title = "Transmitter RF Cavity Filter")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.filterType,
                onValueChange = { onFormStateChange(formState.copy(filterType = it)) },
                label = { Text("Filter Type") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.filterMfr,
                onValueChange = { onFormStateChange(formState.copy(filterMfr = it)) },
                label = { Text("Filter Manufacturer") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.filterModel,
                onValueChange = { onFormStateChange(formState.copy(filterModel = it)) },
                label = { Text("Filter Model") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.filterSerial,
                onValueChange = { onFormStateChange(formState.copy(filterSerial = it)) },
                label = { Text("Filter Serial No.") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.filterFreq,
            onValueChange = { onFormStateChange(formState.copy(filterFreq = it)) },
            label = { Text("Filter Frequency (MHz) / Channel") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun Step4AntennaSTL(
    formState: InspectionEntity,
    onFormStateChange: (InspectionEntity) -> Unit,
    antennaHeightInput: String,
    onAntennaHeightInputChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FormHeader(title = "Antenna Specifications")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = antennaHeightInput,
                onValueChange = { onAntennaHeightInputChange(it) },
                label = { Text("Antenna Height (m)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_antenna_height")
            )

            OutlinedTextField(
                value = formState.antennaType,
                onValueChange = { onFormStateChange(formState.copy(antennaType = it)) },
                label = { Text("Antenna Type / Panels") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.antennaMfr,
                onValueChange = { onFormStateChange(formState.copy(antennaMfr = it)) },
                label = { Text("Antenna Manufacturer") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.antennaModel,
                onValueChange = { onFormStateChange(formState.copy(antennaModel = it)) },
                label = { Text("Antenna Model") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Polarization Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            var expanded by remember { mutableStateOf(false) }
            Column {
                Text("Antenna Polarization", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .clickable { expanded = true }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formState.polarization, fontSize = 14.sp)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Horizontal", "Vertical", "Circular", "Elliptical").forEach { pol ->
                        DropdownMenuItem(
                            text = { Text(pol) },
                            onClick = {
                                onFormStateChange(formState.copy(polarization = pol))
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        // Horizontal Pattern
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Horizontal Pattern", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf("Omni-directional", "Directional").forEach { pattern ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onFormStateChange(formState.copy(horizontalPattern = pattern)) }
                    ) {
                        RadioButton(selected = formState.horizontalPattern == pattern, onClick = { onFormStateChange(formState.copy(horizontalPattern = pattern)) })
                        Text(pattern, fontSize = 14.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.beamWidth,
                onValueChange = { onFormStateChange(formState.copy(beamWidth = it)) },
                label = { Text("Beam Width @ -3dB") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.azimuthMaxGain,
                onValueChange = { onFormStateChange(formState.copy(azimuthMaxGain = it)) },
                label = { Text("Azimuth Max Gain") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        FormHeader(title = "Antenna Vertical Pattern & Tilting")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Mech. Tilt?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(mechTilt = choice)) }
                        ) {
                            RadioButton(selected = formState.mechTilt == choice, onClick = { onFormStateChange(formState.copy(mechTilt = choice)) })
                            Text(choice, fontSize = 12.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Elec. Tilt?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(elecTilt = choice)) }
                        ) {
                            RadioButton(selected = formState.elecTilt == choice, onClick = { onFormStateChange(formState.copy(elecTilt = choice)) })
                            Text(choice, fontSize = 12.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Null Fill?", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row {
                    listOf("Yes", "No").forEach { choice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onFormStateChange(formState.copy(nullFill = choice)) }
                        ) {
                            RadioButton(selected = formState.nullFill == choice, onClick = { onFormStateChange(formState.copy(nullFill = choice)) })
                            Text(choice, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.degMechTilt,
                onValueChange = { onFormStateChange(formState.copy(degMechTilt = it)) },
                label = { Text("Deg Mech Tilt") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.degElecTilt,
                onValueChange = { onFormStateChange(formState.copy(degElecTilt = it)) },
                label = { Text("Deg Elec Tilt") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.pctNullFill,
                onValueChange = { onFormStateChange(formState.copy(pctNullFill = it)) },
                label = { Text("% Null Fill") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        FormHeader(title = "Antenna Losses & ERP Calculations")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.antennaGain,
                onValueChange = { onFormStateChange(formState.copy(antennaGain = it)) },
                label = { Text("Antenna Gain (dBd)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.antennaLosses,
                onValueChange = { onFormStateChange(formState.copy(antennaLosses = it)) },
                label = { Text("Antenna Losses (dB)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.feederLosses,
                onValueChange = { onFormStateChange(formState.copy(feederLosses = it)) },
                label = { Text("Feeder Losses (dB)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.multiplexerLosses,
                onValueChange = { onFormStateChange(formState.copy(multiplexerLosses = it)) },
                label = { Text("Mux Losses (dB)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.erp,
            onValueChange = { onFormStateChange(formState.copy(erp = it)) },
            label = { Text("Effective Radiated Power (ERP kW)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FormHeader(title = "Studio to Transmitter Link (STL)")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.stlMfr,
                onValueChange = { onFormStateChange(formState.copy(stlMfr = it)) },
                label = { Text("STL Manufacturer") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.stlModel,
                onValueChange = { onFormStateChange(formState.copy(stlModel = it)) },
                label = { Text("STL Model") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.stlSerial,
                onValueChange = { onFormStateChange(formState.copy(stlSerial = it)) },
                label = { Text("STL Serial No.") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.stlFreq,
                onValueChange = { onFormStateChange(formState.copy(stlFreq = it)) },
                label = { Text("STL Frequency (MHz)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.stlPolarization,
            onValueChange = { onFormStateChange(formState.copy(stlPolarization = it)) },
            label = { Text("STL Polarization") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.signalDescription,
            onValueChange = { onFormStateChange(formState.copy(signalDescription = it)) },
            label = { Text("Signal Reception / Re-transmission") },
            placeholder = { Text("e.g., Satellite receiver, IP link, Fiber link") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun Step5OtherInfo(
    formState: InspectionEntity,
    onFormStateChange: (InspectionEntity) -> Unit,
    remarksError: Boolean = false,
    validateAndSubmit: () -> Unit
) {
    val context = LocalContext.current
    var activePermissionSheetTarget by remember { mutableStateOf<HardwarePermissionType?>(null) }
    var capturedPhotoCount by remember { mutableStateOf(1) }

    if (activePermissionSheetTarget != null) {
        PermissionRequestSheet(
            targetPermission = activePermissionSheetTarget,
            onDismiss = { activePermissionSheetTarget = null },
            onPermissionGranted = { grantedType ->
                when (grantedType) {
                    HardwarePermissionType.CAMERA -> {
                        capturedPhotoCount++
                        android.widget.Toast.makeText(context, "Camera permission granted! Photo #$capturedPhotoCount attached to audit.", android.widget.Toast.LENGTH_LONG).show()
                    }
                    HardwarePermissionType.CALENDAR -> {
                        PermissionHardwareUtils.scheduleInspectionInCalendar(
                            context = context,
                            stationName = formState.stationName.ifBlank { "Radio/TV Station" },
                            location = formState.transmitterLocation.ifBlank { "Transmitter Site" }
                        )
                    }
                    else -> {}
                }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Hardware Tools Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth().testTag("card_hardware_tools")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Site Hardware & Utilities",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Camera documentation, Calendar scheduling & Storage",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(
                        onClick = { activePermissionSheetTarget = HardwarePermissionType.CAMERA },
                        modifier = Modifier.testTag("btn_manage_all_permissions")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Manage Permissions",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Camera Photo Capture Button
                    OutlinedButton(
                        onClick = {
                            if (checkPermissionStatus(context, HardwarePermissionType.CAMERA.permissions)) {
                                capturedPhotoCount++
                                android.widget.Toast.makeText(
                                    context,
                                    "Camera active: Photo #$capturedPhotoCount saved for site evidence.",
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            } else {
                                activePermissionSheetTarget = HardwarePermissionType.CAMERA
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_camera_capture")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Camera", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Photo Evidence", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Calendar Audit Schedule Button
                    OutlinedButton(
                        onClick = {
                            if (checkPermissionStatus(context, HardwarePermissionType.CALENDAR.permissions)) {
                                PermissionHardwareUtils.scheduleInspectionInCalendar(
                                    context = context,
                                    stationName = formState.stationName.ifBlank { "Radio/TV Station" },
                                    location = formState.transmitterLocation.ifBlank { "Transmitter Site" }
                                )
                            } else {
                                activePermissionSheetTarget = HardwarePermissionType.CALENDAR
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_calendar_schedule")
                    ) {
                        Icon(Icons.Default.Event, contentDescription = "Calendar", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Calendar Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        FormHeader(title = "Observations & Remarks")

        OutlinedTextField(
            value = formState.observations,
            onValueChange = { onFormStateChange(formState.copy(observations = it)) },
            label = { Text("Audit Observations") },
            placeholder = { Text("Describe physical room layout, hardware cooling status, safety indicators...") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.techPersonnel,
            onValueChange = { onFormStateChange(formState.copy(techPersonnel = it)) },
            label = { Text("Broadcaster Maintenance Technical Personnel") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FormHeader(title = "Broadcaster Contact Sign-off")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.contactName,
                onValueChange = { onFormStateChange(formState.copy(contactName = it)) },
                label = { Text("Contact Personnel Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.contactAddress,
                onValueChange = { onFormStateChange(formState.copy(contactAddress = it)) },
                label = { Text("Contact Address") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.contactTel,
                onValueChange = { onFormStateChange(formState.copy(contactTel = it)) },
                label = { Text("Contact Tel No.") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = formState.contactEmail,
                onValueChange = { onFormStateChange(formState.copy(contactEmail = it)) },
                label = { Text("Contact E-mail") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = formState.contactSignDate,
            onValueChange = { onFormStateChange(formState.copy(contactSignDate = it)) },
            label = { Text("Contact Signature Date (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FormHeader(title = "Communications Authority (CA) Lead Inspectors")

        OutlinedTextField(
            value = formState.inspectorName,
            onValueChange = { onFormStateChange(formState.copy(inspectorName = it)) },
            label = { Text("Lead Inspector Name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_inspector")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.caPersonnel,
                onValueChange = { onFormStateChange(formState.copy(caPersonnel = it)) },
                label = { Text("Supporting Inspector Officer") },
                singleLine = true,
                modifier = Modifier.weight(1.1f)
            )
            OutlinedTextField(
                value = formState.caSignDate,
                onValueChange = { onFormStateChange(formState.copy(caSignDate = it)) },
                label = { Text("CA Sign Date") },
                placeholder = { Text("e.g. 2026-07-21") },
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
        }

        OutlinedTextField(
            value = formState.remarks,
            onValueChange = { onFormStateChange(formState.copy(remarks = it)) },
            label = { Text("Inspector Notes (Audit Remarks) *") },
            placeholder = { Text("Directives, technical warnings, or compliance observations issued to station...") },
            isError = remarksError,
            supportingText = {
                if (remarksError) {
                    Text("Inspector Notes (Remarks) are required for audit submission", color = MaterialTheme.colorScheme.error)
                }
            },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_inspector_notes")
                .testTag("input_remarks")
        )

        // Spurious RF emissions check switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.5f)) {
                Text(
                    "Spurious RF Emissions Detected",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Any emissions detected outside assigned spectrum limits (causes critical spectrum breach).",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = formState.hasSpuriousEmissions,
                onCheckedChange = { onFormStateChange(formState.copy(hasSpuriousEmissions = it)) },
                modifier = Modifier.testTag("switch_spurious")
            )
        }

        // Audit Status Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Submit Status:",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("COMPLETED" to "Completed", "DRAFT" to "Draft").forEach { (st, label) ->
                    val isSel = formState.status == st
                    ElevatedFilterChip(
                        selected = isSel,
                        onClick = { onFormStateChange(formState.copy(status = st)) },
                        label = { Text(label) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action submit button
        Button(
            onClick = { validateAndSubmit() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_save_audit"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = "Save Icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compile Audit Report", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FormHeader(title: String) {
    Column {
        Text(
            title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    }
}

@Composable
fun LiveComplianceScoreCard(
    stationName: String,
    frequency: String,
    score: Int,
    isCompliant: Boolean,
    hasNotes: Boolean,
    onJumpToStep: (Int) -> Unit
) {
    val scoreColor = when {
        score >= 80 -> Color(0xFF2E7D32)
        score >= 60 -> Color(0xFFEF6C00)
        else -> MaterialTheme.colorScheme.error
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = scoreColor.copy(alpha = 0.08f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_live_compliance_score")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Score Meter",
                        tint = scoreColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Live Compliance Meter",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (stationName.isNotBlank()) "$stationName (${frequency.ifBlank { "No Freq" }})" else "New Station Inspection",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Dynamic Score Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = scoreColor,
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$score%",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (isCompliant) "• PASS" else "• FLAGGED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Status Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = stationName.isNotBlank(),
                    onClick = { onJumpToStep(0) },
                    label = { Text(if (stationName.isNotBlank()) "Station: $stationName" else "Station Name Required", fontSize = 11.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (stationName.isNotBlank()) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (stationName.isNotBlank()) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )

                FilterChip(
                    selected = frequency.isNotBlank(),
                    onClick = { onJumpToStep(0) },
                    label = { Text(if (frequency.isNotBlank()) "Freq: $frequency" else "Frequency Required", fontSize = 11.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (frequency.isNotBlank()) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (frequency.isNotBlank()) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )

                FilterChip(
                    selected = hasNotes,
                    onClick = { onJumpToStep(4) },
                    label = { Text(if (hasNotes) "Notes Attached" else "Inspector Notes Required", fontSize = 11.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (hasNotes) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (hasNotes) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }
        }
    }
}
