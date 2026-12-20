package com.hannes.stubs.phone

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.hannes.stubs.phone.core.OnboardingDraft
import com.hannes.stubs.phone.core.SportOption
import com.hannes.stubs.phone.ui.onboarding.OnboardingScreen
import com.hannes.stubs.phone.ui.theme.StubsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Headless Compose UI flow & Pixel-resolution PNG screenshot tests via Robolectric.
 * Runs inside `gradle testDebugUnitTest` (and GitHub Actions CI) without needing an emulator.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class StubsUiSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun saveScreenshot(name: String) {
        val dir = File("build/outputs/beta-screenshots").apply { mkdirs() }
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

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

        composeRule.onNodeWithText("I already have a Stubs link").assertIsDisplayed()
        saveScreenshot("01_onboarding_welcome")

        composeRule.onNodeWithText("I already have a Stubs link").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your Stubs link").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in with link").assertIsDisplayed()
        saveScreenshot("02_onboarding_friend_link_sheet")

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
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Couldn't read that Stubs link.").assertIsDisplayed()
    }

    @Test
    fun onboarding_fullEightStepFlowCompletesAndCapturesScreenshots() {
        var finishedDraft: OnboardingDraft? = null

        composeRule.setContent {
            StubsTheme {
                OnboardingScreen(
                    onSignInWithLink = {},
                    onFinish = { finishedDraft = it },
                )
            }
        }

        // Step 1: Welcome -> Name
        composeRule.onNodeWithText("Get started").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("YOUR NAME").assertIsDisplayed()
        composeRule.onNodeWithText("First name").performTextInput("Hannes")
        composeRule.waitForIdle()
        saveScreenshot("03_onboarding_name")

        // Step 2: Name -> Sports
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SPORTS").assertIsDisplayed()
        composeRule.onNodeWithText(SportOption.NFL.title).performClick()
        composeRule.waitForIdle()
        saveScreenshot("04_onboarding_sports")

        // Step 3: Sports -> Teams
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("YOUR TEAMS").assertIsDisplayed()
        saveScreenshot("05_onboarding_teams")

        // Step 4: Teams -> Coverage
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("COVERAGE").assertIsDisplayed()
        saveScreenshot("06_onboarding_coverage")

        // Step 5: Coverage -> TV Language
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("TV LANGUAGE").assertIsDisplayed()
        saveScreenshot("07_onboarding_tv_language")

        // Step 6: TV Language -> Spoilers
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SPOILERS").assertIsDisplayed()
        saveScreenshot("08_onboarding_spoilers")

        // Step 7: Spoilers -> Building Story
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BUILDING STORY").assertIsDisplayed()
        saveScreenshot("09_onboarding_building")

        // Step 8: Finish onboarding
        composeRule.onNodeWithText("I'm done, open Stubs").performClick()
        composeRule.waitForIdle()

        assertNotNull("Expected onboarding onFinish callback", finishedDraft)
        assertEquals("Hannes", finishedDraft!!.name)
        assertTrue(finishedDraft!!.selectedSports.isNotEmpty())
    }
}
