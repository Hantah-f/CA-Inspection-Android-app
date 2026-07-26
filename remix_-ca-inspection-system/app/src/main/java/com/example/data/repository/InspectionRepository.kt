package com.example.data.repository

import com.example.data.dao.InspectionDao
import com.example.data.model.InspectionEntity
import kotlinx.coroutines.flow.Flow

class InspectionRepository(private val inspectionDao: InspectionDao) {
    val allInspections: Flow<List<InspectionEntity>> = inspectionDao.getAllInspections()
    val unsyncedInspections: Flow<List<InspectionEntity>> = inspectionDao.getUnsyncedInspections()

    suspend fun getUnsyncedList(): List<InspectionEntity> = inspectionDao.getUnsyncedInspectionsList()

    suspend fun markAsSynced(id: Long, syncedTime: Long = System.currentTimeMillis()) {
        inspectionDao.markAsSynced(id, syncedTime)
    }

    suspend fun markAllAsSynced(syncedTime: Long = System.currentTimeMillis()) {
        inspectionDao.markAllAsSynced(syncedTime)
    }

    fun getInspectionById(id: Long): Flow<InspectionEntity?> = inspectionDao.getInspectionById(id)

    fun getInspectionsByType(stationType: String): Flow<List<InspectionEntity>> =
        inspectionDao.getInspectionsByType(stationType)

    fun searchInspections(query: String): Flow<List<InspectionEntity>> =
        inspectionDao.searchInspections(query)

    suspend fun getAllInspectionsList(): List<InspectionEntity> =
        inspectionDao.getAllInspectionsList()

    suspend fun insertAll(inspections: List<InspectionEntity>): List<Long> =
        inspectionDao.insertAll(inspections)

    suspend fun deleteAllInspections() =
        inspectionDao.deleteAllInspections()

    suspend fun insertInspection(inspection: InspectionEntity): Long {
        return inspectionDao.insertInspection(inspection)
    }

    suspend fun updateInspection(inspection: InspectionEntity) {
        inspectionDao.updateInspection(inspection)
    }

    suspend fun deleteInspection(inspection: InspectionEntity) {
        inspectionDao.deleteInspection(inspection)
    }

    suspend fun deleteInspectionById(id: Long) {
        inspectionDao.deleteInspectionById(id)
    }
}
