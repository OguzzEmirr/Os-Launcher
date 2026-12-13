package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class AppCategory(@StringRes val displayNameRes: Int) {
    SOCIAL(R.string.cat_social),
    PRODUCTIVITY(R.string.cat_productivity),
    ENTERTAINMENT(R.string.cat_entertainment),
    CREATIVITY(R.string.cat_creativity),
    UTILITIES(R.string.cat_utilities),
    GAMES(R.string.cat_games),
    INFORMATION(R.string.cat_information),
    SHOPPING(R.string.cat_shopping),
    OTHER(R.string.cat_other)
}

data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val isSystemApp: Boolean,
    val icon: ImageBitmap?
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}

enum class GlassStyle(
    @StringRes val displayNameRes: Int,
    @StringRes val shortNameRes: Int,
    @StringRes val subtitleRes: Int,
    val isVipOnly: Boolean
) {
    LIQUID_CLEAR(
        displayNameRes = R.string.glass_clear_name,
        shortNameRes = R.string.glass_clear_short,
        subtitleRes = R.string.glass_clear_sub,
        isVipOnly = false
    ),
    LIQUID_DARK(
        displayNameRes = R.string.glass_dark_name,
        shortNameRes = R.string.glass_dark_short,
        subtitleRes = R.string.glass_dark_sub,
        isVipOnly = true
    ),
    LIQUID_LIGHT(
        displayNameRes = R.string.glass_light_name,
        shortNameRes = R.string.glass_light_short,
        subtitleRes = R.string.glass_light_sub,
        isVipOnly = true
    )
}

enum class IconFinish(
    @StringRes val displayNameRes: Int,
    val isVipOnly: Boolean
) {
    VIVID_IOS(R.string.icon_finish_vivid, isVipOnly = false),
    LIQUID_GLASS(R.string.icon_finish_liquid, isVipOnly = true)
}

enum class IconShapeOption(
    @StringRes val displayNameRes: Int,
    val isVipOnly: Boolean
) {
    SQUIRCLE(R.string.shape_squircle, isVipOnly = false),
    CIRCLE(R.string.shape_circle, isVipOnly = false),
    ROUNDED_SQUARE(R.string.shape_rounded, isVipOnly = false),
    CUT_CORNER(R.string.shape_gem, isVipOnly = true),
    TEARDROP(R.string.shape_teardrop, isVipOnly = true),
    LEAF(R.string.shape_leaf, isVipOnly = true)
}

enum class IconPackSource {
    ZIP_ARCHIVE,
    IMAGE_COLLECTION,
    INSTALLED_APP
}

data class ImportedIconPack(
    val id: String,
    val name: String,
    val sourceType: IconPackSource,
    val sourcePackageName: String? = null,
    val iconEntries: Map<String, String> = emptyMap(),
    val allIconEntries: List<IconPackEntry> = emptyList()
)

data class IconPackEntry(
    val key: String,
    val displayName: String,
    val resourceRef: String
)

sealed interface CustomIconSource {
    data class LocalFile(val path: String) : CustomIconSource
    data class PackEntry(val packId: String, val entryKey: String) : CustomIconSource
    data class BuiltinIosKind(val kindName: String) : CustomIconSource
}

data class AppCustomization(
    val componentKey: String,
    val customLabel: String? = null,
    val iconShape: IconShapeOption? = null,
    val customIconSource: CustomIconSource? = null
)

