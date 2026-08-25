package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.ui.theme.CallGreen
import com.example.ui.theme.IncomingGreen
import com.example.ui.theme.MissedRed
import com.example.ui.theme.OutgoingBlue
import com.example.util.Formatters

@Composable
fun CallLogItemRow(
    callLog: CallLogItem,
    onRowClick: () -> Unit,
    onCallClick: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onRowClick)
            .testTag("call_log_item_${callLog.id}"),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Direction Icon & Avatar
            Box(contentAlignment = Alignment.BottomEnd) {
                CallAvatar(
                    name = callLog.callerName,
                    size = 46.dp
                )
                // Direction badge overlay
                Surface(
                    modifier = Modifier.size(18.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val (icon, tint) = when (callLog.callType) {
                            CallType.INCOMING -> Pair(Icons.AutoMirrored.Filled.CallReceived, IncomingGreen)
                            CallType.OUTGOING -> Pair(Icons.AutoMirrored.Filled.CallMade, OutgoingBlue)
                            CallType.MISSED -> Pair(Icons.AutoMirrored.Filled.CallMissed, MissedRed)
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = callLog.callType.name,
                            tint = tint,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = callLog.callerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (callLog.callType == CallType.MISSED) MissedRed else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusText = when (callLog.callType) {
                        CallType.INCOMING -> "Incoming"
                        CallType.OUTGOING -> "Outgoing"
                        CallType.MISSED -> "Missed call"
                    }
                    val durationText = if (callLog.durationSeconds > 0) {
                        " • ${Formatters.formatDuration(callLog.durationSeconds)}"
                    } else ""

                    Text(
                        text = "$statusText$durationText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Timestamp
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = Formatters.formatRelativeTime(callLog.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    IconButton(
                        onClick = onInfoClick,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("call_log_info_${callLog.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Call info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onCallClick,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("call_log_call_${callLog.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call back",
                            tint = CallGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
