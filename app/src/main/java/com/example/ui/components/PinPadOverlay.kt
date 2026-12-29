package com.example.ui.components

import android.os.SystemClock
import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextFaint

private const val SAME_KEY_DEBOUNCE_MS = 180L
private const val ACTION_DEBOUNCE_MS = 350L

private class PinTapGuard {
    private var lastKey: String? = null
    private var lastTimeMs: Long = -1_000_000L

    fun allow(key: String, nowMs: Long, cooldownMs: Long): Boolean {
        val elapsed = nowMs - lastTimeMs
        if (lastKey == key && elapsed in 0 until cooldownMs) {
            return false
        }
        lastKey = key
        lastTimeMs = nowMs
        return true
    }
}

@Composable
fun PinKeypad(
    pinValue: String,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    maxLength: Int = 8,
    minLength: Int = 4,
    showBiometric: Boolean = false,
    onBiometricClick: () -> Unit = {},
    currentTimeMs: () -> Long = { SystemClock.elapsedRealtime() },
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val tapGuard = remember { PinTapGuard() }
    val currentPin by rememberUpdatedState(pinValue)
    val currentOnPinChange by rememberUpdatedState(onPinChange)
    val currentOnSubmit by rememberUpdatedState(onSubmit)
    val currentOnBiometricClick by rememberUpdatedState(onBiometricClick)
    val currentClock by rememberUpdatedState(currentTimeMs)

    val handleDigitPress: (String) -> Unit = { digit ->
        if (tapGuard.allow("digit_$digit", currentClock(), SAME_KEY_DEBOUNCE_MS) && currentPin.length < maxLength) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            currentOnPinChange(currentPin + digit)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(28.dp)
        ) {
            val dotCount = maxOf(minLength, pinValue.length).coerceAtMost(maxLength)
            repeat(dotCount) { idx ->
                val filled = idx < pinValue.length
                Box(
                    modifier = Modifier
                        .size(if (filled) 13.dp else 10.dp)
                        .clip(CircleShape)
                        .background(if (filled) MascotOrange else TextFaint)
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
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { digit ->
                    PinKeyButton(
                        label = digit,
                        onClick = { handleDigitPress(digit) },
                        modifier = Modifier.testTag("pin_key_$digit")
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBiometric) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(SurfaceDark)
                        .clickable(role = Role.Button) {
                            if (tapGuard.allow("biometric", currentClock(), ACTION_DEBOUNCE_MS)) {
                                currentOnBiometricClick()
                            }
                        }
                        .testTag("pin_key_biometric"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = "Use biometric", tint = MascotOrange, modifier = Modifier.size(28.dp))
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .clickable(enabled = pinValue.isNotEmpty(), role = Role.Button) {
                            if (tapGuard.allow("backspace", currentClock(), SAME_KEY_DEBOUNCE_MS) && currentPin.isNotEmpty()) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentOnPinChange(currentPin.dropLast(1))
                            }
                        }
                        .testTag("pin_key_backspace"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = if (pinValue.isNotEmpty()) PureWhite else TextFaint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            PinKeyButton(
                label = "0",
                onClick = { handleDigitPress("0") },
                modifier = Modifier.testTag("pin_key_0")
            )

            val canSubmit = pinValue.length >= minLength
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(if (canSubmit) MascotOrange else SurfaceDark)
                    .clickable(enabled = canSubmit, role = Role.Button) {
                        if (tapGuard.allow("submit", currentClock(), ACTION_DEBOUNCE_MS) && currentPin.length >= minLength) {
                            currentOnSubmit()
                        }
                    }
                    .testTag("pin_key_submit"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Confirm PIN",
                    tint = if (canSubmit) PureWhite else TextFaint,
                    modifier = Modifier.size(26.dp)
                )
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
    Box(
        modifier = modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(SurfaceDark)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium, fontSize = 24.sp),
            color = PureWhite
        )
    }
}

@Composable
fun PinVerificationOverlay(
    title: String = "Enter Vault PIN",
    subtitle: String = "Verify your identity to continue",
    errorMessage: String? = null,
    isVerifying: Boolean = false,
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
                .background(PureBlack)
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            if (dismissible) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd).testTag("pin_dismiss_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = cs.onSurfaceVariant)
                }
            }

            Column(
                modifier = Modifier.widthIn(max = 400.dp).align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceDark),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVerifying) {
                        CircularProgressIndicator(
                            color = MascotOrange,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = MascotOrange, modifier = Modifier.size(26.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, color = PureWhite, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(14.dp))
                Box(modifier = Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                    when {
                        isVerifying -> {
                            Text("Verifying...", style = MaterialTheme.typography.bodySmall, color = MascotOrange, textAlign = TextAlign.Center)
                        }
                        !errorMessage.isNullOrBlank() -> {
                            Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = cs.error, textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                PinKeypad(
                    pinValue = pin,
                    onPinChange = { if (!isVerifying) pin = it },
                    onSubmit = {
                        if (!isVerifying) {
                            val candidate = pin
                            pin = ""
                            onVerify(candidate)
                        }
                    },
                    showBiometric = showBiometric && !isVerifying,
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
            Surface(modifier = Modifier.fillMaxSize(), color = PureBlack) { content() }
        }
    } else {
        content()
    }
}