enum class WidgetType(
    @StringRes val displayNameRes: Int,
    @StringRes val descriptionRes: Int,
    val isWide: Boolean
) {
    WEATHER_TIME(
        displayNameRes = R.string.widget_weather_name,
        descriptionRes = R.string.widget_weather_desc,
        isWide = true
    ),
    MEDIA_CONTROLS(
        displayNameRes = R.string.widget_media_name,
        descriptionRes = R.string.widget_media_desc,
        isWide = true
    ),
    CALENDAR(
        displayNameRes = R.string.widget_calendar_name,
        descriptionRes = R.string.widget_calendar_desc,
        isWide = false
    ),
    BATTERY(
        displayNameRes = R.string.widget_battery_name,
        descriptionRes = R.string.widget_battery_desc,
        isWide = false
    ),
    STORAGE(
        displayNameRes = R.string.widget_storage_name,
        descriptionRes = R.string.widget_storage_desc,
        isWide = false
    ),
    PHOTOS_FRAME(
        displayNameRes = R.string.widget_photos_name,
        descriptionRes = R.string.widget_photos_desc,
        isWide = false
    ),
    NOTES(
        displayNameRes = R.string.widget_notes_name,
        descriptionRes = R.string.widget_notes_desc,
        isWide = true
    )
}

sealed interface HomeItem {
    val id: String

    data class AppShortcut(
        override val id: String,
        val componentKey: String
    ) : HomeItem

    data class LauncherSettingsShortcut(
        override val id: String = "builtin_launcher_settings"
    ) : HomeItem

    data class Folder(
        override val id: String,
        val title: String,
        val appKeys: List<String>
    ) : HomeItem

    data class Widget(
        override val id: String,
        val type: WidgetType
    ) : HomeItem
}

data class QuickNote(
    val id: String,
    val text: String,
    val isDone: Boolean
)

data class PresetWallpaper(
    val id: String,
    @StringRes val titleRes: Int,
    @DrawableRes val drawableRes: Int,
    val isDarkBackdrop: Boolean,
    val isVipOnly: Boolean = false
)

object LauncherWallpapers {
    val presets = listOf(
        PresetWallpaper(
            id = "aurora",
            titleRes = R.string.wallpaper_aurora,
            drawableRes = R.drawable.img_wallpaper_aurora_1797178059686,
            isDarkBackdrop = true,
            isVipOnly = false
        ),
        PresetWallpaper(
            id = "sunset",
            titleRes = R.string.wallpaper_sunset,
            drawableRes = R.drawable.img_wallpaper_sunset_1797178060038,
            isDarkBackdrop = true,
            isVipOnly = false
        ),
        PresetWallpaper(
            id = "emerald",
            titleRes = R.string.wallpaper_emerald,
            drawableRes = R.drawable.img_wallpaper_emerald_1797178060935,
            isDarkBackdrop = true,
            isVipOnly = true
        ),
        PresetWallpaper(
            id = "titanium",
            titleRes = R.string.wallpaper_titanium,
            drawableRes = R.drawable.img_wallpaper_titanium_1797178060882,
            isDarkBackdrop = true,
            isVipOnly = true
        )
    )

    fun byId(id: String): PresetWallpaper {
        return presets.firstOrNull { it.id == id } ?: presets.first()
    }
}

enum class LockClockStyle(
    @StringRes val displayNameRes: Int,
    val isVipOnly: Boolean
) {
    CLASSIC(R.string.clock_style_classic, isVipOnly = false),
    EDITORIAL(R.string.clock_style_editorial, isVipOnly = true),
    ROUNDED(R.string.clock_style_rounded, isVipOnly = false),
    LIQUID_GLASS(R.string.clock_style_liquid, isVipOnly = true)
}

enum class LockClockTint(
    @StringRes val displayNameRes: Int,
    val colorHex: Long,
    val isVipOnly: Boolean
) {
    CRYSTAL_WHITE(R.string.clock_tint_crystal, 0xFFFFFFFF, isVipOnly = false),
    ICE_BLUE(R.string.clock_tint_sky, 0xFF8CD3FF, isVipOnly = true),
    SUNSET_GOLD(R.string.clock_tint_gold, 0xFFFFD88A, isVipOnly = true),
    MINT_AURORA(R.string.clock_tint_aurora, 0xFF8CFFCB, isVipOnly = true),
    ROSE_QUARTZ(R.string.clock_tint_rose, 0xFFFFB2C8, isVipOnly = true)
}

