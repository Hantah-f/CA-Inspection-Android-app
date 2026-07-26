package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.InspectionDatabase
import com.example.data.model.InspectionEntity
import com.example.data.repository.InspectionRepository
import com.example.util.NetworkConnectivityObserver
import com.example.util.OfflineSyncManager
import com.example.util.SyncState
import com.example.util.DatabaseBackupUtil
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class UserRole {
    ADMIN,
    INSPECTOR
}

data class UserSession(
    val username: String,
    val role: UserRole,
    val fullName: String
)

sealed interface AppScreen {
    object Login : AppScreen
    object Dashboard : AppScreen
    object InspectionList : AppScreen
    object CreateInspection : AppScreen
    data class InspectionDetail(val id: Long) : AppScreen
    object ExportReport : AppScreen
    object GeolocationTracker : AppScreen
    object CaServices : AppScreen
}

data class DashboardStats(
    val totalInspections: Int = 0,
    val compliantCount: Int = 0,
    val nonCompliantCount: Int = 0,
    val fmCount: Int = 0,
    val tvCount: Int = 0,
    val complianceRate: Double = 0.0,
    val powerViolationCount: Int = 0,
    val frequencyViolationCount: Int = 0,
    val harmonicViolationCount: Int = 0,
    val spuriousViolationCount: Int = 0
)

class InspectionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: InspectionRepository
    val networkObserver: NetworkConnectivityObserver
    val syncManager: OfflineSyncManager

    val isOnline: StateFlow<Boolean>
    val isSimulatedOffline: StateFlow<Boolean>
    val syncState: StateFlow<SyncState>
    val unsyncedInspections: StateFlow<List<InspectionEntity>>
    val pendingSyncCount: StateFlow<Int>

    // CA Security & Standards Dialog State
    var showCaSecurityDialog by mutableStateOf(false)

    // Inspector PIN Security Lock State
    var isSecurityPinEnabled by mutableStateOf(false)
        private set
    var securityPinCode by mutableStateOf("2026")
        private set
    var isAppLocked by mutableStateOf(false)
        private set

    fun updateSecurityPinConfig(enabled: Boolean, pin: String) {
        isSecurityPinEnabled = enabled
        if (pin.isNotBlank()) {
            securityPinCode = pin
        }
    }

    fun lockApp() {
        if (isSecurityPinEnabled) {
            isAppLocked = true
        }
    }

    fun unlockAppWithPin(inputPin: String): Boolean {
        return if (inputPin == securityPinCode) {
            isAppLocked = false
            true
        } else {
            false
        }
    }

    // Screen navigation state managed directly in ViewModel for unified backstack
    var currentScreen by mutableStateOf<AppScreen>(AppScreen.Login)
        private set

    // Authenticated user session
    var currentUser by mutableStateOf<UserSession?>(null)
        private set

    fun login(username: String, pword: String): Boolean {
        val u = username.trim().lowercase()
        val p = pword.trim()
        if (u == "admin" && p == "admin123") {
            currentUser = UserSession("admin", UserRole.ADMIN, "System Administrator")
            navigateTo(AppScreen.Dashboard)
            return true
        } else if (u == "inspector" && p == "inspector123") {
            currentUser = UserSession("inspector", UserRole.INSPECTOR, "Lead Inspector Officer")
            navigateTo(AppScreen.Dashboard)
            return true
        }
        return false
    }

    fun logout() {
        currentUser = null
        navigateTo(AppScreen.Login)
    }

    // Inspection data flows
    val allInspections: StateFlow<List<InspectionEntity>>

    // Calculated Dashboard stats
    val dashboardStats: StateFlow<DashboardStats>

    init {
        val database = InspectionDatabase.getDatabase(application)
        repository = InspectionRepository(database.inspectionDao())

        networkObserver = NetworkConnectivityObserver(application)
        syncManager = OfflineSyncManager(repository, networkObserver, viewModelScope)

        isOnline = networkObserver.isOnline
        isSimulatedOffline = networkObserver.isSimulatedOffline
        syncState = syncManager.syncState

        unsyncedInspections = repository.unsyncedInspections
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        pendingSyncCount = unsyncedInspections.map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

        allInspections = repository.allInspections
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Calculate statistics dynamically from inspections list
        dashboardStats = allInspections.map { list ->
            if (list.isEmpty()) {
                DashboardStats()
            } else {
                val total = list.size
                val compliant = list.count { it.isCompliant }
                val nonCompliant = total - compliant
                val fm = list.count { it.stationType == "FM" }
                val tv = list.count { it.stationType == "TV" }
                
                var powerViolations = 0
                var freqViolations = 0
                var harmonicViolations = 0
                var spuriousViolations = 0

                list.forEach { item ->
                    // Check individual parameter violations
                    val powerMin = item.assignedPowerKw * 0.9
                    val powerMax = item.assignedPowerKw * 1.1
                    val powerOk = item.measuredPowerKw in powerMin..powerMax
                    if (!powerOk) powerViolations++

                    val freqLimit = if (item.stationType == "FM") 75.0 else 10.0
                    val freqOk = item.frequencyDeviationKhz <= freqLimit
                    if (!freqOk) freqViolations++

                    val harmonicOk = item.harmonicAttenuationDb >= 60.0
                    if (!harmonicOk) harmonicViolations++

                    if (item.hasSpuriousEmissions) spuriousViolations++
                }

                DashboardStats(
                    totalInspections = total,
                    compliantCount = compliant,
                    nonCompliantCount = nonCompliant,
                    fmCount = fm,
                    tvCount = tv,
                    complianceRate = (compliant.toDouble() / total.toDouble()) * 100.0,
                    powerViolationCount = powerViolations,
                    frequencyViolationCount = freqViolations,
                    harmonicViolationCount = harmonicViolations,
                    spuriousViolationCount = spuriousViolations
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardStats()
        )

        // Seed data if DB is empty
        viewModelScope.launch {
            allInspections.first { true } // wait for initial emission
            if (allInspections.value.isEmpty()) {
                seedSampleData()
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    fun deleteInspection(id: Long) {
        viewModelScope.launch {
            repository.deleteInspectionById(id)
            if (currentScreen is AppScreen.InspectionDetail) {
                navigateTo(AppScreen.InspectionList)
            }
        }
    }

    fun toggleSimulatedOffline(forceOffline: Boolean) {
        networkObserver.toggleSimulatedOffline(forceOffline)
    }

    fun triggerManualSync() {
        syncManager.triggerManualSync()
    }

    fun exportDatabaseToJson(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val list = repository.getAllInspectionsList()
            val json = DatabaseBackupUtil.exportToJson(list)
            onResult(json)
        }
    }

    fun importDatabaseFromJson(jsonString: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val items = DatabaseBackupUtil.importFromJson(jsonString)
            if (items.isNotEmpty()) {
                repository.insertAll(items)
            }
            onComplete(items.size)
        }
    }

    fun saveInspection(entity: InspectionEntity) {
        viewModelScope.launch {
            val isCompliant = checkCompliance(
                stationType = entity.stationType,
                assignedPowerKw = entity.assignedPowerKw,
                measuredPowerKw = entity.measuredPowerKw,
                frequencyDeviationKhz = entity.frequencyDeviationKhz,
                harmonicAttenuationDb = entity.harmonicAttenuationDb,
                hasSpuriousEmissions = entity.hasSpuriousEmissions
            )

            val currentlyOnline = isOnline.value
            val now = System.currentTimeMillis()

            val tempEntity = entity.copy(
                isCompliant = isCompliant,
                timestamp = if (entity.timestamp > 0) entity.timestamp else now,
                isPendingSync = !currentlyOnline,
                offlineCreated = !currentlyOnline,
                lastSyncedTimestamp = if (currentlyOnline) now else 0L
            )

            val newInspection = tempEntity.copy(
                securityHash = tempEntity.computeSecurityHash()
            )

            repository.insertInspection(newInspection)

            if (currentlyOnline) {
                // Instantly sync if online
                syncManager.triggerManualSync()
            }

            navigateTo(AppScreen.InspectionList)
        }
    }

    private fun checkCompliance(
        stationType: String,
        assignedPowerKw: Double,
        measuredPowerKw: Double,
        frequencyDeviationKhz: Double,
        harmonicAttenuationDb: Double,
        hasSpuriousEmissions: Boolean
    ): Boolean {
        val powerMin = assignedPowerKw * 0.9
        val powerMax = assignedPowerKw * 1.1
        val isPowerOk = measuredPowerKw in powerMin..powerMax

        val isFreqOk = if (stationType == "FM") {
            frequencyDeviationKhz <= 75.0
        } else {
            frequencyDeviationKhz <= 10.0
        }

        val isHarmonicOk = harmonicAttenuationDb >= 60.0
        val isSpuriousOk = !hasSpuriousEmissions

        return isPowerOk && isFreqOk && isHarmonicOk && isSpuriousOk
    }

    private suspend fun seedSampleData() {
        val samples = listOf(
            InspectionEntity(
                stationName = "Metro FM",
                stationType = "FM",
                licenseeName = "State Broadcast Corp",
                frequencyOrChannel = "91.5 MHz",
                transmitterLocation = "Limuru Hill Top",
                latitude = -1.134,
                longitude = 36.643,
                assignedPowerKw = 5.0,
                measuredPowerKw = 4.9,
                frequencyDeviationKhz = 12.4,
                harmonicAttenuationDb = 68.2,
                antennaHeightMeters = 120.0,
                polarization = "Circular",
                hasSpuriousEmissions = false,
                inspectorName = "Alex Mercer",
                remarks = "Excellent operational parameters. High quality installation.",
                status = "COMPLETED",
                isCompliant = true,
                timestamp = System.currentTimeMillis() - 86400000L * 4
            ),
            InspectionEntity(
                stationName = "Capital TV",
                stationType = "TV",
                licenseeName = "Capital Media Ltd",
                frequencyOrChannel = "Ch 28",
                transmitterLocation = "Nyambene Peak",
                latitude = 0.231,
                longitude = 37.892,
                assignedPowerKw = 10.0,
                measuredPowerKw = 9.8,
                frequencyDeviationKhz = 2.5,
                harmonicAttenuationDb = 62.1,
                antennaHeightMeters = 85.0,
                polarization = "Horizontal",
                hasSpuriousEmissions = false,
                inspectorName = "Sarah Jenkins",
                remarks = "All TV pilot and power metrics are in spec.",
                status = "COMPLETED",
                isCompliant = true,
                timestamp = System.currentTimeMillis() - 86400000L * 2
            ),
            InspectionEntity(
                stationName = "Lake Breeze FM",
                stationType = "FM",
                licenseeName = "Lake Media Group",
                frequencyOrChannel = "104.2 MHz",
                transmitterLocation = "Kisumu City Complex",
                latitude = -0.102,
                longitude = 34.761,
                assignedPowerKw = 2.5,
                measuredPowerKw = 1.8, // Low power violation (72% of assigned, target is 90%+)
                frequencyDeviationKhz = 32.1,
                harmonicAttenuationDb = 65.5,
                antennaHeightMeters = 60.0,
                polarization = "Vertical",
                hasSpuriousEmissions = false,
                inspectorName = "Alex Mercer",
                remarks = "Under-power operation detected. Licensee instructed to recalibrate output stage.",
                status = "FLAGGED",
                isCompliant = false,
                timestamp = System.currentTimeMillis() - 43200000L
            ),
            InspectionEntity(
                stationName = "Voice of Safari",
                stationType = "FM",
                licenseeName = "Safari Tours Ltd",
                frequencyOrChannel = "98.9 MHz",
                transmitterLocation = "Voi Transmitter Site",
                latitude = -3.394,
                longitude = 38.567,
                assignedPowerKw = 1.0,
                measuredPowerKw = 1.05,
                frequencyDeviationKhz = 82.5, // Frequency deviation violation (>75 kHz)
                harmonicAttenuationDb = 52.0, // Harmonic attenuation violation (<60 dB)
                antennaHeightMeters = 45.0,
                polarization = "Circular",
                hasSpuriousEmissions = true, // Spurious emissions violation
                inspectorName = "Alex Mercer",
                remarks = "Multiple critical parameter violations: over-deviation, poor harmonic attenuation, spurious emissions present.",
                status = "FLAGGED",
                isCompliant = false,
                timestamp = System.currentTimeMillis() - 3600000L * 5
            ),
            InspectionEntity(
                stationName = "Coastal TV",
                stationType = "TV",
                licenseeName = "Coast Broadcast Net",
                frequencyOrChannel = "Ch 42",
                transmitterLocation = "Mazeras Towers",
                latitude = -3.961,
                longitude = 39.544,
                assignedPowerKw = 4.0,
                measuredPowerKw = 3.95,
                frequencyDeviationKhz = 1.8,
                harmonicAttenuationDb = 60.5,
                antennaHeightMeters = 110.0,
                polarization = "Horizontal",
                hasSpuriousEmissions = false,
                inspectorName = "Sarah Jenkins",
                remarks = "Broadcasting within valid limits, borderline harmonic filter performance.",
                status = "COMPLETED",
                isCompliant = true,
                timestamp = System.currentTimeMillis() - 3600000L * 2
            )
        )
        for (item in samples) {
            repository.insertInspection(item)
        }
    }
}
