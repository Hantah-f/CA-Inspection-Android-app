package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NetworkConnectivityObserver(context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isRealNetworkConnected = MutableStateFlow(checkInitialConnection())
    val isRealNetworkConnected: StateFlow<Boolean> = _isRealNetworkConnected.asStateFlow()

    // Simulated offline override for field testing in remote areas
    private val _isSimulatedOffline = MutableStateFlow(false)
    val isSimulatedOffline: StateFlow<Boolean> = _isSimulatedOffline.asStateFlow()

    // Combined effective connection state
    private val _isOnline = MutableStateFlow(calculateEffectiveOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isRealNetworkConnected.value = true
            updateEffectiveState()
        }

        override fun onLost(network: Network) {
            _isRealNetworkConnected.value = false
            updateEffectiveState()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            _isRealNetworkConnected.value = hasInternet
            updateEffectiveState()
        }
    }

    init {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        try {
            connectivityManager.registerNetworkCallback(request, networkCallback)
        } catch (e: Exception) {
            // Fallback for safety in restricted sandbox environments
            _isRealNetworkConnected.value = true
        }
        updateEffectiveState()
    }

    fun toggleSimulatedOffline(forceOffline: Boolean) {
        _isSimulatedOffline.value = forceOffline
        updateEffectiveState()
    }

    private fun checkInitialConnection(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun calculateEffectiveOnline(): Boolean {
        return _isRealNetworkConnected.value && !_isSimulatedOffline.value
    }

    private fun updateEffectiveState() {
        _isOnline.value = calculateEffectiveOnline()
    }
}
