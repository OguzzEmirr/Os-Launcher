package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.ContextMenuTarget
import com.example.model.DeviceStatus
import com.example.model.HomeItem
import com.example.model.LauncherPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenPagerAndDock(
    pagerState: PagerState,
    coroutineScope: CoroutineScope,
    preferences: LauncherPreferences,
    appsByKey: Map<String, AppItem>,
    installedApps: List<AppItem>,
    categorizedApps: Map<AppCategory, List<AppItem>>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    isEditMode: Boolean,
    isAppLibraryListMode: Boolean,
    isMediaPlaying: Boolean,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onShowContextMenu: (ContextMenuTarget) -> Unit,
    onRemoveHomeItem: (itemId: String, pageIndex: Int) -> Unit,
    onRemoveFromDock: (componentKey: String) -> Unit,
    onExitEditMode: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onToggleNote: (String) -> Unit,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onOpenAppLibraryCategory: (AppCategory) -> Unit,
    onSetAppLibraryListMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = preferences.pages.ifEmpty { listOf(emptyList()) }
    val totalPageCount = pages.size + 1
    val isOnAppLibrary = pagerState.currentPage >= pages.size

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        val effectiveColumns = if (isWideScreen) {
            maxOf(6, preferences.gridColumns)
        } else {
            preferences.gridColumns.coerceIn(4, 5)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                val pageModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - (pageOffset * 0.05f)
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (pageOffset * 0.25f)
                    }

                if (pageIndex < pages.size) {
                    val items = pages[pageIndex]
                    Box(
                        modifier = pageModifier
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (isEditMode) onExitEditMode()
                                },
                                onLongClick = {
                                    onOpenSettings()
                                }
                            ),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(effectiveColumns),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                                .testTag("home_grid_page_$pageIndex")
                        ) {
                            itemsIndexed(
                                items = items,
                                key = { _, item -> item.id },
                                span = { _, item ->
                                    when (item) {
                                        is HomeItem.Widget -> {
                                            val spanCount = if (item.type.isWide) {
                                                effectiveColumns
                                            } else {
                                                2.coerceAtMost(effectiveColumns)
                                            }
                                            GridItemSpan(spanCount)
                                        }
                                        else -> GridItemSpan(1)
                                    }
                                }
                            ) { idx, item ->
                                when (item) {
                                    is HomeItem.Widget -> {
                                        HomeWidgetCard(
                                            widgetType = item.type,
                                            deviceStatus = deviceStatus,
                                            quickNotes = preferences.quickNotes,
                                            focusModeEnabled = preferences.focusModeEnabled,
                                            glassStyle = preferences.glassStyle,
                                            isEditMode = isEditMode,
                                            isMediaPlaying = isMediaPlaying,
                                            onLongClick = {
                                                onShowContextMenu(
                                                    ContextMenuTarget.WidgetOnHome(item, pageIndex)
                                                )
                                            },
                                            onRemoveClick = { onRemoveHomeItem(item.id, pageIndex) },
                                            onToggleFocusMode = onToggleFocusMode,
                                            onOpenControlCenter = onOpenControlCenter,
                                            onMediaPlayPause = onMediaPlayPause,
                                            onMediaNext = onMediaNext,
                                            onMediaPrevious = onMediaPrevious,
                                            onToggleNote = onToggleNote,
                                            onAddNote = onAddNote,
                                            onDeleteNote = onDeleteNote
                                        )
                                    }

                                    is HomeItem.LauncherSettingsShortcut -> {
                                        LauncherSettingsTile(
                                            showLabel = preferences.showIconLabels,
                                            isEditMode = isEditMode,
                                            glassStyle = preferences.glassStyle,
                                            globalIconShape = preferences.globalIconShape,
                                            onClick = {
                                                if (isEditMode) onExitEditMode() else onOpenSettings()
                                            },
                                            onLongClick = { onOpenSettings() }
                                        )
                                    }

                                    is HomeItem.Folder -> {
                                        val folderApps = item.appKeys.mapNotNull { appsByKey[it] }
                                        FolderIconTile(
                                            title = item.title,
                                            apps = folderApps,
                                            glassStyle = preferences.glassStyle,
                                            showLabel = preferences.showIconLabels,
                                            isEditMode = isEditMode,
                                            useIosIcons = preferences.useIosIcons,
                                            iconFinish = preferences.iconFinish,
                                            globalIconShape = preferences.globalIconShape,
                                            appCustomizations = preferences.appCustomizations,
                                            customIconBitmaps = customIconBitmaps,
                                            deviceStatus = deviceStatus,
                                            onClick = { onOpenFolder(item.id) },
                                            onLongClick = {
                                                onShowContextMenu(
                                                    ContextMenuTarget.FolderOnHome(item, pageIndex)
                                                )
                                            },
                                            onRemoveClick = { onRemoveHomeItem(item.id, pageIndex) },
                                            seed = idx
                                        )
                                    }

                                    is HomeItem.AppShortcut -> {
                                        val app = appsByKey[item.componentKey]
                                        if (app != null) {
                                            AppIconTile(
                                                app = app,
                                                showLabel = preferences.showIconLabels,
                                                isEditMode = isEditMode,
                                                useIosIcons = preferences.useIosIcons,
                                                useIosNames = preferences.useIosNames,
                                                iconFinish = preferences.iconFinish,
                                                glassStyle = preferences.glassStyle,
                                                globalIconShape = preferences.globalIconShape,
                                                customization = preferences.appCustomizations[app.componentKey],
                                                customIconBitmap = customIconBitmaps[app.componentKey],
                                                deviceStatus = deviceStatus,
                                                onClick = {
                                                    if (isEditMode) onExitEditMode()
                                                    else onLaunchApp(app.componentKey)
                                                },
                                                onLongClick = {
                                                    onShowContextMenu(
                                                        ContextMenuTarget.AppOnHome(item, pageIndex, app)
                                                    )
                                                },
                                                onRemoveClick = { onRemoveHomeItem(item.id, pageIndex) },
                                                seed = idx
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = pageModifier) {
                        AppLibraryScreen(
                            installedApps = installedApps,
                            categorizedApps = categorizedApps,
                            glassStyle = preferences.glassStyle,
                            isDarkGlass = preferences.isDarkGlass,
                            useIosIcons = preferences.useIosIcons,
                            useIosNames = preferences.useIosNames,
                            iconFinish = preferences.iconFinish,
                            globalIconShape = preferences.globalIconShape,
                            appCustomizations = preferences.appCustomizations,
                            customIconBitmaps = customIconBitmaps,
                            deviceStatus = deviceStatus,
                            isListMode = isAppLibraryListMode,
                            onSetListMode = onSetAppLibraryListMode,
                            onLaunchApp = onLaunchApp,
                            onOpenCategory = onOpenAppLibraryCategory,
                            onLongClickApp = { app ->
                                onShowContextMenu(ContextMenuTarget.AppInLibrary(app))
                            }
                        )
                    }
                }
            }

            if (!isOnAppLibrary) {
                val pillTextColor = glassTextColorFor(preferences.glassStyle)
                Row(
                    modifier = Modifier.padding(bottom = 10.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .liquidGlass(
                                glassStyle = preferences.glassStyle,
                                shape = CircleShape,
                                elevation = 8.dp
                            )
                            .clickable { onOpenSpotlight() }
                            .padding(horizontal = 13.dp, vertical = 6.dp)
                            .testTag("home_search_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.spotlight_search_cd),
                            tint = pillTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            color = pillTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier
                            .liquidGlass(
                                glassStyle = preferences.glassStyle,
                                shape = CircleShape,
                                elevation = 8.dp
                            )
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until totalPageCount) {
                            val selected = pagerState.currentPage == i
                            val isLibraryDot = i == totalPageCount - 1
                            if (isLibraryDot) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = stringResource(R.string.app_library_page_cd),
                                    tint = if (selected) pillTextColor else pillTextColor.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clickable {
                                            coroutineScope.launch { pagerState.animateScrollToPage(i) }
                                        }
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(width = if (selected) 16.dp else 6.dp, height = 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) pillTextColor else pillTextColor.copy(alpha = 0.40f)
                                        )
                                        .clickable {
                                            coroutineScope.launch { pagerState.animateScrollToPage(i) }
                                        }
                                )
                            }
                        }
                    }
                }

                // Liquid Glass iOS Dock
                val dockApps = preferences.dockKeys.mapNotNull { appsByKey[it] }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .liquidGlass(
                            glassStyle = preferences.glassStyle,
                            shape = RoundedCornerShape(32.dp),
                            elevation = 16.dp,
                            borderWidth = 1.1.dp,
                            intensify = true
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("ios_dock")
                ) {
                    if (dockApps.isEmpty()) {
                        Text(
                            text = stringResource(R.string.dock_empty_hint),
                            color = glassTextColorFor(preferences.glassStyle).copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(vertical = 18.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dockApps.forEachIndexed { idx, app ->
                                AppIconTile(
                                    app = app,
                                    showLabel = false,
                                    isEditMode = isEditMode,
                                    useIosIcons = preferences.useIosIcons,
                                    useIosNames = preferences.useIosNames,
                                    iconFinish = preferences.iconFinish,
                                    glassStyle = preferences.glassStyle,
                                    globalIconShape = preferences.globalIconShape,
                                    customization = preferences.appCustomizations[app.componentKey],
                                    customIconBitmap = customIconBitmaps[app.componentKey],
                                    deviceStatus = deviceStatus,
                                    onClick = {
                                        if (isEditMode) onExitEditMode()
                                        else onLaunchApp(app.componentKey)
                                    },
                                    onLongClick = {
                                        onShowContextMenu(ContextMenuTarget.AppInDock(app))
                                    },
                                    onRemoveClick = { onRemoveFromDock(app.componentKey) },
                                    iconSize = 58.dp,
                                    seed = idx + 11,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
