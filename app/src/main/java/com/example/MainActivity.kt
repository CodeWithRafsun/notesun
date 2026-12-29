package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.security.BiometricHelper
import com.example.ui.components.MascotWelcomeHero
import com.example.ui.components.NoteSunSplashAnimation
import com.example.ui.navigation.NoteSunMainShell
import com.example.ui.components.PinVerificationOverlay
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.theme.NoteSunTheme
import com.example.ui.viewmodel.VaultViewModel

class MainActivity : FragmentActivity() {

    private lateinit var viewModel: VaultViewModel
    private var sensitiveScreenActive: Boolean = false
    private var globalScreenshotsBlocked: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as NoteSunApplication).container
        viewModel = ViewModelProvider(this, VaultViewModel.Factory(appContainer))[VaultViewModel::class.java]

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
            val pinError by viewModel.pinError.collectAsStateWithLifecycle()
            val isVerifyingPin by viewModel.isVerifyingPin.collectAsStateWithLifecycle()

            var splashDone by remember { mutableStateOf(false) }
            val biometricAvailable = remember { BiometricHelper.isBiometricAvailable(this@MainActivity) }

            LaunchedEffect(prefs.screenshotsBlocked) {
                globalScreenshotsBlocked = prefs.screenshotsBlocked
                applyScreenshotProtection()
            }

            NoteSunTheme(themeMode = prefs.themeMode) {
                when {
                    !prefsLoaded -> {
                        MascotWelcomeHero(showCta = false)
                    }
                    !prefs.onboardingCompleted -> {
                        OnboardingScreen(
                            currentTheme = prefs.themeMode,
                            biometricAvailable = biometricAvailable,
                            onSelectTheme = viewModel::setThemeMode,
                            onOpenUrl = { url ->
                                runCatching {
                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                            onComplete = { pin, bio, blockShots, firstName, lastName, goals, style ->
                                splashDone = true
                                viewModel.completeOnboarding(
                                    pin = pin,
                                    enableBiometric = bio,
                                    blockScreenshots = blockShots,
                                    firstName = firstName,
                                    lastName = lastName,
                                    usageGoals = goals,
                                    preferredStyle = style
                                )
                            }
                        )
                    }
                    !splashDone -> {
                        NoteSunSplashAnimation(
                            onFinished = { splashDone = true }
                        )
                    }
                    !isUnlocked -> {
                        LaunchedEffect(prefs.screenshotsBlocked) {
                            // Never force FLAG_SECURE on the unlock keypad itself;
                            // sensitive secret screens still enable FLAG_SECURE when allowed in Settings.
                            applyScreenshotProtection(forceSecure = false)
                        }
                        val lastName = prefs.greetingLastName
                        PinVerificationOverlay(
                            title = if (lastName.isNotBlank()) "Welcome back, $lastName" else "Unlock NoteSun",
                            subtitle = "Enter your PIN to open your private vault.",
                            errorMessage = pinError,
                            isVerifying = isVerifyingPin,
                            showBiometric = prefs.biometricEnabled && biometricAvailable,
                            onBiometricClick = {
                                BiometricHelper.authenticate(
                                    activity = this@MainActivity,
                                    onSuccess = { viewModel.unlockWithBiometric() },
                                    onError = { /* Keep PIN pad accessible */ }
                                )
                            },
                            onVerify = { pin -> viewModel.verifyPinAndUnlock(pin) }
                        )
                    }
                    else -> {
                        NoteSunMainShell(
                            viewModel = viewModel,
                            onSensitiveScreenVisible = { active ->
                                sensitiveScreenActive = active
                                applyScreenshotProtection()
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (::viewModel.isInitialized) {
            viewModel.onAppResumed()
        }
        applyScreenshotProtection()
    }

    override fun onStop() {
        if (::viewModel.isInitialized) {
            viewModel.onAppBackgrounded()
        }
        super.onStop()
    }

    private fun applyScreenshotProtection(forceSecure: Boolean = false) {
        val shouldProtect = forceSecure || (globalScreenshotsBlocked && sensitiveScreenActive)
        if (shouldProtect) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
