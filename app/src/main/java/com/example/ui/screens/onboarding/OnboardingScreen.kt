package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ThemeMode
import com.example.ui.components.EditorialCard
import com.example.ui.components.PinKeypad
import com.example.ui.components.SunSpotBannerCard
import com.example.ui.components.SunSpotData
import com.example.ui.theme.LocalNoteSunColors

/**
 * 7-screen interactive editorial onboarding introducing NoteSun, offline philosophy,
 * AES-256-GCM encryption, uninstall data loss, categories, theme/security prefs,
 * and mandatory initial PIN creation + confirmation.
 */
@Composable
fun OnboardingScreen(
    currentTheme: ThemeMode,
    biometricAvailable: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onOpenUrl: (String) -> Unit,
    onComplete: (pin: String, enableBiometric: Boolean, blockScreenshots: Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current
    var page by remember { mutableIntStateOf(0) }
    val totalPages = 7

    var enableBiometric by remember { mutableStateOf(false) }
    var blockScreenshots by remember { mutableStateOf(true) }
    var initialPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top header bar: back arrow + minimal step progress bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (page > 0) {
                IconButton(
                    onClick = {
                        if (page == 6 && isConfirming) {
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
                        tint = cs.onBackground
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(totalPages) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx <= page) cs.primary else cs.outline
                            )
                    )
                }
            }

            Text(
                text = "${page + 1}/$totalPages",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.width(36.dp),
                textAlign = TextAlign.End
            )
        }

        // Page content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = page,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_page"
            ) { targetPage ->
                when (targetPage) {
                    0 -> WelcomePage()
                    1 -> OfflinePhilosophyPage()
                    2 -> EncryptionPage()
                    3 -> LocalStorageWarningPage(warningColor = extras.warning)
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
        }

        if (page < 6) {
            Button(
                onClick = { page++ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_next_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                )
            ) {
                Text(
                    text = if (page == 0) "Begin Setup" else "Continue",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    val cs = MaterialTheme.colorScheme
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_onboarding_vault) else null
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = R.drawable.img_onboarding_vault,
            contentDescription = "NoteSun Digital Vault illustration",
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, cs.outline, RoundedCornerShape(22.dp))
        )
        Spacer(modifier = Modifier.height(26.dp))
        Text(
            text = "CODESUN PRESENTS",
            style = MaterialTheme.typography.labelMedium,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "NoteSun",
            style = MaterialTheme.typography.displayLarge,
            color = cs.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your Private Digital Vault.",
            style = MaterialTheme.typography.headlineMedium,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "A calm, encrypted space for notes, code, credentials, environment variables, documents, and private media — crafted for absolute ownership.",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
    }
}

@Composable
private fun OfflinePhilosophyPage() {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        IconBadge(icon = Icons.Rounded.WifiOff)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "100% Offline.\nZero Accounts.",
            style = MaterialTheme.typography.displayMedium,
            color = cs.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "NoteSun never requests internet access for core features. No sign-ups, no cloud sync, no trackers, no third-party APIs.",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(22.dp))
        FeaturePoint("Your data", "Notes, passwords, code, and files live strictly on this phone.")
        Spacer(modifier = Modifier.height(12.dp))
        FeaturePoint("Your device", "Encrypted in private app storage with Android Keystore protection.")
        Spacer(modifier = Modifier.height(12.dp))
        FeaturePoint("Your control", "Export to PDF, HTML, TXT, CSV, JSON, .env, PNG, or encrypted ZIP anytime.")
    }
}

@Composable
private fun EncryptionPage() {
    val cs = MaterialTheme.colorScheme
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_onboarding_privacy) else null
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = R.drawable.img_onboarding_privacy,
            contentDescription = "AES-256-GCM encryption shield illustration",
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, cs.outline, RoundedCornerShape(22.dp))
        )
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "AES-256-GCM\nAt Rest",
            style = MaterialTheme.typography.displayMedium,
            color = cs.onBackground
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Passwords, API keys, credentials, PINs, and .env secrets are never stored in plaintext. Viewing, copying, editing, or exporting requires PIN verification.",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        FeaturePoint("Screenshot Protection", "Sensitive screens enable FLAG_SECURE to block captures.")
        Spacer(modifier = Modifier.height(10.dp))
        FeaturePoint("Auto-Clearing Clipboard", "Copied secrets are flagged sensitive and cleared automatically.")
    }
}

