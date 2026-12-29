package com.nagopy.android.yoursystemisuptodate

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast

class StartActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (resolveUpdateTarget(intent.action)) {
            UpdateTarget.SYSTEM -> openSystemUpdateSettings()
            UpdateTarget.GOOGLE_PLAY -> if (!GooglePlaySystemUpdate.open(this)) {
                Toast.makeText(this, R.string.play_update_open_failed, Toast.LENGTH_LONG).show()
            }
            UpdateTarget.UNKNOWN -> Log.e(TAG, "Unexpected action: ${intent.action}")
        }
        // Refresh after the launch, so a failure here cannot keep the screen from opening,
        // and do not let it crash the app either.
        try {
            AndroidVersionWidgetProvider.refreshAllWidgets(this)
            GooglePlayUpdateWidgetProvider.refreshAllWidgets(this)
        } catch (e: RuntimeException) {
            Log.e(TAG, "Failed to refresh the widgets", e)
        }
        requestAgeSignal(this)
        finish()
    }

    private fun openSystemUpdateSettings() {
        if (tryOpenSettings(ACTION_SYSTEM_UPDATE_SETTINGS)) return

        val message = if (tryOpenSettings(Settings.ACTION_DEVICE_INFO_SETTINGS)) {
            R.string.device_info_opened
        } else {
            R.string.system_update_open_failed
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun tryOpenSettings(action: String): Boolean {
        val intent = Intent(action)
        return try {
            intent.component = findSettingsActivity(intent) ?: return false
            startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "Activity not found for $action", e)
            false
        } catch (e: SecurityException) {
            Log.e(TAG, "Not allowed to start $action", e)
            false
        }
    }

    private fun findSettingsActivity(intent: Intent): ComponentName? {
        val deviceInfo = intent.action == Settings.ACTION_DEVICE_INFO_SETTINGS
        val resolveInfos = packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_SYSTEM_ONLY or (if (deviceInfo) PackageManager.MATCH_DEFAULT_ONLY else 0),
        )
        if (deviceInfo) {
            val info = resolveInfos.firstOrNull { it.activityInfo?.exported == true }?.activityInfo
                ?: return null
            return ComponentName(info.packageName, info.name)
        }
        val candidates = resolveInfos.mapNotNull { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
            if (!activityInfo.exported) return@mapNotNull null
            SystemUpdateActivityCandidate(
                packageName = activityInfo.packageName,
                className = activityInfo.name,
                priority = resolveInfo.priority,
            )
        }
        val selected = selectSystemUpdateActivity(candidates) ?: return null
        return ComponentName(selected.packageName, selected.className)
    }

    companion object {
        private const val TAG = "StartActivity"
        private const val ACTION_SYSTEM_UPDATE_SETTINGS = "android.settings.SYSTEM_UPDATE_SETTINGS"
    }
}

internal data class SystemUpdateActivityCandidate(
    val packageName: String,
    val className: String,
    val priority: Int,
)

internal fun selectSystemUpdateActivity(
    candidates: List<SystemUpdateActivityCandidate>,
): SystemUpdateActivityCandidate? = candidates
    .filter { it.priority > 0 }
    .maxByOrNull { it.priority }
    ?: candidates.singleOrNull { it.priority == 0 }
