package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.data.model.ThemeMode
import com.example.ui.components.NoteSunSplashAnimation
import com.example.ui.components.PinVerificationOverlay
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.theme.NoteSunTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
class NoteSunStartupDiagnosticTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun splashCompletes() {
        var finished = false
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            NoteSunTheme(ThemeMode.DARK) {
                NoteSunSplashAnimation(onFinished = { finished = true })
            }
        }
        composeRule.mainClock.advanceTimeBy(2500)
        composeRule.waitForIdle()
        assert(finished) { "Splash did not finish within 2500ms!" }
    }

    @Test
    fun onboardingRendersAndIsVisible() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            NoteSunTheme(ThemeMode.DARK) {
                OnboardingScreen(
                    currentTheme = ThemeMode.DARK,
                    biometricAvailable = false,
                    onSelectTheme = {},
                    onOpenUrl = {},
                    onComplete = { _, _, _ -> }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(2500)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your notes").assertIsDisplayed()
        composeRule.onNodeWithText("Get Started").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()
    }

    @Test
    fun homeScreenRenders() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            NoteSunTheme(ThemeMode.DARK) {
                HomeScreen(
                    allItems = emptyList(),
                    searchQuery = "",
                    onSearchChange = {},
                    onItemClick = {},
                    onCreateClick = {},
                    onCreateTypeClick = {},
                    onOpenLibrary = {},
                    onOpenSettings = {},
                    onOpenAbout = {},
                    onLockVault = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(1000)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your notes").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_create").assertIsDisplayed()
    }

    @Test
    fun pinOverlayRenders() {
        composeRule.setContent {
            NoteSunTheme(ThemeMode.DARK) {
                PinVerificationOverlay(
                    title = "Unlock NoteSun",
                    subtitle = "Enter your PIN to open your private vault.",
                    onVerify = {}
                )
            }
        }
        composeRule.onNodeWithText("Unlock NoteSun").assertIsDisplayed()
    }
}
