package com.example.customartcraftorder

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

// Integration test - poori app khul kar screen flow test karna
class IntegrationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appOpens_andHomeScreenShows() {
        // Splash screen par Skip dabao, Login page khulega
        composeRule.onNodeWithText("Skip").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Agar pehle se login hai to seedha Home, warna Guest se Home
        val guest = composeRule.onNodeWithText("Continue as Guest")
        try {
            guest.assertExists()
            guest.performScrollTo().performClick()
            composeRule.waitForIdle()
        } catch (e: AssertionError) {
            // Already logged in, Home pehle hi khul gayi hai
        }

        composeRule.onNodeWithText("Categories").assertExists()
        composeRule.onNodeWithText("Explore").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Explore Crafts").assertIsDisplayed()
    }
}