enum class LockNotificationMode(@StringRes val displayNameRes: Int) {
    STACK(R.string.notif_mode_stack),
    LIST(R.string.notif_mode_list),
    COUNT(R.string.notif_mode_count)
}

enum class LockNotificationCategory {
    SYSTEM_BATTERY,
    FOCUS,
    TIMER,
    MEDIA,
    STORAGE,
    REMINDER,
    LAUNCHER_TIP
}

data class LockNotificationItem(
    val id: String,
    val appLabel: String,
    val title: String,
    val body: String,
    val timestampLabel: String,
    val category: LockNotificationCategory,
    val isUserReminder: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class FaceIdPhase {
    LOCKED,
    SCANNING,
    VERIFIED,
    PASSCODE_ENTRY
}

data class LauncherPreferences(
    val isVipUnlocked: Boolean = false,
    val selectedWallpaperId: String = "aurora",
    val customWallpaperUri: String? = null,
    val glassStyle: GlassStyle = GlassStyle.LIQUID_CLEAR,
    val iconFinish: IconFinish = IconFinish.VIVID_IOS,
    val globalIconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    val activeIconPackId: String? = null,
    val importedIconPacks: List<ImportedIconPack> = emptyList(),
    val appCustomizations: Map<String, AppCustomization> = emptyMap(),
    val isDarkGlass: Boolean = true,
    val showIconLabels: Boolean = true,
    val useIosIcons: Boolean = true,
    val useIosNames: Boolean = false,
    val gridColumns: Int = 4,
    val dockKeys: List<String> = emptyList(),
    val pages: List<List<HomeItem>> = emptyList(),
    val quickNotes: List<QuickNote> = emptyList(),
    val focusModeEnabled: Boolean = false,
    val lockScreenEnabled: Boolean = true,
    val lockClockStyle: LockClockStyle = LockClockStyle.CLASSIC,
    val lockClockTint: LockClockTint = LockClockTint.CRYSTAL_WHITE,
    val lockNotificationMode: LockNotificationMode = LockNotificationMode.STACK,
    val showLockScreenWidgets: Boolean = true,
    val lockPasscode: String? = null,
    val lockReminders: List<LockNotificationItem> = emptyList(),
    val dismissedLockNotifIds: Set<String> = emptySet(),
    val hasInitializedLayout: Boolean = false
)

data class DeviceStatus(
    val timeFormatted: String = "09:41",
    val dateFormatted: String = "Sunday, Dec 13",
    val dayOfWeekShort: String = "SUN",
    val dayNumber: String = "13",
    val monthName: String = "DECEMBER",
    val monthShortName: String = "DEC",
    val monthYearLabel: String = "December 2026",
    val weekdayInitials: List<String> = listOf("S", "M", "T", "W", "T", "F", "S"),
    val firstDayOfWeekOffset: Int = 1,
    val daysInMonth: Int = 31,
    val currentDayOfMonth: Int = 13,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val storageUsedGb: Float = 24f,
    val storageFreeGb: Float = 40f,
    val storageTotalGb: Float = 64f,
    val launcherFootprintMb: Float = 0f,
    val launcherCacheMb: Float = 0f,
    val wifiConnected: Boolean = true,
    val isTorchOn: Boolean = false,
    val hasFlash: Boolean = false,
    val mediaVolume: Int = 8,
    val maxMediaVolume: Int = 15,
    val isDefaultLauncher: Boolean = false
)

sealed interface ContextMenuTarget {
    data class AppOnHome(
        val item: HomeItem.AppShortcut,
        val pageIndex: Int,
        val app: AppItem
    ) : ContextMenuTarget

    data class AppInDock(
        val app: AppItem
    ) : ContextMenuTarget

    data class FolderOnHome(
        val folder: HomeItem.Folder,
        val pageIndex: Int
    ) : ContextMenuTarget

    data class WidgetOnHome(
        val widget: HomeItem.Widget,
        val pageIndex: Int
    ) : ContextMenuTarget

    data class AppInLibrary(
        val app: AppItem
    ) : ContextMenuTarget
}
