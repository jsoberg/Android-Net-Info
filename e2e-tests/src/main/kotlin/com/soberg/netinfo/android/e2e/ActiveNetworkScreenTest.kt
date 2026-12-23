package com.soberg.netinfo.android.e2e

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.textAsString
import androidx.test.uiautomator.uiAutomator
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
internal class ActiveNetworkScreenTest {
    /** Simple E2E test that launches the app and confirms basic information is shown. */
    @Test
    fun launchesAndShowsBasicWifiInformation() = uiAutomator {
        device.executeShellCommand("svc wifi enable")
        startApp(
            packageName = instrumentation.targetContext.packageName,
            intentFlags = listOf(Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )

        onElement { textAsString() == "Connection Type" }
        onElement { textAsString() == "WiFi" }
        assertNull(onElementOrNull(timeoutMs = 0) { textAsString() == "Cellular" })
        onElement { textAsString() == "Active Interface Name" }
        onElement { textAsString() == "Local IP Address" }
    }
}
