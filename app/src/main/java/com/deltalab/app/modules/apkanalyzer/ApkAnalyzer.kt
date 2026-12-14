package com.deltalab.app.modules.apkanalyzer

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.DigestInputStream
import java.security.MessageDigest

class ApkAnalyzer(private val context: Context) {
    fun analyze(uri: Uri): ApkAnalysisResult {
        val fileName = displayName(uri)
        val temporaryApk = File.createTempFile("delta-apk-", ".apk", context.cacheDir)
        try {
            val apkDigest = MessageDigest.getInstance("SHA-256")
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Não foi possível abrir o arquivo selecionado.")
            DigestInputStream(input, apkDigest).use { digestInput ->
                FileOutputStream(temporaryApk).use { output ->
                    digestInput.copyTo(output)
                }
            }

            val packageInfo = readPackageInfo(temporaryApk)
            val applicationInfo = packageInfo.applicationInfo
                ?: throw InvalidApkException("O APK não contém informações de aplicativo válidas.")
            applicationInfo.sourceDir = temporaryApk.absolutePath
            applicationInfo.publicSourceDir = temporaryApk.absolutePath

            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            val signingCertificates = signingCertificates(packageInfo)

            return ApkAnalysisResult(
                fileName = fileName,
                fileSizeBytes = temporaryApk.length(),
                applicationName = context.packageManager.getApplicationLabel(applicationInfo).toString(),
                packageName = packageInfo.packageName,
                versionName = packageInfo.versionName,
                versionCode = versionCode,
                minSdkVersion = applicationInfo.minSdkVersion,
                targetSdkVersion = applicationInfo.targetSdkVersion,
                requestedPermissions = packageInfo.requestedPermissions
                    .orEmpty()
                    .distinct()
                    .sorted(),
                components = components(packageInfo),
                signingCertificateSha256 = signingCertificates,
                apkSha256 = apkDigest.digest().toHex(),
                analyzedAtEpochMillis = System.currentTimeMillis(),
            )
        } finally {
            temporaryApk.delete()
        }
    }

    private fun displayName(uri: Uri): String {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            val nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameColumn >= 0 && cursor.moveToFirst()) {
                cursor.getString(nameColumn)?.takeIf(String::isNotBlank)?.let { return it }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf(String::isNotBlank)
            ?: "aplicativo.apk"
    }

    private fun readPackageInfo(file: File): PackageInfo {
        var flags = PackageManager.GET_ACTIVITIES or
            PackageManager.GET_SERVICES or
            PackageManager.GET_RECEIVERS or
            PackageManager.GET_PROVIDERS or
            PackageManager.GET_PERMISSIONS
        flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            flags or PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            flags or PackageManager.GET_SIGNATURES
        }
        return context.packageManager.getPackageArchiveInfo(file.absolutePath, flags)
            ?: throw InvalidApkException("O arquivo selecionado não é um APK válido ou legível.")
    }

    private fun signingCertificates(packageInfo: PackageInfo): List<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.signingInfo?.apkContentsSigners.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            packageInfo.signatures.orEmpty()
        }
        return signatures
            .map { signature -> MessageDigest.getInstance("SHA-256").digest(signature.toByteArray()).toHex() }
            .distinct()
            .sorted()
    }

    private fun components(packageInfo: PackageInfo): List<ApkComponent> = buildList {
        packageInfo.activities.orEmpty().forEach {
            add(ApkComponent("Activity", it.name, it.exported))
        }
        packageInfo.services.orEmpty().forEach {
            add(ApkComponent("Service", it.name, it.exported))
        }
        packageInfo.receivers.orEmpty().forEach {
            add(ApkComponent("Receiver", it.name, it.exported))
        }
        packageInfo.providers.orEmpty().forEach {
            add(ApkComponent("Provider", it.name, it.exported))
        }
    }.sortedWith(compareBy(ApkComponent::type, ApkComponent::className))
}

class InvalidApkException(message: String) : IOException(message)

private fun ByteArray.toHex(): String = joinToString(separator = "") { byte ->
    "%02x".format(byte.toInt() and 0xff)
}
