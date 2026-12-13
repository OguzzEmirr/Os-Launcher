package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppRepository
import com.example.data.BillingRepository
import com.example.data.BillingUiState
import com.example.data.DeviceStatusRepository
import com.example.data.IconPackRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.AppCategory
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.ContextMenuTarget
import com.example.model.CustomIconSource
import com.example.model.DeviceStatus
import com.example.model.FaceIdPhase
import com.example.model.GlassStyle
import com.example.model.HomeItem
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import com.example.model.ImportedIconPack
import com.example.model.LauncherPreferences
import com.example.model.LauncherWallpapers
import com.example.model.LockClockStyle
import com.example.model.LockClockTint
import com.example.model.LockNotificationCategory
import com.example.model.LockNotificationItem
import com.example.model.LockNotificationMode
import com.example.model.QuickNote
import com.example.model.WidgetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

data class LauncherOverlayState(
    val isEditMode: Boolean = false,
    val openFolderId: String? = null,
    val isSpotlightOpen: Boolean = false,
    val spotlightQuery: String = "",
    val isControlCenterOpen: Boolean = false,
    val isWidgetGalleryOpen: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val customizingAppKey: String? = null,
    val isDynamicIslandExpanded: Boolean = false,
    val activeAppLibraryCategory: AppCategory? = null,
    val isAppLibraryListMode: Boolean = false,
    val contextMenuTarget: ContextMenuTarget? = null,
    val windowBrightness: Float? = null,
    val quickTimerRemainingSec: Int? = null,
    val quickTimerRunning: Boolean = false,
    val isMediaPlayingToggle: Boolean = false,
    val currentPageIndex: Int = 0,
    val toastMessage: String? = null,
    val isLocked: Boolean = true,
    val faceIdPhase: FaceIdPhase = FaceIdPhase.LOCKED,
    val isLockCustomizeOpen: Boolean = false,
    val isLockNotificationsExpanded: Boolean = false,
    val isReminderComposerOpen: Boolean = false,
    val isVipPaywallOpen: Boolean = false
)

