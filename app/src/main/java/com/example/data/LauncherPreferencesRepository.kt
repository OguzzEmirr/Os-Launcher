package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppCategory
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.CustomIconSource
import com.example.model.GlassStyle
import com.example.model.HomeItem
import com.example.model.IconFinish
import com.example.model.IconPackEntry
import com.example.model.IconPackSource
import com.example.model.IconShapeOption
import com.example.model.ImportedIconPack
import com.example.model.LauncherPreferences
import com.example.model.LockClockStyle
import com.example.model.LockClockTint
import com.example.model.LockNotificationCategory
import com.example.model.LockNotificationItem
import com.example.model.LockNotificationMode
import com.example.model.QuickNote
import com.example.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "os_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_WALLPAPER = stringPreferencesKey("selected_wallpaper")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val ICON_FINISH = stringPreferencesKey("icon_finish")
        val GLOBAL_ICON_SHAPE = stringPreferencesKey("global_icon_shape")
        val ACTIVE_ICON_PACK_ID = stringPreferencesKey("active_icon_pack_id")
        val IMPORTED_ICON_PACKS_JSON = stringPreferencesKey("imported_icon_packs_json")
        val APP_CUSTOMIZATIONS_JSON = stringPreferencesKey("app_customizations_json")
        val IS_DARK_GLASS = booleanPreferencesKey("is_dark_glass")
        val SHOW_ICON_LABELS = booleanPreferencesKey("show_icon_labels")
        val USE_IOS_ICONS = booleanPreferencesKey("use_ios_icons")
        val USE_IOS_NAMES = booleanPreferencesKey("use_ios_names")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val DOCK_KEYS_JSON = stringPreferencesKey("dock_keys_json")
        val PAGES_JSON = stringPreferencesKey("pages_json")
        val QUICK_NOTES_JSON = stringPreferencesKey("quick_notes_json")
        val FOCUS_MODE = booleanPreferencesKey("focus_mode")
        val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val LOCK_CLOCK_TINT = stringPreferencesKey("lock_clock_tint")
        val LOCK_NOTIFICATION_MODE = stringPreferencesKey("lock_notification_mode")
        val SHOW_LOCK_SCREEN_WIDGETS = booleanPreferencesKey("show_lock_screen_widgets")
        val LOCK_PASSCODE = stringPreferencesKey("lock_passcode")
        val LOCK_REMINDERS_JSON = stringPreferencesKey("lock_reminders_json")
        val DISMISSED_LOCK_NOTIF_IDS_JSON = stringPreferencesKey("dismissed_lock_notif_ids_json")
        val IS_VIP_UNLOCKED = booleanPreferencesKey("is_vip_unlocked")
        val HAS_INITIALIZED = booleanPreferencesKey("has_initialized")
    }

    private fun localizedDefaultQuickNotes(): List<QuickNote> = listOf(
        QuickNote("note_1", context.getString(com.example.R.string.default_quick_note_1), false),
        QuickNote("note_2", context.getString(com.example.R.string.default_quick_note_2), false),
        QuickNote("note_3", context.getString(com.example.R.string.default_quick_note_3), false)
    )

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        val notesJson = prefs[Keys.QUICK_NOTES_JSON]
        val quickNotes = if (notesJson != null) {
            decodeQuickNotes(notesJson)
        } else {
            localizedDefaultQuickNotes()
        }

        val darkGlass = prefs[Keys.IS_DARK_GLASS] ?: true
        val glassStyleName = prefs[Keys.GLASS_STYLE]
        val glassStyle = GlassStyle.entries.firstOrNull { it.name == glassStyleName }
            ?: if (darkGlass) GlassStyle.LIQUID_CLEAR else GlassStyle.LIQUID_LIGHT
        val iconFinishName = prefs[Keys.ICON_FINISH]
        val iconFinish = IconFinish.entries.firstOrNull { it.name == iconFinishName }
            ?: IconFinish.VIVID_IOS
        val globalShapeName = prefs[Keys.GLOBAL_ICON_SHAPE]
        val globalIconShape = IconShapeOption.entries.firstOrNull { it.name == globalShapeName }
            ?: IconShapeOption.SQUIRCLE

        val lockClockStyle = LockClockStyle.entries.firstOrNull { it.name == prefs[Keys.LOCK_CLOCK_STYLE] }
            ?: LockClockStyle.CLASSIC
        val lockClockTint = LockClockTint.entries.firstOrNull { it.name == prefs[Keys.LOCK_CLOCK_TINT] }
            ?: LockClockTint.CRYSTAL_WHITE
        val lockNotifMode = LockNotificationMode.entries.firstOrNull { it.name == prefs[Keys.LOCK_NOTIFICATION_MODE] }
            ?: LockNotificationMode.STACK

        LauncherPreferences(
            isVipUnlocked = prefs[Keys.IS_VIP_UNLOCKED] ?: false,
            selectedWallpaperId = prefs[Keys.SELECTED_WALLPAPER] ?: "aurora",
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            glassStyle = glassStyle,
            iconFinish = iconFinish,
            globalIconShape = globalIconShape,
            activeIconPackId = prefs[Keys.ACTIVE_ICON_PACK_ID],
            importedIconPacks = decodeIconPacks(prefs[Keys.IMPORTED_ICON_PACKS_JSON]),
            appCustomizations = decodeAppCustomizations(prefs[Keys.APP_CUSTOMIZATIONS_JSON]),
            isDarkGlass = glassStyle != GlassStyle.LIQUID_LIGHT,
            showIconLabels = prefs[Keys.SHOW_ICON_LABELS] ?: true,
            useIosIcons = prefs[Keys.USE_IOS_ICONS] ?: true,
            useIosNames = prefs[Keys.USE_IOS_NAMES] ?: false,
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
            dockKeys = decodeStringList(prefs[Keys.DOCK_KEYS_JSON]),
            pages = decodePages(prefs[Keys.PAGES_JSON]),
            quickNotes = quickNotes,
            focusModeEnabled = prefs[Keys.FOCUS_MODE] ?: false,
            lockScreenEnabled = prefs[Keys.LOCK_SCREEN_ENABLED] ?: true,
            lockClockStyle = lockClockStyle,
            lockClockTint = lockClockTint,
            lockNotificationMode = lockNotifMode,
            showLockScreenWidgets = prefs[Keys.SHOW_LOCK_SCREEN_WIDGETS] ?: true,
            lockPasscode = prefs[Keys.LOCK_PASSCODE]?.takeIf { it.length == 4 },
            lockReminders = decodeLockReminders(prefs[Keys.LOCK_REMINDERS_JSON]),
            dismissedLockNotifIds = decodeStringList(prefs[Keys.DISMISSED_LOCK_NOTIF_IDS_JSON]).toSet(),
            hasInitializedLayout = prefs[Keys.HAS_INITIALIZED] ?: false
        )
    }

    suspend fun setVipUnlocked(unlocked: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.IS_VIP_UNLOCKED] = unlocked
        }
    }

    suspend fun initializeDefaultLayoutIfNeeded(apps: List<AppItem>) {
        if (apps.isEmpty()) return
        context.launcherDataStore.edit { prefs ->
            if (prefs[Keys.HAS_INITIALIZED] == true) return@edit

            val (dockKeys, pages) = buildSmartInitialLayout(apps)
            prefs[Keys.DOCK_KEYS_JSON] = encodeStringList(dockKeys)
            prefs[Keys.PAGES_JSON] = encodePages(pages)
            prefs[Keys.HAS_INITIALIZED] = true
        }
    }

    suspend fun saveLayout(dockKeys: List<String>, pages: List<List<HomeItem>>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DOCK_KEYS_JSON] = encodeStringList(dockKeys)
            prefs[Keys.PAGES_JSON] = encodePages(pages)
            prefs[Keys.HAS_INITIALIZED] = true
        }
    }

    suspend fun resetLayout(apps: List<AppItem>) {
        val (dockKeys, pages) = buildSmartInitialLayout(apps)
        saveLayout(dockKeys, pages)
    }

    suspend fun setWallpaper(presetId: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SELECTED_WALLPAPER] = presetId
            prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
        }
    }

    suspend fun setCustomWallpaperUri(uri: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_WALLPAPER_URI] = uri
        }
    }

    suspend fun setDarkGlass(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_GLASS] = enabled
            prefs[Keys.GLASS_STYLE] = if (enabled) GlassStyle.LIQUID_DARK.name else GlassStyle.LIQUID_LIGHT.name
        }
    }

    suspend fun setGlassStyle(style: GlassStyle) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.GLASS_STYLE] = style.name
            prefs[Keys.IS_DARK_GLASS] = style != GlassStyle.LIQUID_LIGHT
        }
    }

    suspend fun setIconFinish(finish: IconFinish) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_FINISH] = finish.name
        }
    }

    suspend fun setGlobalIconShape(shape: IconShapeOption) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.GLOBAL_ICON_SHAPE] = shape.name
        }
    }

    suspend fun setActiveIconPackId(packId: String?) {
        context.launcherDataStore.edit { prefs ->
            if (packId == null) {
                prefs.remove(Keys.ACTIVE_ICON_PACK_ID)
            } else {
                prefs[Keys.ACTIVE_ICON_PACK_ID] = packId
            }
        }
    }

    suspend fun saveImportedIconPacks(packs: List<ImportedIconPack>, activePackId: String? = null) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.IMPORTED_ICON_PACKS_JSON] = encodeIconPacks(packs)
            if (activePackId != null) {
                prefs[Keys.ACTIVE_ICON_PACK_ID] = activePackId
            } else {
                val currentActive = prefs[Keys.ACTIVE_ICON_PACK_ID]
                if (currentActive != null && packs.none { it.id == currentActive }) {
                    prefs.remove(Keys.ACTIVE_ICON_PACK_ID)
                }
            }
        }
    }

    suspend fun saveAppCustomization(customization: AppCustomization) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeAppCustomizations(prefs[Keys.APP_CUSTOMIZATIONS_JSON]).toMutableMap()
            val isEmptyOverride = customization.customLabel.isNullOrBlank() &&
                customization.iconShape == null &&
                customization.customIconSource == null
            if (isEmptyOverride) {
                current.remove(customization.componentKey)
            } else {
                current[customization.componentKey] = customization
            }
            prefs[Keys.APP_CUSTOMIZATIONS_JSON] = encodeAppCustomizations(current)
        }
    }

    suspend fun clearAppCustomization(componentKey: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeAppCustomizations(prefs[Keys.APP_CUSTOMIZATIONS_JSON]).toMutableMap()
            current.remove(componentKey)
            prefs[Keys.APP_CUSTOMIZATIONS_JSON] = encodeAppCustomizations(current)
        }
    }

    suspend fun setShowIconLabels(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_ICON_LABELS] = show
        }
    }

    suspend fun setUseIosIcons(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.USE_IOS_ICONS] = enabled
        }
    }

    suspend fun setUseIosNames(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.USE_IOS_NAMES] = enabled
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5)
        }
    }

    suspend fun setFocusMode(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.FOCUS_MODE] = enabled
        }
    }

    suspend fun saveQuickNotes(notes: List<QuickNote>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.QUICK_NOTES_JSON] = encodeQuickNotes(notes)
        }
    }

    suspend fun setLockScreenEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LOCK_SCREEN_ENABLED] = enabled
        }
    }

    suspend fun setLockClockStyle(style: LockClockStyle) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LOCK_CLOCK_STYLE] = style.name
        }
    }

    suspend fun setLockClockTint(tint: LockClockTint) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LOCK_CLOCK_TINT] = tint.name
        }
    }

    suspend fun setLockNotificationMode(mode: LockNotificationMode) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LOCK_NOTIFICATION_MODE] = mode.name
        }
    }

    suspend fun setShowLockScreenWidgets(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_LOCK_SCREEN_WIDGETS] = show
        }
    }

    suspend fun setLockPasscode(passcode: String?) {
        context.launcherDataStore.edit { prefs ->
            if (passcode != null && passcode.length == 4) {
                prefs[Keys.LOCK_PASSCODE] = passcode
            } else {
                prefs.remove(Keys.LOCK_PASSCODE)
            }
        }
    }

    suspend fun saveLockReminders(reminders: List<LockNotificationItem>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LOCK_REMINDERS_JSON] = encodeLockReminders(reminders)
        }
    }

    suspend fun setDismissedLockNotifIds(ids: Set<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_LOCK_NOTIF_IDS_JSON] = encodeStringList(ids.toList())
        }
    }

    fun buildSmartInitialLayout(apps: List<AppItem>): Pair<List<String>, List<List<HomeItem>>> {
        val selectedDock = mutableListOf<AppItem>()

        fun pickFirst(vararg tokens: String): AppItem? {
            return apps.firstOrNull { app ->
                app !in selectedDock && tokens.any { token ->
                    app.packageName.lowercase().contains(token) ||
                        app.label.lowercase().contains(token)
                }
            }
        }

        listOfNotNull(
            pickFirst("dialer", "phone", "contacts"),
            pickFirst("messaging", "mms", "messages", "whatsapp", "telegram"),
            pickFirst("chrome", "browser", "firefox", "edge"),
            pickFirst("camera", "photos", "gallery", "youtube")
        ).forEach { selectedDock.add(it) }

        for (app in apps) {
            if (selectedDock.size >= 4) break
            if (app !in selectedDock) selectedDock.add(app)
        }

        val dockKeys = selectedDock.take(4).map { it.componentKey }
        val remaining = apps.filter { it.componentKey !in dockKeys }

        val pages = mutableListOf<List<HomeItem>>()

        val page0 = mutableListOf<HomeItem>()
        page0.add(HomeItem.Widget(id = "widget_weather_time", type = WidgetType.WEATHER_TIME))
        page0.add(HomeItem.Widget(id = "widget_calendar", type = WidgetType.CALENDAR))
        page0.add(HomeItem.Widget(id = "widget_battery", type = WidgetType.BATTERY))

        val utilityApps = remaining.filter {
            it.category == AppCategory.UTILITIES || it.category == AppCategory.INFORMATION
        }.take(6)

        val primaryApps = remaining.filterNot { it in utilityApps }.take(7)
        primaryApps.forEach { app ->
            page0.add(HomeItem.AppShortcut(id = "app_${app.componentKey}", componentKey = app.componentKey))
        }

        if (utilityApps.size >= 2) {
            page0.add(
                HomeItem.Folder(
                    id = "folder_utilities",
                    title = context.getString(com.example.R.string.default_folder_utilities),
                    appKeys = utilityApps.map { it.componentKey }
                )
            )
        } else {
            utilityApps.forEach { app ->
                page0.add(HomeItem.AppShortcut(id = "app_${app.componentKey}", componentKey = app.componentKey))
            }
        }

        page0.add(HomeItem.LauncherSettingsShortcut())
        pages.add(page0)

        val placedKeys = (dockKeys + primaryApps.map { it.componentKey } + utilityApps.map { it.componentKey }).toSet()
        val unplaced = apps.filter { it.componentKey !in placedKeys }

        if (unplaced.isNotEmpty()) {
            val page1 = mutableListOf<HomeItem>()
            page1.add(HomeItem.Widget(id = "widget_notes", type = WidgetType.NOTES))
            val firstBatch = unplaced.take(12)
            firstBatch.forEach { app ->
                page1.add(HomeItem.AppShortcut(id = "app_${app.componentKey}", componentKey = app.componentKey))
            }
            pages.add(page1)

            val overflow = unplaced.drop(12)
            overflow.chunked(20).forEach { chunk ->
                pages.add(
                    chunk.map { app ->
                        HomeItem.AppShortcut(id = "app_${app.componentKey}", componentKey = app.componentKey)
                    }
                )
            }
        } else {
            val page1 = listOf(
                HomeItem.Widget(id = "widget_notes", type = WidgetType.NOTES),
                HomeItem.Widget(id = "widget_storage", type = WidgetType.STORAGE)
            )
            pages.add(page1)
        }

        return dockKeys to pages
    }

    private fun encodeStringList(list: List<String>): String = JSONArray(list).toString()

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.getString(idx) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeIconPacks(packs: List<ImportedIconPack>): String {
        val root = JSONArray()
        packs.forEach { pack ->
            val entriesObj = JSONObject()
            pack.iconEntries.forEach { (k, v) -> entriesObj.put(k, v) }

            val allArr = JSONArray()
            pack.allIconEntries.forEach { entry ->
                allArr.put(
                    JSONObject().apply {
                        put("key", entry.key)
                        put("displayName", entry.displayName)
                        put("resourceRef", entry.resourceRef)
                    }
                )
            }

            root.put(
                JSONObject().apply {
                    put("id", pack.id)
                    put("name", pack.name)
                    put("sourceType", pack.sourceType.name)
                    if (pack.sourcePackageName != null) {
                        put("sourcePackageName", pack.sourcePackageName)
                    }
                    put("iconEntries", entriesObj)
                    put("allIconEntries", allArr)
                }
            )
        }
        return root.toString()
    }

    private fun decodeIconPacks(raw: String?): List<ImportedIconPack> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val root = JSONArray(raw)
            List(root.length()) { i ->
                val obj = root.getJSONObject(i)
                val entriesObj = obj.optJSONObject("iconEntries") ?: JSONObject()
                val entriesMap = mutableMapOf<String, String>()
                entriesObj.keys().forEach { key ->
                    entriesMap[key] = entriesObj.optString(key)
                }

                val allArr = obj.optJSONArray("allIconEntries") ?: JSONArray()
                val allList = List(allArr.length()) { idx ->
                    val eo = allArr.getJSONObject(idx)
                    IconPackEntry(
                        key = eo.optString("key"),
                        displayName = eo.optString("displayName"),
                        resourceRef = eo.optString("resourceRef")
                    )
                }

                val srcName = obj.optString("sourceType", IconPackSource.ZIP_ARCHIVE.name)
                val sourceType = IconPackSource.entries.firstOrNull { it.name == srcName }
                    ?: IconPackSource.ZIP_ARCHIVE

                ImportedIconPack(
                    id = obj.getString("id"),
                    name = obj.optString("name", context.getString(com.example.R.string.custom_pack_default_name_fmt, i + 1)),
                    sourceType = sourceType,
                    sourcePackageName = obj.optString("sourcePackageName").takeIf { it.isNotBlank() },
                    iconEntries = entriesMap,
                    allIconEntries = allList
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeAppCustomizations(map: Map<String, AppCustomization>): String {
        val root = JSONArray()
        map.values.forEach { custom ->
            val obj = JSONObject().apply {
                put("componentKey", custom.componentKey)
                if (custom.customLabel != null) put("customLabel", custom.customLabel)
                if (custom.iconShape != null) put("iconShape", custom.iconShape.name)
                when (val src = custom.customIconSource) {
                    is CustomIconSource.LocalFile -> {
                        put("iconKind", "local")
                        put("iconValue", src.path)
                    }
                    is CustomIconSource.PackEntry -> {
                        put("iconKind", "pack")
                        put("iconPackId", src.packId)
                        put("iconValue", src.entryKey)
                    }
                    is CustomIconSource.BuiltinIosKind -> {
                        put("iconKind", "builtin_ios")
                        put("iconValue", src.kindName)
                    }
                    null -> Unit
                }
            }
            root.put(obj)
        }
        return root.toString()
    }

    private fun decodeAppCustomizations(raw: String?): Map<String, AppCustomization> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val root = JSONArray(raw)
            val result = mutableMapOf<String, AppCustomization>()
            for (i in 0 until root.length()) {
                val obj = root.getJSONObject(i)
                val key = obj.optString("componentKey").takeIf { it.isNotBlank() } ?: continue
                val customLabel = obj.optString("customLabel").takeIf { it.isNotBlank() }
                val shapeName = obj.optString("iconShape")
                val shape = IconShapeOption.entries.firstOrNull { it.name == shapeName }
                val source = when (obj.optString("iconKind")) {
                    "local" -> obj.optString("iconValue").takeIf { it.isNotBlank() }?.let {
                        CustomIconSource.LocalFile(it)
                    }
                    "pack" -> {
                        val packId = obj.optString("iconPackId")
                        val entryKey = obj.optString("iconValue")
                        if (packId.isNotBlank() && entryKey.isNotBlank()) {
                            CustomIconSource.PackEntry(packId, entryKey)
                        } else null
                    }
                    "builtin_ios" -> obj.optString("iconValue").takeIf { it.isNotBlank() }?.let {
                        CustomIconSource.BuiltinIosKind(it)
                    }
                    else -> null
                }
                result[key] = AppCustomization(
                    componentKey = key,
                    customLabel = customLabel,
                    iconShape = shape,
                    customIconSource = source
                )
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodePages(pages: List<List<HomeItem>>): String {
        val root = JSONArray()
        pages.forEach { page ->
            val pageArr = JSONArray()
            page.forEach { item ->
                val obj = JSONObject()
                when (item) {
                    is HomeItem.AppShortcut -> {
                        obj.put("kind", "app")
                        obj.put("id", item.id)
                        obj.put("key", item.componentKey)
                    }
                    is HomeItem.LauncherSettingsShortcut -> {
                        obj.put("kind", "launcher_settings")
                        obj.put("id", item.id)
                    }
                    is HomeItem.Folder -> {
                        obj.put("kind", "folder")
                        obj.put("id", item.id)
                        obj.put("title", item.title)
                        obj.put("apps", JSONArray(item.appKeys))
                    }
                    is HomeItem.Widget -> {
                        obj.put("kind", "widget")
                        obj.put("id", item.id)
                        obj.put("widgetType", item.type.name)
                    }
                }
                pageArr.put(obj)
            }
            root.put(pageArr)
        }
        return root.toString()
    }

    private fun decodePages(raw: String?): List<List<HomeItem>> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val root = JSONArray(raw)
            val result = mutableListOf<List<HomeItem>>()
            for (p in 0 until root.length()) {
                val pageArr = root.getJSONArray(p)
                val items = mutableListOf<HomeItem>()
                for (i in 0 until pageArr.length()) {
                    val obj = pageArr.getJSONObject(i)
                    when (obj.optString("kind")) {
                        "app" -> items.add(
                            HomeItem.AppShortcut(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                componentKey = obj.getString("key")
                            )
                        )
                        "launcher_settings" -> items.add(
                            HomeItem.LauncherSettingsShortcut(
                                id = obj.optString("id", "builtin_launcher_settings")
                            )
                        )
                        "folder" -> {
                            val appsArr = obj.optJSONArray("apps") ?: JSONArray()
                            val appKeys = List(appsArr.length()) { idx -> appsArr.getString(idx) }
                            items.add(
                                HomeItem.Folder(
                                    id = obj.optString("id", UUID.randomUUID().toString()),
                                    title = obj.optString("title", context.getString(com.example.R.string.default_folder_title)),
                                    appKeys = appKeys
                                )
                            )
                        }
                        "widget" -> {
                            val typeName = obj.optString("widgetType")
                            val type = WidgetType.entries.firstOrNull { it.name == typeName }
                            if (type != null) {
                                items.add(
                                    HomeItem.Widget(
                                        id = obj.optString("id", UUID.randomUUID().toString()),
                                        type = type
                                    )
                                )
                            }
                        }
                    }
                }
                result.add(items)
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeQuickNotes(notes: List<QuickNote>): String {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("text", n.text)
                    put("done", n.isDone)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeQuickNotes(raw: String): List<QuickNote> {
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                QuickNote(
                    id = o.optString("id", "note_$i"),
                    text = o.optString("text", ""),
                    isDone = o.optBoolean("done", false)
                )
            }
        } catch (_: Exception) {
            localizedDefaultQuickNotes()
        }
    }

    private fun encodeLockReminders(items: List<LockNotificationItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("appLabel", item.appLabel)
                    put("title", item.title)
                    put("body", item.body)
                    put("timestampLabel", item.timestampLabel)
                    put("category", item.category.name)
                    put("isUserReminder", item.isUserReminder)
                    put("createdAtMillis", item.createdAtMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeLockReminders(raw: String?): List<LockNotificationItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val catName = o.optString("category", LockNotificationCategory.REMINDER.name)
                val category = LockNotificationCategory.entries.firstOrNull { it.name == catName }
                    ?: LockNotificationCategory.REMINDER
                LockNotificationItem(
                    id = o.optString("id", "rem_$i"),
                    appLabel = o.optString("appLabel", context.getString(com.example.R.string.notif_app_reminders)),
                    title = o.optString("title", context.getString(com.example.R.string.notif_reminder_default_title)),
                    body = o.optString("body", ""),
                    timestampLabel = o.optString("timestampLabel", context.getString(com.example.R.string.notif_time_now)),
                    category = category,
                    isUserReminder = o.optBoolean("isUserReminder", true),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
