package com.example.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ContextMenuTarget
import com.example.model.GlassStyle
import com.example.model.HomeItem
import com.example.model.LauncherWallpapers
import com.example.model.LockNotificationCategory
import com.example.ui.components.AppCustomizeSheet
import com.example.ui.components.AppLibraryCategoryOverlay
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.FolderOverlay
import com.example.ui.components.HomeScreenPagerAndDock
import com.example.ui.components.IosContextMenuOverlay
import com.example.ui.components.LauncherSettingsSheet
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.SpotlightSearchOverlay
import com.example.ui.components.TopStatusBarAndDynamicIsland
import com.example.ui.components.VipPaywallSheet
import com.example.ui.components.WidgetGallerySheet
import com.example.ui.components.glassTextColorFor
import com.example.ui.components.liquidGlass
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun LauncherRootScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onPickCustomPhoto: () -> Unit,
    onImportZipIconPack: () -> Unit,
    onImportImagesPack: () -> Unit,
    onPickCustomAppIconPhoto: (String) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onPurchaseVipLifetime: () -> Unit
) {
    val preferences = uiState.preferences
    val overlay = uiState.overlay
    val pages = preferences.pages.ifEmpty { listOf(emptyList()) }
    val totalPageCount = pages.size + 1
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { totalPageCount }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        viewModel.setCurrentPageIndex(pagerState.currentPage.coerceAtMost(pages.lastIndex.coerceAtLeast(0)))
    }

    BackHandler(enabled = true) {
        if (!viewModel.handleBackPress()) {
            if (pagerState.currentPage > 0) {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(0)
                }
            }
        }
    }

    val isAnyFullscreenOverlayOpen = overlay.isLocked ||
        overlay.isSpotlightOpen ||
        overlay.isControlCenterOpen ||
        overlay.openFolderId != null ||
        overlay.activeAppLibraryCategory != null ||
        overlay.contextMenuTarget != null

    val shouldBlurBackdrop = isAnyFullscreenOverlayOpen ||
        overlay.isSettingsSheetOpen ||
        overlay.isWidgetGalleryOpen ||
        overlay.customizingAppKey != null ||
        overlay.isVipPaywallOpen

    val backdropBlurRadius by animateDpAsState(
        targetValue = if (shouldBlurBackdrop) 26.dp else 0.dp,
        animationSpec = tween(durationMillis = 220),
        label = "backdropBlur"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropBlurRadius > 0.dp) {
        Modifier.blur(backdropBlurRadius)
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isAnyFullscreenOverlayOpen, overlay.isEditMode) {
                if (isAnyFullscreenOverlayOpen) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startX = down.position.x
                    val startY = down.position.y
                    var triggered = false

                    while (!triggered) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val dx = change.position.x - startX
                        val dy = change.position.y - startY

                        if (dy > 95f && abs(dy) > abs(dx) * 1.5f) {
                            triggered = true
                            change.consume()
                            if (startX > size.width * 0.62f && startY < size.height * 0.35f) {
                                viewModel.openControlCenter()
                            } else if (startY < size.height * 0.14f) {
                                viewModel.lockScreen()
                            } else {
                                viewModel.openSpotlight()
                            }
                        }
                    }
                }
            }
    ) {
        // Blurred Home & Wallpaper Backdrop Layer for genuine Liquid Glass refraction
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            if (preferences.customWallpaperUri != null) {
                AsyncImage(
                    model = preferences.customWallpaperUri,
                    contentDescription = stringResource(R.string.home_wallpaper_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val preset = LauncherWallpapers.byId(preferences.selectedWallpaperId)
                Image(
                    painter = painterResource(id = preset.drawableRes),
                    contentDescription = stringResource(preset.titleRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.20f)
                            )
                        )
                    )
            )

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    TopStatusBarAndDynamicIsland(
                        deviceStatus = uiState.deviceStatus,
                        focusModeEnabled = preferences.focusModeEnabled,
                        glassStyle = preferences.glassStyle,
                        isEditMode = overlay.isEditMode,
                        isDynamicIslandExpanded = overlay.isDynamicIslandExpanded,
                        quickTimerRemainingSec = overlay.quickTimerRemainingSec,
                        isMediaPlaying = overlay.isMediaPlayingToggle,
                        onToggleDynamicIsland = { viewModel.toggleDynamicIsland() },
                        onOpenControlCenter = { viewModel.openControlCenter() },
                        onOpenWidgetGallery = { viewModel.openWidgetGallery() },
                        onDoneEditing = { viewModel.setEditMode(false) },
                        onToggleFocusMode = { viewModel.toggleFocusMode() },
                        onToggleTorch = { viewModel.toggleFlashlight() },
                        onStartTimer = { sec -> viewModel.startQuickTimer(sec) },
                        onStopTimer = { viewModel.stopQuickTimer() },
                        onMediaPlayPause = { viewModel.mediaPlayPause() },
                        onMediaNext = { viewModel.mediaNext() },
                        onMediaPrevious = { viewModel.mediaPrevious() },
                        onOpenSettings = { viewModel.openSettingsSheet() },
                        onLockScreen = { viewModel.lockScreen() }
                    )

                    HomeScreenPagerAndDock(
                        pagerState = pagerState,
                        coroutineScope = coroutineScope,
                        preferences = preferences,
                        appsByKey = uiState.appsByKey,
                        installedApps = uiState.installedApps,
                        categorizedApps = uiState.categorizedApps,
                        customIconBitmaps = uiState.customIconBitmaps,
                        deviceStatus = uiState.deviceStatus,
                        isEditMode = overlay.isEditMode,
                        isAppLibraryListMode = overlay.isAppLibraryListMode,
                        isMediaPlaying = overlay.isMediaPlayingToggle,
                        onLaunchApp = { key -> viewModel.launchApp(key) },
                        onOpenFolder = { folderId -> viewModel.openFolder(folderId) },
                        onOpenSettings = { viewModel.openSettingsSheet() },
                        onShowContextMenu = { target -> viewModel.showContextMenu(target) },
                        onRemoveHomeItem = { id, pageIdx -> viewModel.removeItemFromHome(id, pageIdx) },
                        onRemoveFromDock = { key -> viewModel.removeFromDock(key) },
                        onExitEditMode = { viewModel.setEditMode(false) },
                        onOpenSpotlight = { viewModel.openSpotlight() },
                        onOpenControlCenter = { viewModel.openControlCenter() },
                        onToggleFocusMode = { viewModel.toggleFocusMode() },
                        onMediaPlayPause = { viewModel.mediaPlayPause() },
                        onMediaNext = { viewModel.mediaNext() },
                        onMediaPrevious = { viewModel.mediaPrevious() },
                        onToggleNote = { noteId -> viewModel.toggleQuickNote(noteId) },
                        onAddNote = { text -> viewModel.addQuickNote(text) },
                        onDeleteNote = { noteId -> viewModel.deleteQuickNote(noteId) },
                        onOpenAppLibraryCategory = { cat -> viewModel.openAppLibraryCategory(cat) },
                        onSetAppLibraryListMode = { listMode -> viewModel.setAppLibraryListMode(listMode) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Open Folder Modal
        AnimatedVisibility(
            visible = uiState.openFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut() + scaleOut(targetScale = 0.88f)
        ) {
            uiState.openFolder?.let { folder ->
                FolderOverlay(
                    folder = folder,
                    appsByKey = uiState.appsByKey,
                    glassStyle = preferences.glassStyle,
                    useIosIcons = preferences.useIosIcons,
                    useIosNames = preferences.useIosNames,
                    iconFinish = preferences.iconFinish,
                    globalIconShape = preferences.globalIconShape,
                    appCustomizations = preferences.appCustomizations,
                    customIconBitmaps = uiState.customIconBitmaps,
                    deviceStatus = uiState.deviceStatus,
                    isEditMode = overlay.isEditMode,
                    onRenameFolder = { newTitle -> viewModel.renameFolder(folder.id, newTitle) },
                    onLaunchApp = { key -> viewModel.launchApp(key) },
                    onMoveAppOutOfFolder = { key ->
                        viewModel.removeAppFromFolder(folder.id, key, moveToHome = true)
                    },
                    onDismiss = { viewModel.closeFolder() }
                )
            }
        }

        // App Library Category Modal
        AnimatedVisibility(
            visible = overlay.activeAppLibraryCategory != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            overlay.activeAppLibraryCategory?.let { category ->
                AppLibraryCategoryOverlay(
                    category = category,
                    apps = uiState.categorizedApps[category].orEmpty(),
                    glassStyle = preferences.glassStyle,
                    useIosIcons = preferences.useIosIcons,
                    useIosNames = preferences.useIosNames,
                    iconFinish = preferences.iconFinish,
                    globalIconShape = preferences.globalIconShape,
                    appCustomizations = preferences.appCustomizations,
                    customIconBitmaps = uiState.customIconBitmaps,
                    deviceStatus = uiState.deviceStatus,
                    onLaunchApp = { key -> viewModel.launchApp(key) },
                    onLongClickApp = { app ->
                        viewModel.openAppLibraryCategory(null)
                        viewModel.showContextMenu(ContextMenuTarget.AppInLibrary(app))
                    },
                    onDismiss = { viewModel.openAppLibraryCategory(null) }
                )
            }
        }

        // Spotlight Search Overlay
        AnimatedVisibility(
            visible = overlay.isSpotlightOpen,
            enter = fadeIn() + slideInVertically { -it / 6 },
            exit = fadeOut() + slideOutVertically { -it / 6 }
        ) {
            SpotlightSearchOverlay(
                query = overlay.spotlightQuery,
                mathResult = uiState.spotlightMathResult,
                installedApps = uiState.installedApps,
                glassStyle = preferences.glassStyle,
                useIosIcons = preferences.useIosIcons,
                useIosNames = preferences.useIosNames,
                iconFinish = preferences.iconFinish,
                globalIconShape = preferences.globalIconShape,
                appCustomizations = preferences.appCustomizations,
                customIconBitmaps = uiState.customIconBitmaps,
                deviceStatus = uiState.deviceStatus,
                onQueryChange = { viewModel.updateSpotlightQuery(it) },
                onLaunchApp = { key -> viewModel.launchApp(key) },
                onOpenWebSearch = { q -> viewModel.openWebSearch(q) },
                onDismiss = { viewModel.closeSpotlight() }
            )
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = overlay.isControlCenterOpen,
            enter = fadeIn() + slideInVertically { -it / 5 },
            exit = fadeOut() + slideOutVertically { -it / 5 }
        ) {
            ControlCenterOverlay(
                deviceStatus = uiState.deviceStatus,
                focusModeEnabled = preferences.focusModeEnabled,
                glassStyle = preferences.glassStyle,
                isVipUnlocked = preferences.isVipUnlocked,
                windowBrightness = overlay.windowBrightness,
                isMediaPlaying = overlay.isMediaPlayingToggle,
                onToggleFocusMode = { viewModel.toggleFocusMode() },
                onCycleGlassStyle = {
                    if (!preferences.isVipUnlocked) {
                        viewModel.openVipPaywall()
                    } else {
                        val styles = GlassStyle.entries
                        val next = styles[(styles.indexOf(preferences.glassStyle) + 1) % styles.size]
                        viewModel.setGlassStyle(next)
                    }
                },
                onToggleTorch = { viewModel.toggleFlashlight() },
                onBrightnessChange = { b -> viewModel.setWindowBrightness(b) },
                onVolumeChange = { v -> viewModel.setMediaVolume(v) },
                onMediaPlayPause = { viewModel.mediaPlayPause() },
                onMediaNext = { viewModel.mediaNext() },
                onMediaPrevious = { viewModel.mediaPrevious() },
                onOpenWifiSettings = { viewModel.openWifiSettings() },
                onOpenBluetoothSettings = { viewModel.openBluetoothSettings() },
                onOpenDisplaySettings = { viewModel.openDisplaySettings() },
                onOpenSoundSettings = { viewModel.openSoundSettings() },
                onOpenSystemSettings = { viewModel.openSystemSettingsApp() },
                onOpenLauncherSettings = { viewModel.openSettingsSheet() },
                onLockScreen = { viewModel.lockScreen() },
                onDismiss = { viewModel.closeControlCenter() }
            )
        }

        // Long-Press Context Menu
        AnimatedVisibility(
            visible = overlay.contextMenuTarget != null,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            overlay.contextMenuTarget?.let { target ->
                val folders = pages.flatten().filterIsInstance<HomeItem.Folder>()
                IosContextMenuOverlay(
                    target = target,
                    availableFolders = folders,
                    totalPageCount = pages.size,
                    glassStyle = preferences.glassStyle,
                    useIosIcons = preferences.useIosIcons,
                    useIosNames = preferences.useIosNames,
                    iconFinish = preferences.iconFinish,
                    globalIconShape = preferences.globalIconShape,
                    appCustomizations = preferences.appCustomizations,
                    customIconBitmaps = uiState.customIconBitmaps,
                    deviceStatus = uiState.deviceStatus,
                    onDismiss = { viewModel.dismissContextMenu() },
                    onEnterEditMode = { viewModel.setEditMode(true) },
                    onCustomizeApp = { key -> viewModel.openAppCustomizeSheet(key) },
                    onMoveEarlier = { pIdx, id -> viewModel.moveItemOnPage(pIdx, id, -1) },
                    onMoveLater = { pIdx, id -> viewModel.moveItemOnPage(pIdx, id, +1) },
                    onMoveToDock = { key, fromPage, id ->
                        viewModel.moveAppToDock(key, fromPage, id)
                    },
                    onCreateFolder = { key, pIdx, id ->
                        viewModel.createFolderFromApp(key, pIdx, id)
                    },
                    onAddToExistingFolder = { folderId, key, removeId, fromPage ->
                        viewModel.addAppToFolder(folderId, key, removeId, fromPage)
                    },
                    onMoveToNextPage = { fromPage, id ->
                        val next = if (fromPage + 1 < pages.size) fromPage + 1 else 0
                        viewModel.moveItemToPage(fromPage, id, next)
                    },
                    onAddToHomeScreen = { key ->
                        viewModel.addAppToHomeScreen(key, overlay.currentPageIndex)
                    },
                    onRemoveFromHome = { id, pIdx -> viewModel.removeItemFromHome(id, pIdx) },
                    onRemoveFromDock = { key -> viewModel.removeFromDock(key) },
                    onOpenAppInfo = { pkg -> viewModel.openAppInfo(pkg) },
                    onUninstallApp = { pkg -> viewModel.requestUninstall(pkg) }
                )
            }
        }

        // Widget Gallery Sheet
        if (overlay.isWidgetGalleryOpen) {
            WidgetGallerySheet(
                deviceStatus = uiState.deviceStatus,
                preferences = preferences,
                onAddWidget = { type ->
                    viewModel.addWidgetToPage(type, overlay.currentPageIndex)
                },
                onDismiss = { viewModel.closeWidgetGallery() }
            )
        }

        // Wallpaper, Icon Packs, Shapes, Storage & Launcher Settings Sheet
        if (overlay.isSettingsSheetOpen) {
            LauncherSettingsSheet(
                preferences = preferences,
                installedApps = uiState.installedApps,
                availableIconPacks = uiState.availableIconPacks,
                customIconBitmaps = uiState.customIconBitmaps,
                deviceStatus = uiState.deviceStatus,
                onOpenVipPaywall = { viewModel.openVipPaywall() },
                onSelectPresetWallpaper = { id -> viewModel.selectPresetWallpaper(id) },
                onPickCustomPhoto = onPickCustomPhoto,
                onSetGlassStyle = { style -> viewModel.setGlassStyle(style) },
                onSetIconFinish = { finish -> viewModel.setIconFinish(finish) },
                onSetGlobalIconShape = { shape -> viewModel.setGlobalIconShape(shape) },
                onImportZipIconPack = onImportZipIconPack,
                onImportImagesPack = onImportImagesPack,
                onSelectIconPack = { packId -> viewModel.selectIconPack(packId) },
                onDeleteIconPack = { packId -> viewModel.deleteImportedIconPack(packId) },
                onCustomizeApp = { key -> viewModel.openAppCustomizeSheet(key) },
                onClearLauncherCache = { viewModel.clearLauncherCache() },
                onOpenStorageManager = { viewModel.openStorageManager() },
                onSetShowLabels = { show -> viewModel.setShowIconLabels(show) },
                onSetUseIosIcons = { enabled -> viewModel.setUseIosIcons(enabled) },
                onSetUseIosNames = { enabled -> viewModel.setUseIosNames(enabled) },
                onSetGridColumns = { cols -> viewModel.setGridColumns(cols) },
                onSetDefaultLauncher = onRequestDefaultLauncher,
                onOpenWidgetGallery = { viewModel.openWidgetGallery() },
                onEnterEditMode = { viewModel.setEditMode(true) },
                onResetLayout = { viewModel.resetHomeLayout() },
                onSetLockScreenEnabled = { viewModel.setLockScreenEnabled(it) },
                onSetLockClockStyle = { viewModel.setLockClockStyle(it) },
                onSetLockClockTint = { viewModel.setLockClockTint(it) },
                onSetLockNotificationMode = { viewModel.setLockNotificationMode(it) },
                onSetShowLockScreenWidgets = { viewModel.setShowLockScreenWidgets(it) },
                onSetLockPasscode = { viewModel.setLockPasscode(it) },
                onLockScreenNow = { viewModel.lockScreen() },
                onDismiss = { viewModel.closeSettingsSheet() }
            )
        }

        // Individual App Icon, Shape & Name Customizer Sheet
        uiState.customizingApp?.let { app ->
            AppCustomizeSheet(
                app = app,
                customization = preferences.appCustomizations[app.componentKey],
                customIconBitmap = uiState.customIconBitmaps[app.componentKey],
                globalIconShape = preferences.globalIconShape,
                useIosIcons = preferences.useIosIcons,
                useIosNames = preferences.useIosNames,
                iconFinish = preferences.iconFinish,
                glassStyle = preferences.glassStyle,
                isVipUnlocked = preferences.isVipUnlocked,
                deviceStatus = uiState.deviceStatus,
                availablePacks = uiState.availableIconPacks,
                iconPackRepository = viewModel.iconPackRepository,
                onOpenVipPaywall = { viewModel.openVipPaywall() },
                onUpdateLabel = { label -> viewModel.updateAppCustomLabel(app.componentKey, label) },
                onUpdateShape = { shape -> viewModel.updateAppIconShape(app.componentKey, shape) },
                onPickCustomIconPhoto = { onPickCustomAppIconPhoto(app.componentKey) },
                onSelectCustomSource = { src -> viewModel.setAppCustomIconSource(app.componentKey, src) },
                onResetAll = { viewModel.resetAppCustomization(app.componentKey) },
                onDismiss = { viewModel.closeAppCustomizeSheet() }
            )
        }

        // Authentic iOS Lock Screen Overlay
        AnimatedVisibility(
            visible = overlay.isLocked,
            enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { -it },
            exit = fadeOut(tween(240)) + slideOutVertically(tween(340)) { -it }
        ) {
            LockScreenOverlay(
                preferences = preferences,
                deviceStatus = uiState.deviceStatus,
                notifications = uiState.lockNotifications,
                faceIdPhase = overlay.faceIdPhase,
                isNotificationsExpanded = overlay.isLockNotificationsExpanded,
                isCustomizeOpen = overlay.isLockCustomizeOpen,
                isReminderComposerOpen = overlay.isReminderComposerOpen,
                quickTimerRemainingSec = overlay.quickTimerRemainingSec,
                isMediaPlaying = overlay.isMediaPlayingToggle,
                hasPostNotificationsPermission = viewModel.hasPostNotificationsPermission(),
                onStartFaceIdUnlock = { viewModel.startFaceIdUnlock() },
                onShowPasscodeEntry = { viewModel.showPasscodeEntry() },
                onCancelPasscodeEntry = { viewModel.cancelPasscodeEntry() },
                onVerifyPasscode = { pin -> viewModel.verifyPasscodeAndUnlock(pin) },
                onToggleTorch = { viewModel.toggleFlashlight() },
                onOpenCamera = { viewModel.openCameraFromLockScreen() },
                onToggleFocusMode = { viewModel.toggleFocusMode() },
                onToggleQuickTimer = {
                    if (overlay.quickTimerRemainingSec != null) {
                        viewModel.stopQuickTimer()
                    } else {
                        viewModel.startQuickTimer(60)
                    }
                },
                onToggleNotificationsExpanded = { viewModel.toggleLockNotificationsExpanded() },
                onTapNotification = { notif ->
                    viewModel.startFaceIdUnlock {
                        when (notif.category) {
                            LockNotificationCategory.STORAGE -> viewModel.openStorageManager()
                            LockNotificationCategory.LAUNCHER_TIP -> onRequestDefaultLauncher()
                            LockNotificationCategory.FOCUS -> viewModel.openControlCenter()
                            LockNotificationCategory.TIMER -> viewModel.toggleDynamicIsland()
                            else -> Unit
                        }
                    }
                },
                onDismissNotification = { id -> viewModel.dismissLockNotification(id) },
                onClearAllNotifications = { viewModel.clearAllLockNotifications() },
                onOpenReminderComposer = { viewModel.setReminderComposerOpen(true) },
                onDismissReminderComposer = { viewModel.setReminderComposerOpen(false) },
                onCreateReminder = { title, body, postToBar ->
                    viewModel.addLockReminder(title, body, postToBar)
                },
                onRequestNotificationsPermission = onRequestNotificationsPermission,
                onMediaPlayPause = { viewModel.mediaPlayPause() },
                onMediaNext = { viewModel.mediaNext() },
                onMediaPrevious = { viewModel.mediaPrevious() },
                onSetCustomizeOpen = { open -> viewModel.setLockCustomizeOpen(open) },
                onSetClockStyle = { style -> viewModel.setLockClockStyle(style) },
                onSetClockTint = { tint -> viewModel.setLockClockTint(tint) },
                onSetNotificationMode = { mode -> viewModel.setLockNotificationMode(mode) },
                onSetShowWidgets = { show -> viewModel.setShowLockScreenWidgets(show) },
                onOpenWallpaperSettings = {
                    viewModel.startFaceIdUnlock {
                        viewModel.openSettingsSheet()
                    }
                },
                onOpenVipPaywall = { viewModel.openVipPaywall() }
            )
        }

        if (overlay.isVipPaywallOpen) {
            VipPaywallSheet(
                isVipUnlocked = preferences.isVipUnlocked,
                billing = uiState.billing,
                onDismiss = { viewModel.closeVipPaywall() },
                onPurchaseVip = onPurchaseVipLifetime,
                onRestorePurchase = { viewModel.restoreVipPurchases() },
                onRetryConnection = { viewModel.retryBillingConnection() }
            )
        }

        // Liquid Glass Feedback Toast Pill
        AnimatedVisibility(
            visible = overlay.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 84.dp)
        ) {
            overlay.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .liquidGlass(
                            glassStyle = preferences.glassStyle,
                            shape = CircleShape,
                            elevation = 14.dp,
                            intensify = true
                        )
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        color = glassTextColorFor(preferences.glassStyle),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
