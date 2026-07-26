package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CreateInspectionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InspectionDetailScreen
import com.example.ui.screens.InspectionListScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ExportReportScreen
import com.example.ui.screens.GeolocationTrackerScreen
import com.example.ui.screens.CaServicesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.InspectionViewModel
import com.example.ui.viewmodel.UserRole

import com.example.ui.components.CaStandardsAndSecurityDialog
import com.example.ui.screens.InspectorPinLockScreen

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: InspectionViewModel = viewModel()
        val inspections by viewModel.allInspections.collectAsStateWithLifecycle()
        val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()

        val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
        val isSimulatedOffline by viewModel.isSimulatedOffline.collectAsStateWithLifecycle()
        val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
        val syncState by viewModel.syncState.collectAsStateWithLifecycle()
        
        // CA Standards & Security Dialog
        if (viewModel.showCaSecurityDialog) {
            CaStandardsAndSecurityDialog(
                isSecurityPinEnabled = viewModel.isSecurityPinEnabled,
                securityPinCode = viewModel.securityPinCode,
                onUpdateSecurityPin = { enabled, pin ->
                    viewModel.updateSecurityPinConfig(enabled, pin)
                },
                onDismiss = { viewModel.showCaSecurityDialog = false }
            )
        }

        if (viewModel.isAppLocked) {
            InspectorPinLockScreen(
                onUnlockWithPin = { pin -> viewModel.unlockAppWithPin(pin) }
            )
        } else {
            // Handle physical Android back clicks contextually
            when (val screen = viewModel.currentScreen) {
                is AppScreen.Login -> {
                    // Let the OS handle back exit
                }
                is AppScreen.Dashboard -> {
                    // Let the OS handle back exit
                }
                is AppScreen.InspectionList -> {
                    BackHandler {
                        viewModel.navigateTo(AppScreen.Dashboard)
                    }
                }
                is AppScreen.CreateInspection -> {
                    BackHandler {
                        viewModel.navigateTo(AppScreen.Dashboard)
                    }
                }
                is AppScreen.InspectionDetail -> {
                    BackHandler {
                        viewModel.navigateTo(AppScreen.InspectionList)
                    }
                }
                is AppScreen.ExportReport -> {
                    BackHandler {
                        viewModel.navigateTo(AppScreen.Dashboard)
                    }
                }
                is AppScreen.GeolocationTracker -> {
                    BackHandler {
                        viewModel.navigateTo(AppScreen.Dashboard)
                    }
                }
                is AppScreen.CaServices -> {
                    BackHandler {
                        viewModel.navigateTo(AppScreen.Dashboard)
                    }
                }
            }

            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
              Crossfade(
                  targetState = viewModel.currentScreen,
                  modifier = Modifier
                      .fillMaxSize()
                      .padding(innerPadding),
                  label = "screen_transition"
              ) { screenState ->
                  when (screenState) {
                      is AppScreen.Login -> {
                          LoginScreen(
                              onLoginSuccess = { user, pass -> viewModel.login(user, pass) }
                          )
                      }
                      is AppScreen.Dashboard -> {
                          DashboardScreen(
                              stats = stats,
                              inspections = inspections,
                              currentUser = viewModel.currentUser,
                              isOnline = isOnline,
                              isSimulatedOffline = isSimulatedOffline,
                              pendingSyncCount = pendingSyncCount,
                              syncState = syncState,
                              onToggleSimulatedOffline = { viewModel.toggleSimulatedOffline(it) },
                              onTriggerSync = { viewModel.triggerManualSync() },
                              onOpenCaSecurityDialog = { viewModel.showCaSecurityDialog = true },
                              onLockApp = { viewModel.lockApp() },
                              onLogout = { viewModel.logout() },
                              onNavigate = { viewModel.navigateTo(it) }
                          )
                      }
                      is AppScreen.InspectionList -> {
                          InspectionListScreen(
                              inspections = inspections,
                              isOnline = isOnline,
                              isSimulatedOffline = isSimulatedOffline,
                              pendingSyncCount = pendingSyncCount,
                              syncState = syncState,
                              onToggleSimulatedOffline = { viewModel.toggleSimulatedOffline(it) },
                              onTriggerSync = { viewModel.triggerManualSync() },
                              onNavigate = { viewModel.navigateTo(it) }
                          )
                      }
                      is AppScreen.CreateInspection -> {
                          CreateInspectionScreen(
                              onSave = { entity ->
                                  viewModel.saveInspection(entity)
                              },
                              onNavigate = { viewModel.navigateTo(it) },
                              isOnline = isOnline
                          )
                      }
                      is AppScreen.InspectionDetail -> {
                          val currentInspection = inspections.find { it.id == screenState.id }
                          InspectionDetailScreen(
                              inspection = currentInspection,
                              isAdmin = viewModel.currentUser?.role == UserRole.ADMIN,
                              onNavigate = { viewModel.navigateTo(it) },
                              onDelete = { viewModel.deleteInspection(it) }
                          )
                      }
                      is AppScreen.ExportReport -> {
                          ExportReportScreen(
                              inspections = inspections,
                              onNavigate = { viewModel.navigateTo(it) },
                              onExportDatabaseJson = { callback ->
                                  viewModel.exportDatabaseToJson(callback)
                              },
                              onImportDatabaseJson = { json, callback ->
                                  viewModel.importDatabaseFromJson(json, callback)
                              }
                          )
                      }
                      is AppScreen.GeolocationTracker -> {
                          GeolocationTrackerScreen(
                              inspections = inspections,
                              onNavigate = { viewModel.navigateTo(it) }
                          )
                      }
                      is AppScreen.CaServices -> {
                          CaServicesScreen(
                              onNavigate = { viewModel.navigateTo(it) },
                              isOnline = isOnline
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
