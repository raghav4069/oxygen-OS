package com.oxygen.experience.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager

/**
 * Real PackageManager-backed source of truth for installed apps. No mock
 * data, no placeholders — this queries the actual device.
 */
class AppRepository(context: Context) {

    private val pm: PackageManager = context.applicationContext.packageManager

    /** All apps that expose a launcher activity, alphabetically sorted. */
    fun getInstalledApps(): List<AppInfo> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(launcherIntent, 0)

        return resolved
            .mapNotNull { resolveInfo ->
                val appInfo = resolveInfo.activityInfo?.applicationInfo ?: return@mapNotNull null
                AppInfo(
                    label = resolveInfo.loadLabel(pm).toString(),
                    packageName = appInfo.packageName,
                    icon = resolveInfo.loadIcon(pm),
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun getLaunchIntent(packageName: String): Intent? =
        pm.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun getPackageInfo(packageName: String) =
        pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)

    fun getRequestedPermissions(packageName: String): List<String> =
        getPackageInfo(packageName).requestedPermissions?.toList().orEmpty()
}
