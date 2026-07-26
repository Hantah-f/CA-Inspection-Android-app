package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InspectionEntity
import com.example.ui.viewmodel.AppScreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionDetailScreen(
    inspection: InspectionEntity?,
    isAdmin: Boolean,
    onNavigate: (AppScreen) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (inspection == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val scrollState = rememberScrollState()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val df = SimpleDateFormat("EEEE, dd MMM yyyy 'at' HH:mm", Locale.getDefault())
    val formattedDate = df.format(Date(inspection.timestamp))

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Audit Log") },
            text = { Text("Are you sure you want to permanently delete the audit record for ${inspection.stationName}? This operation is irreversible.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(inspection.id)
                    },
                    modifier = Modifier.testTag("btn_confirm_delete")
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(inspection.stationName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate(AppScreen.InspectionList) },
                        modifier = Modifier.testTag("btn_back_to_list")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back Icon")
                    }
                },
                actions = {
                    if (isAdmin) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("btn_trigger_delete")
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete Audit",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compliance Overview Banner
            ComplianceHeaderBanner(inspection)

            // Station Identity Info Card
            IdentityCard(inspection, formattedDate)

            // Technical Telemetry Audit Checklist
            TelemetryChecklist(inspection)

            // Physical Hardware & GPS Details
            InfrastructureCard(inspection)

            // Full Expanded Technical Audit Specs
            TechnicalAuditDetailsCard(inspection)

            // Lead Inspector & directives remarks
            InspectorCard(inspection)
        }
    }
}

@Composable
fun ComplianceHeaderBanner(inspection: InspectionEntity) {
    val score = inspection.calculateComplianceScore()
    val isCompliant = inspection.isCompliant
    val stationType = inspection.stationType

    val bannerColor = if (isCompliant) Color(0xFFD1FAE5) else Color(0xFFFEE2E2)
    val strokeColor = if (isCompliant) Color(0xFF10B981) else Color(0xFFEF4444)
    val textColor = if (isCompliant) Color(0xFF065F46) else Color(0xFF991B1B)
    val headingText = if (isCompliant) "STATION COMPLIANT ($score%)" else "SPECTRUM VIOLATIONS DETECTED ($score%)"
    val subtext = if (isCompliant) {
        "This $stationType transmitter meets all official licensing standards and spectrum rules."
    } else {
        "One or more technical parameters operate outside statutory limits. Spectrum breach flagged."
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bannerColor)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isCompliant) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = "Status Banner Icon",
                    tint = strokeColor,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        headingText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        subtext,
                        fontSize = 11.sp,
                        color = textColor.copy(alpha = 0.9f),
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = strokeColor,
                contentColor = Color.White
            ) {
                Text(
                    text = "$score%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun IdentityCard(inspection: InspectionEntity, formattedDate: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "STATION & LICENSEE DETAILS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            DetailRow(label = "Broadcast Medium", value = if (inspection.stationType == "FM") "FM Radio (Audio Only)" else "Digital TV Video Broadcast")
            DetailRow(label = "Station Call Sign", value = inspection.stationName)
            DetailRow(label = "Spectrum Channel", value = inspection.frequencyOrChannel)
            DetailRow(label = "Official Licensee", value = inspection.licenseeName)
            DetailRow(label = "Audit Execution", value = formattedDate)

            val syncStatusText = if (inspection.isPendingSync) "Cached Locally (Offline Mode)" else "Uploaded & Synced to Central Server"
            val syncTimeText = if (inspection.lastSyncedTimestamp > 0) {
                SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(inspection.lastSyncedTimestamp))
            } else "Pending Connection"
            DetailRow(label = "Local Cache Status", value = "$syncStatusText • $syncTimeText")
        }
    }
}

