package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.InspectionEntity
import com.example.ui.viewmodel.AppScreen
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeolocationTrackerScreen(
    inspections: List<InspectionEntity>,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Default location (e.g., Nairobi/Central Office coordinates as standard CA center)
    var currentLatitude by remember { mutableStateOf(-1.2921) }
    var currentLongitude by remember { mutableStateOf(36.8219) }
    var locationProvider by remember { mutableStateOf("Pending Permission...") }
    var isPermissionGranted by remember { mutableStateOf(false) }
    
    // Animation/Simulation States
    var isSimulating by remember { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    
    // Simulated radar sweep angle
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )
    
    // Simulated pulse radius for active radar animation
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseOutQuad),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            isPermissionGranted = true
            locationProvider = "Active GPS/Network"
        } else {
            Toast.makeText(context, "Location permission denied. Utilizing simulated GPS fallback.", Toast.LENGTH_LONG).show()
            locationProvider = "Simulated Fallback Mode"
        }
    }

    // Check existing permissions on launch
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            isPermissionGranted = true
            locationProvider = "Active GPS/Network"
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Actual Location Retrieval Logic
    LaunchedEffect(isPermissionGranted) {
        if (isPermissionGranted) {
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val providers = locationManager.getProviders(true)
                
                val locationListener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (!isSimulating) {
                            currentLatitude = location.latitude
                            currentLongitude = location.longitude
                            locationProvider = "Real-time Live GPS (${location.provider?.uppercase() ?: "GPS"})"
                        }
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                // Request fine updates first if provider exists
                val preferredProvider = when {
                    locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    else -> null
                }

                if (preferredProvider != null) {
                    val lastKnown = locationManager.getLastKnownLocation(preferredProvider)
                    if (lastKnown != null && !isSimulating) {
                        currentLatitude = lastKnown.latitude
                        currentLongitude = lastKnown.longitude
                        locationProvider = "Last Known Position (${preferredProvider.uppercase()})"
                    }
                    
                    locationManager.requestLocationUpdates(
                        preferredProvider,
                        5000L, // 5 seconds
                        5f,    // 5 meters
                        locationListener
                    )
                } else {
                    locationProvider = "Active permission, but GPS Service is disabled"
                }
            } catch (e: SecurityException) {
                locationProvider = "Location Security Exception"
            } catch (e: Exception) {
                locationProvider = "Sensor Fetch Interrupted"
            }
        }
    }

    // Simulation effect to animate GPS coordinates
    LaunchedEffect(isSimulating) {
        var angle = 0.0
        while (isSimulating) {
            // Move around the center point in an elegant oval pathway
            angle += 0.05
            currentLatitude = -1.2921 + 0.02 * sin(angle)
            currentLongitude = 36.8219 + 0.03 * cos(angle)
            locationProvider = "Active GPS Simulation Drive"
            delay(200)
        }
    }

    // Dynamic distance calculation helper
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return r * c
    }

    // Calculate proximity sorted broadcasters list
    val localizedBroadcasters = remember(inspections, currentLatitude, currentLongitude) {
        inspections.map { entity ->
            val dist = calculateDistanceKm(currentLatitude, currentLongitude, entity.latitude, entity.longitude)
            entity to dist
        }.sortedBy { it.second }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Broadcaster GPS Radar",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate(AppScreen.Dashboard) },
                        modifier = Modifier.testTag("btn_back_tracker_to_dashboard")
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Status Card showing coordinates and provider info
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSimulating) Icons.Default.DirectionsCar else Icons.Default.MyLocation,
                            contentDescription = "GPS active icon",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSimulating) "Simulated GPS active" else "Live Geolocation Tracker",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Lat: %.5f° N, Lon: %.5f° E".format(currentLatitude, currentLongitude),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Provider: $locationProvider",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    // Simulation toggle button
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Simulate GPS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = isSimulating,
                            onCheckedChange = { isSimulating = it },
                            modifier = Modifier.testTag("switch_gps_simulation")
                        )
                    }
                }
            }

            // Radar Widget displaying the nearby stations visually
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F172A) // Sleek space-midnight dark background for radar look
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Radar Canvas Drawing Section
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(150.dp)) {
                            val center = Offset(size.width / 2, size.height / 2)
                            val radius = size.width / 2

                            // 1. Draw outer radar circles
                            drawCircle(
                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                radius = radius * 0.66f,
                                center = center,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                radius = radius * 0.33f,
                                center = center,
                                style = Stroke(width = 1.dp.toPx())
                            )

                            // 2. Draw cross-hair lines
                            drawLine(
                                color = Color(0xFF10B981).copy(alpha = 0.1f),
                                start = Offset(center.x - radius, center.y),
                                end = Offset(center.x + radius, center.y),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color(0xFF10B981).copy(alpha = 0.1f),
                                start = Offset(center.x, center.y - radius),
                                end = Offset(center.x, center.y + radius),
                                strokeWidth = 1.dp.toPx()
                            )

                            // 3. Draw pulse rings
                            drawCircle(
                                color = Color(0xFF38BDF8).copy(alpha = (1f - pulseRadius).coerceIn(0f, 1f)),
                                radius = radius * pulseRadius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // 4. Draw Radar Sweep line
                            val angleRad = Math.toRadians(sweepAngle.toDouble())
                            val sweepX = center.x + radius * cos(angleRad).toFloat()
                            val sweepY = center.y + radius * sin(angleRad).toFloat()
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF10B981), Color(0xFF10B981).copy(alpha = 0f)),
                                    start = center,
                                    end = Offset(sweepX, sweepY)
                                ),
                                start = center,
                                end = Offset(sweepX, sweepY),
                                strokeWidth = 3.5.dp.toPx()
                            )

                            // 5. Draw Blip indicators for actual live transmitters in range
                            val maxRadarRangeKm = 300.0 // Representing a 300 km dynamic radar radius mapping
                            localizedBroadcasters.forEach { (broadcaster, distance) ->
                                val dy = (broadcaster.latitude - currentLatitude) * 111.0
                                val dx = (broadcaster.longitude - currentLongitude) * 111.0 * cos(Math.toRadians(currentLatitude))
                                
                                if (distance <= maxRadarRangeKm) {
                                    val scale = radius / maxRadarRangeKm
                                    val blipX = (center.x + dx * scale).toFloat()
                                    // Y is inverted in Android canvas drawing
                                    val blipY = (center.y - dy * scale).toFloat()
                                    
                                    val distFromCenter = kotlin.math.sqrt((blipX - center.x) * (blipX - center.x) + (blipY - center.y) * (blipY - center.y))
                                    if (distFromCenter <= radius) {
                                        drawCircle(
                                            color = if (broadcaster.isCompliant) Color(0xFF10B981) else Color.Red,
                                            radius = 4.5.dp.toPx(),
                                            center = Offset(blipX, blipY)
                                        )
                                        drawCircle(
                                            color = (if (broadcaster.isCompliant) Color(0xFF10B981) else Color.Red).copy(alpha = 0.35f),
                                            radius = 8.dp.toPx(),
                                            center = Offset(blipX, blipY)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Radar Stats Side Information Panel
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "RADIO SPECTRUM RADAR",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Live RF Range Active",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Closest Station is within ${"%.1f".format(localizedBroadcasters.firstOrNull()?.second ?: 0.0)} km",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF10B981), shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Transmitting Live",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color(0xFF10B981)
                            )
                        }
                    }
                }
            }

            // Closest Stations Header Title
            Text(
                "Nearby Broadcasters & Transmitters",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Localized proximity-based list / empty placeholder handling
            if (localizedBroadcasters.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = "No data active",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Live Broadcasters Registered",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Please create and save a transmitter inspection log containing valid latitude and longitude parameters to track signal range real-time on this radar screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(localizedBroadcasters) { (broadcaster, distance) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("proximity_broadcaster_${broadcaster.id}"),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Signal visual indicator
                                Surface(
                                    shape = CircleShape,
                                    color = if (broadcaster.isCompliant) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (broadcaster.stationType == "FM") Icons.Default.Radio else Icons.Default.Tv,
                                            contentDescription = "Station Type Icon",
                                            tint = if (broadcaster.isCompliant) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.error
                                            }
                                        )
                                    }
                                }

                                // Info details
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = broadcaster.stationName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Frequency/Channel: ${broadcaster.frequencyOrChannel} • Site: ${broadcaster.transmitterLocation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Distance and status badge
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${"%.1f".format(distance)} km",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (broadcaster.isCompliant) "COMPLIANT" else "WARNING",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (broadcaster.isCompliant) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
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
