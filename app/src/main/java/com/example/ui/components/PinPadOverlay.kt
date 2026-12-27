package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun PinKeypad(
    pinValue: String,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    maxLength: Int = 8,
    minLength: Int = 4,
    showBiometric: Boolean = false,
    onBiometricClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal dot indicator strip
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(28.dp)
        ) {
            val dotCount = maxOf(minLength, pinValue.length).coerceAtMost(maxLength)
            repeat(dotCount) { idx ->
                val filled = idx < pinValue.length
                Box(
                    modifier = Modifier
                        .size(if (filled) 13.dp else 11.dp)
                        .clip(CircleShape)
                        .background(if (filled) cs.primary else cs.outlineVariant.copy(alpha = 0.45f))
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { digit ->
                    PinKeyButton(
                        label = digit,
                        onClick = {
                            if (pinValue.length < maxLength) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPinChange(pinValue + digit)
                            }
                        },
                        modifier = Modifier.testTag("pin_key_$digit")
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left slot: biometric or backspace
            if (showBiometric) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(1.dp, cs.outline, CircleShape)
                        .clickable { onBiometricClick() }
                        .testTag("pin_key_biometric"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = "Use biometric",
                        tint = cs.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .clickable(enabled = pinValue.isNotEmpty()) {
                            onPinChange(pinValue.dropLast(1))
                        }
                        .testTag("pin_key_backspace"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = if (pinValue.isNotEmpty()) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            PinKeyButton(
                label = "0",
                onClick = {
                    if (pinValue.length < maxLength) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPinChange(pinValue + "0")
                    }
                },
                modifier = Modifier.testTag("pin_key_0")
            )

            // Right slot: Confirm or Backspace
            val canSubmit = pinValue.length >= minLength
            if (showBiometric && pinValue.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(if (canSubmit) cs.primary else cs.surfaceVariant)
                        .clickable(enabled = canSubmit) { onSubmit() }
                        .testTag("pin_key_submit"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Confirm PIN",
                        tint = if (canSubmit) cs.onPrimary else cs.onSurfaceVariant,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else if (!showBiometric) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(if (canSubmit) cs.primary else cs.surfaceVariant)
                        .clickable(enabled = canSubmit) { onSubmit() }
                        .testTag("pin_key_submit"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Confirm PIN",
                        tint = if (canSubmit) cs.onPrimary else cs.onSurfaceVariant,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                Box(modifier = Modifier.size(68.dp))
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(cs.surface)
            .border(1.dp, cs.outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp
            ),
            color = cs.onSurface
        )
    }
}

@Composable
fun PinVerificationOverlay(
    title: String = "Enter Vault PIN",
    subtitle: String = "Verify your identity to continue",
    errorMessage: String? = null,
    showBiometric: Boolean = false,
    dismissible: Boolean = false,
    onVerify: (String) -> Unit,
    onBiometricClick: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    var pin by remember { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme

    val content: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cs.background)
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            if (dismissible) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("pin_dismiss_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel",
                        tint = cs.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(cs.surface)
                        .border(1.dp, cs.outline, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = cs.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(modifier = Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.error,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                PinKeypad(
                    pinValue = pin,
                    onPinChange = { pin = it },
                    onSubmit = {
                        val candidate = pin
                        pin = ""
                        onVerify(candidate)
                    },
                    showBiometric = showBiometric,
                    onBiometricClick = onBiometricClick
                )
            }
        }
    }

    if (dismissible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = cs.background) {
                content()
            }
        }
    } else {
        content()
    }
}
