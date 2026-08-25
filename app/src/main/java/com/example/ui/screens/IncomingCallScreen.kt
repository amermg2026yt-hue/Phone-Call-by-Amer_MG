package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CallAvatar
import com.example.ui.theme.CallEndRed
import com.example.ui.theme.CallGreen
import com.example.util.Formatters
import com.example.viewmodel.IncomingCallState
import com.example.viewmodel.PhoneViewModel

@Composable
fun IncomingCallScreen(
    incomingState: IncomingCallState,
    viewModel: PhoneViewModel,
    modifier: Modifier = Modifier
) {
    var showQuickReplyMenu by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "ringing_transition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringing_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF064E3B),
                        Color(0xFF0F172A),
                        Color(0xFF020617)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("incoming_call_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Text(
                    text = "INCOMING CALL",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CallGreen,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(150.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(CallGreen.copy(alpha = 0.25f))
                    )

                    CallAvatar(
                        name = incomingState.callerName,
                        size = 110.dp,
                        colorHex = incomingState.avatarColorHex,
                        showBorder = true,
                        borderColor = CallGreen
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = incomingState.callerName,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = Formatters.formatPhoneNumber(incomingState.phoneNumber),
                    fontSize = 17.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
            }

            // Quick Message Option
            Box(
                contentAlignment = Alignment.Center
            ) {
                OutlinedButton(
                    onClick = { showQuickReplyMenu = true },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE2E8F0)),
                    modifier = Modifier.testTag("btn_incoming_quick_message")
                ) {
                    Icon(
                        imageVector = Icons.Default.Message,
                        contentDescription = "Quick Reply",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Quick Decline Message", fontSize = 13.sp)
                }

                DropdownMenu(
                    expanded = showQuickReplyMenu,
                    onDismissRequest = { showQuickReplyMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Can't talk now. What's up?") },
                        onClick = {
                            showQuickReplyMenu = false
                            viewModel.declineIncomingCall("Can't talk now. What's up?")
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("I'll call you right back.") },
                        onClick = {
                            showQuickReplyMenu = false
                            viewModel.declineIncomingCall("I'll call you right back.")
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("In a meeting, text me later.") },
                        onClick = {
                            showQuickReplyMenu = false
                            viewModel.declineIncomingCall("In a meeting, text me later.")
                        }
                    )
                }
            }

            // Decline & Accept Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Decline Button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .testTag("btn_decline_incoming_call"),
                        shape = CircleShape,
                        color = CallEndRed,
                        shadowElevation = 6.dp,
                        onClick = { viewModel.declineIncomingCall() }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "Decline Call",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Decline",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFEF4444)
                    )
                }

                // Accept Button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .testTag("btn_accept_incoming_call"),
                        shape = CircleShape,
                        color = CallGreen,
                        shadowElevation = 6.dp,
                        onClick = { viewModel.acceptIncomingCall() }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Accept Call",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Accept",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = CallGreen
                    )
                }
            }
        }
    }
}
