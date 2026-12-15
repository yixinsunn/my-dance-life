package com.yixinsunn.mydancelife

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ManifestPermissionTest {

    @Test
    fun appRequestsNoNetworkPermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = packageInfo.requestedPermissions?.toList().orEmpty()

        assertFalse(requested.contains(Manifest.permission.INTERNET))
        assertFalse(requested.contains(Manifest.permission.ACCESS_NETWORK_STATE))
    }

    @Test
    fun appDeclaresLauncherIconAndDisablesBackup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertTrue("应用必须声明启动图标", context.applicationInfo.icon != 0)
        assertTrue(
            "allowBackup 必须关闭",
            context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP == 0
        )
    }

    @Test
    fun appProvidesDataExtractionRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val rulesId = context.resources.getIdentifier(
            "data_extraction_rules",
            "xml",
            context.packageName
        )

        assertTrue("Android 12+ 必须提供 data_extraction_rules", rulesId != 0)
    }
}
