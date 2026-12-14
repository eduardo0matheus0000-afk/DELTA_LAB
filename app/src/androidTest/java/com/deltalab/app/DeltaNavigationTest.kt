package com.deltalab.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onAllNodesWithText("DELTA LAB").onFirst().assertIsDisplayed()
        listOf(
            "APK Analyzer", "Game Engineering", "Aim Lab", "ESP Lab",
            "Memory Lab", "Combat Lab", "Weapon Lab"
        ).forEach { module ->
            composeRule.onNodeWithTag("dashboard_feature_grid")
                .performScrollToNode(hasText(module))
            composeRule.onNodeWithText(module).performClick()
            composeRule.onAllNodesWithText(module).onLast().assertIsDisplayed()
            if (module == "APK Analyzer") {
                composeRule.onNodeWithText("Selecionar arquivo APK").assertIsDisplayed()
            } else if (module == "Weapon Lab") {
                composeRule.onNodeWithText("Arsenal").assertIsDisplayed()
                composeRule.onNodeWithText("Acessórios").assertIsDisplayed()
            } else {
                composeRule.onNodeWithText("Este módulo ainda não está implementado.").assertIsDisplayed()
            }
            composeRule.onNodeWithContentDescription("Voltar").performClick()
        }
    }

    @Test
    fun settingsCanBeOpenedAndThemeControlIsVisible() {
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onNodeWithText("Ajustes").performClick()
        composeRule.onNodeWithText("Tema escuro").assertIsDisplayed()
        composeRule.onNodeWithText("Preferência salva neste dispositivo").assertIsDisplayed()
    }

    @Test
    fun themePreferenceIsPersisted() {
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onNodeWithText("Ajustes").performClick()
        composeRule.onNode(isToggleable()).performClick()
        composeRule.waitForIdle()

        assertFalse(
            composeRule.activity.getSharedPreferences("delta_lab_preferences", 0)
                .getBoolean("dark_theme", true)
        )
    }

    @Test
    fun researchAndAboutScreensAreReachableFromDashboardNavigation() {
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onNodeWithText("Pesquisa").performClick()
        composeRule.onNodeWithText("O centro de pesquisa ainda está sendo estruturado.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Sobre").performClick()
        composeRule.onNodeWithText("Versão 1.0.0 · Missão 01").assertIsDisplayed()
    }

    @Test
    fun arsenalTabsAndWeaponEditorAreReachable() {
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onNodeWithTag("dashboard_feature_grid").performScrollToNode(hasText("Weapon Lab"))
        composeRule.onNodeWithText("Weapon Lab").performClick()
        composeRule.onNodeWithText("Arsenal").assertIsDisplayed()
        composeRule.onNodeWithText("Armas").assertIsDisplayed()
        composeRule.onNodeWithText("Acessórios").performClick()
        composeRule.onNodeWithText("Adicionar acessório").performClick()
        composeRule.onNodeWithText("Fonte").assertIsDisplayed()
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.onNodeWithContentDescription("Voltar").performClick()
    }
}
