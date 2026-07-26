package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.automirrored.filled.Logout
import com.example.ui.viewmodel.AppScreen
import com.example.ui.components.HardwarePermissionType
import com.example.ui.components.PermissionRequestSheet
import com.example.ui.viewmodel.DashboardStats
import com.example.ui.viewmodel.UserSession
import com.example.ui.viewmodel.UserRole
import com.example.data.model.InspectionEntity

import com.example.ui.components.OfflineSyncBanner
import com.example.util.SyncState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    stats: DashboardStats,
    inspections: List<InspectionEntity> = emptyList(),
    currentUser: UserSession?,
    isOnline: Boolean = true,
    isSimulatedOffline: Boolean = false,
    pendingSyncCount: Int = 0,
    syncState: SyncState = SyncState.Idle,
    onToggleSimulatedOffline: (Boolean) -> Unit = {},
    onTriggerSync: () -> Unit = {},
    onOpenCaSecurityDialog: () -> Unit = {},
    onLockApp: () -> Unit = {},
    onLogout: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showPermissionSheet by remember { mutableStateOf(false) }

    if (showPermissionSheet) {
        PermissionRequestSheet(
            onDismiss = { showPermissionSheet = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageOfRadio(),
                            contentDescription = "Radio Transmitter Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Spectrum Compliance",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenCaSecurityDialog,
                        modifier = Modifier.testTag("btn_ca_security_standards")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "CA Security & Regulations",
                            tint = Color(0xFF0284C7)
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(AppScreen.CaServices) },
                        modifier = Modifier.testTag("btn_top_ca_services")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Domain,
                            contentDescription = "CA Exclusive Services",
                            tint = Color(0xFF0284C7)
                        )
                    }
                    IconButton(
                        onClick = onLockApp,
                        modifier = Modifier.testTag("btn_lock_app")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock App Security",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showPermissionSheet = true },
                        modifier = Modifier.testTag("btn_dashboard_permissions")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Hardware Permissions",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("btn_logout")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Log Out"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Offline Caching & Sync Banner
            OfflineSyncBanner(
                isOnline = isOnline,
                isSimulatedOffline = isSimulatedOffline,
                pendingSyncCount = pendingSyncCount,
                syncState = syncState,
                onToggleSimulatedOffline = onToggleSimulatedOffline,
                onTriggerSync = onTriggerSync,
                modifier = Modifier.padding(horizontal = 0.dp)
            )

            // Hero Spectrum banner card
            HeroBanner()

            // User Session Profile Card
            currentUser?.let { session ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("user_profile_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (session.role == UserRole.ADMIN) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (session.role == UserRole.ADMIN) Icons.Default.Shield else Icons.Default.Engineering,
                                    contentDescription = "User Icon",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.fullName,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (session.role == UserRole.ADMIN) "System Administrator Role" else "Licensed Field Inspector",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }

                        Surface(
                            onClick = { showPermissionSheet = true },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("btn_profile_hardware_permissions")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Permissions",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Permissions",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Main Compliance Meter gauge card
            ComplianceMeterCard(stats.complianceRate, stats.compliantCount, stats.totalInspections)

            // Stations count metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "FM Radio",
                    value = stats.fmCount.toString(),
                    subValue = "Stations",
                    icon = Icons.Default.Radio,
                    color = Color(0xFF6366F1),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "TV Broadcast",
                    value = stats.tvCount.toString(),
                    subValue = "Transmitters",
                    icon = Icons.Default.Tv,
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
            }

            // Technical Violations summary card
            ViolationsCard(stats)

            // Main Stations Inspection Directory & CA Services Component
            MainStationsAndCaServicesDashboardComponent(
                inspections = inspections,
                onNavigate = onNavigate
            )

            // Regional Compliance Dashboard Card
            RegionalComplianceDashboardCard(inspections = inspections)

            // Navigation quick buttons
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Operational Controls",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onNavigate(AppScreen.CreateInspection) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_new_inspection"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Icon")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Inspection", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { onNavigate(AppScreen.InspectionList) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_all_inspections")
                        ) {
                            Icon(Icons.Default.History, contentDescription = "List Icon")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("All Logs", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { onNavigate(AppScreen.ExportReport) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_export_logs_dashboard"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Export Icon")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Logs & Reports", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { onNavigate(AppScreen.GeolocationTracker) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_gps_radar_dashboard"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "Radar Icon")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Live Broadcaster GPS Radar", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { onNavigate(AppScreen.CaServices) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_ca_exclusive_services_dashboard"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0284C7)
                        )
                    ) {
                        Icon(Icons.Default.Domain, contentDescription = "CA Services Icon")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CA Exclusive Regulatory Services", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HeroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1E3A8A),
                        Color(0xFF3B82F6)
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                "CA INSPECTION PORTAL",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "RF Spectrum Audit",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "FM Radio & TV Transmitter Compliance Systems",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun ComplianceMeterCard(
    rate: Double,
    compliantCount: Int,
    totalCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    "Spectrum Compliance Rate",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "All metrics matched for $compliantCount out of $totalCount stations audited. Lower frequency spill and correct output parameters ensure smooth broadcasting.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            // Canvas semi-circular gauge
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .weight(0.8f),
                contentAlignment = Alignment.Center
            ) {
                var animatedProgress by remember { mutableStateOf(0f) }
                val progressAnimation by animateFloatAsState(
                    targetValue = animatedProgress,
                    animationSpec = tween(durationMillis = 1000)
                )

                LaunchedEffect(rate) {
                    animatedProgress = if (rate.isNaN()) 0f else (rate / 100.0).toFloat()
                }

                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant

                Canvas(modifier = Modifier.size(90.dp)) {
                    // Draw backgrounds track arch
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw actual compliance sweep progress
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color(0xFFF59E0B), Color(0xFF10B981), primaryColor)
                        ),
                        startAngle = 135f,
                        sweepAngle = 270f * progressAnimation,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (rate.isNaN()) "0%" else "${rate.toInt()}%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "COMPLIANT",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (rate >= 80) Color(0xFF10B981) else Color(0xFFF59E0B)
                    )
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subValue: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = "$title Icon",
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subValue,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ViolationsCard(stats: DashboardStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Spectrum Violations Tracker",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (stats.nonCompliantCount > 0) Color(0xFFFEE2E2) else Color(0xFFD1FAE5)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (stats.nonCompliantCount > 0) "${stats.nonCompliantCount} Outstanding" else "All In Spec",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (stats.nonCompliantCount > 0) Color(0xFFEF4444) else Color(0xFF10B981)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ViolationProgressIndicator(
                    name = "Power Error",
                    count = stats.powerViolationCount,
                    total = stats.totalInspections,
                    color = Color(0xFFEF4444),
                    modifier = Modifier.weight(1f)
                )
                ViolationProgressIndicator(
                    name = "Frequency Drift",
                    count = stats.frequencyViolationCount,
                    total = stats.totalInspections,
                    color = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ViolationProgressIndicator(
                    name = "Filter Leakage",
                    count = stats.harmonicViolationCount,
                    total = stats.totalInspections,
                    color = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f)
                )
                ViolationProgressIndicator(
                    name = "Spurious Spills",
                    count = stats.spuriousViolationCount,
                    total = stats.totalInspections,
                    color = Color(0xFFEC4899),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ViolationProgressIndicator(
    name: String,
    count: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (total > 0) count.toFloat() / total.toFloat() else 0f
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "$count/$total",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (count > 0) color else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

// Helper to provide nice icons backward-compatible across targets
@Composable
fun imageOfRadio(): androidx.compose.ui.graphics.vector.ImageVector {
    return Icons.Default.Radio
}

// ----------------------------------------------------
// REGIONAL SPECTRUM COMPLIANCE DASHBOARD COMPONENTS
// ----------------------------------------------------

data class RegionalStats(
    val regionName: String,
    val totalInspections: Int,
    val compliantCount: Int,
    val complianceRate: Double,
    val fmCount: Int,
    val tvCount: Int,
    val powerComplianceRate: Double,
    val frequencyComplianceRate: Double,
    val harmonicComplianceRate: Double,
    val spuriousComplianceRate: Double
)

fun getRegion(entity: InspectionEntity): String {
    val searchStr = (entity.transmitterLocation + " " + entity.town + " " + entity.location + " " + entity.physLocation + " " + entity.physArea).lowercase()
    return when {
        searchStr.contains("limuru") || searchStr.contains("nairobi") || searchStr.contains("central") -> "Central & Nairobi"
        searchStr.contains("kisumu") || searchStr.contains("nyanza") || searchStr.contains("western") || searchStr.contains("lake") -> "Western & Nyanza"
        searchStr.contains("voi") || searchStr.contains("mazeras") || searchStr.contains("coast") || searchStr.contains("mombasa") -> "Coastal"
        searchStr.contains("nyambene") || searchStr.contains("meru") || searchStr.contains("eastern") || searchStr.contains("machakos") -> "Eastern"
        searchStr.contains("nakuru") || searchStr.contains("eldoret") || searchStr.contains("rift") -> "Rift Valley"
        else -> {
            val lat = entity.latitude
            val lng = entity.longitude
            when {
                lat < -3.5 && lng > 38.0 -> "Coastal"
                lat > -0.5 && lng > 37.0 -> "Eastern"
                lat > -0.5 && lng < 35.5 -> "Western & Nyanza"
                else -> "Central & Nairobi"
            }
        }
    }
}

@Composable
fun FilterChipCustom(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .height(38.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun RegionalComplianceDashboardCard(
    inspections: List<InspectionEntity>,
    modifier: Modifier = Modifier
) {
    var stationFilter by remember { mutableStateOf("All") }
    var selectedRegion by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = modifier.fillMaxWidth().testTag("regional_compliance_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Regional Spectrum Compliance",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Live station audit status by geographic region",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = "Analytics Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            // Station Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipCustom(
                    selected = stationFilter == "All",
                    label = "All Sites",
                    onClick = { stationFilter = "All" },
                    testTag = "chip_filter_all"
                )
                FilterChipCustom(
                    selected = stationFilter == "FM",
                    label = "FM Radio",
                    onClick = { stationFilter = "FM" },
                    testTag = "chip_filter_fm"
                )
                FilterChipCustom(
                    selected = stationFilter == "TV",
                    label = "TV Stations",
                    onClick = { stationFilter = "TV" },
                    testTag = "chip_filter_tv"
                )
            }

            // Calculations
            val standardRegions = listOf(
                "Central & Nairobi",
                "Coastal",
                "Eastern",
                "Western & Nyanza",
                "Rift Valley"
            )

            val regionalStatsList = standardRegions.map { region ->
                val regionInspections = inspections.filter { getRegion(it) == region }
                
                val filteredInspections = when (stationFilter) {
                    "FM" -> regionInspections.filter { it.stationType == "FM" }
                    "TV" -> regionInspections.filter { it.stationType == "TV" }
                    else -> regionInspections
                }
                
                val total = filteredInspections.size
                val compliant = filteredInspections.count { it.isCompliant }
                val rate = if (total > 0) (compliant.toDouble() / total.toDouble() * 100.0) else Double.NaN
                
                val fm = filteredInspections.count { it.stationType == "FM" }
                val tv = filteredInspections.count { it.stationType == "TV" }
                
                val powerOk = filteredInspections.count { it.measuredPowerKw in (it.assignedPowerKw * 0.9)..(it.assignedPowerKw * 1.1) }
                val freqOk = filteredInspections.count {
                    val limit = if (it.stationType == "FM") 75.0 else 10.0
                    it.frequencyDeviationKhz <= limit
                }
                val harmonicOk = filteredInspections.count { it.harmonicAttenuationDb >= 60.0 }
                val spuriousOk = filteredInspections.count { !it.hasSpuriousEmissions }
                
                RegionalStats(
                    regionName = region,
                    totalInspections = total,
                    compliantCount = compliant,
                    complianceRate = rate,
                    fmCount = fm,
                    tvCount = tv,
                    powerComplianceRate = if (total > 0) (powerOk.toDouble() / total * 100.0) else Double.NaN,
                    frequencyComplianceRate = if (total > 0) (freqOk.toDouble() / total * 100.0) else Double.NaN,
                    harmonicComplianceRate = if (total > 0) (harmonicOk.toDouble() / total * 100.0) else Double.NaN,
                    spuriousComplianceRate = if (total > 0) (spuriousOk.toDouble() / total * 100.0) else Double.NaN
                )
            }

            // List of Region Rows
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                regionalStatsList.forEach { regionStats ->
                    val isSelected = selectedRegion == regionStats.regionName
                    
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("region_row_${regionStats.regionName.replace(" ", "_").lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                        onClick = {
                            selectedRegion = if (isSelected) null else regionStats.regionName
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        imageVector = if (isSelected) Icons.Default.Map else Icons.Default.Place,
                                        contentDescription = "Region Icon",
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = regionStats.regionName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (regionStats.totalInspections > 0) {
                                                "${regionStats.fmCount} FM / ${regionStats.tvCount} TV audited"
                                            } else {
                                                "No audits registered for $stationFilter"
                                            },
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (regionStats.totalInspections == 0) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        ) {
                                            Text(
                                                text = "PENDING",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    Column(horizontalAlignment = Alignment.End) {
                                        val pct = regionStats.complianceRate
                                        Text(
                                            text = "${pct.toInt()}%",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = if (pct >= 90) Color(0xFF10B981) else if (pct >= 70) Color(0xFFF59E0B) else Color(0xFFEF4444)
                                        )
                                        Text(
                                            text = "COMPLIANT",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp,
                                            color = if (pct >= 90) Color(0xFF10B981) else if (pct >= 70) Color(0xFFF59E0B) else Color(0xFFEF4444)
                                        )
                                    }
                                }
                            }

                            if (regionStats.totalInspections > 0) {
                                val rateProgress = (regionStats.complianceRate / 100.0).toFloat()
                                val activeColor = if (regionStats.complianceRate >= 90) {
                                    Color(0xFF10B981)
                                } else if (regionStats.complianceRate >= 70) {
                                    Color(0xFFF59E0B)
                                } else {
                                    Color(0xFFEF4444)
                                }

                                LinearProgressIndicator(
                                    progress = { rateProgress },
                                    color = activeColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }

                            if (isSelected && regionStats.totalInspections > 0) {
                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                Text(
                                    text = "Technical Compliance Sub-metrics",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    RegionSubMetricRow(
                                        label = "Transmitter Power Output",
                                        percentage = regionStats.powerComplianceRate,
                                        color = Color(0xFF6366F1)
                                    )
                                    RegionSubMetricRow(
                                        label = "Frequency Deviation Stability",
                                        percentage = regionStats.frequencyComplianceRate,
                                        color = Color(0xFF10B981)
                                    )
                                    RegionSubMetricRow(
                                        label = "Harmonic Attenuation Control",
                                        percentage = regionStats.harmonicComplianceRate,
                                        color = Color(0xFFF59E0B)
                                    )
                                    RegionSubMetricRow(
                                        label = "Spurious Emissions Suppression",
                                        percentage = regionStats.spuriousComplianceRate,
                                        color = Color(0xFFEC4899)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RegionSubMetricRow(
    label: String,
    percentage: Double,
    color: Color
) {
    val rateProgress = if (percentage.isNaN()) 0f else (percentage / 100.0).toFloat()
    
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (percentage.isNaN()) "N/A" else "${percentage.toInt()}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        
        LinearProgressIndicator(
            progress = { rateProgress },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

// ----------------------------------------------------
// MAIN STATIONS COMPLIANCE & CA SERVICES DASHBOARD
// ----------------------------------------------------

@Composable
fun MainStationsAndCaServicesDashboardComponent(
    inspections: List<InspectionEntity>,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: All Stations, 1: FM Radio, 2: TV Broadcast, 3: Non-Compliant, 4: CA Services Hub
    var searchQuery by remember { mutableStateOf("") }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    val filteredStations = remember(inspections, selectedTab, searchQuery) {
        inspections.filter { item ->
            val matchesTab = when (selectedTab) {
                1 -> item.stationType == "FM"
                2 -> item.stationType == "TV"
                3 -> !item.isCompliant
                else -> true
            }
            val matchesSearch = searchQuery.isEmpty() ||
                    item.stationName.contains(searchQuery, ignoreCase = true) ||
                    item.licenseeName.contains(searchQuery, ignoreCase = true) ||
                    item.frequencyOrChannel.contains(searchQuery, ignoreCase = true) ||
                    item.transmitterLocation.contains(searchQuery, ignoreCase = true)
            matchesTab && matchesSearch
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("main_stations_ca_services_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0284C7),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CellTower,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "Station Directory & CA Services",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Live FM/TV station compliance status & CA regulatory services",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = { onNavigate(AppScreen.CaServices) },
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE0F2FE),
                    modifier = Modifier.testTag("btn_open_ca_services_hub")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Domain,
                            contentDescription = null,
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "CA Portal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0284C7)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            // Scrollable Tab Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipCustom(
                    selected = selectedTab == 0,
                    label = "All (${inspections.size})",
                    onClick = { selectedTab = 0 },
                    testTag = "tab_stations_all"
                )
                FilterChipCustom(
                    selected = selectedTab == 1,
                    label = "FM (${inspections.count { it.stationType == "FM" }})",
                    onClick = { selectedTab = 1 },
                    testTag = "tab_stations_fm"
                )
                FilterChipCustom(
                    selected = selectedTab == 2,
                    label = "TV (${inspections.count { it.stationType == "TV" }})",
                    onClick = { selectedTab = 2 },
                    testTag = "tab_stations_tv"
                )
                FilterChipCustom(
                    selected = selectedTab == 3,
                    label = "Violations (${inspections.count { !it.isCompliant }})",
                    onClick = { selectedTab = 3 },
                    testTag = "tab_stations_violations"
                )
                FilterChipCustom(
                    selected = selectedTab == 4,
                    label = "CA Services",
                    onClick = { selectedTab = 4 },
                    testTag = "tab_ca_services_embedded"
                )
            }

            if (selectedTab != 4) {
                // Search Input for Stations
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search station name, frequency, location...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("input_search_stations_dashboard")
                )

                if (filteredStations.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No station inspection records match current filter.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredStations.take(6).forEach { station ->
                            StationInspectionCardItem(
                                station = station,
                                dateFormat = dateFormat,
                                onViewDetail = { onNavigate(AppScreen.InspectionDetail(station.id)) },
                                onLinkCaService = { onNavigate(AppScreen.CaServices) }
                            )
                        }

                        if (filteredStations.size > 6) {
                            TextButton(
                                onClick = { onNavigate(AppScreen.InspectionList) },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "View All ${filteredStations.size} Station Records →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }
                        }
                    }
                }
            } else {
                // CA Services Hub Panel inside Dashboard
                EmbeddedCaServicesHubPanel(
                    onNavigate = onNavigate
                )
            }
        }
    }
}

@Composable
private fun StationInspectionCardItem(
    station: InspectionEntity,
    dateFormat: SimpleDateFormat,
    onViewDetail: () -> Unit,
    onLinkCaService: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("station_card_${station.id}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (station.isCompliant) Color(0xFF22C55E).copy(alpha = 0.3f) else Color(0xFFEF4444).copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (station.stationType == "FM") Color(0xFF6366F1) else Color(0xFF10B981),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (station.stationType == "FM") Icons.Default.Radio else Icons.Default.Tv,
                                contentDescription = station.stationType,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = station.stationName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${station.licenseeName} • ${station.frequencyOrChannel}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Compliance Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (station.isCompliant) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                ) {
                    Text(
                        text = if (station.isCompliant) "COMPLIANT" else "NON-COMPLIANT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (station.isCompliant) Color(0xFF15803D) else Color(0xFFB91C1C),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = station.transmitterLocation,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    val dateStr = try {
                        dateFormat.format(Date(station.timestamp))
                    } catch (e: Exception) {
                        "Recent Audit"
                    }
                    Text(
                        text = "Last Audit: $dateStr",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Power & Frequency Technical Summary Pills + Link CA Service
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Power: ${station.measuredPowerKw} kW / ${station.assignedPowerKw} kW",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Dev: ${station.frequencyDeviationKhz} kHz",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Link CA Service",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    modifier = Modifier
                        .clickable { onLinkCaService() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )

                Text(
                    text = "View Audit",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onViewDetail() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun EmbeddedCaServicesHubPanel(
    onNavigate: (AppScreen) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Communications Authority (CA) Regulatory Services Hub",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF0369A1)
                )
                Text(
                    text = "Request type approvals, spectrum permits, DTT slot allocations, and CIRT incident telemetry directly tied to station compliance records.",
                    fontSize = 11.sp,
                    color = Color(0xFF334155)
                )
            }
        }

        val services = listOf(
            Triple("Equipment Type Approval & Homologation", "Lab verification for transmitter units & cellular equipment", Icons.Default.PhoneAndroid),
            Triple("Temporary Spectrum Permit (SNG Links)", "Short term frequency permits for live OB vans and broadcast events", Icons.Default.CellTower),
            Triple("DTT Multiplex Channel Slot Allocation", "Terrestrial TV channel distribution and multiplex slot licensing", Icons.Default.Radio),
            Triple("USSD & Premium Short Code Allocation", "Short codes (*100#), toll-free numbers, and MNC allocations", Icons.Default.ConfirmationNumber),
            Triple("National CIRT Security & Telemetry", "Infrastructure IP range registration and threat audit clearance", Icons.Default.Security),
            Triple("Postal & Courier Operator Authorization", "Express courier licensing and postal safety compliance", Icons.Default.LocalShipping)
        )

        services.forEach { (title, desc, icon) ->
            Surface(
                onClick = { onNavigate(AppScreen.CaServices) },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp))
                        Column {
                            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = desc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Button(
                        onClick = { onNavigate(AppScreen.CaServices) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Apply", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
