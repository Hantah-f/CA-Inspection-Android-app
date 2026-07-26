package com.example.util

import com.example.data.model.InspectionEntity
import org.json.JSONArray
import org.json.JSONObject

object DatabaseBackupUtil {

    /**
     * Serializes a list of InspectionEntity records into a JSON backup payload.
     */
    fun exportToJson(inspections: List<InspectionEntity>): String {
        val root = JSONObject()
        root.put("app", "CA Spectrum Audit & Inspection")
        root.put("version", "2026.1")
        root.put("exportedAt", System.currentTimeMillis())
        root.put("recordCount", inspections.size)

        val array = JSONArray()
        for (item in inspections) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("stationName", item.stationName)
            obj.put("stationType", item.stationType)
            obj.put("licenseeName", item.licenseeName)
            obj.put("frequencyOrChannel", item.frequencyOrChannel)
            obj.put("transmitterLocation", item.transmitterLocation)
            obj.put("latitude", item.latitude)
            obj.put("longitude", item.longitude)
            obj.put("assignedPowerKw", item.assignedPowerKw)
            obj.put("measuredPowerKw", item.measuredPowerKw)
            obj.put("frequencyDeviationKhz", item.frequencyDeviationKhz)
            obj.put("harmonicAttenuationDb", item.harmonicAttenuationDb)
            obj.put("antennaHeightMeters", item.antennaHeightMeters)
            obj.put("polarization", item.polarization)
            obj.put("hasSpuriousEmissions", item.hasSpuriousEmissions)
            obj.put("inspectorName", item.inspectorName)
            obj.put("remarks", item.remarks)
            obj.put("status", item.status)
            obj.put("isCompliant", item.isCompliant)
            obj.put("timestamp", item.timestamp)
            obj.put("securityHash", item.securityHash.ifEmpty { item.computeSecurityHash() })
            obj.put("isPendingSync", item.isPendingSync)
            obj.put("lastSyncedTimestamp", item.lastSyncedTimestamp)

            array.put(obj)
        }
        root.put("inspections", array)
        return root.toString(2)
    }

    /**
     * Parses a JSON backup payload and returns a list of InspectionEntity records.
     */
    fun importFromJson(jsonString: String): List<InspectionEntity> {
        val list = mutableListOf<InspectionEntity>()
        try {
            val root = JSONObject(jsonString)
            val array = root.optJSONArray("inspections") ?: return list

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val entity = InspectionEntity(
                    id = 0, // Reset auto-increment ID to avoid primary key conflict on restore
                    stationName = obj.optString("stationName", "Unknown Station"),
                    stationType = obj.optString("stationType", "FM"),
                    licenseeName = obj.optString("licenseeName", "Licensed Broadcaster"),
                    frequencyOrChannel = obj.optString("frequencyOrChannel", "91.5 MHz"),
                    transmitterLocation = obj.optString("transmitterLocation", "Central Site"),
                    latitude = obj.optDouble("latitude", 0.0),
                    longitude = obj.optDouble("longitude", 0.0),
                    assignedPowerKw = obj.optDouble("assignedPowerKw", 5.0),
                    measuredPowerKw = obj.optDouble("measuredPowerKw", 5.0),
                    frequencyDeviationKhz = obj.optDouble("frequencyDeviationKhz", 0.0),
                    harmonicAttenuationDb = obj.optDouble("harmonicAttenuationDb", 65.0),
                    antennaHeightMeters = obj.optDouble("antennaHeightMeters", 50.0),
                    polarization = obj.optString("polarization", "Vertical"),
                    hasSpuriousEmissions = obj.optBoolean("hasSpuriousEmissions", false),
                    inspectorName = obj.optString("inspectorName", "CA Lead Inspector"),
                    remarks = obj.optString("remarks", "Imported from DB backup"),
                    status = obj.optString("status", "COMPLETED"),
                    isCompliant = obj.optBoolean("isCompliant", true),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    securityHash = obj.optString("securityHash", ""),
                    isPendingSync = obj.optBoolean("isPendingSync", false),
                    lastSyncedTimestamp = obj.optLong("lastSyncedTimestamp", System.currentTimeMillis())
                )
                list.add(entity)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
