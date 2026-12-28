package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.ui.components.EditorialCard
import com.example.ui.components.MascotWelcomeHero
import com.example.ui.components.PinKeypad
import com.example.ui.components.SunSpotBannerCard
import com.example.ui.components.SunSpotData
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted

/**
 * 7-screen interactive onboarding matching design.md:
 * Page 0 is the iconic Welcome hero screen with yellow/orange paper stickers,
 * paperclips, dashed brackets, grey pen doodle, staggered Kalam subtitle,
 * living large scalloped orange mascot, and white pill CTA.
 * Pages 1-6 preserve every NoteSun offline privacy, encryption, warning,
 * category showcase, preferences, and PIN setup flow.
 */
@Composable
fun OnboardingScreen(
    currentTheme: ThemeMode,
    biometricAvailable: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onOpenUrl: (String) -> Unit,
    onComplete: (pin: String, enableBiometric: Boolean, blockScreenshots: Boolean) -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val totalPages = 7

    var enableBiometric by remember { mutableStateOf(false) }
    var blockScreenshots by remember { mutableStateOf(true) }
    var initialPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
            label = "onboarding_page"
        ) { targetPage ->
            if (targetPage == 0) {
                MascotWelcomeHero(
                    showCta = true,
                    onGetStarted = { page = 1 }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureBlack)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    // Minimal top bar with flat orange progress segments
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (targetPage == 6 && isConfirming) {
                                    isConfirming = false
                                    confirmPin = ""
                                    pinError = null
                                } else {
                                    page--
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Previous",
                                tint = PureWhite
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            repeat(totalPages) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(if (idx <= targetPage) MascotOrange else Color(0xFF242424))
                                )
                            }
                        }

                        Text(
                            text = "${targetPage + 1}/$totalPages",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.End
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (targetPage) {
                            1 -> OfflinePhilosophyPage()
                            2 -> EncryptionPage()
                            3 -> LocalStorageWarningPage()
                            4 -> CategoriesShowcasePage(onOpenUrl = onOpenUrl)
                            5 -> PreferencesSetupPage(
                                selectedTheme = currentTheme,
                                biometricAvailable = biometricAvailable,
                                enableBiometric = enableBiometric,
                                blockScreenshots = blockScreenshots,
                                onThemeSelected = onSelectTheme,
                                onBiometricToggle = { enableBiometric = it },
                                onScreenshotToggle = { blockScreenshots = it }
                            )
                            6 -> CreatePinPage(
                                isConfirming = isConfirming,
                                pinValue = if (isConfirming) confirmPin else initialPin,
                                errorMessage = pinError,
                                onPinChange = {
                                    pinError = null
                                    if (isConfirming) confirmPin = it else initialPin = it
                                },
                                onSubmit = {
                                    if (!isConfirming) {
                                        if (initialPin.length < 4) {
                                            pinError = "Enter at least 4 digits."
                                        } else {
                                            isConfirming = true
                                        }
                                    } else {
                                        if (confirmPin != initialPin) {
                                            pinError = "PINs do not match. Try again."
                                            confirmPin = ""
                                        } else {
                                            onComplete(initialPin, enableBiometric, blockScreenshots)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    if (targetPage < 6) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { page++ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("onboarding_next_button"),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MascotOrange,
                                contentColor = PureWhite
                            )
                        ) {
                            Text("Continue", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflinePhilosophyPage() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        OrangeIconBadge(icon = Icons.Rounded.WifiOff)
        Spacer(modifier = Modifier.height(20.dp))
        Text("100% Offline.\nZero Accounts.", style = MaterialTheme.typography.displayMedium, color = PureWhite)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "NoteSun never requests internet access for core features. No sign-ups, no cloud sync, no trackers.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(22.dp))
        FlatFeatureRow("Your data", "Notes, passwords, code, and files live strictly on this phone.")
        Spacer(modifier = Modifier.height(10.dp))
        FlatFeatureRow("Your device", "Encrypted in private storage with Android Keystore protection.")
        Spacer(modifier = Modifier.height(10.dp))
        FlatFeatureRow("Your control", "Export to PDF, HTML, TXT, CSV, JSON, .env, PNG, or encrypted ZIP anytime.")
    }
}

@Composable
private fun EncryptionPage() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        OrangeIconBadge(icon = Icons.Rounded.Security)
        Spacer(modifier = Modifier.height(20.dp))
        Text("AES-256-GCM\nAt Rest", style = MaterialTheme.typography.displayMedium, color = PureWhite)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "Passwords, API keys, credentials, PINs, and .env secrets are never stored in plaintext. Viewing, copying, editing, or exporting requires PIN verification.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(20.dp))
        FlatFeatureRow("Screenshot Protection", "Sensitive screens enable FLAG_SECURE to block captures.")
        Spacer(modifier = Modifier.height(10.dp))
        FlatFeatureRow("Auto-Clearing Clipboard", "Copied secrets are flagged sensitive and cleared automatically.")
    }
}

@Composable
private fun LocalStorageWarningPage() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        OrangeIconBadge(icon = Icons.Rounded.Storage)
        Spacer(modifier = Modifier.height(20.dp))
        Text("Local Ownership &\nUninstall Notice", style = MaterialTheme.typography.displayMedium, color = PureWhite)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Because NoteSun avoids cloud backup and external servers, you are the sole custodian of your vault.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(18.dp))
        EditorialCard {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MascotOrange, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Uninstalling deletes all vault data", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Removing NoteSun permanently erases all local notes, secrets, and imported media. Create password-protected encrypted ZIP backups regularly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        EditorialCard {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MascotOrange, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Remember your PIN", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "There is no forgot-password server. Losing your PIN may permanently lock access to encrypted records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoriesShowcasePage(onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Text("Everything,\nOrganized.", style = MaterialTheme.typography.displayMedium, color = PureWhite)
        Text(
            "Dedicated editors crafted specifically for each type of personal knowledge.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
        val tiles = listOf(
            Triple(Icons.Rounded.Description, "Rich Notes", "Live bold, italic, lists, links"),
            Triple(Icons.Rounded.Code, "Codebase", "Syntax highlight, 18 languages"),
            Triple(Icons.Rounded.Password, "Passwords", "Generator & masked auto-clear"),
            Triple(Icons.Rounded.Key, "API Keys", "Encrypted tokens & endpoints"),
            Triple(Icons.Rounded.Terminal, ".env Vault", "Key-value pairs & .env export"),
            Triple(Icons.Rounded.Image, "Media & Docs", "Private images, video & docs")
        )
        tiles.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (icon, title, subtitle) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceDark)
                            .padding(14.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = MascotOrange, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }
        SunSpotBannerCard(promo = SunSpotData.promotions.first(), onOpenUrl = onOpenUrl)
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PreferencesSetupPage(
    selectedTheme: ThemeMode,
    biometricAvailable: Boolean,
    enableBiometric: Boolean,
    blockScreenshots: Boolean,
    onThemeSelected: (ThemeMode) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onScreenshotToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        OrangeIconBadge(icon = Icons.Rounded.Security)
        Spacer(modifier = Modifier.height(18.dp))
        Text("Tune Your\nExperience", style = MaterialTheme.typography.displayMedium, color = PureWhite)
        Spacer(modifier = Modifier.height(8.dp))
        Text("You can adjust these anytime inside Settings.", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
        Spacer(modifier = Modifier.height(22.dp))

        Text("APPEARANCE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val active = selectedTheme == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) PureWhite else Color(0xFF222222))
                        .clickable { onThemeSelected(mode) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (mode) {
                            ThemeMode.DARK -> "Dark"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.SYSTEM -> "System"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) InkBlack else TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        EditorialCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Security, null, tint = MascotOrange, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Block Screenshots", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text("Protect sensitive vault screens", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                Switch(
                    checked = blockScreenshots,
                    onCheckedChange = onScreenshotToggle,
                    colors = SwitchDefaults.colors(checkedTrackColor = MascotOrange, checkedThumbColor = PureWhite)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        EditorialCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Fingerprint, null, tint = MascotOrange, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Biometric Unlock", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(
                            if (biometricAvailable) "Optional fingerprint / face unlock"
                            else "Not configured on this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                Switch(
                    checked = enableBiometric && biometricAvailable,
                    enabled = biometricAvailable,
                    onCheckedChange = onBiometricToggle,
                    colors = SwitchDefaults.colors(checkedTrackColor = MascotOrange, checkedThumbColor = PureWhite)
                )
            }
        }
    }
}

@Composable
private fun CreatePinPage(
    isConfirming: Boolean,
    pinValue: String,
    errorMessage: String?,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OrangeIconBadge(icon = Icons.Rounded.Lock)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isConfirming) "Confirm Your PIN" else "Create Vault PIN",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isConfirming) "Re-enter your PIN to lock in setup."
            else "Choose a 4–8 digit PIN. Losing it may lock access to encrypted content.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.Center) {
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        PinKeypad(
            pinValue = pinValue,
            onPinChange = onPinChange,
            onSubmit = onSubmit
        )
    }
}

@Composable
private fun OrangeIconBadge(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MascotOrange, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun FlatFeatureRow(title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(7.dp)
                .clip(CircleShape)
                .background(MascotOrange)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}
