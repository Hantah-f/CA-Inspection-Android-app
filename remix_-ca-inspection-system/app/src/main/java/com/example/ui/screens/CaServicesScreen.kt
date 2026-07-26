package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.viewmodel.AppScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CaServiceItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val icon: ImageVector,
    val estimatedDays: String,
    val feeStructure: String,
    val keyRequirements: List<String>
)

data class CaServiceApplication(
    val trackingCode: String,
    val serviceTitle: String,
    val applicantName: String,
    val licenseeId: String,
    val status: String,
    val timestamp: Long,
    val feeAmount: String,
    val securityHash: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaServicesScreen(
    onNavigate: (AppScreen) -> Unit,
    isOnline: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Catalog, 1: Apply & Calculate, 2: Track Applications
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    // Selected service for detail modal
    var detailService by remember { mutableStateOf<CaServiceItem?>(null) }

    // Form inputs for Application
    var formApplicantName by remember { mutableStateOf("") }
    var formLicenseeId by remember { mutableStateOf("") }
    var formSelectedServiceId by remember { mutableStateOf("TYPE_APP") }
    var formDetails by remember { mutableStateOf("") }
    var lastSubmittedApplication by remember { mutableStateOf<CaServiceApplication?>(null) }

    // Sample Active Applications List
    val applicationsList = remember {
        mutableStateListOf(
            CaServiceApplication(
                trackingCode = "CA-SRV-2026-9041",
                serviceTitle = "Equipment Type Approval & Homologation",
                applicantName = "Spectrum Tech Ltd",
                licenseeId = "CA/LIC/8842",
                status = "APPROVED",
                timestamp = System.currentTimeMillis() - 86400000L * 2,
                feeAmount = "$ 450.00",
                securityHash = "CA-SEC-9041-A8F"
            ),
            CaServiceApplication(
                trackingCode = "CA-SRV-2026-7812",
                serviceTitle = "Temporary Spectrum Permit (SNG Link)",
                applicantName = "National Broadcast Network",
                licenseeId = "CA/BROAD/102",
                status = "IN LAB TEST",
                timestamp = System.currentTimeMillis() - 86400000L * 4,
                feeAmount = "$ 250.00",
                securityHash = "CA-SEC-7812-B2C"
            ),
            CaServiceApplication(
                trackingCode = "CA-SRV-2026-6190",
                serviceTitle = "USSD & Premium Short Code Allocation",
                applicantName = "FinTech Solutions Ltd",
                licenseeId = "CA/NUM/501",
                status = "PENDING REVIEW",
                timestamp = System.currentTimeMillis() - 3600000L * 5,
                feeAmount = "$ 800.00",
                securityHash = "CA-SEC-6190-C4D"
            )
        )
    }

    val serviceCatalog = remember {
        listOf(
            CaServiceItem(
                id = "TYPE_APP",
                title = "Equipment Type Approval & Homologation",
                category = "Equipment",
                description = "Certification and lab verification for cellular devices, satellite terminals, and radio transmitters before national deployment.",
                icon = Icons.Default.PhoneAndroid,
                estimatedDays = "5 - 7 Days",
                feeStructure = "$ 450 per model",
                keyRequirements = listOf(
                    "Sample test report from ISO 17025 accredited laboratory",
                    "Declaration of Conformity (DoC)",
                    "User manual and RF technical specifications brochure"
                )
            ),
            CaServiceItem(
                id = "TEMP_SPEC",
                title = "Temporary Spectrum Permit (SNG & Live Events)",
                category = "Spectrum",
                description = "Authorizes short-term frequency slots for sports broadcasts, Satellite News Gathering (SNG), and temporary microwave links.",
                icon = Icons.Default.CellTower,
                estimatedDays = "1 - 2 Days",
                feeStructure = "$ 250 / week",
                keyRequirements = listOf(
                    "Coordinates of transmission & reception sites",
                    "Transmission power and bandwidth declaration",
                    "Broadcaster license accreditation number"
                )
            ),
            CaServiceItem(
                id = "DTT_MUX",
                title = "DTT Multiplex Slot & Signal Distribution",
                category = "Broadcasting",
                description = "Slot allocation for Digital Terrestrial Television (DTT) multiplex channels and terrestrial broadcast coverage extension.",
                icon = Icons.Default.Radio,
                estimatedDays = "10 - 14 Days",
                feeStructure = "$ 1,200 annual slot fee",
                keyRequirements = listOf(
                    "Commercial Broadcasting License",
                    "Content Compliance clearance certificate",
                    "E-PG (Electronic Program Guide) technical metadata"
                )
            ),
            CaServiceItem(
                id = "SHORT_CODE",
                title = "USSD & Premium Short Code Allocation",
                category = "Numbering",
                description = "Allocation of USSD codes (*100#), 4-digit SMS short codes, toll-free numbers, and Carrier Mobile Network Codes (MNC).",
                icon = Icons.Default.ConfirmationNumber,
                estimatedDays = "3 - 5 Days",
                feeStructure = "$ 800 initial / $ 300 annual",
                keyRequirements = listOf(
                    "Mobile Network Operator interconnection agreement",
                    "Consumer protection compliance undertaking",
                    "Data privacy impact assessment (DPIA)"
                )
            ),
            CaServiceItem(
                id = "CIRT_CYBER",
                title = "National CIRT Security & Threat Telemetry",
                category = "Cybersecurity",
                description = "Registration of critical infrastructure IP ranges, SIM registration audit clearance, and CIRT incident response telemetry.",
                icon = Icons.Default.Security,
                estimatedDays = "2 - 3 Days",
                feeStructure = "Complimentary Regulatory Service",
                keyRequirements = listOf(
                    "Designated CISO contact info",
                    "Infrastructure network architecture diagram",
                    "Quarterly SIM registration audit verification logs"
                )
            ),
            CaServiceItem(
                id = "COURIER_LIC",
                title = "Postal & Courier Operator Authorization",
                category = "Courier",
                description = "Licensing for international, regional, and intra-city express courier operators and postal safety compliance.",
                icon = Icons.Default.LocalShipping,
                estimatedDays = "7 - 10 Days",
                feeStructure = "$ 650 initial license",
                keyRequirements = listOf(
                    "Proof of track-and-trace security architecture",
                    "Hazardous goods transport compliance policy",
                    "Bond deposit / security guarantee"
                )
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CA Exclusive Services",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Communications Authority Regulatory Hub",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate(AppScreen.Dashboard) },
                        modifier = Modifier.testTag("btn_back_dashboard")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Dashboard"
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isOnline) Color(0xFFDCFCE7) else Color(0xFFFFEDD5),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = if (isOnline) Color(0xFF15803D) else Color(0xFFC2410C),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isOnline) "ONLINE PORTAL" else "OFFLINE CACHE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOnline) Color(0xFF15803D) else Color(0xFFC2410C)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        },
        modifier = modifier.testTag("screen_ca_services")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tabs Bar
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFF0284C7)
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Service Catalog", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.Domain, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_ca_catalog")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Apply & Calculate", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_ca_apply")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Track Requests", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_ca_track")
                )
            }

            when (selectedTab) {
                0 -> {
                    // Catalog Tab
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Search bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search CA services, spectrum or licenses...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_search_ca_services")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category Pills
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            val categories = listOf("ALL", "Equipment", "Spectrum", "Broadcasting", "Numbering", "Cybersecurity")
                            categories.take(4).forEach { cat ->
                                val isSelected = selectedCategoryFilter == cat
                                Surface(
                                    onClick = { selectedCategoryFilter = cat },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color(0xFF0284C7) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.testTag("chip_cat_$cat")
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val filteredServices = serviceCatalog.filter { item ->
                            val matchesCat = selectedCategoryFilter == "ALL" || item.category.equals(selectedCategoryFilter, ignoreCase = true)
                            val matchesSearch = searchQuery.isEmpty() ||
                                    item.title.contains(searchQuery, ignoreCase = true) ||
                                    item.description.contains(searchQuery, ignoreCase = true)
                            matchesCat && matchesSearch
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredServices) { service ->
                                ServiceCatalogCard(
                                    service = service,
                                    onViewDetails = { detailService = service },
                                    onApplyDirect = {
                                        formSelectedServiceId = service.id
                                        selectedTab = 1
                                    }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // Apply & Calculate Tab
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF0284C7))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Receipt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .align(Alignment.Center)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Official CA Service Request Portal",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Submit authorizations online or cache offline with digital token signature",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = formApplicantName,
                                    onValueChange = { formApplicantName = it },
                                    label = { Text("Applicant / Company Name") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_ca_applicant_name")
                                )

                                OutlinedTextField(
                                    value = formLicenseeId,
                                    onValueChange = { formLicenseeId = it },
                                    label = { Text("Licensee Accreditation ID (e.g. CA/BROAD/2026)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_ca_licensee_id")
                                )

                                Text(
                                    text = "Select Service Type",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    serviceCatalog.forEach { item ->
                                        val isSelected = formSelectedServiceId == item.id
                                        Surface(
                                            onClick = { formSelectedServiceId = item.id },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) Color(0xFFE0F2FE) else Color(0xFFF1F5F9),
                                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0284C7)) else null,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = item.icon,
                                                        contentDescription = null,
                                                        tint = if (isSelected) Color(0xFF0284C7) else Color(0xFF64748B),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = item.title,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) Color(0xFF0369A1) else Color(0xFF1E293B)
                                                        )
                                                        Text(
                                                            text = "Fee: ${item.feeStructure} • Est: ${item.estimatedDays}",
                                                            fontSize = 10.sp,
                                                            color = Color(0xFF64748B)
                                                        )
                                                    }
                                                }
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0284C7),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = formDetails,
                                    onValueChange = { formDetails = it },
                                    label = { Text("Technical Specifications & Notes") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .testTag("input_ca_service_details")
                                )

                                Button(
                                    onClick = {
                                        if (formApplicantName.isBlank()) {
                                            Toast.makeText(context, "Please enter applicant name", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val selectedItem = serviceCatalog.find { it.id == formSelectedServiceId }
                                        val code = "CA-SRV-2026-${(1000..9999).random()}"
                                        val app = CaServiceApplication(
                                            trackingCode = code,
                                            serviceTitle = selectedItem?.title ?: "CA Service",
                                            applicantName = formApplicantName,
                                            licenseeId = formLicenseeId.ifEmpty { "CA/GEN/2026" },
                                            status = if (isOnline) "IN LAB TEST" else "PENDING REVIEW",
                                            timestamp = System.currentTimeMillis(),
                                            feeAmount = selectedItem?.feeStructure ?: "$ 250.00",
                                            securityHash = "CA-SEC-${(1000..9999).random()}-SEAL"
                                        )
                                        applicationsList.add(0, app)
                                        lastSubmittedApplication = app
                                        Toast.makeText(context, "CA Service Request Submitted: $code", Toast.LENGTH_LONG).show()
                                        formApplicantName = ""
                                        formDetails = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("btn_submit_ca_application")
                                ) {
                                    Icon(imageVector = Icons.Default.Verified, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Submit CA Authorization Request", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        lastSubmittedApplication?.let { app ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF15803D)
                                        )
                                        Text(
                                            text = "Application Signed & Registered!",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF15803D),
                                            fontSize = 13.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = "Tracking Code: ${app.trackingCode}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = "Security Seal: ${app.securityHash}", fontSize = 11.sp, color = Color(0xFF166534))
                                    Text(text = "Status: ${app.status} • Fee: ${app.feeAmount}", fontSize = 11.sp, color = Color(0xFF166534))
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Track Requests Tab
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "LIVE CA SERVICE APPLICATION LOGS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0284C7),
                                letterSpacing = 1.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(applicationsList) { app ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = app.trackingCode,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFF0284C7)
                                            )

                                            val statusColor = when (app.status) {
                                                "APPROVED" -> Color(0xFF15803D)
                                                "IN LAB TEST" -> Color(0xFF1D4ED8)
                                                else -> Color(0xFFC2410C)
                                            }
                                            val statusBg = when (app.status) {
                                                "APPROVED" -> Color(0xFFDCFCE7)
                                                "IN LAB TEST" -> Color(0xFFDBEAFE)
                                                else -> Color(0xFFFFEDD5)
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = statusBg
                                            ) {
                                                Text(
                                                    text = app.status,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(text = app.serviceTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
                                        Text(text = "Applicant: ${app.applicantName} (${app.licenseeId})", fontSize = 11.sp, color = Color(0xFF475569))

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Seal: ${app.securityHash}",
                                                fontSize = 10.sp,
                                                color = Color(0xFF64748B)
                                            )
                                            val formattedDate = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(app.timestamp))
                                            Text(
                                                text = formattedDate,
                                                fontSize = 10.sp,
                                                color = Color(0xFF64748B)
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
    }

    // Detail Modal Dialog
    detailService?.let { service ->
        AlertDialog(
            onDismissRequest = { detailService = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = service.icon, contentDescription = null, tint = Color(0xFF0284C7))
                    Text(text = service.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = service.description, fontSize = 12.sp, color = Color(0xFF334155))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text(text = "Processing Time", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text(text = service.estimatedDays, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                        }
                        Column {
                            Text(text = "Fee Schedule", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text(text = service.feeStructure, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                        }
                    }

                    Text(text = "Mandatory Compliance Checklist:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    service.keyRequirements.forEach { req ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(14.dp))
                            Text(text = req, fontSize = 11.sp, color = Color(0xFF475569))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        formSelectedServiceId = service.id
                        selectedTab = 1
                        detailService = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Apply for this Service", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { detailService = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ServiceCatalogCard(
    service: CaServiceItem,
    onViewDetails: () -> Unit,
    onApplyDirect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7))
                    ) {
                        Icon(
                            imageVector = service.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.Center)
                        )
                    }
                    Column {
                        Text(
                            text = service.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Text(
                                text = service.category,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = service.description,
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${service.feeStructure} • ${service.estimatedDays}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onViewDetails,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Info", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onApplyDirect,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