data class LauncherUiState(
    val isLoading: Boolean = true,
    val installedApps: List<AppItem> = emptyList(),
    val appsByKey: Map<String, AppItem> = emptyMap(),
    val categorizedApps: Map<AppCategory, List<AppItem>> = emptyMap(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val availableIconPacks: List<ImportedIconPack> = emptyList(),
    val customIconBitmaps: Map<String, ImageBitmap> = emptyMap(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val overlay: LauncherOverlayState = LauncherOverlayState(),
    val lockNotifications: List<LockNotificationItem> = emptyList(),
    val spotlightMathResult: String? = null,
    val billing: BillingUiState = BillingUiState()
) {
    val openFolder: HomeItem.Folder?
        get() {
            val id = overlay.openFolderId ?: return null
            return preferences.pages.flatten()
                .filterIsInstance<HomeItem.Folder>()
                .firstOrNull { it.id == id }
        }

    val customizingApp: AppItem?
        get() = overlay.customizingAppKey?.let { appsByKey[it] }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val appRepository = AppRepository(application)
    private val prefsRepository = LauncherPreferencesRepository(application)
    private val deviceRepository = DeviceStatusRepository(application)
    private val billingRepository = BillingRepository(application)
    val iconPackRepository = IconPackRepository(application)

    private val overlayState = MutableStateFlow(LauncherOverlayState())
    private val installedPacksFlow = MutableStateFlow<List<ImportedIconPack>>(emptyList())
    private val iconRefreshVersion = MutableStateFlow(0)
    private var timerJob: Job? = null
    private var toastJob: Job? = null
    private var faceIdJob: Job? = null
    private var appliedInitialLockPref = false

    val uiState: StateFlow<LauncherUiState> = combine(
        appRepository.observeInstalledApps(),
        prefsRepository.preferencesFlow,
        deviceRepository.observeDeviceStatus(),
        overlayState,
        combine(
            installedPacksFlow,
            iconRefreshVersion,
            billingRepository.state
        ) { packs, ver, billing -> Triple(packs, ver, billing) }
    ) { apps, prefs, status, overlay, (discoveredPacks, _, billing) ->
        val effectivePrefs = prefs.copy(
            isVipUnlocked = prefs.isVipUnlocked || billing.isVipPurchased
        )
        val appMap = apps.associateBy { it.componentKey }
        val categorized = apps
            .groupBy { it.category }
            .toSortedMap(compareBy { it.ordinal })

        val allPacks = (effectivePrefs.importedIconPacks + discoveredPacks).distinctBy { it.id }
        val activePack = effectivePrefs.activeIconPackId?.let { id -> allPacks.firstOrNull { it.id == id } }

        val customBitmaps = mutableMapOf<String, ImageBitmap>()
        apps.forEach { app ->
            val customization = effectivePrefs.appCustomizations[app.componentKey]
            val bmp = iconPackRepository.resolveIconBitmap(
                app = app,
                customization = customization,
                activePack = activePack,
                allPacks = allPacks
            )
            if (bmp != null) {
                customBitmaps[app.componentKey] = bmp
            }
        }

        val mathResult = if (overlay.isSpotlightOpen && overlay.spotlightQuery.isNotBlank()) {
            evaluateMathExpression(overlay.spotlightQuery)
        } else {
            null
        }

        val lockNotifications = buildLockNotifications(effectivePrefs, status, overlay)

        LauncherUiState(
            isLoading = apps.isEmpty() && !effectivePrefs.hasInitializedLayout,
            installedApps = apps,
            appsByKey = appMap,
            categorizedApps = categorized,
            preferences = effectivePrefs,
            availableIconPacks = allPacks,
            customIconBitmaps = customBitmaps,
            deviceStatus = status,
            overlay = overlay,
            lockNotifications = lockNotifications,
            spotlightMathResult = mathResult,
            billing = billing
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LauncherUiState()
        )

    init {
        viewModelScope.launch {
            appRepository.observeInstalledApps().collect { apps ->
                if (apps.isNotEmpty()) {
                    prefsRepository.initializeDefaultLayoutIfNeeded(apps)
                }
            }
        }
        viewModelScope.launch {
            prefsRepository.preferencesFlow.collect { prefs ->
                if (!appliedInitialLockPref) {
                    appliedInitialLockPref = true
                    if (!prefs.lockScreenEnabled) {
                        overlayState.update { it.copy(isLocked = false) }
                    }
                }
            }
        }
        viewModelScope.launch {
            billingRepository.state.collect { billing ->
                if (billing.hasVerifiedPlayEntitlement) {
                    prefsRepository.setVipUnlocked(billing.isVipPurchased)
                }
                val msgRes = billing.statusMessageRes
                if (msgRes != null) {
                    showToast(appContext.getString(msgRes))
                    billingRepository.clearStatusMessage()
                }
            }
        }
        refreshInstalledIconPacks()
    }

    override fun onCleared() {
        billingRepository.endConnection()
        super.onCleared()
    }

    // --- VIP & Play Billing ---

    fun openVipPaywall() {
        overlayState.update { it.copy(isVipPaywallOpen = true, contextMenuTarget = null) }
        billingRepository.refreshPurchases(userInitiatedRestore = false)
    }

    fun closeVipPaywall() {
        overlayState.update { it.copy(isVipPaywallOpen = false) }
    }

    fun purchaseVipLifetime(activity: Activity) {
        billingRepository.launchVipPurchase(activity)
    }

    fun restoreVipPurchases() {
        billingRepository.refreshPurchases(userInitiatedRestore = true)
    }

    fun retryBillingConnection() {
        billingRepository.connectAndQuery(userInitiatedRestore = false)
    }

    fun refreshBilling() {
        billingRepository.refreshPurchases(userInitiatedRestore = false)
    }

    private fun requireVipOrOpenPaywall(): Boolean {
        if (uiState.value.preferences.isVipUnlocked) return true
        openVipPaywall()
        showToast(appContext.getString(R.string.vip_required_toast))
        return false
    }

    fun refreshInstalledIconPacks() {
        viewModelScope.launch {
            val found = iconPackRepository.discoverInstalledIconPacks()
            installedPacksFlow.value = found
        }
    }

    fun setCurrentPageIndex(index: Int) {
        overlayState.update { it.copy(currentPageIndex = index) }
    }

    fun launchApp(componentKey: String) {
        if (overlayState.value.isEditMode) return
        val launched = appRepository.launchApp(componentKey)
        if (launched) {
            overlayState.update {
                it.copy(
                    isSpotlightOpen = false,
                    spotlightQuery = "",
                    openFolderId = null,
                    activeAppLibraryCategory = null,
                    contextMenuTarget = null
                )
            }
        } else {
            showToast(appContext.getString(R.string.toast_unable_open_app))
        }
    }

    fun openAppInfo(packageName: String) {
        dismissContextMenu()
        appRepository.openAppInfo(packageName)
    }

    fun requestUninstall(packageName: String) {
        dismissContextMenu()
        appRepository.requestUninstall(packageName)
    }

    fun openWebSearch(query: String) {
        if (query.isBlank()) return
        appRepository.openWebSearch(query.trim())
        closeSpotlight()
    }

    // --- Overlays & Navigation ---

    fun setEditMode(enabled: Boolean) {
        overlayState.update {
            it.copy(
                isEditMode = enabled,
                contextMenuTarget = null
            )
        }
    }

    fun openFolder(folderId: String) {
        overlayState.update { it.copy(openFolderId = folderId, contextMenuTarget = null) }
    }

    fun closeFolder() {
        overlayState.update { it.copy(openFolderId = null) }
    }

    fun openSpotlight() {
        overlayState.update {
            it.copy(
                isSpotlightOpen = true,
                isControlCenterOpen = false,
                isDynamicIslandExpanded = false,
                contextMenuTarget = null
            )
        }
    }

    fun closeSpotlight() {
        overlayState.update { it.copy(isSpotlightOpen = false, spotlightQuery = "") }
    }

    fun updateSpotlightQuery(query: String) {
        overlayState.update { it.copy(spotlightQuery = query) }
    }

    fun openControlCenter() {
        overlayState.update {
            it.copy(
                isControlCenterOpen = true,
                isSpotlightOpen = false,
                isDynamicIslandExpanded = false,
                contextMenuTarget = null
            )
        }
    }

    fun closeControlCenter() {
        overlayState.update { it.copy(isControlCenterOpen = false) }
    }

    fun openWidgetGallery() {
        overlayState.update { it.copy(isWidgetGalleryOpen = true, contextMenuTarget = null) }
    }

    fun closeWidgetGallery() {
        overlayState.update { it.copy(isWidgetGalleryOpen = false) }
    }

    fun openSettingsSheet() {
        overlayState.update {
            it.copy(
                isSettingsSheetOpen = true,
                isControlCenterOpen = false,
                isDynamicIslandExpanded = false,
                contextMenuTarget = null
            )
        }
    }

    fun closeSettingsSheet() {
        overlayState.update { it.copy(isSettingsSheetOpen = false) }
    }

    fun openAppCustomizeSheet(componentKey: String) {
        overlayState.update {
            it.copy(
                customizingAppKey = componentKey,
                contextMenuTarget = null
            )
        }
    }

    fun closeAppCustomizeSheet() {
        overlayState.update { it.copy(customizingAppKey = null) }
    }

    fun toggleDynamicIsland() {
        overlayState.update {
            it.copy(isDynamicIslandExpanded = !it.isDynamicIslandExpanded)
        }
    }

    fun collapseDynamicIsland() {
        overlayState.update { it.copy(isDynamicIslandExpanded = false) }
    }

    fun openAppLibraryCategory(category: AppCategory?) {
        overlayState.update { it.copy(activeAppLibraryCategory = category) }
    }

    fun setAppLibraryListMode(isListMode: Boolean) {
        overlayState.update { it.copy(isAppLibraryListMode = isListMode) }
    }

    fun showContextMenu(target: ContextMenuTarget) {
        overlayState.update { it.copy(contextMenuTarget = target) }
    }

    fun dismissContextMenu() {
        overlayState.update { it.copy(contextMenuTarget = null) }
    }

    // --- Custom Icon Packs & Per-App Customization ---

    fun importZipIconPack(uri: Uri) {
        if (!requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            showToast(appContext.getString(R.string.toast_importing_pack))
            val imported = iconPackRepository.importZipIconPack(uri)
            if (imported != null) {
                val updated = uiState.value.preferences.importedIconPacks + imported
                prefsRepository.saveImportedIconPacks(updated, activePackId = imported.id)
                iconRefreshVersion.update { it + 1 }
                showToast(
                    appContext.getString(
                        R.string.toast_imported_pack_fmt,
                        imported.name,
                        imported.allIconEntries.size
                    )
                )
            } else {
                showToast(appContext.getString(R.string.toast_no_png_in_zip))
            }
        }
    }

    fun importImagesAsPack(uris: List<Uri>) {
        if (uris.isEmpty()) return
        if (!requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            val packNum = uiState.value.preferences.importedIconPacks.size + 1
            val imported = iconPackRepository.importImagesAsPack(
                uris = uris,
                packTitle = appContext.getString(R.string.custom_pack_default_name_fmt, packNum)
            )
            if (imported != null) {
                val updated = uiState.value.preferences.importedIconPacks + imported
                prefsRepository.saveImportedIconPacks(updated, activePackId = imported.id)
                iconRefreshVersion.update { it + 1 }
                showToast(
                    appContext.getString(
                        R.string.toast_added_images_fmt,
                        imported.allIconEntries.size,
                        imported.name
                    )
                )
            } else {
                showToast(appContext.getString(R.string.toast_unable_import_images))
            }
        }
    }

    fun selectIconPack(packId: String?) {
        if (packId != null && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setActiveIconPackId(packId)
            iconRefreshVersion.update { it + 1 }
            val packName = uiState.value.availableIconPacks.firstOrNull { it.id == packId }?.name
            showToast(
                if (packName != null) {
                    appContext.getString(R.string.toast_applied_pack_fmt, packName)
                } else {
                    appContext.getString(R.string.toast_using_default_icons)
                }
            )
        }
    }

    fun deleteImportedIconPack(packId: String) {
        viewModelScope.launch {
            val current = uiState.value.preferences.importedIconPacks
            val target = current.firstOrNull { it.id == packId } ?: return@launch
            withContext(Dispatchers.IO) {
                iconPackRepository.deletePackFiles(target)
            }
            prefsRepository.saveImportedIconPacks(current.filterNot { it.id == packId })
            iconRefreshVersion.update { it + 1 }
            showToast(appContext.getString(R.string.toast_removed_pack_fmt, target.name))
        }
    }

    fun setGlobalIconShape(shape: IconShapeOption) {
        if (shape.isVipOnly && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setGlobalIconShape(shape)
        }
    }

    fun updateAppCustomLabel(componentKey: String, customLabel: String?) {
        val current = uiState.value.preferences.appCustomizations[componentKey]
            ?: AppCustomization(componentKey = componentKey)
        val cleaned = customLabel?.trim()?.takeIf { it.isNotEmpty() }
        viewModelScope.launch {
            prefsRepository.saveAppCustomization(current.copy(customLabel = cleaned))
        }
    }

    fun updateAppIconShape(componentKey: String, shape: IconShapeOption?) {
        if (shape != null && shape.isVipOnly && !requireVipOrOpenPaywall()) return
        val current = uiState.value.preferences.appCustomizations[componentKey]
            ?: AppCustomization(componentKey = componentKey)
        viewModelScope.launch {
            prefsRepository.saveAppCustomization(current.copy(iconShape = shape))
        }
    }

    fun setAppCustomIconSource(componentKey: String, source: CustomIconSource?) {
        if (source != null && !requireVipOrOpenPaywall()) return
        val current = uiState.value.preferences.appCustomizations[componentKey]
            ?: AppCustomization(componentKey = componentKey)
        viewModelScope.launch {
            prefsRepository.saveAppCustomization(current.copy(customIconSource = source))
            iconRefreshVersion.update { it + 1 }
        }
    }

    fun setAppCustomIconFromUri(componentKey: String, uri: Uri) {
        if (!requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            val path = iconPackRepository.saveCustomAppIconFromUri(componentKey, uri)
            if (path != null) {
                setAppCustomIconSource(componentKey, CustomIconSource.LocalFile(path))
                showToast(appContext.getString(R.string.toast_custom_icon_applied))
            } else {
                showToast(appContext.getString(R.string.toast_could_not_load_image))
            }
        }
    }

    fun resetAppCustomization(componentKey: String) {
        viewModelScope.launch {
            prefsRepository.clearAppCustomization(componentKey)
            iconRefreshVersion.update { it + 1 }
            showToast(appContext.getString(R.string.toast_restored_default_icon))
        }
    }

    // --- Storage Management ---

    fun clearLauncherCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val freed = iconPackRepository.clearLauncherCache()
            val freedMb = freed / (1024f * 1024f)
            withContext(Dispatchers.Main) {
                iconRefreshVersion.update { it + 1 }
                showToast(
                    if (freedMb >= 0.1f) {
                        appContext.getString(R.string.toast_cleared_cache_fmt, freedMb)
                    } else {
                        appContext.getString(R.string.toast_cache_clean)
                    }
                )
            }
        }
    }

    fun openStorageManager() {
        closeSettingsSheet()
        deviceRepository.openStorageManager()
    }

    // --- Home Layout Mutations ---

    fun removeItemFromHome(itemId: String, pageIndex: Int) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        val updatedPages = prefs.pages.mapIndexed { idx, items ->
            if (idx == pageIndex) items.filterNot { it.id == itemId } else items
        }.filterIndexed { idx, items -> idx == 0 || items.isNotEmpty() }

        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, updatedPages)
        }
    }

    fun removeFromDock(componentKey: String) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        val updatedDock = prefs.dockKeys.filterNot { it == componentKey }
        viewModelScope.launch {
            prefsRepository.saveLayout(updatedDock, prefs.pages)
        }
    }

    fun addAppToHomeScreen(componentKey: String, targetPageIndex: Int? = null) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        val pages = prefs.pages.map { it.toMutableList() }.toMutableList()
        if (pages.isEmpty()) pages.add(mutableListOf())

        val pageIdx = (targetPageIndex ?: (pages.lastIndex.coerceAtLeast(0))).coerceIn(0, pages.lastIndex)
        val alreadyOnPage = pages[pageIdx].any {
            it is HomeItem.AppShortcut && it.componentKey == componentKey
        }
        if (!alreadyOnPage) {
            pages[pageIdx].add(
                HomeItem.AppShortcut(
                    id = "app_${componentKey}_${UUID.randomUUID().toString().take(6)}",
                    componentKey = componentKey
                )
            )
            viewModelScope.launch {
                prefsRepository.saveLayout(prefs.dockKeys, pages)
            }
            showToast(appContext.getString(R.string.toast_added_home))
        } else {
            showToast(appContext.getString(R.string.toast_already_on_page))
        }
    }

    fun moveAppToDock(componentKey: String, fromPageIndex: Int? = null, itemId: String? = null) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        if (componentKey in prefs.dockKeys) {
            showToast(appContext.getString(R.string.toast_already_in_dock))
            return
        }
        val newDock = prefs.dockKeys.toMutableList()
        var displacedKey: String? = null
        if (newDock.size >= 4) {
            displacedKey = newDock.removeAt(newDock.lastIndex)
        }
        newDock.add(componentKey)

        val pages = prefs.pages.mapIndexed { idx, items ->
            val mutable = items.toMutableList()
            if (fromPageIndex != null && idx == fromPageIndex && itemId != null) {
                mutable.removeAll { it.id == itemId }
            }
            if (idx == (fromPageIndex ?: 0) && displacedKey != null) {
                mutable.add(
                    HomeItem.AppShortcut(
                        id = "app_${displacedKey}_${UUID.randomUUID().toString().take(6)}",
                        componentKey = displacedKey
                    )
                )
            }
            mutable
        }

        viewModelScope.launch {
            prefsRepository.saveLayout(newDock, pages)
        }
    }

    fun moveItemOnPage(pageIndex: Int, itemId: String, delta: Int) {
        val prefs = uiState.value.preferences
        val pages = prefs.pages.map { it.toMutableList() }.toMutableList()
        val page = pages.getOrNull(pageIndex) ?: return
        val index = page.indexOfFirst { it.id == itemId }
        if (index == -1) return
        val newIndex = (index + delta).coerceIn(0, page.lastIndex)
        if (index == newIndex) return
        val item = page.removeAt(index)
        page.add(newIndex, item)
        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, pages)
        }
    }

    fun moveItemToPage(fromPageIndex: Int, itemId: String, toPageIndex: Int) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        val pages = prefs.pages.map { it.toMutableList() }.toMutableList()
        val source = pages.getOrNull(fromPageIndex) ?: return
        val item = source.firstOrNull { it.id == itemId } ?: return
        source.removeAll { it.id == itemId }

        while (pages.size <= toPageIndex) {
            pages.add(mutableListOf())
        }
        pages[toPageIndex].add(item)
        val cleaned = pages.filterIndexed { idx, list -> idx == 0 || list.isNotEmpty() }
        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, cleaned)
        }
    }

    fun addNewHomePageWithApp(fromPageIndex: Int, itemId: String) {
        val targetIdx = uiState.value.preferences.pages.size
        moveItemToPage(fromPageIndex, itemId, targetIdx)
        overlayState.update { it.copy(currentPageIndex = targetIdx) }
    }

    fun createFolderFromApp(componentKey: String, pageIndex: Int, itemId: String) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        val app = uiState.value.appsByKey[componentKey]
        val defaultTitle = app?.let { appContext.getString(it.category.displayNameRes) }
            ?.split(" ")
            ?.firstOrNull()
            ?: appContext.getString(R.string.default_folder_title)
        val pages = prefs.pages.map { it.toMutableList() }.toMutableList()
        val page = pages.getOrNull(pageIndex) ?: return
        val idx = page.indexOfFirst { it.id == itemId }
        if (idx == -1) return

        val folder = HomeItem.Folder(
            id = "folder_${UUID.randomUUID().toString().take(8)}",
            title = defaultTitle,
            appKeys = listOf(componentKey)
        )
        page[idx] = folder

        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, pages)
        }
        openFolder(folder.id)
    }

    fun addAppToFolder(folderId: String, componentKey: String, removeSourceItemId: String? = null, sourcePageIndex: Int? = null) {
        dismissContextMenu()
        val prefs = uiState.value.preferences
        val pages = prefs.pages.mapIndexed { pIdx, items ->
            items.mapNotNull { item ->
                if (removeSourceItemId != null && pIdx == sourcePageIndex && item.id == removeSourceItemId) {
                    null
                } else if (item is HomeItem.Folder && item.id == folderId) {
                    if (componentKey in item.appKeys) item
                    else item.copy(appKeys = item.appKeys + componentKey)
                } else {
                    item
                }
            }
        }
        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, pages)
        }
    }

    fun removeAppFromFolder(folderId: String, componentKey: String, moveToHome: Boolean) {
        val prefs = uiState.value.preferences
        var folderPageIdx = 0
        val pages = prefs.pages.mapIndexed { idx, items ->
            items.mapNotNull { item ->
                if (item is HomeItem.Folder && item.id == folderId) {
                    folderPageIdx = idx
                    val remaining = item.appKeys.filterNot { it == componentKey }
                    if (remaining.isEmpty()) null else item.copy(appKeys = remaining)
                } else {
                    item
                }
            }.toMutableList()
        }.toMutableList()

        if (moveToHome) {
            pages[folderPageIdx].add(
                HomeItem.AppShortcut(
                    id = "app_${componentKey}_${UUID.randomUUID().toString().take(6)}",
                    componentKey = componentKey
                )
            )
        }

        val folderStillExists = pages.flatten().any { it is HomeItem.Folder && it.id == folderId }
        if (!folderStillExists) {
            closeFolder()
        }

        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, pages)
        }
    }

    fun renameFolder(folderId: String, newTitle: String) {
        val trimmed = newTitle.trim().ifEmpty { appContext.getString(R.string.default_folder_title) }
        val prefs = uiState.value.preferences
        val pages = prefs.pages.map { items ->
            items.map { item ->
                if (item is HomeItem.Folder && item.id == folderId) {
                    item.copy(title = trimmed)
                } else {
                    item
                }
            }
        }
        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, pages)
        }
    }

    fun addWidgetToPage(widgetType: WidgetType, pageIndex: Int) {
        closeWidgetGallery()
        val prefs = uiState.value.preferences
        val pages = prefs.pages.map { it.toMutableList() }.toMutableList()
        if (pages.isEmpty()) pages.add(mutableListOf())
        val safeIdx = pageIndex.coerceIn(0, pages.lastIndex)
        pages[safeIdx].add(
            0,
            HomeItem.Widget(
                id = "widget_${widgetType.name.lowercase()}_${UUID.randomUUID().toString().take(6)}",
                type = widgetType
            )
        )
        viewModelScope.launch {
            prefsRepository.saveLayout(prefs.dockKeys, pages)
        }
    }

    // --- Quick Notes Widget ---

    fun toggleQuickNote(noteId: String) {
        val current = uiState.value.preferences.quickNotes
        val updated = current.map {
            if (it.id == noteId) it.copy(isDone = !it.isDone) else it
        }
        viewModelScope.launch {
            prefsRepository.saveQuickNotes(updated)
        }
    }

    fun addQuickNote(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val current = uiState.value.preferences.quickNotes
        val updated = listOf(
            QuickNote(
                id = "note_${UUID.randomUUID().toString().take(6)}",
                text = trimmed,
                isDone = false
            )
        ) + current
        viewModelScope.launch {
            prefsRepository.saveQuickNotes(updated.take(8))
        }
    }

    fun deleteQuickNote(noteId: String) {
        val updated = uiState.value.preferences.quickNotes.filterNot { it.id == noteId }
        viewModelScope.launch {
            prefsRepository.saveQuickNotes(updated)
        }
    }

    // --- Appearance & Settings ---

    fun selectPresetWallpaper(presetId: String) {
        if (LauncherWallpapers.byId(presetId).isVipOnly && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setWallpaper(presetId)
        }
    }

    fun selectCustomWallpaperUri(uriString: String) {
        if (!requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setCustomWallpaperUri(uriString)
        }
    }

    fun setDarkGlass(enabled: Boolean) {
        if (enabled && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setDarkGlass(enabled)
        }
    }

    fun setGlassStyle(style: GlassStyle) {
        if (style.isVipOnly && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setGlassStyle(style)
        }
    }

    fun setIconFinish(finish: IconFinish) {
        if (finish.isVipOnly && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setIconFinish(finish)
        }
    }

    fun setShowIconLabels(show: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShowIconLabels(show)
        }
    }

    fun setUseIosIcons(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setUseIosIcons(enabled)
        }
    }

    fun setUseIosNames(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setUseIosNames(enabled)
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch {
            prefsRepository.setGridColumns(columns)
        }
    }

    fun toggleFocusMode() {
        val next = !uiState.value.preferences.focusModeEnabled
        viewModelScope.launch {
            prefsRepository.setFocusMode(next)
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            prefsRepository.resetLayout(uiState.value.installedApps)
            showToast(appContext.getString(R.string.toast_home_reset))
        }
    }

    // --- Device Controls ---

    fun toggleFlashlight() {
        val success = deviceRepository.toggleTorch()
        if (!success) {
            showToast(appContext.getString(R.string.toast_flashlight_unavailable))
        }
    }

    fun setMediaVolume(volume: Int) {
        deviceRepository.setMediaVolume(volume)
    }

    fun mediaPlayPause() {
        deviceRepository.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        overlayState.update { it.copy(isMediaPlayingToggle = !it.isMediaPlayingToggle) }
    }

    fun mediaNext() {
        deviceRepository.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        overlayState.update { it.copy(isMediaPlayingToggle = true) }
    }

    fun mediaPrevious() {
        deviceRepository.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        overlayState.update { it.copy(isMediaPlayingToggle = true) }
    }

    fun setWindowBrightness(brightness: Float) {
        overlayState.update { it.copy(windowBrightness = brightness.coerceIn(0.08f, 1.0f)) }
    }

    fun openWifiSettings() {
        closeControlCenter()
        deviceRepository.openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() {
        closeControlCenter()
        deviceRepository.openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openDisplaySettings() {
        closeControlCenter()
        deviceRepository.openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun openSoundSettings() {
        closeControlCenter()
        deviceRepository.openSystemSettings(Settings.ACTION_SOUND_SETTINGS)
    }

    fun openSystemSettingsApp() {
        closeControlCenter()
        deviceRepository.openSystemSettings(Settings.ACTION_SETTINGS)
    }

    fun buildDefaultLauncherIntent(): Intent {
        return deviceRepository.buildDefaultLauncherIntent()
    }

    // --- Dynamic Island Quick Timer ---

    fun startQuickTimer(seconds: Int = 60) {
        timerJob?.cancel()
        overlayState.update {
            it.copy(quickTimerRemainingSec = seconds, quickTimerRunning = true)
        }
        timerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                overlayState.update { it.copy(quickTimerRemainingSec = remaining) }
            }
            overlayState.update {
                it.copy(
                    quickTimerRemainingSec = null,
                    quickTimerRunning = false,
                    toastMessage = appContext.getString(R.string.toast_timer_finished)
                )
            }
        }
    }

    fun stopQuickTimer() {
        timerJob?.cancel()
        overlayState.update {
            it.copy(quickTimerRemainingSec = null, quickTimerRunning = false)
        }
    }

    // --- Lock Screen, Face ID & Notifications ---

    fun lockScreen() {
        faceIdJob?.cancel()
        overlayState.update {
            it.copy(
                isLocked = true,
                faceIdPhase = FaceIdPhase.LOCKED,
                isLockCustomizeOpen = false,
                isLockNotificationsExpanded = false,
                isReminderComposerOpen = false,
                isControlCenterOpen = false,
                isSpotlightOpen = false,
                isSettingsSheetOpen = false,
                isWidgetGalleryOpen = false,
                openFolderId = null,
                contextMenuTarget = null,
                isDynamicIslandExpanded = false,
                isEditMode = false
            )
        }
    }

    fun startFaceIdUnlock(onUnlocked: (() -> Unit)? = null) {
        if (!overlayState.value.isLocked) {
            onUnlocked?.invoke()
            return
        }
        if (overlayState.value.faceIdPhase == FaceIdPhase.SCANNING ||
            overlayState.value.faceIdPhase == FaceIdPhase.VERIFIED
        ) {
            return
        }
        val requiredPasscode = uiState.value.preferences.lockPasscode
        faceIdJob?.cancel()
        faceIdJob = viewModelScope.launch {
            overlayState.update {
                it.copy(
                    faceIdPhase = FaceIdPhase.SCANNING,
                    isLockCustomizeOpen = false,
                    isReminderComposerOpen = false
                )
            }
            delay(620L)
            overlayState.update { it.copy(faceIdPhase = FaceIdPhase.VERIFIED) }
            delay(420L)
            overlayState.update {
                it.copy(
                    isLocked = false,
                    faceIdPhase = FaceIdPhase.LOCKED,
                    isLockCustomizeOpen = false,
                    isReminderComposerOpen = false
                )
            }
            if (requiredPasscode != null) {
                // Keep passcode available via direct entry when user chooses passcode fallback
            }
            onUnlocked?.invoke()
        }
    }

    fun showPasscodeEntry() {
        faceIdJob?.cancel()
        overlayState.update {
            it.copy(faceIdPhase = FaceIdPhase.PASSCODE_ENTRY)
        }
    }

    fun cancelPasscodeEntry() {
        overlayState.update {
            it.copy(faceIdPhase = FaceIdPhase.LOCKED)
        }
    }

    fun verifyPasscodeAndUnlock(pin: String): Boolean {
        val expected = uiState.value.preferences.lockPasscode ?: return false
        if (pin == expected) {
            faceIdJob?.cancel()
            faceIdJob = viewModelScope.launch {
                overlayState.update { it.copy(faceIdPhase = FaceIdPhase.VERIFIED) }
                delay(280L)
                overlayState.update {
                    it.copy(
                        isLocked = false,
                        faceIdPhase = FaceIdPhase.LOCKED,
                        isLockCustomizeOpen = false,
                        isReminderComposerOpen = false
                    )
                }
            }
            return true
        }
        return false
    }

    fun setLockCustomizeOpen(open: Boolean) {
        overlayState.update { it.copy(isLockCustomizeOpen = open) }
    }

    fun toggleLockNotificationsExpanded() {
        overlayState.update {
            it.copy(isLockNotificationsExpanded = !it.isLockNotificationsExpanded)
        }
    }

    fun setReminderComposerOpen(open: Boolean) {
        overlayState.update { it.copy(isReminderComposerOpen = open) }
    }

    fun openCameraFromLockScreen() {
        val opened = deviceRepository.openCamera()
        if (opened) {
            overlayState.update {
                it.copy(isLocked = false, faceIdPhase = FaceIdPhase.LOCKED)
            }
            return
        }
        val camApp = uiState.value.installedApps.firstOrNull { app ->
            app.packageName.contains("camera", ignoreCase = true) ||
                app.label.contains("camera", ignoreCase = true)
        }
        if (camApp != null && appRepository.launchApp(camApp.componentKey)) {
            overlayState.update {
                it.copy(isLocked = false, faceIdPhase = FaceIdPhase.LOCKED)
            }
        } else {
            showToast(appContext.getString(R.string.toast_camera_unavailable))
        }
    }

    fun addLockReminder(title: String, body: String, postToSystemBar: Boolean) {
        val cleanTitle = title.trim().ifEmpty { appContext.getString(R.string.notif_reminder_default_title) }
        val cleanBody = body.trim().ifEmpty { appContext.getString(R.string.notif_reminder_default_body) }
        val timeLabel = uiState.value.deviceStatus.timeFormatted
        val item = LockNotificationItem(
            id = "rem_${UUID.randomUUID().toString().take(8)}",
            appLabel = appContext.getString(R.string.notif_app_reminders),
            title = cleanTitle,
            body = cleanBody,
            timestampLabel = timeLabel,
            category = LockNotificationCategory.REMINDER,
            isUserReminder = true
        )
        val current = uiState.value.preferences.lockReminders
        viewModelScope.launch {
            prefsRepository.saveLockReminders((listOf(item) + current).take(20))
        }
        if (postToSystemBar) {
            deviceRepository.postLocalReminderNotification(cleanTitle, cleanBody)
        }
        overlayState.update {
            it.copy(
                isReminderComposerOpen = false,
                isLockNotificationsExpanded = true
            )
        }
        showToast(appContext.getString(R.string.toast_reminder_added))
    }

    fun hasPostNotificationsPermission(): Boolean {
        return deviceRepository.hasPostNotificationsPermission()
    }

    fun dismissLockNotification(notificationId: String) {
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            if (prefs.lockReminders.any { it.id == notificationId }) {
                prefsRepository.saveLockReminders(prefs.lockReminders.filterNot { it.id == notificationId })
            } else if (notificationId.startsWith("quicknote_")) {
                val noteId = notificationId.removePrefix("quicknote_")
                val updatedNotes = prefs.quickNotes.map {
                    if (it.id == noteId) it.copy(isDone = true) else it
                }
                prefsRepository.saveQuickNotes(updatedNotes)
            } else {
                prefsRepository.setDismissedLockNotifIds(prefs.dismissedLockNotifIds + notificationId)
            }
        }
    }

    fun clearAllLockNotifications() {
        val prefs = uiState.value.preferences
        val systemIds = uiState.value.lockNotifications
            .filterNot { it.isUserReminder || it.id.startsWith("quicknote_") }
            .map { it.id }
            .toSet()
        viewModelScope.launch {
            if (prefs.lockReminders.isNotEmpty()) {
                prefsRepository.saveLockReminders(emptyList())
            }
            if (systemIds.isNotEmpty()) {
                prefsRepository.setDismissedLockNotifIds(prefs.dismissedLockNotifIds + systemIds)
            }
        }
        overlayState.update { it.copy(isLockNotificationsExpanded = false) }
    }

    fun setLockScreenEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setLockScreenEnabled(enabled)
        }
    }

    fun setLockClockStyle(style: LockClockStyle) {
        if (style.isVipOnly && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setLockClockStyle(style)
        }
    }

    fun setLockClockTint(tint: LockClockTint) {
        if (tint.isVipOnly && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setLockClockTint(tint)
        }
    }

    fun setLockNotificationMode(mode: LockNotificationMode) {
        viewModelScope.launch {
            prefsRepository.setLockNotificationMode(mode)
        }
    }

    fun setShowLockScreenWidgets(show: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShowLockScreenWidgets(show)
        }
    }

    fun setLockPasscode(pin: String?) {
        if (!pin.isNullOrEmpty() && !requireVipOrOpenPaywall()) return
        viewModelScope.launch {
            prefsRepository.setLockPasscode(pin)
        }
    }

    private fun buildLockNotifications(
        prefs: LauncherPreferences,
        status: DeviceStatus,
        overlay: LauncherOverlayState
    ): List<LockNotificationItem> {
        val list = mutableListOf<LockNotificationItem>()
        val dismissed = prefs.dismissedLockNotifIds

        // 1. User-created Lock Screen Reminders
        list.addAll(prefs.lockReminders)

        // 2. Live Quick Timer Alert
        val remaining = overlay.quickTimerRemainingSec
        if (remaining != null && remaining > 0) {
            val formattedDuration = String.format(Locale.getDefault(), "%d:%02d", remaining / 60, remaining % 60)
            list.add(
                LockNotificationItem(
                    id = "live_timer",
                    appLabel = appContext.getString(R.string.notif_app_clock),
                    title = appContext.getString(R.string.notif_timer_running),
                    body = appContext.getString(R.string.notif_timer_remaining_fmt, formattedDuration),
                    timestampLabel = appContext.getString(R.string.notif_time_now),
                    category = LockNotificationCategory.TIMER
                )
            )
        }

        // 3. Focus Mode live status
        if (prefs.focusModeEnabled && "sys_focus" !in dismissed) {
            list.add(
                LockNotificationItem(
                    id = "sys_focus",
                    appLabel = appContext.getString(R.string.notif_app_focus),
                    title = appContext.getString(R.string.notif_focus_on),
                    body = appContext.getString(R.string.notif_focus_body),
                    timestampLabel = appContext.getString(R.string.notif_active_label),
                    category = LockNotificationCategory.FOCUS
                )
            )
        }

        // 4. Real Battery status alert
        if (status.isCharging && "sys_battery_charging" !in dismissed) {
            list.add(
                LockNotificationItem(
                    id = "sys_battery_charging",
                    appLabel = appContext.getString(R.string.notif_app_battery),
                    title = appContext.getString(R.string.notif_charging_fmt, status.batteryPercent),
                    body = if (status.batteryPercent >= 99) {
                        appContext.getString(R.string.notif_battery_full)
                    } else {
                        appContext.getString(R.string.notif_battery_connected)
                    },
                    timestampLabel = status.timeFormatted,
                    category = LockNotificationCategory.SYSTEM_BATTERY
                )
            )
        } else if (status.batteryPercent <= 20 && "sys_battery_low" !in dismissed) {
            list.add(
                LockNotificationItem(
                    id = "sys_battery_low",
                    appLabel = appContext.getString(R.string.notif_app_battery),
                    title = appContext.getString(R.string.notif_low_battery_fmt, status.batteryPercent),
                    body = appContext.getString(R.string.notif_low_battery_body),
                    timestampLabel = status.timeFormatted,
                    category = LockNotificationCategory.SYSTEM_BATTERY
                )
            )
        }

        // 5. Unchecked Quick Notes from user's Quick Notes widget
        prefs.quickNotes.filterNot { it.isDone }.take(3).forEach { note ->
            list.add(
                LockNotificationItem(
                    id = "quicknote_${note.id}",
                    appLabel = appContext.getString(R.string.notif_app_reminders),
                    title = appContext.getString(R.string.notif_quick_note_title),
                    body = note.text,
                    timestampLabel = appContext.getString(R.string.notif_today_label),
                    category = LockNotificationCategory.REMINDER
                )
            )
        }

        // 6. Real Storage health notification
        if ("sys_storage_status" !in dismissed) {
            list.add(
                LockNotificationItem(
                    id = "sys_storage_status",
                    appLabel = appContext.getString(R.string.widget_storage_name),
                    title = appContext.getString(R.string.notif_storage_avail_fmt, status.storageFreeGb),
                    body = appContext.getString(
                        R.string.notif_storage_used_fmt,
                        status.storageUsedGb,
                        status.storageTotalGb
                    ),
                    timestampLabel = appContext.getString(R.string.notif_system_label),
                    category = LockNotificationCategory.STORAGE
                )
            )
        }

        // 7. Default launcher prompt if not set yet
        if (!status.isDefaultLauncher && "sys_default_launcher" !in dismissed) {
            list.add(
                LockNotificationItem(
                    id = "sys_default_launcher",
                    appLabel = appContext.getString(R.string.app_name),
                    title = appContext.getString(R.string.notif_default_launcher_title),
                    body = appContext.getString(R.string.notif_default_launcher_body),
                    timestampLabel = appContext.getString(R.string.notif_setup_label),
                    category = LockNotificationCategory.LAUNCHER_TIP
                )
            )
        }

        return list
    }

    fun handleBackPress(): Boolean {
        val overlay = overlayState.value
        return when {
            overlay.isVipPaywallOpen -> {
                closeVipPaywall()
                true
            }
            overlay.isLocked -> {
                when {
                    overlay.isReminderComposerOpen -> {
                        setReminderComposerOpen(false)
                        true
                    }
                    overlay.isLockCustomizeOpen -> {
                        setLockCustomizeOpen(false)
                        true
                    }
                    overlay.faceIdPhase == FaceIdPhase.PASSCODE_ENTRY -> {
                        cancelPasscodeEntry()
                        true
                    }
                    overlay.isLockNotificationsExpanded -> {
                        toggleLockNotificationsExpanded()
                        true
                    }
                    else -> true
                }
            }
            overlay.customizingAppKey != null -> {
                closeAppCustomizeSheet()
                true
            }
            overlay.contextMenuTarget != null -> {
                dismissContextMenu()
                true
            }
            overlay.isSettingsSheetOpen -> {
                closeSettingsSheet()
                true
            }
            overlay.isWidgetGalleryOpen -> {
                closeWidgetGallery()
                true
            }
            overlay.isControlCenterOpen -> {
                closeControlCenter()
                true
            }
            overlay.isSpotlightOpen -> {
                closeSpotlight()
                true
            }
            overlay.openFolderId != null -> {
                closeFolder()
                true
            }
            overlay.activeAppLibraryCategory != null -> {
                openAppLibraryCategory(null)
                true
            }
            overlay.isDynamicIslandExpanded -> {
                collapseDynamicIsland()
                true
            }
            overlay.isEditMode -> {
                setEditMode(false)
                true
            }
            else -> false
        }
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        overlayState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2400L)
            overlayState.update { it.copy(toastMessage = null) }
        }
    }

    private fun evaluateMathExpression(raw: String): String? {
        val cleaned = raw.replace(" ", "").replace("×", "*").replace("÷", "/")
        if (cleaned.length < 3) return null
        if (!cleaned.any { it in charArrayOf('+', '-', '*', '/', '%') }) return null
        if (!cleaned.all { it.isDigit() || it in charArrayOf('+', '-', '*', '/', '.', '(', ')', '%') }) {
            return null
        }
        return try {
            val result = MathParser(cleaned).parse()
            if (result.isNaN() || result.isInfinite()) return null
            if (abs(result - result.toLong()) < 1e-9) {
                result.toLong().toString()
            } else {
                String.format(Locale.US, "%.4f", result).trimEnd('0').trimEnd('.')
            }
        } catch (_: Exception) {
            null
        }
    }

    private class MathParser(private val expr: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < expr.length) expr[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < expr.length) throw IllegalArgumentException("Unexpected")
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> x /= parseFactor()
                    eat('%'.code) -> x %= parseFactor()
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            val startPos = pos
            var x: Double
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException("Missing )")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = expr.substring(startPos, pos).toDouble()
            } else {
                throw IllegalArgumentException("Unexpected char")
            }
            return x
        }
    }
}
