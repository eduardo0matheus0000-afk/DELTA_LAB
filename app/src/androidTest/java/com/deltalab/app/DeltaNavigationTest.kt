package com.deltalab.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeltaNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun clearThemePreference() {
        composeRule.activity.getSharedPreferences("delta_lab_preferences", 0)
            .edit().clear().commit()
        composeRule.activityRule.scenario.recreate()
    }

    @Test
    fun launchesDashboardAndOpensEveryModule() {
        composeRule.onAllNodesWithText("DELTA LAB").onFirst().assertIsDisplayed()
        listOf(
            "APK Analyzer", "Game Engineering", "Aim Lab", "ESP Lab",
            "Memory Lab", "Combat Lab", "Weapon Lab", "Research Center"
        ).forEach { module ->
            composeRule.onNodeWithText(module).performScrollTo().performClick()
            composeRule.onAllNodesWithText(module).onLast().assertIsDisplayed()
            composeRule.onNodeWithContentDescription("Voltar").performClick()
        }
    }

    @Test
    fun settingsCanBeOpenedAndThemeControlIsVisible() {
        composeRule.onNodeWithContentDescription("Configurações").performClick()
        composeRule.onNodeWithText("Tema escuro").assertIsDisplayed()
        composeRule.onNodeWithText("Preferência salva neste dispositivo").assertIsDisplayed()
    }

    @Test
    fun themePreferenceIsPersisted() {
        composeRule.onNodeWithContentDescription("Configurações").performClick()
        composeRule.onNode(isToggleable()).performClick()
        composeRule.waitForIdle()

        assertFalse(
            composeRule.activity.getSharedPreferences("delta_lab_preferences", 0)
                .getBoolean("dark_theme", true)
        )
    }
}
