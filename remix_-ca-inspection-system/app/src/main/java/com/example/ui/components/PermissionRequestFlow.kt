package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.CalendarContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import java.io.File
import java.util.Calendar

/**
import android.os.Environment
*/

enum class HardwarePermissionType(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val permissions: Array<String>
) {
    CAMERA(
        title = "Camera Hardware",
        description = "Capture photo documentation of transmitters, antenna towers, and spectrum analyzer screens.",
        icon = Icons.Default.CameraAlt,
        permissions = arrayOf(Manifest.permission.CAMERA)
    ),
    STORAGE(
        title = "Storage & Files",
        description = "Save and export official compliance audit reports (PDF, CSV, JSON) to local device storage.",
        icon = Icons.Default.Folder,
        permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    ),
    CALENDAR(
        title = "Device Calendar",
        description = "Schedule field audits, set recurring re-inspection reminders, and sync with inspector calendars.",
        icon = Icons.Default.Event,
        permissions = arrayOf(
            Manifest.permission.READ_CALENDAR,
            Manifest.permission.WRITE_CALENDAR
        )
    ),
    LOCATION(
        title = "GPS Geolocation",
        description = "Record precise latitude/longitude coordinates and verify transmitter site locations.",
        icon = Icons.Default.MyLocation,
        permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
}

fun checkPermissionStatus(context: Context, permissions: Array<String>): Boolean {
    return permissions.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionRequestSheet(
    onDismiss: () -> Unit,
    targetPermission: HardwarePermissionType? = null,
    onPermissionGranted: ((HardwarePermissionType) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionStates by remember {
        mutableStateOf(
            HardwarePermissionType.values().associateWith { permission ->
                checkPermissionStatus(context, permission.permissions)
            }
        )
    }

    var selectedTypeForRequest by remember { mutableStateOf<HardwarePermissionType?>(targetPermission) }

    // Launcher for requesting dynamic permissions
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val currentTarget = selectedTypeForRequest
        if (currentTarget != null) {
            val allGranted = currentTarget.permissions.all { results[it] == true }
            permissionStates = permissionStates.toMutableMap().apply {
                put(currentTarget, checkPermissionStatus(context, currentTarget.permissions))
            }
            if (allGranted) {
                Toast.makeText(context, "${currentTarget.title} permission granted!", Toast.LENGTH_SHORT).show()
                onPermissionGranted?.invoke(currentTarget)
            } else {
                Toast.makeText(context, "${currentTarget.title} permission denied.", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Update all states
            permissionStates = HardwarePermissionType.values().associateWith { permission ->
                checkPermissionStatus(context, permission.permissions)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp)
                .testTag("dialog_hardware_permissions")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Security Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Device Access & Security",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "CA Technical Audit System Access Flow",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_permission_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Text(
                    text = "Grant hardware access to safely capture photos, schedule audits, export reports, and record coordinates.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )

                // Cards for each Permission Type
                HardwarePermissionType.values().forEach { permissionType ->
                    val isGranted = permissionStates[permissionType] == true

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isGranted) {
                                Color(0xFF10B981).copy(alpha = 0.08f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("permission_card_${permissionType.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isGranted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = permissionType.icon,
                                                contentDescription = permissionType.title,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = permissionType.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isGranted) Color(0xFF10B981) else Color(0xFFEF4444))
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isGranted) "Granted & Active" else "Access Required",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isGranted) Color(0xFF10B981) else Color(0xFFEF4444)
                                            )
                                        }
                                    }
                                }

                                if (!isGranted) {
                                    Button(
                                        onClick = {
                                            selectedTypeForRequest = permissionType
                                            requestPermissionLauncher.launch(permissionType.permissions)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .height(34.dp)
                                            .testTag("btn_grant_${permissionType.name.lowercase()}")
                                    ) {
                                        Text("Grant", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Granted",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Text(
                                text = permissionType.description,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Action Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_permission_done")
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Utility functions to trigger real Android hardware actions safely after permission checks:
 */
object PermissionHardwareUtils {

    /**
     * Safely schedules an inspection event in the device Calendar app.
     */
    fun scheduleInspectionInCalendar(
        context: Context,
        stationName: String,
        location: String,
        scheduledTimeInMillis: Long = System.currentTimeMillis() + 86400000L // default tomorrow
    ) {
        val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "CA Field Inspection: $stationName")
            putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            putExtra(CalendarContract.Events.DESCRIPTION, "Official Communications Authority Spectrum Audit for $stationName.")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, scheduledTimeInMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, scheduledTimeInMillis + 3600000L) // 1 hour duration
        }
        try {
            context.startActivity(calendarIntent)
            Toast.makeText(context, "Opening Calendar to add audit schedule...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Calendar application unavailable on this device.", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Export report data to public download folder safely.
     */
    fun exportReportToStorage(
        context: Context,
        fileName: String,
        content: String
    ): Boolean {
        return try {
            val downloadsDir = context.getExternalFilesDir(null) ?: context.filesDir
            val reportFile = File(downloadsDir, fileName)
            reportFile.writeText(content)
            Toast.makeText(context, "Report saved to ${reportFile.absolutePath}", Toast.LENGTH_LONG).show()
            true
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to save report: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }
}
