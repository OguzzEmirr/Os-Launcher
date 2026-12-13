package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.provider.Settings
import android.text.format.DateFormat
import android.view.KeyEvent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.DeviceStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DeviceStatusRepository(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private var torchEnabled = false

    fun observeDeviceStatus(): Flow<DeviceStatus> = callbackFlow {
        fun snapshot(): DeviceStatus {
            val locale = Locale.getDefault()
            val cal = Calendar.getInstance(locale)
            val timePattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
            val datePattern = DateFormat.getBestDateTimePattern(locale, "EEEEMMMd")
            val monthYearPattern = DateFormat.getBestDateTimePattern(locale, "MMMMyyyy")

            val timeFmt = SimpleDateFormat(timePattern, locale)
            val dateFmt = SimpleDateFormat(datePattern, locale)
            val dowFmt = SimpleDateFormat("EEE", locale)
            val monthFmt = SimpleDateFormat("MMMM", locale)
            val monthShortFmt = SimpleDateFormat("MMM", locale)
            val monthYearFmt = SimpleDateFormat(monthYearPattern, locale)

            val shortWeekdays = DateFormatSymbols.getInstance(locale).shortWeekdays
            val weekdayInitials = listOf(
                Calendar.SUNDAY,
                Calendar.MONDAY,
                Calendar.TUESDAY,
                Calendar.WEDNESDAY,
                Calendar.THURSDAY,
                Calendar.FRIDAY,
                Calendar.SATURDAY
            ).map { dow ->
                shortWeekdays.getOrNull(dow)?.trim()?.take(1)?.uppercase(locale) ?: ""
            }

            val monthStartCal = (cal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }
            // Sunday = 0 .. Saturday = 6
            val firstDayOffset = (monthStartCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val currentDay = cal.get(Calendar.DAY_OF_MONTH)

            val batteryIntent = ContextCompat.registerReceiver(
                context,
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_EXPORTED
            )
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val batteryPct = if (scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100

            val (usedGb, freeGb, totalGb) = readStorageGb()
            val (footprintMb, cacheMb) = readLauncherFootprintMb()
            val wifiConnected = isWifiConnected()
            val hasFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
            val vol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
            val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15

            return DeviceStatus(
                timeFormatted = timeFmt.format(cal.time),
                dateFormatted = dateFmt.format(cal.time),
                dayOfWeekShort = dowFmt.format(cal.time).uppercase(locale),
                dayNumber = currentDay.toString(),
                monthName = monthFmt.format(cal.time).uppercase(locale),
                monthShortName = monthShortFmt.format(cal.time).uppercase(locale),
                monthYearLabel = monthYearFmt.format(cal.time),
                weekdayInitials = weekdayInitials,
                firstDayOfWeekOffset = firstDayOffset,
                daysInMonth = daysInMonth,
                currentDayOfMonth = currentDay,
                batteryPercent = batteryPct,
                isCharging = isCharging,
                storageUsedGb = usedGb,
                storageFreeGb = freeGb,
                storageTotalGb = totalGb,
                launcherFootprintMb = footprintMb,
                launcherCacheMb = cacheMb,
                wifiConnected = wifiConnected,
                isTorchOn = torchEnabled,
                hasFlash = hasFlash,
                mediaVolume = vol,
                maxMediaVolume = maxVol,
                isDefaultLauncher = isAppDefaultLauncher()
            )
        }

        trySend(snapshot())

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(snapshot())
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_LOCALE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)

        val torchCallback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && cameraManager != null) {
            object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                    torchEnabled = enabled
                    trySend(snapshot())
                }
            }.also { cb ->
                try {
                    cameraManager.registerTorchCallback(cb, null)
                } catch (_: Exception) {
                }
            }
        } else null

        val tickerJob = launch {
            while (true) {
                delay(5_000L)
                trySend(snapshot())
            }
        }

        awaitClose {
            tickerJob.cancel()
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
            if (torchCallback != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    cameraManager?.unregisterTorchCallback(torchCallback)
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun readStorageGb(): Triple<Float, Float, Float> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.toDouble()
            val availBytes = stat.availableBytes.toDouble()
            val usedBytes = (totalBytes - availBytes).coerceAtLeast(0.0)
            val gbDivisor = 1024.0 * 1024.0 * 1024.0
            Triple(
                (usedBytes / gbDivisor).toFloat(),
                (availBytes / gbDivisor).toFloat(),
                (totalBytes / gbDivisor).toFloat()
            )
        } catch (_: Exception) {
            Triple(16f, 48f, 64f)
        }
    }

    private fun readLauncherFootprintMb(): Pair<Float, Float> {
        return try {
            val filesBytes = dirBytes(context.filesDir)
            val cacheBytes = dirBytes(context.cacheDir)
            val mbDivisor = 1024f * 1024f
            Pair((filesBytes + cacheBytes) / mbDivisor, cacheBytes / mbDivisor)
        } catch (_: Exception) {
            Pair(0f, 0f)
        }
    }

    private fun dirBytes(file: java.io.File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { dirBytes(it) } ?: 0L
    }

    fun openStorageManager() {
        val primaryAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            android.os.storage.StorageManager.ACTION_MANAGE_STORAGE
        } else {
            Settings.ACTION_INTERNAL_STORAGE_SETTINGS
        }
        try {
            context.startActivity(
                Intent(primaryAction).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
        } catch (_: Exception) {
            openSystemSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
        }
    }

    private fun isWifiConnected(): Boolean {
        return try {
            val cm = connectivityManager ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        } catch (_: Exception) {
            false
        }
    }

    fun isAppDefaultLauncher(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolveInfo?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun toggleTorch(): Boolean {
        return try {
            val cm = cameraManager ?: return false
            val backCameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false

            val next = !torchEnabled
            cm.setTorchMode(backCameraId, next)
            torchEnabled = next
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openCamera(): Boolean {
        val actions = listOf(
            MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA,
            MediaStore.ACTION_IMAGE_CAPTURE
        )
        for (action in actions) {
            try {
                val intent = Intent(action).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                return true
            } catch (_: Exception) {
            }
        }
        return false
    }

    fun hasPostNotificationsPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postLocalReminderNotification(title: String, body: String): Boolean {
        if (!hasPostNotificationsPermission()) return false
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return false
            val channelId = "os_launcher_reminders"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notif_channel_desc)
                }
                nm.createNotificationChannel(channel)
            }
            val openIntent = PendingIntent.getActivity(
                context,
                1001,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title.ifBlank { context.getString(R.string.notif_reminder_default_title) })
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(openIntent)
                .setAutoCancel(true)
                .build()
            nm.notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notification)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun setMediaVolume(volume: Int) {
        try {
            val am = audioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, volume.coerceIn(0, max), 0)
        } catch (_: Exception) {
        }
    }

    fun sendMediaKey(keyCode: Int) {
        try {
            val am = audioManager ?: return
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        } catch (_: Exception) {
        }
    }

    fun openSystemSettings(action: String) {
        try {
            val intent = Intent(action).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                )
            } catch (_: Exception) {
            }
        }
    }

    fun buildDefaultLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }
}
