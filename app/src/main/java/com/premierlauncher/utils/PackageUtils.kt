package com.premierlauncher.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import timber.log.Timber
import javax.inject.Inject

/**
 * Utility class that queries [PackageManager] for all apps that have a
 * launcher entry point (i.e., those that appear in the OS drawer).
 *
 * Results are sorted alphabetically by label.
 */
class PackageUtils @Inject constructor(
    private val context: Context
) {

    /**
     * Returns a list of package names for every launchable (HOME-intent-capable) app.
     *
     * On Android 11+ this requires QUERY_ALL_PACKAGES in the manifest.
     * On older devices the flag is ignored and all apps are returned.
     */
    fun getInstalledApps(): List<String> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return try {
            val resolveInfos: List<ResolveInfo> = pm.queryIntentActivities(mainIntent, 0)
            resolveInfos
                .filter { it.activityInfo.packageName != context.packageName } // exclude self
                .sortedBy { it.loadLabel(pm).toString().lowercase() }
                .map { it.activityInfo.packageName }
        } catch (e: Exception) {
            Timber.e(e, "Failed to query installed apps")
            emptyList()
        }
    }

    /** Creates a launch [Intent] for the given package, or null if unavailable. */
    fun getLaunchIntent(packageName: String): Intent? =
        context.packageManager.getLaunchIntentForPackage(packageName)

    /** Human-readable app label, falling back to the package name. */
    fun getLabel(packageName: String): String = try {
        val pm = context.packageManager
        val info = pm.getApplicationInfo(packageName, 0)
        pm.getApplicationLabel(info).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        packageName
    }
}
