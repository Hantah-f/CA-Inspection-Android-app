package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InspectionEntity
import com.example.ui.components.HardwarePermissionType
import com.example.ui.components.PermissionHardwareUtils
import com.example.ui.components.PermissionRequestSheet
import com.example.ui.components.checkPermissionStatus
import com.example.ui.viewmodel.AppScreen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SaveAlt
import com.example.util.PdfReportGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat {
    PDF,
    MARKDOWN,
    JSON,
    CSV
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportReportScreen(
    inspections: List<InspectionEntity>,
    onNavigate: (AppScreen) -> Unit,
    onExportDatabaseJson: (((String) -> Unit) -> Unit)? = null,
    onImportDatabaseJson: ((String, (Int) -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedFormat by remember { mutableStateOf(ExportFormat.PDF) }
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "FM", "TV", "NON_COMPLIANT", "COMPLIANT"
    var importJsonInput by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    var showPermissionSheet by remember { mutableStateOf(false) }

    // Filter list contextually
    val filteredInspections = remember(inspections, selectedFilter) {
        when (selectedFilter) {
            "FM" -> inspections.filter { it.stationType == "FM" }
            "TV" -> inspections.filter { it.stationType == "TV" }
            "NON_COMPLIANT" -> inspections.filter { !it.isCompliant }
            "COMPLIANT" -> inspections.filter { it.isCompliant }
            else -> inspections
        }
    }

    // Generate formatted text based on selection
    val exportedText = remember(filteredInspections, selectedFormat) {
        if (filteredInspections.isEmpty()) {
            "No inspection logs matched the selected filter criteria."
        } else {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val exportDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            when (selectedFormat) {
                ExportFormat.PDF -> {
                    val header = """===================================================
COMMUNICATIONS AUTHORITY OF KENYA
OFFICIAL TECHNICAL SPECTRUM AUDIT REPORT (PDF)
Generated on: $exportDateStr
Filter Scope: $selectedFilter
Total Audited Records: ${filteredInspections.size}
Compliant: ${filteredInspections.count { it.isCompliant }}  |  Non-Compliant: ${filteredInspections.count { !it.isCompliant }}
===================================================

[PDF DOCUMENT PREVIEW READY]
Document formatted according to official Communications Authority
technical report guidelines with A4 layout, headers, station audit tables,
technical metrics, and inspector signature blocks.

Click 'Generate PDF Report' below to render and save the file.
"""
                    val logs = filteredInspections.joinToString(separator = "\n\n") { entity ->
                        val status = if (entity.isCompliant) "✅ COMPLIANT" else "❌ NON-COMPLIANT"
                        "• ${entity.stationName} (${entity.stationType}) - $status\n  Licensee: ${entity.licenseeName}\n  Location: ${entity.transmitterLocation}\n  Power: Assigned ${entity.assignedPowerKw} kW / Measured ${entity.measuredPowerKw} kW\n  Inspector: ${entity.inspectorName}"
                    }
                    header + "\n\n" + logs
                }
                ExportFormat.JSON -> {
                    val items = filteredInspections.joinToString(separator = ",\n", prefix = "[\n", postfix = "\n]") { entity ->
                        val itemDate = dateFormat.format(Date(entity.timestamp))
                        """  {
    "id": ${entity.id},
    "stationName": "${entity.stationName.escapeJson()}",
    "stationType": "${entity.stationType.escapeJson()}",
    "licenseeName": "${entity.licenseeName.escapeJson()}",
    "frequencyOrChannel": "${entity.frequencyOrChannel.escapeJson()}",
    "transmitterLocation": "${entity.transmitterLocation.escapeJson()}",
    "coordinates": "${entity.latitude}, ${entity.longitude}",
    "assignedPowerKw": ${entity.assignedPowerKw},
    "measuredPowerKw": ${entity.measuredPowerKw},
    "isCompliant": ${entity.isCompliant},
    "remarks": "${entity.remarks.escapeJson()}",
    "inspectorName": "${entity.inspectorName.escapeJson()}",
    "timestamp": "$itemDate"
  }"""
                    }
                    items
                }
                ExportFormat.CSV -> {
                    val header = "ID,Station Name,Type,Licensee,Frequency/Channel,Location,Latitude,Longitude,Assigned Power (kW),Measured Power (kW),Compliant,Inspector,Date\n"
                    val rows = filteredInspections.joinToString(separator = "\n") { entity ->
                        val itemDate = dateFormat.format(Date(entity.timestamp))
                        val cleanStationName = entity.stationName.escapeCsv()
                        val cleanLicensee = entity.licenseeName.escapeCsv()
                        val cleanFreq = entity.frequencyOrChannel.escapeCsv()
                        val cleanLoc = entity.transmitterLocation.escapeCsv()
                        val cleanInspector = entity.inspectorName.escapeCsv()
                        "${entity.id},\"$cleanStationName\",\"${entity.stationType}\",\"$cleanLicensee\",\"$cleanFreq\",\"$cleanLoc\",${entity.latitude},${entity.longitude},${entity.assignedPowerKw},${entity.measuredPowerKw},${entity.isCompliant},\"$cleanInspector\",\"$itemDate\""
                    }
                    header + rows
                }
                ExportFormat.MARKDOWN -> {
                    val header = """# CA Compliance Field Audit Report
Generated on: $exportDateStr
Filter Mode: $selectedFilter
Total Audit Records: ${filteredInspections.size}

| Station | Type | Frequency | Location | Power (Assigned/Measured) | Compliance Status | Inspector |
|---|---|---|---|---|---|---|
"""
                    val rows = filteredInspections.joinToString(separator = "\n") { entity ->
                        val complianceStatus = if (entity.isCompliant) "✅ Compliant" else "❌ Non-Compliant"
                        "| ${entity.stationName} | ${entity.stationType} | ${entity.frequencyOrChannel} | ${entity.transmitterLocation} | ${entity.assignedPowerKw} kW / ${entity.measuredPowerKw} kW | $complianceStatus | ${entity.inspectorName} |"
                    }
                    header + rows
                }
            }
        }
    }

    if (showPermissionSheet) {
        PermissionRequestSheet(
            targetPermission = HardwarePermissionType.STORAGE,
            onDismiss = { showPermissionSheet = false },
            onPermissionGranted = { permissionType ->
                if (permissionType == HardwarePermissionType.STORAGE) {
                    if (selectedFormat == ExportFormat.PDF) {
                        PdfReportGenerator.generatePdfReport(context, filteredInspections, selectedFilter)
                    } else {
                        val fileExtension = when (selectedFormat) {
                            ExportFormat.JSON -> "json"
                            ExportFormat.CSV -> "csv"
                            ExportFormat.MARKDOWN -> "md"
                            ExportFormat.PDF -> "pdf"
                        }
                        val fileName = "CA_Audit_Report_${System.currentTimeMillis()}.$fileExtension"
                        PermissionHardwareUtils.exportReportToStorage(context, fileName, exportedText)
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Export Reports",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate(AppScreen.Dashboard) },
                        modifier = Modifier.testTag("btn_back_to_dashboard_from_export")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back Icon")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filters and Format Options Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Configure Report Export",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Filter segment selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Filter Scope:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filterOptions = listOf("ALL", "FM", "TV", "NON_COMPLIANT")
                        filterOptions.forEach { option ->
                            val label = when (option) {
                                "ALL" -> "All"
                                "FM" -> "FM Radio"
                                "TV" -> "TV Video"
                                "NON_COMPLIANT" -> "Violations"
                                else -> option
                            }
                            FilterChip(
                                selected = selectedFilter == option,
                                onClick = { selectedFilter = option },
                                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.testTag("chip_filter_$option")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Format selection segment
                    Text(
                        "Structured File Format:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExportFormat.values().forEach { format ->
                            val label = when (format) {
                                ExportFormat.PDF -> "PDF Doc"
                                ExportFormat.MARKDOWN -> "Markdown"
                                ExportFormat.JSON -> "JSON"
                                ExportFormat.CSV -> "CSV"
                            }
                            ElevatedFilterChip(
                                selected = selectedFormat == format,
                                onClick = { selectedFormat = format },
                                label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chip_format_${format.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Summary Panel & Primary Action Button
            Button(
                onClick = {
                    if (selectedFormat == ExportFormat.PDF) {
                        if (checkPermissionStatus(context, HardwarePermissionType.STORAGE.permissions)) {
                            PdfReportGenerator.generatePdfReport(context, filteredInspections, selectedFilter)
                        } else {
                            showPermissionSheet = true
                        }
                    } else {
                        if (checkPermissionStatus(context, HardwarePermissionType.STORAGE.permissions)) {
                            val fileExtension = when (selectedFormat) {
                                ExportFormat.JSON -> "json"
                                ExportFormat.CSV -> "csv"
                                ExportFormat.MARKDOWN -> "md"
                                ExportFormat.PDF -> "pdf"
                            }
                            val fileName = "CA_Audit_Report_${System.currentTimeMillis()}.$fileExtension"
                            PermissionHardwareUtils.exportReportToStorage(context, fileName, exportedText)
                        } else {
                            showPermissionSheet = true
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedFormat == ExportFormat.PDF) Color(0xFF0F172A) else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_export_action_main")
            ) {
                Icon(
                    imageVector = if (selectedFormat == ExportFormat.PDF) Icons.Default.PictureAsPdf else Icons.Default.SaveAlt,
                    contentDescription = "Export Action Icon",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedFormat == ExportFormat.PDF) "Generate & Export PDF Report" else "Export File (${selectedFormat.name})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Filtered records: ${filteredInspections.size} audits found",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Ready to report in ${selectedFormat.name} format.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    // Save to Storage File Action
                    IconButton(
                        onClick = {
                            if (selectedFormat == ExportFormat.PDF) {
                                if (checkPermissionStatus(context, HardwarePermissionType.STORAGE.permissions)) {
                                    PdfReportGenerator.generatePdfReport(context, filteredInspections, selectedFilter)
                                } else {
                                    showPermissionSheet = true
                                }
                            } else {
                                if (checkPermissionStatus(context, HardwarePermissionType.STORAGE.permissions)) {
                                    val fileExtension = when (selectedFormat) {
                                        ExportFormat.JSON -> "json"
                                        ExportFormat.CSV -> "csv"
                                        ExportFormat.MARKDOWN -> "md"
                                        ExportFormat.PDF -> "pdf"
                                    }
                                    val fileName = "CA_Audit_Report_${System.currentTimeMillis()}.$fileExtension"
                                    PermissionHardwareUtils.exportReportToStorage(context, fileName, exportedText)
                                } else {
                                    showPermissionSheet = true
                                }
                            }
                        },
                        modifier = Modifier.testTag("btn_save_report_file")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SaveAlt,
                            contentDescription = "Save Report File",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Share and Copy Row Actions
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(exportedText))
                            Toast.makeText(context, "Copied report to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("btn_copy_report")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Report Content",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, exportedText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share Inspection Report")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.testTag("btn_share_report")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Report",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Database Backup & Synchronization Link Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF1F5F9)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DATABASE BACKUP & OFFLINE RESTORE LINK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0284C7)
                        )
                    )
                    Text(
                        text = "Link local Room inspection records across inspector devices or backup to encrypted JSON DB format.",
                        fontSize = 11.sp,
                        color = Color(0xFF475569)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onExportDatabaseJson?.invoke { jsonPayload ->
                                    clipboardManager.setText(AnnotatedString(jsonPayload))
                                    Toast.makeText(context, "Full Room DB backup copied to clipboard!", Toast.LENGTH_LONG).show()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_export_db_backup")
                        ) {
                            Text("Export DB Backup", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showImportDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_import_db_backup")
                        ) {
                            Text("Restore DB", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Structured content preview box
            Text(
                "Structured Live Preview",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B) // Slate dark code background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .verticalScroll(scrollState)
                ) {
                    Text(
                        text = exportedText,
                        color = Color(0xFF38BDF8), // Cyan-blue code font
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = {
                Text(
                    text = "Restore Room Inspection Database",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Paste JSON database backup payload below to restore and link inspection records into local SQLite database:",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    OutlinedTextField(
                        value = importJsonInput,
                        onValueChange = { importJsonInput = it },
                        placeholder = { Text("Paste JSON backup payload here...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("input_db_json_import")
                    )
                    if (importMessage.isNotEmpty()) {
                        Text(
                            text = importMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (importJsonInput.isNotBlank()) {
                            onImportDatabaseJson?.invoke(importJsonInput) { count ->
                                importMessage = "✓ Restored $count inspection records successfully!"
                                importJsonInput = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Execute Database Import", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

// Helpers to sanitize input fields in CSV and JSON output safely
private fun String.escapeJson(): String {
    return this.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
}

private fun String.escapeCsv(): String {
    return this.replace("\"", "\"\"")
}
