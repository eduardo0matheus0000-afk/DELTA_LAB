package com.deltalab.app.modules.apkanalyzer

data class ApkAnalysisResult(
    val fileName: String,
    val fileSizeBytes: Long,
    val applicationName: String,
    val packageName: String,
    val versionName: String?,
    val versionCode: Long,
    val minSdkVersion: Int,
    val targetSdkVersion: Int,
    val requestedPermissions: List<String>,
    val components: List<ApkComponent>,
    val signingCertificateSha256: List<String>,
    val apkSha256: String,
    val analyzedAtEpochMillis: Long,
)

data class ApkComponent(
    val type: String,
    val className: String,
    val exported: Boolean,
)

data class ApkAnalysisHistoryEntry(
    val fileName: String,
    val packageName: String,
    val versionName: String?,
    val apkSha256: String,
    val analyzedAtEpochMillis: Long,
)
