package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CallGreenDark

data class KeypadButtonData(
    val digit: Char,
    val subtext: String
)

val KeypadRows = listOf(
    listOf(KeypadButtonData('1', "➿"), KeypadButtonData('2', "ABC"), KeypadButtonData('3', "DEF")),
    listOf(KeypadButtonData('4', "GHI"), KeypadButtonData('5', "JKL"), KeypadButtonData('6', "MNO")),
    listOf(KeypadButtonData('7', "PQRS"), KeypadButtonData('8', "TUV"), KeypadButtonData('9', "WXYZ")),
    listOf(KeypadButtonData('*', ""), KeypadButtonData('0', "+"), KeypadButtonData('#', ""))
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialPadKey(
    data: KeypadButtonData,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isDarkStyle: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.92f else 1f, label = "key_scale")

    val baseBackground = if (isDarkStyle) {
        if (isPressed) Color(0xFF36343B) else Color(0xFF2B2930)
    } else {
        if (isPressed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
    }

    val primaryTextColor = if (isDarkStyle) Color.White else MaterialTheme.colorScheme.onSurface
    val subtextColor = if (isDarkStyle) Color(0xFFCAC4D0) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .size(72.dp)
            .scale(scale)
            .clip(CircleShape)
            .testTag("dial_key_${data.digit}")
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true, radius = 36.dp),
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = CircleShape,
        color = baseBackground
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = data.digit.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = primaryTextColor,
                lineHeight = 28.sp
            )
            if (data.subtext.isNotEmpty()) {
                Text(
                    text = data.subtext,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = subtextColor,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
fun DialPadGrid(
    onDigitClick: (Char) -> Unit,
    onDigitLongClick: (Char) -> Unit,
    onCallClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onBackspaceLongClick: () -> Unit,
    onAddContactClick: () -> Unit,
    hasInput: Boolean,
    modifier: Modifier = Modifier,
    isDarkStyle: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KeypadRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                row.forEach { buttonData ->
                    DialPadKey(
                        data = buttonData,
                        onClick = { onDigitClick(buttonData.digit) },
                        onLongClick = { onDigitLongClick(buttonData.digit) },
                        isDarkStyle = isDarkStyle
                    )
                }
            }
        }

        // Action Row: Add Contact / Spacer, Call Button, Backspace Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Action: Add Contact icon if input exists, otherwise empty box
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                if (hasInput) {
                    IconButton(
                        onClick = onAddContactClick,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("dial_add_contact_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Add to contacts",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Center Action: Call FAB Button
            Surface(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .testTag("dial_call_button"),
                shape = CircleShape,
                color = CallGreen,
                shadowElevation = 4.dp,
                onClick = onCallClick
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Right Action: Backspace if input exists
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                if (hasInput) {
                    IconButton(
                        onClick = onBackspaceClick,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("dial_backspace_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Backspace",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}
