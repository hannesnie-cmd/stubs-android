package com.hannes.stubs.phone

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hannes.stubs.phone.ui.onboarding.OnboardingScreen
import com.hannes.stubs.phone.ui.theme.StubsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Headless Compose UI smoke tests via Robolectric.
 * Runs inside `gradle testDebugUnitTest` (and GitHub Actions CI) without needing an emulator.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StubsUiSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboardingWelcome_showsFriendSignInAndOpensSheet() {
        var submittedLink: String? = null

        composeRule.setContent {
            StubsTheme {
                OnboardingScreen(
                    onSignInWithLink = { submittedLink = it },
                    onFinish = {},
                )
            }
        }

        // Welcome headline & existing-friend button render
        composeRule.onNodeWithText("I already have a Stubs link").assertIsDisplayed()

        // Tapping opens the friend link bottom sheet
        composeRule.onNodeWithText("I already have a Stubs link").performClick()
        composeRule.onNodeWithText("Your Stubs link").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in with link").assertIsDisplayed()

        assertEquals(null, submittedLink)
    }

    @Test
    fun onboardingWelcome_showsSignInErrorWhenProvided() {
        composeRule.setContent {
            StubsTheme {
                OnboardingScreen(
                    signInError = "Couldn't read that Stubs link.",
                    onSignInWithLink = {},
                    onFinish = {},
                )
            }
        }

        composeRule.onNodeWithText("I already have a Stubs link").performClick()
        composeRule.onNodeWithText("Couldn't read that Stubs link.").assertIsDisplayed()
    }
}
