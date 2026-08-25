package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CallAvatar
import com.example.ui.components.KeypadRows
import com.example.ui.theme.CallEndRed
import com.example.ui.theme.CallGreen
import com.example.util.Formatters
import com.example.viewmodel.ActiveCallState
import com.example.viewmodel.CallStatus
import com.example.viewmodel.PhoneViewModel

@Composable
fun ActiveCallScreen(
    callState: ActiveCallState,
    viewModel: PhoneViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Pulsing animation for calling status
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_transition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF020617),
                        Color(0xFF0B1329)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("active_call_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header: System Call fallback hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = {
                        launchRealPhoneCall(context, callState.phoneNumber)
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8)),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF475569)))
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("btn_switch_to_system_call")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneForwarded,
                        contentDescription = "Open in System Phone App",
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "System Dialer",
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            // Caller Info & Avatar with Pulsating Ring
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(140.dp)
                ) {
                    // Pulsing outer halo when dialing
                    if (callState.status == CallStatus.DIALING || callState.status == CallStatus.CONNECTING) {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(CallGreen.copy(alpha = 0.2f))
                        )
                    }

                    CallAvatar(
                        name = callState.contactName,
                        size = 100.dp,
                        showBorder = true,
                        borderColor = if (callState.status == CallStatus.ACTIVE) CallGreen else Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = callState.contactName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = Formatters.formatPhoneNumber(callState.phoneNumber),
                    fontSize = 16.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Call Status / Duration indicator
                val statusString = when (callState.status) {
                    CallStatus.DIALING -> "Dialing..."
                    CallStatus.CONNECTING -> "Connecting..."
                    CallStatus.ACTIVE -> {
                        if (callState.isOnHold) "Call On Hold • ${Formatters.formatDuration(callState.durationSeconds)}"
                        else "Connected • ${Formatters.formatDuration(callState.durationSeconds)}"
                    }
                    CallStatus.ENDED -> "Call Ended"
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (callState.status == CallStatus.ACTIVE) Color(0xFF1E293B) else Color(0xFF1E293B).copy(alpha = 0.6f)
                ) {
                    Text(
                        text = statusString,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (callState.isOnHold) Color(0xFFF59E0B) else if (callState.status == CallStatus.ACTIVE) CallGreen else Color(0xFFCBD5E1),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // In-Call DTMF digits display if any
                if (callState.dtmfKeys.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Keys: ${callState.dtmfKeys}",
                        fontSize = 14.sp,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // In-Call Keypad Overlay OR In-Call Control Buttons Grid
            if (callState.isKeypadOpen) {
                // In-Call Keypad
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp)),
                        color = Color(0xFF0F172A).copy(alpha = 0.9f),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KeypadRows.take(4).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    row.forEach { btn ->
                                        Surface(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape),
                                            shape = CircleShape,
                                            color = Color(0xFF1E293B),
                                            onClick = { viewModel.sendInCallDtmf(btn.digit) }
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = btn.digit.toString(),
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            TextButton(
                                onClick = { viewModel.toggleInCallKeypad() },
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text("Hide Keypad", color = Color(0xFF38BDF8))
                            }
                        }
                    }
                }
            } else {
                // Standard 2x3 Grid of In-Call Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InCallActionButton(
                            icon = if (callState.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            label = if (callState.isMuted) "Unmute" else "Mute",
                            isActive = callState.isMuted,
                            onClick = { viewModel.toggleMute() },
                            testTag = "in_call_btn_mute"
                        )

                        InCallActionButton(
                            icon = Icons.Default.Dialpad,
                            label = "Keypad",
                            isActive = callState.isKeypadOpen,
                            onClick = { viewModel.toggleInCallKeypad() },
                            testTag = "in_call_btn_keypad"
                        )

                        InCallActionButton(
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            label = "Speaker",
                            isActive = callState.isSpeakerOn,
                            onClick = { viewModel.toggleSpeaker() },
                            testTag = "in_call_btn_speaker"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InCallActionButton(
                            icon = Icons.Default.PersonAdd,
                            label = "Add call",
                            isActive = false,
                            onClick = { viewModel.toggleInCallKeypad() },
                            testTag = "in_call_btn_add_call"
                        )

                        InCallActionButton(
                            icon = if (callState.isOnHold) Icons.Default.PlayArrow else Icons.Default.Pause,
                            label = if (callState.isOnHold) "Resume" else "Hold",
                            isActive = callState.isOnHold,
                            onClick = { viewModel.toggleHold() },
                            testTag = "in_call_btn_hold"
                        )

                        InCallActionButton(
                            icon = Icons.Default.Videocam,
                            label = "Video",
                            isActive = false,
                            onClick = {},
                            testTag = "in_call_btn_video"
                        )
                    }
                }
            }

            // Bottom Section: Big Red End Call Button
            Surface(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .testTag("in_call_btn_end"),
                shape = CircleShape,
                color = CallEndRed,
                shadowElevation = 8.dp,
                onClick = { viewModel.endCall() }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "End Call",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InCallActionButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.testTag(testTag)
    ) {
        Surface(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape),
            shape = CircleShape,
            color = if (isActive) Color.White else Color(0xFF1E293B),
            onClick = onClick
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) Color(0xFF0F172A) else Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isActive) Color.White else Color(0xFF94A3B8)
        )
    }
}

private fun launchRealPhoneCall(context: Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${Uri.encode(phoneNumber)}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback
    }
}
