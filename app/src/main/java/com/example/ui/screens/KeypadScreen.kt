package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Contact
import com.example.ui.components.CallAvatar
import com.example.ui.components.DialPadGrid
import com.example.ui.theme.CallGreen
import com.example.util.Formatters
import com.example.viewmodel.PhoneViewModel

@Composable
fun KeypadScreen(
    viewModel: PhoneViewModel,
    modifier: Modifier = Modifier
) {
    val dialerInput by viewModel.dialerInput.collectAsStateWithLifecycle()
    val matchedContacts by viewModel.dialerMatchedContacts.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Section: Number Display & T9 Suggestions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Simulator Quick Test bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = { viewModel.simulateIncomingCall() },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("btn_test_incoming_call")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneCallback,
                        contentDescription = "Test Incoming Call",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Simulate Call",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Formatted Phone Number Display
            val formattedDisplay = if (dialerInput.isEmpty()) {
                ""
            } else {
                Formatters.formatPhoneNumber(dialerInput)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                if (dialerInput.isEmpty()) {
                    Text(
                        text = "Enter a number...",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center
                    )
                } else {
                    val fontSize = when {
                        formattedDisplay.length > 16 -> 24.sp
                        formattedDisplay.length > 12 -> 30.sp
                        else -> 36.sp
                    }
                    Text(
                        text = formattedDisplay,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.testTag("dialer_number_display")
                    )
                }
            }

            // T9 Predictive Match Suggestions Row
            AnimatedVisibility(
                visible = matchedContacts.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = "Matching Contacts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(matchedContacts, key = { it.id }) { contact ->
                            SuggestionChipItem(
                                contact = contact,
                                onClick = {
                                    viewModel.startCall(contact.name, contact.phoneNumber)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Section: Dial Pad Grid
        DialPadGrid(
            onDigitClick = { viewModel.onDialerDigit(it) },
            onDigitLongClick = { viewModel.onDialerLongPress(it) },
            onCallClick = { viewModel.startCall(number = dialerInput) },
            onBackspaceClick = { viewModel.onDialerBackspace() },
            onBackspaceLongClick = { viewModel.onDialerClear() },
            onAddContactClick = { viewModel.openAddContactDialog(prefilledPhone = dialerInput) },
            hasInput = dialerInput.isNotEmpty(),
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun SuggestionChipItem(
    contact: Contact,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("suggestion_chip_${contact.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CallAvatar(name = contact.name, size = 28.dp, colorHex = contact.avatarColorHex)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Call",
                tint = CallGreen,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
