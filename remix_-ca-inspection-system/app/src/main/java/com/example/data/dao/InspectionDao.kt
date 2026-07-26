package com.example.data.dao

import androidx.room.*
import com.example.data.model.InspectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InspectionDao {
    @Query("SELECT * FROM inspections ORDER BY timestamp DESC")
    fun getAllInspections(): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspections WHERE id = :id")
    fun getInspectionById(id: Long): Flow<InspectionEntity?>

    @Query("SELECT * FROM inspections WHERE stationType = :stationType ORDER BY timestamp DESC")
    fun getInspectionsByType(stationType: String): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspections WHERE isPendingSync = 1 ORDER BY timestamp DESC")
    fun getUnsyncedInspections(): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspections WHERE isPendingSync = 1")
    suspend fun getUnsyncedInspectionsList(): List<InspectionEntity>

    @Query("UPDATE inspections SET isPendingSync = 0, lastSyncedTimestamp = :syncedTimestamp WHERE id = :id")
    suspend fun markAsSynced(id: Long, syncedTimestamp: Long)

    @Query("UPDATE inspections SET isPendingSync = 0, lastSyncedTimestamp = :syncedTimestamp WHERE isPendingSync = 1")
    suspend fun markAllAsSynced(syncedTimestamp: Long)

    @Query("SELECT * FROM inspections WHERE stationName LIKE '%' || :query || '%' OR licenseeName LIKE '%' || :query || '%' OR frequencyOrChannel LIKE '%' || :query || '%' OR transmitterLocation LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchInspections(query: String): Flow<List<InspectionEntity>>

    @Query("SELECT * FROM inspections")
    suspend fun getAllInspectionsList(): List<InspectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(inspections: List<InspectionEntity>): List<Long>

    @Query("DELETE FROM inspections")
    suspend fun deleteAllInspections()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspection(inspection: InspectionEntity): Long

    @Update
    suspend fun updateInspection(inspection: InspectionEntity)

    @Delete
    suspend fun deleteInspection(inspection: InspectionEntity)

    @Query("DELETE FROM inspections WHERE id = :id")
    suspend fun deleteInspectionById(id: Long)
}
