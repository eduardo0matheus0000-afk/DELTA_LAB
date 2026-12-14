package com.deltalab.app

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deltalab.app.modules.apkanalyzer.ApkAnalysisHistory
import com.deltalab.app.modules.apkanalyzer.ApkAnalysisResult
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationAndComponentsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun clearThemePreference() {
        composeRule.activity.getSharedPreferences("delta_lab_preferences", 0)
            .edit().clear().commit()
        composeRule.activityRule.scenario.recreate()
    }

    @Test
    fun splashOpensDashboardAndApkAnalyzerOpensLocalFilePicker() {
        composeRule.onNodeWithText("INICIAR MISSÃO").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Painel de operações").assertIsDisplayed()
        composeRule.onNodeWithText("APK Analyzer").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Selecionar arquivo APK").assertIsDisplayed()
        composeRule.onNodeWithText("O APK não é instalado, executado nem enviado. A análise lê o arquivo selecionado neste dispositivo.")
            .assertIsDisplayed()
    }

    @Test
    fun apkSelectionLaunchesTheAndroidDocumentPicker() {
        Intents.init()
        try {
            intending(hasAction(Intent.ACTION_OPEN_DOCUMENT)).respondWith(
                Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null),
            )

            composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
            composeRule.onNodeWithText("APK Analyzer").performClick()
            composeRule.onNodeWithText("Selecionar arquivo APK").performClick()

            intended(hasAction(Intent.ACTION_OPEN_DOCUMENT))
        } finally {
            Intents.release()
        }
    }

    @Test
    fun dashboardNavigationOpensResearchSettingsAndAbout() {
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onNodeWithText("Pesquisa").performClick()
        composeRule.onNodeWithText("O centro de pesquisa ainda está sendo estruturado.").assertIsDisplayed()
        composeRule.onNodeWithText("Ajustes").performClick()
        composeRule.onNodeWithText("Preferência salva neste dispositivo").assertIsDisplayed()
        composeRule.onNodeWithText("Sobre").performClick()
        composeRule.onNodeWithText("Versão 1.0.0 · Missão 01").assertIsDisplayed()
    }

    @Test
    fun themeSwitchChangesTheAppAppearanceSetting() {
        composeRule.onNodeWithText("INICIAR MISSÃO").performClick()
        composeRule.onNodeWithText("Ajustes").performClick()
        composeRule.onNodeWithContentDescription("Tema escuro").assertIsOn().performClick().assertIsOff()
    }

    @Test
    fun apkAnalysisHistoryPersistsAndKeepsTheNewestTwentyEntries() {
        val preferences = composeRule.activity.getSharedPreferences("apk_history_test", 0)
        preferences.edit().clear().commit()
        val history = ApkAnalysisHistory(preferences)

        repeat(22) { index ->
            history.record(
                ApkAnalysisResult(
                    fileName = "sample-$index.apk",
                    fileSizeBytes = 100,
                    applicationName = "Sample",
                    packageName = "com.example.sample",
                    versionName = "1.0",
                    versionCode = 1,
                    minSdkVersion = 26,
                    targetSdkVersion = 35,
                    requestedPermissions = emptyList(),
                    components = emptyList(),
                    signingCertificateSha256 = emptyList(),
                    apkSha256 = "hash-$index",
                    analyzedAtEpochMillis = index.toLong(),
                ),
            )
        }

        val loaded = ApkAnalysisHistory(preferences).load()
        assertEquals(20, loaded.size)
        assertEquals("sample-21.apk", loaded.first().fileName)
        assertEquals("sample-2.apk", loaded.last().fileName)
    }
}
