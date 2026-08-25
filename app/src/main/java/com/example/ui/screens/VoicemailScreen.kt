package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.VoicemailItemRow
import com.example.ui.theme.DialTeal
import com.example.viewmodel.PhoneViewModel

@Composable
fun VoicemailScreen(
    viewModel: PhoneViewModel,
    modifier: Modifier = Modifier
) {
    val voicemails by viewModel.allVoicemails.collectAsStateWithLifecycle()
    val playingVoicemailId by viewModel.playingVoicemailId.collectAsStateWithLifecycle()
    val playbackProgress by viewModel.voicemailProgress.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Voicemail",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedButton(
                onClick = { viewModel.startCall(name = "Voicemail Service", number = "123") },
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("btn_call_voicemail_service")
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = DialTeal
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Dial 123",
                    style = MaterialTheme.typography.labelMedium,
                    color = DialTeal
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (voicemails.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Voicemail,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No voicemails",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You're all caught up! New voicemail messages and transcripts will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(voicemails, key = { it.id }) { voicemail ->
                    VoicemailItemRow(
                        voicemail = voicemail,
                        isPlaying = playingVoicemailId == voicemail.id,
                        progress = playbackProgress,
                        onTogglePlay = { viewModel.togglePlayVoicemail(voicemail) },
                        onCallClick = { viewModel.startCall(voicemail.callerName, voicemail.phoneNumber) },
                        onDeleteClick = { viewModel.deleteVoicemail(voicemail) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
