package com.deltalab.app.modules.apkanalyzer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkReportFormatterTest {
    @Test
    fun jsonReportEscapesTextAndIncludesAllAnalysisSections() {
        val result = sampleResult(
            applicationName = "Delta \"Lab\"\nTools",
            requestedPermissions = listOf("android.permission.CAMERA"),
            components = listOf(ApkComponent("Activity", "com.example.Main", exported = true)),
        )

        val json = ApkReportFormatter.toJson(result)

        assertTrue(json.contains("\"applicationName\": \"Delta \\\"Lab\\\"\\nTools\""))
        assertTrue(json.contains("\"requestedPermissions\": [\"android.permission.CAMERA\"]"))
        assertTrue(json.contains("\"exported\": true"))
        assertTrue(json.contains("\"apkSha256\": \"abcd\""))
    }

    @Test
    fun textReportLabelsMissingSignatureAndKeepsLocalSafetyDisclosure() {
        val report = ApkReportFormatter.toText(sampleResult())

        assertTrue(report.contains("Certificados SHA-256:\n- não disponível"))
        assertTrue(report.contains("O arquivo foi inspecionado localmente; não foi executado nem enviado."))
        assertFalse(report.contains("null"))
    }

    private fun sampleResult(
        applicationName: String = "Sample app",
        requestedPermissions: List<String> = emptyList(),
        components: List<ApkComponent> = emptyList(),
    ) = ApkAnalysisResult(
        fileName = "sample.apk",
        fileSizeBytes = 1024,
        applicationName = applicationName,
        packageName = "com.example.sample",
        versionName = null,
        versionCode = 4,
        minSdkVersion = 26,
        targetSdkVersion = 35,
        requestedPermissions = requestedPermissions,
        components = components,
        signingCertificateSha256 = emptyList(),
        apkSha256 = "abcd",
        analyzedAtEpochMillis = 1234,
    )
}