@Composable
fun TelemetryChecklist(inspection: InspectionEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "RF SIGNAL & COMPLIANCE TELEMETRY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            // 1. Power check
            val powerMin = inspection.assignedPowerKw * 0.9
            val powerMax = inspection.assignedPowerKw * 1.1
            val powerOk = inspection.measuredPowerKw in powerMin..powerMax
            TelemetryParamRow(
                paramName = "Transmitter Power",
                measured = "${inspection.measuredPowerKw} kW",
                requirement = "Assigned: ${inspection.assignedPowerKw} kW (Range: ${String.format("%.2f", powerMin)} - ${String.format("%.2f", powerMax)} kW)",
                isOk = powerOk
            )

            // 2. Frequency error check
            val freqLimit = if (inspection.stationType == "FM") 75.0 else 10.0
            val freqOk = inspection.frequencyDeviationKhz <= freqLimit
            TelemetryParamRow(
                paramName = if (inspection.stationType == "FM") "Frequency Deviation" else "Carrier Offset Error",
                measured = "${inspection.frequencyDeviationKhz} kHz",
                requirement = "Statutory Max Limit: <= $freqLimit kHz",
                isOk = freqOk
            )

            // 3. Harmonic check
            val harmonicOk = inspection.harmonicAttenuationDb >= 60.0
            TelemetryParamRow(
                paramName = "Harmonic Attenuation",
                measured = "${inspection.harmonicAttenuationDb} dB",
                requirement = "Statutory Suppression: >= 60.0 dB",
                isOk = harmonicOk
            )

            // 4. Spurious check
            val spuriousOk = !inspection.hasSpuriousEmissions
            TelemetryParamRow(
                paramName = "Spurious Out-of-band",
                measured = if (inspection.hasSpuriousEmissions) "EMISSIONS DETECTED" else "Clean Spectrum",
                requirement = "Statutory Threshold: Zero Spills Allowed",
                isOk = spuriousOk
            )
        }
    }
}

@Composable
fun InfrastructureCard(inspection: InspectionEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "INFRASTRUCTURE & SITE SPECIFICS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            DetailRow(label = "Site Location", value = inspection.transmitterLocation)
            DetailRow(label = "GPS Coordinates", value = "${inspection.latitude}° N, ${inspection.longitude}° E")
            DetailRow(label = "Antenna Mast Height", value = "${inspection.antennaHeightMeters} meters")
            DetailRow(label = "Wave Polarization", value = inspection.polarization)
        }
    }
}

