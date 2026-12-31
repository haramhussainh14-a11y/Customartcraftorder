package com.example.customartcraftorder

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Widget/UI test - ek button widget ko test karna
class WidgetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun primaryButton_isShownAndClickable() {
        var clicked = false
        composeRule.setContent {
            MaterialTheme {
                PrimaryButton("Place Order") { clicked = true }
            }
        }

        composeRule.onNodeWithText("Place Order")
            .assertIsDisplayed()
            .performClick()

        assertTrue(clicked)
    }

    @Test
    fun statBox_showsValueAndLabel() {
        composeRule.setContent {
            MaterialTheme {
                StatBox("6", "In Cart")
            }
        }

        composeRule.onNodeWithText("6").assertIsDisplayed()
        composeRule.onNodeWithText("In Cart").assertIsDisplayed()
    }
}
