package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ThemeMode
import com.example.ui.components.EditorialCard
import com.example.ui.components.MascotWelcomeHero
import com.example.ui.components.OvershootDesignEasing
import com.example.ui.components.PinKeypad
import com.example.ui.components.SunSpotBannerCard
import com.example.ui.components.SunSpotData
import com.example.ui.theme.InkBlack
import com.example.ui.theme.KalamFamily
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PoppinsFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SearchBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch

/**
 * 8-screen animated interactive onboarding matching design.md:
 * 0: Giant scalloped orange mascot welcome hero
 * 1: Meet Keown & set First/Last Name (saved locally for greetings & Keown)
 * 2: Onboarding Question 1 — what you'll save (multi-select)
 * 3: Onboarding Question 2 — preferred workflow/style (single-select)
 * 4: Offline-first privacy & AES-256-GCM encryption
 * 5: Local ownership & uninstall warning
 * 6: Appearance & security setup
 * 7: Create & confirm Vault PIN
 */
@Composable
fun OnboardingScreen(
    currentTheme: ThemeMode,
    biometricAvailable: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onOpenUrl: (String) -> Unit,
    onComplete: (
        pin: String,
        enableBiometric: Boolean,
        blockScreenshots: Boolean,
        firstName: String,
        lastName: String,
        usageGoals: Set<String>,
        preferredStyle: String
    ) -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val totalPages = 8

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var selectedGoals by remember { mutableStateOf(setOf("Notes & Ideas")) }
    var preferredStyle by remember { mutableStateOf("Rich Notes") }

    var enableBiometric by remember { mutableStateOf(false) }
    var blockScreenshots by remember { mutableStateOf(true) }
    var initialPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    val greetingName = lastName.trim().ifBlank { firstName.trim() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val forward = targetState >= initialState
                (fadeIn(tween(240)) + slideInHorizontally(tween(280)) { if (forward) it / 8 else -it / 8 })
                    .togetherWith(
                        fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { if (forward) -it / 10 else it / 10 }
                    )
            },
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
                        .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    // Sleek animated progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (targetPage == 7 && isConfirming) {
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
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(totalPages) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.5.dp)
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
                            1 -> MeetKeownNamePage(
                                firstName = firstName,
                                lastName = lastName,
                                onFirstNameChange = { firstName = it },
                                onLastNameChange = { lastName = it }
                            )
                            2 -> GoalsQuestionPage(
                                greetingName = greetingName,
                                selectedGoals = selectedGoals,
                                onToggleGoal = { goal ->
                                    selectedGoals = if (goal in selectedGoals && selectedGoals.size > 1) {
                                        selectedGoals - goal
                                    } else {
                                        selectedGoals + goal
                                    }
                                }
                            )
                            3 -> StyleQuestionPage(
                                greetingName = greetingName,
                                selectedStyle = preferredStyle,
                                onSelectStyle = { preferredStyle = it }
                            )
                            4 -> PrivacyEncryptionPage(onOpenUrl = onOpenUrl)
                            5 -> LocalStorageWarningPage(greetingName = greetingName)
                            6 -> PreferencesSetupPage(
                                selectedTheme = currentTheme,
                                biometricAvailable = biometricAvailable,
                                enableBiometric = enableBiometric,
                                blockScreenshots = blockScreenshots,
                                onThemeSelected = onSelectTheme,
                                onBiometricToggle = { enableBiometric = it },
                                onScreenshotToggle = { blockScreenshots = it }
                            )
                            7 -> CreatePinPage(
                                greetingName = greetingName,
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
                                            onComplete(
                                                initialPin,
                                                enableBiometric,
                                                blockScreenshots,
                                                firstName.trim(),
                                                lastName.trim(),
                                                selectedGoals,
                                                preferredStyle
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }

                    if (targetPage < 7) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val canContinue = targetPage != 1 || lastName.isNotBlank() || firstName.isNotBlank()
                        Button(
                            onClick = { page++ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("onboarding_next_button"),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canContinue) MascotOrange else SurfaceDark,
                                contentColor = if (canContinue) PureWhite else TextMuted
                            )
                        ) {
                            Text(
                                text = when {
                                    targetPage == 1 && !canContinue -> "Skip for now"
                                    else -> "Continue"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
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
private fun KeownAvatarBubble(
    message: String,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val bounce = remember { Animatable(0f) }
    val floatInf = rememberInfiniteTransition(label = "ob_keown")
    val bob by floatInf.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ob_keown_bob"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceDark)
            .border(1.dp, SearchBorder, RoundedCornerShape(20.dp))
            .clickable {
                scope.launch {
                    bounce.snapTo(1f)
                    bounce.animateTo(0f, tween(380, easing = OvershootDesignEasing))
                }
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MascotOrange.copy(alpha = 0.14f))
            )
            Image(
                painter = painterResource(id = R.drawable.img_keown_mascot),
                contentDescription = "Keown mascot assistant",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(64.dp)
                    .graphicsLayer {
                        translationY = (bob - bounce.value * 12f) * density
                        scaleX = 1f + bounce.value * 0.08f
                        scaleY = 1f + bounce.value * 0.08f
                    }
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Keown",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MascotOrange
                )
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MascotOrange, modifier = Modifier.size(13.dp))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = KalamFamily,
                    fontSize = 15.sp,
                    lineHeight = 19.sp
                ),
                color = PureWhite
            )
        }
    }
}

