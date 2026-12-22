package org.open.desktop.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import org.open.desktop.core.AppCatalogue
import org.open.desktop.core.DesktopApp
import java.util.concurrent.ConcurrentHashMap

data class LoadedApplication(
    val app: DesktopApp,
    val icon: Drawable?,
)

class InstalledAppsRepository(
    private val context: Context,
) {
    private val packageManager: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, Drawable?>()

    @Suppress("DEPRECATION")
    suspend fun loadApplications(): List<LoadedApplication> =
        withContext(Dispatchers.IO) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            packageManager
                .queryIntentActivities(intent, 0)
                .distinctBy { it.activityInfo.packageName }
                .mapNotNull { resolveInfo ->
                    val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
                    val packageName = activityInfo.packageName ?: return@mapNotNull null
                    val applicationInfo = activityInfo.applicationInfo ?: return@mapNotNull null
                    val label =
                        resolveInfo
                            .loadLabel(packageManager)
                            .toString()
                            .takeIf { it.isNotBlank() }
                            ?: packageName
                    val icon = runCatching { resolveInfo.loadIcon(packageManager) }.getOrNull()
                    iconCache[packageName] = icon
                    LoadedApplication(
                        app =
                            DesktopApp(
                                packageName = packageName,
                                activityName = activityInfo.name.orEmpty(),
                                label = label,
                                category = categoryOf(applicationInfo),
                            ),
                        icon = icon,
                    )
                }.sortedBy { it.app.label.lowercase() }
        }

    fun iconFor(packageName: String): Drawable? =
        iconCache.getOrPut(packageName) {
            runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
        }

    fun launchIntent(packageName: String): Intent? = packageManager.getLaunchIntentForPackage(packageName)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun applicationLabel(packageName: String): String =
        runCatching {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)

    val packageChanges: Flow<Unit> =
        callbackFlow {
            val receiver =
                object : BroadcastReceiver() {
                    override fun onReceive(
                        context: Context,
                        intent: Intent,
                    ) {
                        trySend(Unit)
                    }
                }
            val filter =
                IntentFilter().apply {
                    addAction(Intent.ACTION_PACKAGE_ADDED)
                    addAction(Intent.ACTION_PACKAGE_REMOVED)
                    addAction(Intent.ACTION_PACKAGE_CHANGED)
                    addAction(Intent.ACTION_PACKAGE_REPLACED)
                    addDataScheme("package")
                }
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            trySend(Unit)
            awaitClose { context.unregisterReceiver(receiver) }
        }

    private fun categoryOf(applicationInfo: ApplicationInfo): org.open.desktop.core.AppCategory = AppCatalogue.mapAndroidCategory(applicationInfo.category)
}
