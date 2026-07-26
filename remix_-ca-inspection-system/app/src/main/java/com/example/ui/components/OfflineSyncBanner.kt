package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.SyncState

@Composable
fun OfflineSyncBanner(
    isOnline: Boolean,
    isSimulatedOffline: Boolean,
    pendingSyncCount: Int,
    syncState: SyncState,
    onToggleSimulatedOffline: (Boolean) -> Unit,
    onTriggerSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerBg by animateColorAsState(
        targetValue = when {
            syncState is SyncState.Syncing -> MaterialTheme.colorScheme.primaryContainer
            !isOnline -> Color(0xFFFFF7ED) // Light amber for offline mode
            pendingSyncCount > 0 -> Color(0xFFFEF3C7) // Amber notice
            else -> Color(0xFFF0FDF4) // Light green for connected & synced
        },
        label = "bannerBg"
    )

    val borderStrokeColor by animateColorAsState(
        targetValue = when {
            syncState is SyncState.Syncing -> MaterialTheme.colorScheme.primary
            !isOnline -> Color(0xFFF97316) // Orange
            pendingSyncCount > 0 -> Color(0xFFF59E0B) // Amber
            else -> Color(0xFF10B981) // Green
        },
        label = "borderColor"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = bannerBg),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("card_offline_sync_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Status Indicator Icon & Text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (isOnline) Color(0xFF10B981) else Color(0xFFF97316)
                            )
                    )

                    Icon(
                        imageVector = when {
                            syncState is SyncState.Syncing -> Icons.Default.CloudSync
                            !isOnline -> Icons.Default.CloudOff
                            else -> Icons.Default.CloudDone
                        },
                        contentDescription = "Network Status",
                        tint = borderStrokeColor,
                        modifier = Modifier.size(20.dp)
                    )

                    Column {
                        Text(
                            text = when {
                                syncState is SyncState.Syncing -> "Auto-Syncing Remote Cache..."
                                !isOnline && isSimulatedOffline -> "Simulated Remote Area (Offline)"
                                !isOnline -> "Offline Field Mode (No Internet)"
                                pendingSyncCount > 0 -> "Online • $pendingSyncCount Unsynced Cached Record(s)"
                                else -> "Connected • All Local Inspections Synced"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = if (!isOnline) {
                                "Inspections saved locally to Room cache; auto-syncs when online."
                            } else if (pendingSyncCount > 0) {
                                "Pending cloud upload to CA Central Server database."
                            } else {
                                "Local database synchronized with Central Server."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Action Controls (Manual Sync Button & Simulated Offline Switch)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isOnline && pendingSyncCount > 0 && syncState !is SyncState.Syncing) {
                        Button(
                            onClick = onTriggerSync,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = ButtonDefaults.ContentPadding,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("btn_trigger_sync_now")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sync Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Remote Field Simulation Switch
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isSimulatedOffline) "Remote" else "Online",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSimulatedOffline) Color(0xFFC2410C) else Color(0xFF15803D)
                            )
                            Switch(
                                checked = isSimulatedOffline,
                                onCheckedChange = onToggleSimulatedOffline,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFFF97316),
                                    checkedTrackColor = Color(0xFFFFEDD5)
                                ),
                                modifier = Modifier
                                    .size(width = 34.dp, height = 20.dp)
                                    .testTag("switch_toggle_simulated_offline")
                            )
                        }
                    }
                }
            }

            // Sync Progress Indicator
            AnimatedVisibility(
                visible = syncState is SyncState.Syncing,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (syncState is SyncState.Syncing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Uploading: ${syncState.currentStationName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${syncState.currentItemIndex}/${syncState.totalItems}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val progress = syncState.currentItemIndex.toFloat() / syncState.totalItems.toFloat()
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Sync Success Banner Notice
            AnimatedVisibility(
                visible = syncState is SyncState.Success && syncState.syncedCount > 0,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (syncState is SyncState.Success) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Success",
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Auto-sync complete! ${syncState.syncedCount} cached inspection(s) uploaded to Central Server.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }
        }
    }
}
