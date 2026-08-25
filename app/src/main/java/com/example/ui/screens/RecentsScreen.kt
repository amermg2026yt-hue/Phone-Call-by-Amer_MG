package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.ui.components.CallLogItemRow
import com.example.ui.theme.MissedRed
import com.example.util.Formatters
import com.example.viewmodel.PhoneViewModel
import com.example.viewmodel.RecentsFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentsScreen(
    viewModel: PhoneViewModel,
    modifier: Modifier = Modifier
) {
    val callLogs by viewModel.allCallLogs.collectAsStateWithLifecycle()
    val currentFilter by viewModel.recentsFilter.collectAsStateWithLifecycle()

    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var selectedCallLogForAction by remember { mutableStateOf<CallLogItem?>(null) }

    val filteredLogs = remember(callLogs, currentFilter) {
        when (currentFilter) {
            RecentsFilter.ALL -> callLogs
            RecentsFilter.MISSED -> callLogs.filter { it.callType == CallType.MISSED }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recents",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (callLogs.isNotEmpty()) {
                IconButton(
                    onClick = { showClearConfirmDialog = true },
                    modifier = Modifier.testTag("btn_clear_call_history")
                ) {
                    Icon(
                        imageVector = Icons.Default.ClearAll,
                        contentDescription = "Clear call history",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Filter Chips (All / Missed)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = currentFilter == RecentsFilter.ALL,
                onClick = { viewModel.setRecentsFilter(RecentsFilter.ALL) },
                label = { Text("All Calls (${callLogs.size})") },
                modifier = Modifier.testTag("filter_all_calls")
            )

            val missedCount = callLogs.count { it.callType == CallType.MISSED }
            FilterChip(
                selected = currentFilter == RecentsFilter.MISSED,
                onClick = { viewModel.setRecentsFilter(RecentsFilter.MISSED) },
                label = { Text("Missed ($missedCount)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MissedRed.copy(alpha = 0.15f),
                    selectedLabelColor = MissedRed
                ),
                modifier = Modifier.testTag("filter_missed_calls")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Logs List or Empty State
        if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PhoneMissed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (currentFilter == RecentsFilter.MISSED) "No missed calls" else "No recent calls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Calls you make or receive will show up here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(filteredLogs, key = { it.id }) { logItem ->
                    CallLogItemRow(
                        callLog = logItem,
                        onRowClick = {
                            viewModel.startCall(logItem.callerName, logItem.phoneNumber)
                        },
                        onCallClick = {
                            viewModel.startCall(logItem.callerName, logItem.phoneNumber)
                        },
                        onInfoClick = {
                            selectedCallLogForAction = logItem
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    // Call Log Item Detail / Delete Bottom Sheet
    selectedCallLogForAction?.let { logItem ->
        ModalBottomSheet(
            onDismissRequest = { selectedCallLogForAction = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = logItem.callerName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = Formatters.formatPhoneNumber(logItem.phoneNumber),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${logItem.callType.name} • ${Formatters.formatRelativeTime(logItem.timestamp)}" +
                            if (logItem.durationSeconds > 0) " (${Formatters.formatDuration(logItem.durationSeconds)})" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            selectedCallLogForAction = null
                            viewModel.startCall(logItem.callerName, logItem.phoneNumber)
                        },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Call Back")
                    }

                    OutlinedButton(
                        onClick = {
                            selectedCallLogForAction = null
                            viewModel.openAddContactDialog(prefilledPhone = logItem.phoneNumber)
                        },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Add Contact")
                    }

                    FilledTonalButton(
                        onClick = {
                            val target = selectedCallLogForAction
                            selectedCallLogForAction = null
                            if (target != null) {
                                viewModel.deleteCallLog(target)
                            }
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }

    // Clear Confirmation Dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Clear Call History?") },
            text = { Text("This will remove all recent call records permanently.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllCallLogs()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
