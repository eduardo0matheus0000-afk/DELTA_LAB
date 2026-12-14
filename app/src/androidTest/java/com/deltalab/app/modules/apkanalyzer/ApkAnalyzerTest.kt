package com.deltalab.app.modules.apkanalyzer

import android.app.Activity
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.IBinder
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApkAnalyzerTest {
    @Test
    fun analyzesApkMetadataPermissionsComponentsAndSha256() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val apkFile = File(context.applicationInfo.sourceDir)

        val result = ApkAnalyzer(context).analyze(Uri.fromFile(apkFile))

        assertEquals("base.apk", result.fileName)
        assertEquals(apkFile.length(), result.fileSizeBytes)
        assertEquals(context.packageName, result.packageName)
        assertEquals("1.0.0", result.versionName)
        assertEquals(1L, result.versionCode)
        assertEquals(26, result.minSdkVersion)
        assertEquals(35, result.targetSdkVersion)
        assertEquals(
            context.packageManager.getApplicationLabel(context.applicationInfo).toString(),
            result.applicationName,
        )
        assertTrue(
            result.components.any {
                it.type == "Activity" &&
                    it.className.endsWith(".MainActivity") &&
                    it.exported
            },
        )
        assertEquals(sha256(apkFile), result.apkSha256)
        assertFalse(result.apkSha256.isBlank())
    }

    @Test
    fun readsDeclaredPermissionAndActivityServiceAndReceiverComponents() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val testApkContext = instrumentation.context
        val testApk = File(testApkContext.applicationInfo.sourceDir)

        val result = ApkAnalyzer(instrumentation.targetContext).analyze(Uri.fromFile(testApk))

        assertTrue("android.permission.ACCESS_NETWORK_STATE" in result.requestedPermissions)
        assertTrue(result.requestedPermissions == result.requestedPermissions.sorted())
        assertTrue(
            result.components.any {
                it.type == "Activity" && it.className.endsWith("AnalyzerFixtureActivity") && !it.exported
            },
        )
        assertTrue(
            result.components.any {
                it.type == "Service" && it.className.endsWith("AnalyzerFixtureService") && !it.exported
            },
        )
        assertTrue(
            result.components.any {
                it.type == "Receiver" && it.className.endsWith("AnalyzerFixtureReceiver") && !it.exported
            },
        )
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }

        return digest.digest().joinToString(separator = "") { byte ->
            "%02x".format(byte.toInt() and 0xff)
        }
    }
}

class AnalyzerFixtureActivity : Activity()

class AnalyzerFixtureService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}

class AnalyzerFixtureReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) = Unit
}
