package com.example.study_nest

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented UI tests covering core screens and Compose interactions
 */
@RunWith(AndroidJUnit4::class)
class StudyNestComposeUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testHomeScreen_rendersStudyNestTitle() {
        composeTestRule.onNodeWithText("StudyNest").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quick actions").assertIsDisplayed()
        composeTestRule.onNodeWithText("My courses").assertIsDisplayed()
    }

    @Test
    fun testBottomNavigation_coursesTab() {
        composeTestRule.onNodeWithText("Courses").performClick()
        composeTestRule.onNodeWithText("Mobile Application Development").assertIsDisplayed()
        composeTestRule.onNodeWithText("Database Systems").assertIsDisplayed()
    }

    @Test
    fun testBottomNavigation_aiRevisionTab() {
        composeTestRule.onNodeWithText("AI revision").performClick()
        composeTestRule.onNodeWithText("Pick a topic and Gemini will generate revision questions. Needs internet.").assertIsDisplayed()
    }

    @Test
    fun testBottomNavigation_remindersTab() {
        composeTestRule.onNodeWithText("Reminders").performClick()
        composeTestRule.onNodeWithText("Mobility").assertIsDisplayed()
        composeTestRule.onNodeWithText("Normalisation").assertIsDisplayed()
    }
}