@Composable
private fun MeetKeownNamePage(
    firstName: String,
    lastName: String,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit
) {
    val previewName = lastName.trim().ifBlank { firstName.trim() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        KeownAvatarBubble(
            message = if (previewName.isNotBlank()) {
                "Nice to meet you, $previewName! I'll remember your name right here on your device."
            } else {
                "Hi! I'm Keown, your offline NoteSun mascot. What should I call you?"
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "What's your name?",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Stored 100% locally — zero accounts or cloud sync. NoteSun & Keown use your last name to greet you.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = firstName,
            onValueChange = onFirstNameChange,
            label = { Text("First Name") },
            placeholder = { Text("e.g. Mahedi", color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Person, null, tint = MascotOrange) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MascotOrange,
                unfocusedBorderColor = SearchBorder,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                focusedLabelColor = MascotOrange,
                unfocusedLabelColor = TextMuted,
                cursorColor = MascotOrange
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_first_name_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = lastName,
            onValueChange = onLastNameChange,
            label = { Text("Last Name (used for greetings)") },
            placeholder = { Text("e.g. Rafsun", color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.EditNote, null, tint = MascotOrange) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MascotOrange,
                unfocusedBorderColor = SearchBorder,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                focusedLabelColor = MascotOrange,
                unfocusedLabelColor = TextMuted,
                cursorColor = MascotOrange
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_last_name_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (previewName.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MascotOrange.copy(alpha = 0.12f))
                    .border(1.dp, MascotOrange.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = MascotOrange, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Home preview: \"Welcome back again, $previewName\"",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun GoalsQuestionPage(
    greetingName: String,
    selectedGoals: Set<String>,
    onToggleGoal: (String) -> Unit
) {
    val options = listOf(
        Triple("Notes & Ideas", "Daily thoughts, checklists & rich text", Icons.Rounded.Description),
        Triple("Passwords & PINs", "Encrypted AES-256 credentials vault", Icons.Rounded.Password),
        Triple("Code & .env", "Snippets in 18 languages & secret configs", Icons.Rounded.Code),
        Triple("Docs & Media", "Private images, videos & documents", Icons.Rounded.Image),
        Triple("Daily Journal", "Personal reflections kept strictly offline", Icons.Rounded.MenuBook)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        KeownAvatarBubble(
            message = if (greetingName.isNotBlank()) {
                "Pick everything you plan to save, $greetingName — I'll tailor tips just for you."
            } else {
                "Pick everything you plan to save — I'll tailor my tips just for you."
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "What brings you\nto NoteSun?",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text("Select one or more options.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Spacer(modifier = Modifier.height(16.dp))

        options.forEach { (title, subtitle, icon) ->
            val selected = title in selectedGoals
            OnboardingChoiceCard(
                icon = icon,
                title = title,
                subtitle = subtitle,
                selected = selected,
                onClick = { onToggleGoal(title) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun StyleQuestionPage(
    greetingName: String,
    selectedStyle: String,
    onSelectStyle: (String) -> Unit
) {
    val options = listOf(
        Triple("Quick Notes", "Fast capture with clean, minimal checklists", Icons.Rounded.FlashOn),
        Triple("Rich Notes", "Bold, italic, highlights & custom colors", Icons.Rounded.EditNote),
        Triple("Code & Snippets", "Syntax-highlighted dev vault & .env keys", Icons.Rounded.Code),
        Triple("Security-First", "Everything locked behind PIN & biometrics", Icons.Rounded.Shield)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        KeownAvatarBubble(
            message = when (selectedStyle) {
                "Quick Notes" -> "Speed mode! I'll keep quick-capture ideas ready on tap."
                "Rich Notes" -> "Ooh, try the custom HSV Color Generator in the editor!"
                "Code & Snippets" -> "Nice — 18 languages ready with live highlighting."
                else -> "Smart choice${if (greetingName.isNotBlank()) ", $greetingName" else ""}! I'll run offline security audits for you."
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "How do you like\nto organize?",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text("You can change this anytime in Settings.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Spacer(modifier = Modifier.height(16.dp))

        options.forEach { (title, subtitle, icon) ->
            val selected = title == selectedStyle
            OnboardingChoiceCard(
                icon = icon,
                title = title,
                subtitle = subtitle,
                selected = selected,
                onClick = { onSelectStyle(title) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun OnboardingChoiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) MascotOrange.copy(alpha = 0.14f) else SurfaceDark)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MascotOrange else SearchBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable {
                scope.launch {
                    scale.animateTo(0.96f, tween(80))
                    scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 400f))
                }
                onClick()
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) MascotOrange else PureBlack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PureWhite else MascotOrange,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) MascotOrange else Color.Transparent)
                .border(1.5.dp, if (selected) MascotOrange else SearchBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun PrivacyEncryptionPage(onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OrangeIconBadge(icon = Icons.Rounded.WifiOff)
            OrangeIconBadge(icon = Icons.Rounded.Security)
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            "100% Offline.\nAES-256-GCM.",
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold),
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "Zero accounts, zero cloud sync, zero trackers. Passwords, API keys, and locked notes are encrypted using Android Keystore before saving.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(18.dp))
        FlatFeatureRow("Instant Verification", "PIN checks run off the main thread so unlocking stays snappy.")
        Spacer(modifier = Modifier.height(10.dp))
        FlatFeatureRow("Screenshot Protection", "Sensitive screens enable FLAG_SECURE to block captures.")
        Spacer(modifier = Modifier.height(10.dp))
        FlatFeatureRow("Auto-Clearing Clipboard", "Copied secrets are flagged sensitive and cleared automatically.")
        Spacer(modifier = Modifier.height(14.dp))
        SunSpotBannerCard(promo = SunSpotData.promotions.first(), onOpenUrl = onOpenUrl)
    }
}

@Composable
private fun LocalStorageWarningPage(greetingName: String) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        OrangeIconBadge(icon = Icons.Rounded.Storage)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "Local Ownership &\nUninstall Notice",
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold),
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Because NoteSun avoids cloud servers, you are the sole custodian of your vault${if (greetingName.isNotBlank()) ", $greetingName" else ""}.",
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
                        "Removing NoteSun permanently erases local notes, secrets, and media. Export encrypted ZIP backups regularly.",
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
        Text(
            "Tune Your\nExperience",
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold),
            color = PureWhite
        )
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
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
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
    greetingName: String,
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
            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold),
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isConfirming) "Re-enter your PIN to finish setting up your vault."
            else "Last step${if (greetingName.isNotBlank()) ", $greetingName" else ""} — pick a 4–8 digit PIN to protect encrypted items.",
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