@Composable
fun InspectorCard(inspection: InspectionEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "AUDITOR SIGN-OFF",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Text(
                    "INSPECTOR: ${inspection.inspectorName.uppercase()}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Text(
                "Inspector's Executive Directives:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = inspection.remarks.ifBlank { "No directive notes or hardware adjustments specified during this technical spectrum audit cycle." },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun TechnicalAuditDetailsCard(inspection: InspectionEntity) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "FULL AUDIT SPECS & FINDINGS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand/Collapse",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Admin Info
                Text("ADMINISTRATIVE PARTICULARS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                DetailRow(label = "P.O. Box / Postal Code", value = "${inspection.poBox.ifBlank { "N/A" }} / ${inspection.postalCode.ifBlank { "N/A" }}")
                DetailRow(label = "Town / Area Location", value = "${inspection.town.ifBlank { "N/A" }} / ${inspection.location.ifBlank { "N/A" }}")
                DetailRow(label = "Street / Phone No", value = "${inspection.street.ifBlank { "N/A" }} / ${inspection.phone.ifBlank { "N/A" }}")

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Tower parameters
                Text("SITE TOWER PARAMETERS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                DetailRow(label = "Tower Owner / Height", value = "${inspection.towerOwner.ifBlank { "N/A" }} / ${inspection.towerHeight.ifBlank { "N/A" }}m")
                DetailRow(label = "Type of Tower", value = inspection.towerType.ifBlank { "N/A" })
                DetailRow(label = "Rust Protection", value = inspection.rustProtection.ifBlank { "N/A" })
                DetailRow(label = "Mfr / Model / Year", value = "${inspection.towerManufacturer.ifBlank { "N/A" }} / ${inspection.towerModel.ifBlank { "N/A" }} / ${inspection.towerInstallYear.ifBlank { "N/A" }}")
                DetailRow(label = "Concrete Base / Grounded", value = "${inspection.concreteBase.ifBlank { "N/A" }} / ${inspection.towerGrounded.ifBlank { "N/A" }}")
                DetailRow(label = "Lightning Protec / Aviation", value = "${inspection.lightningProtection.ifBlank { "N/A" }} / ${inspection.aviationLight.ifBlank { "N/A" }}")

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Transmitter Parameters
                Text("TRANSMITTER SYSTEM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                DetailRow(label = "Exciter Mfr / Model", value = "${inspection.exciterMfr.ifBlank { "N/A" }} / ${inspection.exciterModel.ifBlank { "N/A" }}")
                DetailRow(label = "Exciter Nom / Act Power", value = "${inspection.exciterNominalPower.ifBlank { "N/A" }}W / ${inspection.exciterActualPower.ifBlank { "N/A" }}W")
                DetailRow(label = "PA Mfr / Model / Serial", value = "${inspection.ampMfr.ifBlank { "N/A" }} / ${inspection.ampModel.ifBlank { "N/A" }} / ${inspection.ampSerial.ifBlank { "N/A" }}")
                DetailRow(label = "PA Nom / Act Power", value = "${inspection.ampNominalPower.ifBlank { "N/A" }}W / ${inspection.ampActualPower.ifBlank { "N/A" }}W")
                DetailRow(label = "Audio Limiter / Stereo Coder", value = "${inspection.internalAudioLimiter.ifBlank { "N/A" }} / ${inspection.internalStereoCoder.ifBlank { "N/A" }}")
                DetailRow(label = "RF Cavity Filter Type", value = inspection.filterType.ifBlank { "N/A" })
                DetailRow(label = "Filter Mfr / Model / Freq", value = "${inspection.filterMfr.ifBlank { "N/A" }} / ${inspection.filterModel.ifBlank { "N/A" }} / ${inspection.filterFreq.ifBlank { "N/A" }}")

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Antenna System & STL
                Text("ANTENNA SYSTEM & STL LINK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                DetailRow(label = "Antenna Mfr / Model", value = "${inspection.antennaMfr.ifBlank { "N/A" }} / ${inspection.antennaModel.ifBlank { "N/A" }}")
                DetailRow(label = "Mech / Elec Tilt / Null Fill", value = "${inspection.mechTilt.ifBlank { "N/A" }} / ${inspection.elecTilt.ifBlank { "N/A" }} / ${inspection.nullFill.ifBlank { "N/A" }}")
                DetailRow(label = "Tilt/Fill Deg & Pct", value = "Mech: ${inspection.degMechTilt.ifBlank { "0" }}° / Elec: ${inspection.degElecTilt.ifBlank { "0" }}° / Null: ${inspection.pctNullFill.ifBlank { "0" }}%")
                DetailRow(label = "Mux Loss / ERP kW", value = "${inspection.multiplexerLosses.ifBlank { "N/A" }} dB / ${inspection.erp.ifBlank { "N/A" }} kW")
                DetailRow(label = "STL Mfr / Model / Freq", value = "${inspection.stlMfr.ifBlank { "N/A" }} / ${inspection.stlModel.ifBlank { "N/A" }} / ${inspection.stlFreq.ifBlank { "N/A" }} MHz")
                DetailRow(label = "Signal Reception", value = inspection.signalDescription.ifBlank { "N/A" })

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

                // Sign-off
                Text("AUDITOR & STATION SIGN-OFF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                DetailRow(label = "Audit Observations", value = inspection.observations.ifBlank { "No physical observations noted." })
                DetailRow(label = "Tech Maintenance Personnel", value = inspection.techPersonnel.ifBlank { "N/A" })
                DetailRow(label = "Station Sign-off Contact", value = inspection.contactName.ifBlank { "N/A" })
                DetailRow(label = "Contact Address & Phone", value = "${inspection.contactAddress.ifBlank { "N/A" }} / ${inspection.contactTel.ifBlank { "N/A" }}")
                DetailRow(label = "Contact Email", value = inspection.contactEmail.ifBlank { "N/A" })
                DetailRow(label = "Contact Sign Date", value = inspection.contactSignDate.ifBlank { "N/A" })
                DetailRow(label = "Supporting CA Officer", value = inspection.caPersonnel.ifBlank { "N/A" })
                DetailRow(label = "CA Sign Date", value = inspection.caSignDate.ifBlank { "N/A" })
            } else {
                Text(
                    "Click to expand and view full regulatory compliance logs, tower parameters, amplifier telemetry, antenna gains, and broadcaster sign-off sheets.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1.5f)
        )
    }
}

@Composable
fun TelemetryParamRow(
    paramName: String,
    measured: String,
    requirement: String,
    isOk: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isOk) Color(0xFFF3FBF7) else Color(0xFFFFF5F5)
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = "Parameter compliance status icon",
            tint = if (isOk) Color(0xFF10B981) else Color(0xFFEF4444),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    paramName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    measured,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isOk) Color(0xFF047857) else Color(0xFFB91C1C)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                requirement,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}