@Composable
private fun LocalStorageWarningPage(warningColor: androidx.compose.ui.graphics.Color) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        IconBadge(icon = Icons.Rounded.Storage)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Local Ownership &\nUninstall Notice",
            style = MaterialTheme.typography.displayMedium,
            color = cs.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Because NoteSun intentionally avoids cloud backup and external servers, you are the sole custodian of your vault.",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))
        EditorialCard {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = "Warning",
                    tint = warningColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Uninstalling deletes all vault data",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Removing NoteSun or clearing app data permanently erases all local notes, secrets, and imported media. Create password-protected encrypted ZIP backups regularly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        EditorialCard {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "PIN warning",
                    tint = cs.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Remember your PIN",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "There is no forgot-password server. Losing your PIN may permanently block access to encrypted records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoriesShowcasePage(onOpenUrl: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Everything,\nOrganized.",
            style = MaterialTheme.typography.displayMedium,
            color = cs.onBackground
        )
        Text(
            text = "Dedicated editors crafted specifically for each type of personal knowledge.",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        val tiles = listOf(
            Triple(Icons.Rounded.Description, "Rich Notes", "Formatting, lists, headings, links"),
            Triple(Icons.Rounded.Code, "Codebase", "Syntax highlight, line numbers, 18 langs"),
            Triple(Icons.Rounded.Password, "Passwords", "Generator, masked view, auto-clear"),
            Triple(Icons.Rounded.Key, "API Keys", "Tokens, endpoints, encrypted storage"),
            Triple(Icons.Rounded.Terminal, ".env Vault", "Key-value pairs & raw .env export"),
            Triple(Icons.Rounded.Image, "Media & Docs", "Private images, videos & documents")
        )
        tiles.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (icon, title, subtitle) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Tasteful local SunSpot introduction
        SunSpotBannerCard(
            promo = SunSpotData.promotions.first(),
            onOpenUrl = onOpenUrl
        )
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
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        IconBadge(icon = Icons.Rounded.Security)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Tune Your\nExperience",
            style = MaterialTheme.typography.displayMedium,
            color = cs.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "You can adjust these anytime inside Settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = cs.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(22.dp))

        Text("APPEARANCE", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val active = selectedTheme == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) cs.primary else cs.surface)
                        .border(1.dp, if (active) cs.primary else cs.outline, RoundedCornerShape(14.dp))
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
                        color = if (active) cs.onPrimary else cs.onSurface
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
                    Icon(Icons.Rounded.Security, null, tint = cs.onSurface, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Block Screenshots", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text("Protect sensitive vault screens", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }
                Switch(checked = blockScreenshots, onCheckedChange = onScreenshotToggle)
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
                    Icon(Icons.Rounded.Fingerprint, null, tint = cs.onSurface, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Biometric Unlock", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text(
                            if (biometricAvailable) "Optional fingerprint / face unlock"
                            else "Not configured on this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = enableBiometric && biometricAvailable,
                    enabled = biometricAvailable,
                    onCheckedChange = onBiometricToggle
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
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconBadge(icon = Icons.Rounded.Lock)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = if (isConfirming) "Confirm Your PIN" else "Create Vault PIN",
            style = MaterialTheme.typography.headlineLarge,
            color = cs.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isConfirming) "Re-enter your PIN to lock in setup."
            else "Choose a 4–8 digit PIN. Losing it may lock access to encrypted content.",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.Center) {
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = cs.error)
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
private fun IconBadge(icon: ImageVector) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun FeaturePoint(title: String, description: String) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(cs.primary)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }
}
