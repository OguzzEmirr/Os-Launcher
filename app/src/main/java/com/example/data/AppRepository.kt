package com.example.data

import android.app.ActivityOptions
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.example.model.AppCategory
import com.example.model.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    fun observeInstalledApps(): Flow<List<AppItem>> = callbackFlow {
        val emitCurrentApps = suspend {
            trySend(loadInstalledAppsInternal())
        }

        trySend(withContext(Dispatchers.IO) { loadInstalledAppsInternal() })

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                if (pkg != null) {
                    iconCache.keys.filter { it.startsWith("$pkg/") }.forEach { iconCache.remove(it) }
                }
                trySend(loadInstalledAppsInternal())
            }
        }

        val localeReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(loadInstalledAppsInternal())
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        ContextCompat.registerReceiver(
            context,
            localeReceiver,
            IntentFilter(Intent.ACTION_LOCALE_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )

        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
            try {
                context.unregisterReceiver(localeReceiver)
            } catch (_: Exception) {
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun loadInstalledAppsInternal(): List<AppItem> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        val ownPackage = context.packageName

        return resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != ownPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val activityInfo = info.activityInfo
                val pkgName = activityInfo.packageName
                val actName = activityInfo.name
                val key = "$pkgName/$actName"
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkgName }
                val appInfo = activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val iconBitmap = iconCache.getOrPut(key) {
                    renderDrawableToBitmap(info.loadIcon(packageManager))
                }
                AppItem(
                    packageName = pkgName,
                    activityName = actName,
                    label = label,
                    category = resolveCategory(pkgName, label, appInfo),
                    isSystemApp = isSystem,
                    icon = iconBitmap
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun renderDrawableToBitmap(drawable: Drawable): ImageBitmap {
        val sizePx = 192
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    private fun resolveCategory(
        packageName: String,
        label: String,
        appInfo: ApplicationInfo
    ): AppCategory {
        val pkgLower = packageName.lowercase()
        val labelLower = label.lowercase()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_AUDIO -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.CREATIVITY
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.INFORMATION
                ApplicationInfo.CATEGORY_MAPS -> return AppCategory.INFORMATION
            }
        }

        return when {
            pkgLower.containsAny(
                "messaging", "mms", "dialer", "telecom", "contacts", "whatsapp",
                "telegram", "instagram", "facebook", "twitter", "discord", "slack",
                "signal", "snapchat", "messenger", "phone", "meet", "zoom"
            ) || labelLower.containsAny("phone", "messages", "contacts", "chat", "social") ->
                AppCategory.SOCIAL

            pkgLower.containsAny(
                "camera", "gallery", "photos", "snapseed", "lightroom", "canva",
                "draw", "sketch", "studio", "editor"
            ) || labelLower.containsAny("camera", "photos", "gallery") ->
                AppCategory.CREATIVITY

            pkgLower.containsAny(
                "youtube", "netflix", "spotify", "music", "video", "vlc", "twitch",
                "podcast", "radio", "disney", "hulu", "primevideo", "tiktok"
            ) || labelLower.containsAny("music", "video", "tv", "play") ->
                AppCategory.ENTERTAINMENT

            pkgLower.containsAny(
                "mail", "gmail", "calendar", "docs", "sheets", "drive", "keep",
                "notes", "office", "notion", "todo", "wallet", "bank", "pay", "finance"
            ) || labelLower.containsAny("mail", "calendar", "notes", "drive", "docs", "files") ->
                AppCategory.PRODUCTIVITY

            pkgLower.containsAny(
                "chrome", "browser", "firefox", "edge", "opera", "maps", "news",
                "wikipedia", "reddit", "medium", "kindle", "weather", "translate"
            ) || labelLower.containsAny("browser", "chrome", "maps", "news", "weather") ->
                AppCategory.INFORMATION

            pkgLower.containsAny(
                "amazon", "shop", "ebay", "uber", "doordash", "grubhub", "store", "vending"
            ) || labelLower.containsAny("play store", "shop", "store") ->
                AppCategory.SHOPPING

            pkgLower.containsAny("game", "unity", "roblox", "minecraft", "chess") ->
                AppCategory.GAMES

            pkgLower.containsAny(
                "settings", "deskclock", "clock", "calculator", "documentsui",
                "files", "recorder", "compass", "flashlight", "android.permission"
            ) || labelLower.containsAny("settings", "clock", "calculator", "files", "recorder") ->
                AppCategory.UTILITIES

            else -> AppCategory.OTHER
        }
    }

    private fun String.containsAny(vararg tokens: String): Boolean {
        return tokens.any { this.contains(it) }
    }

    fun launchApp(componentKey: String): Boolean {
        val parts = componentKey.split("/", limit = 2)
        if (parts.size != 2) return false
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(parts[0], parts[1])
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            val options = ActivityOptions.makeBasic()
            context.startActivity(intent, options.toBundle())
            true
        } catch (_: Exception) {
            try {
                val fallback = packageManager.getLaunchIntentForPackage(parts[0])?.apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                } ?: return false
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun requestUninstall(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openWebSearch(query: String) {
        try {
            val encoded = Uri.encode(query)
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=$encoded")
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
