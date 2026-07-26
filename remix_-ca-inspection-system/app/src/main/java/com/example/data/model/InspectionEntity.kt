package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inspections",
    indices = [
        Index(value = ["stationType"]),
        Index(value = ["isPendingSync"]),
        Index(value = ["isCompliant"]),
        Index(value = ["timestamp"])
    ]
)
data class InspectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stationName: String,
    val stationType: String, // "FM" or "TV"
    val licenseeName: String,
    val frequencyOrChannel: String, // e.g., "91.5 MHz" or "Ch 21"
    val transmitterLocation: String,
    val latitude: Double,
    val longitude: Double,
    val assignedPowerKw: Double,
    val measuredPowerKw: Double,
    val frequencyDeviationKhz: Double, // kHz (frequency error/deviation)
    val harmonicAttenuationDb: Double, // dB
    val antennaHeightMeters: Double,
    val polarization: String, // "Horizontal", "Vertical", "Circular"
    val hasSpuriousEmissions: Boolean,
    val inspectorName: String,
    val remarks: String,
    val status: String, // "COMPLETED", "DRAFT", "FLAGGED"
    val isCompliant: Boolean,
    val timestamp: Long = System.currentTimeMillis(),

    // Step 1: Admin Info
    val poBox: String = "",
    val postalCode: String = "",
    val town: String = "",
    val location: String = "",
    val street: String = "",
    val phone: String = "",

    // Step 2: General & Tower
    val physLocation: String = "",
    val physStreet: String = "",
    val physArea: String = "",
    val altitude: String = "",
    val landOwner: String = "",
    val otherTelecom: String = "",
    val otherTelecomElaborate: String = "",
    val towerOwner: String = "",
    val towerHeight: String = "",
    val towerAboveRoof: String = "",
    val buildingHeight: String = "",
    val towerType: String = "",
    val rustProtection: String = "", // Comma-separated or serialized
    val towerInstallYear: String = "",
    val towerManufacturer: String = "",
    val towerModel: String = "",
    val maxWindLoad: String = "",
    val maxLoadCharge: String = "",
    val towerInsurance: String = "",
    val insurerName: String = "",
    val concreteBase: String = "",
    val lightningProtection: String = "",
    val towerGrounded: String = "",
    val aviationLight: String = "",
    val otherAntennas: String = "",
    val otherAntennasElaborate: String = "",

    // Step 3: Transmitter
    val exciterMfr: String = "",
    val exciterModel: String = "",
    val exciterSerial: String = "",
    val exciterNominalPower: String = "",
    val exciterActualPower: String = "",
    val ampMfr: String = "",
    val ampModel: String = "",
    val ampSerial: String = "",
    val ampNominalPower: String = "",
    val ampActualPower: String = "",
    val rfConnector: String = "",
    val freqRange: String = "",
    val freqStability: String = "",
    val spuriousEmission: String = "",
    val internalAudioLimiter: String = "",
    val internalStereoCoder: String = "",
    val transmitBandwidth: String = "",
    val filterType: String = "",
    val filterMfr: String = "",
    val filterModel: String = "",
    val filterSerial: String = "",
    val filterFreq: String = "",

    // Step 4: Antenna System & STL
    val antennaType: String = "",
    val antennaMfr: String = "",
    val antennaModel: String = "",
    val horizontalPattern: String = "",
    val beamWidth: String = "",
    val azimuthMaxGain: String = "",
    val mechTilt: String = "",
    val elecTilt: String = "",
    val nullFill: String = "",
    val degMechTilt: String = "",
    val degElecTilt: String = "",
    val pctNullFill: String = "",
    val antennaGain: String = "",
    val antennaLosses: String = "",
    val feederLosses: String = "",
    val multiplexerLosses: String = "",
    val erp: String = "",
    val stlMfr: String = "",
    val stlModel: String = "",
    val stlSerial: String = "",
    val stlFreq: String = "",
    val stlPolarization: String = "",
    val signalDescription: String = "",

    // Step 5: Other Info
    val observations: String = "",
    val techPersonnel: String = "",
    val contactName: String = "",
    val contactAddress: String = "",
    val contactTel: String = "",
    val contactEmail: String = "",
    val contactSignDate: String = "",
    val caPersonnel: String = "",
    val caSignDate: String = "",

    // Offline Caching & Sync Tracking
    val isPendingSync: Boolean = false,
    val lastSyncedTimestamp: Long = 0L,
    val offlineCreated: Boolean = false,

    // CA Security & Anti-Tamper Digital Audit Trail
    val securityHash: String = ""
) {
    /**
     * Generates a CA digital security signature hash for anti-tamper audit verification.
     */
    fun computeSecurityHash(): String {
        val rawData = "$id|$stationName|$frequencyOrChannel|$assignedPowerKw|$measuredPowerKw|$inspectorName|$timestamp|$isCompliant"
        val bytes = rawData.toByteArray(Charsets.UTF_8)
        var hash = 0L
        for (b in bytes) {
            hash = (hash * 31 + (b.toInt() and 0xFF)) and 0x7FFFFFFFFFFFFFFF
        }
        return "CA-SEC-2026-${hash.toString(16).uppercase()}"
    }

    /**
     * Calculates dynamic compliance percentage score (0 - 100%).
     */
    fun calculateComplianceScore(): Int {
        var score = 100
        if (assignedPowerKw > 0) {
            val powerMin = assignedPowerKw * 0.9
            val powerMax = assignedPowerKw * 1.1
            if (measuredPowerKw !in powerMin..powerMax) {
                val diffPct = Math.abs(measuredPowerKw - assignedPowerKw) / assignedPowerKw
                score -= (diffPct * 100).toInt().coerceIn(15, 30)
            }
        }
        val freqLimit = if (stationType == "FM") 75.0 else 10.0
        if (frequencyDeviationKhz > freqLimit) {
            val excess = frequencyDeviationKhz - freqLimit
            score -= (excess * 0.5).toInt().coerceIn(15, 30)
        }
        if (harmonicAttenuationDb < 60.0) {
            val deficit = 60.0 - harmonicAttenuationDb
            score -= (deficit * 2).toInt().coerceIn(10, 25)
        }
        if (hasSpuriousEmissions) {
            score -= 20
        }
        return score.coerceIn(0, 100)
    }
}

