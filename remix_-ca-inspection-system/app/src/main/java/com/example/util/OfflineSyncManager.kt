package com.example.util

import com.example.data.repository.InspectionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface SyncState {
    object Idle : SyncState
    data class Syncing(val currentItemIndex: Int, val totalItems: Int, val currentStationName: String) : SyncState
    data class Success(val syncedCount: Int, val timestamp: Long) : SyncState
    data class Error(val message: String) : SyncState
}

class OfflineSyncManager(
    private val repository: InspectionRepository,
    private val networkObserver: NetworkConnectivityObserver,
    private val externalScope: CoroutineScope
) {

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow<Long>(0L)
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    init {
        // Monitor network state. When transitioning to Online, automatically sync cached records!
        externalScope.launch(Dispatchers.IO) {
            networkObserver.isOnline.collectLatest { isOnline ->
                if (isOnline) {
                    val unsyncedList = repository.getUnsyncedList()
                    if (unsyncedList.isNotEmpty()) {
                        performAutoSyncInternal()
                    }
                }
            }
        }
    }

    fun triggerManualSync() {
        externalScope.launch(Dispatchers.IO) {
            performAutoSyncInternal()
        }
    }

    private suspend fun performAutoSyncInternal() {
        if (_syncState.value is SyncState.Syncing) return

        if (!networkObserver.isOnline.value) {
            _syncState.value = SyncState.Error("No network connection. Local cache will sync automatically once online.")
            return
        }

        val pendingList = repository.getUnsyncedList()
        if (pendingList.isEmpty()) {
            _syncState.value = SyncState.Success(0, System.currentTimeMillis())
            delay(3000)
            _syncState.value = SyncState.Idle
            return
        }

        val total = pendingList.size
        for ((index, item) in pendingList.withIndex()) {
            _syncState.value = SyncState.Syncing(index + 1, total, item.stationName)
            
            // Simulate cloud REST API network upload delay per record
            delay(600)

            // Mark record as synced in local Room storage
            val syncTime = System.currentTimeMillis()
            repository.markAsSynced(item.id, syncTime)
        }

        val completedTime = System.currentTimeMillis()
        _lastSyncTimestamp.value = completedTime
        _syncState.value = SyncState.Success(total, completedTime)

        // Reset state back to Idle after brief display delay
        delay(4000)
        _syncState.value = SyncState.Idle
    }
}
