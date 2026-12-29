package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.ThemeMode
import com.example.ui.components.NoteSunSplashAnimation
import com.example.ui.components.PinKeypad
import com.example.ui.components.PinVerificationOverlay
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.theme.NoteSunTheme
import org.junit.Assert.assertEquals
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
                    onComplete = { _, _, _, _, _, _, _ -> }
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

    @Test
    fun pinKeypadIgnoresRapidDuplicateTaps() {
        var nowMs = 1_000L
        var pin by mutableStateOf("")

        composeRule.setContent {
            NoteSunTheme(ThemeMode.DARK) {
                PinKeypad(
                    pinValue = pin,
                    onPinChange = { pin = it },
                    onSubmit = {},
                    currentTimeMs = { nowMs }
                )
            }
        }

        // Single physical press mirrored twice within 40ms must enter only one "8".
        composeRule.onNodeWithTag("pin_key_8").performClick()
        nowMs += 40L
        composeRule.onNodeWithTag("pin_key_8").performClick()
        composeRule.waitForIdle()
        assertEquals("8", pin)

        // Switching to a different key immediately must not be blocked.
        nowMs += 20L
        composeRule.onNodeWithTag("pin_key_0").performClick()
        composeRule.waitForIdle()
        assertEquals("80", pin)

        // Deliberate repeated taps spaced past the debounce window enter "8000".
        nowMs += 220L
        composeRule.onNodeWithTag("pin_key_0").performClick()
        nowMs += 220L
        composeRule.onNodeWithTag("pin_key_0").performClick()
        composeRule.waitForIdle()
        assertEquals("8000", pin)

        // Duplicate backspace events within 50ms must remove only one digit.
        nowMs += 220L
        composeRule.onNodeWithTag("pin_key_backspace").performClick()
        nowMs += 50L
        composeRule.onNodeWithTag("pin_key_backspace").performClick()
        composeRule.waitForIdle()
        assertEquals("800", pin)

        // Normal subsequent backspace removes one more digit.
        nowMs += 220L
        composeRule.onNodeWithTag("pin_key_backspace").performClick()
        composeRule.waitForIdle()
        assertEquals("80", pin)
    }
}
