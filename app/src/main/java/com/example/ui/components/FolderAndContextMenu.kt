package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.ContextMenuTarget
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.HomeItem
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosRed

@Composable
fun FolderOverlay(
    folder: HomeItem.Folder,
    appsByKey: Map<String, AppItem>,
    glassStyle: GlassStyle,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    isEditMode: Boolean,
    onRenameFolder: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onMoveAppOutOfFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleText by remember(folder.id, folder.title) { mutableStateOf(folder.title) }
    val folderApps = remember(folder.appKeys, appsByKey) {
        folder.appKeys.mapNotNull { appsByKey[it] }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (titleText != folder.title) onRenameFolder(titleText)
                    onDismiss()
                }
            )
            .padding(horizontal = 24.dp)
            .testTag("folder_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BasicTextField(
                value = titleText,
                onValueChange = {
                    titleText = it
                    onRenameFolder(it)
                },
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(IosBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onRenameFolder(titleText) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .testTag("folder_title_input")
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 380.dp)
                    .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(34.dp), elevation = 18.dp, intensify = true)
                    .padding(18.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(folderApps, key = { it.componentKey }) { app ->
                        AppIconTile(
                            app = app,
                            showLabel = true,
                            isEditMode = isEditMode,
                            useIosIcons = useIosIcons,
                            useIosNames = useIosNames,
                            iconFinish = iconFinish,
                            glassStyle = glassStyle,
                            globalIconShape = globalIconShape,
                            customization = appCustomizations[app.componentKey],
                            customIconBitmap = customIconBitmaps[app.componentKey],
                            deviceStatus = deviceStatus,
                            onClick = { onLaunchApp(app.componentKey) },
                            onLongClick = { onMoveAppOutOfFolder(app.componentKey) },
                            onRemoveClick = { onMoveAppOutOfFolder(app.componentKey) },
                            iconSize = 60.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.folder_hint),
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun AppLibraryCategoryOverlay(
    category: AppCategory,
    apps: List<AppItem>,
    glassStyle: GlassStyle,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    onLaunchApp: (String) -> Unit,
    onLongClickApp: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 24.dp)
            .testTag("app_library_category_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(category.displayNameRes),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 440.dp)
                    .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(34.dp), elevation = 18.dp, intensify = true)
                    .padding(18.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(apps, key = { it.componentKey }) { app ->
                        AppIconTile(
                            app = app,
                            showLabel = true,
                            isEditMode = false,
                            useIosIcons = useIosIcons,
                            useIosNames = useIosNames,
                            iconFinish = iconFinish,
                            glassStyle = glassStyle,
                            globalIconShape = globalIconShape,
                            customization = appCustomizations[app.componentKey],
                            customIconBitmap = customIconBitmaps[app.componentKey],
                            deviceStatus = deviceStatus,
                            onClick = { onLaunchApp(app.componentKey) },
                            onLongClick = { onLongClickApp(app) },
                            iconSize = 60.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IosContextMenuOverlay(
    target: ContextMenuTarget,
    availableFolders: List<HomeItem.Folder>,
    totalPageCount: Int,
    glassStyle: GlassStyle,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    onDismiss: () -> Unit,
    onEnterEditMode: () -> Unit,
    onCustomizeApp: (String) -> Unit,
    onMoveEarlier: (pageIndex: Int, itemId: String) -> Unit,
    onMoveLater: (pageIndex: Int, itemId: String) -> Unit,
    onMoveToDock: (componentKey: String, fromPageIndex: Int?, itemId: String?) -> Unit,
    onCreateFolder: (componentKey: String, pageIndex: Int, itemId: String) -> Unit,
    onAddToExistingFolder: (folderId: String, componentKey: String, removeItemId: String?, fromPageIndex: Int?) -> Unit,
    onMoveToNextPage: (fromPageIndex: Int, itemId: String) -> Unit,
    onAddToHomeScreen: (componentKey: String) -> Unit,
    onRemoveFromHome: (itemId: String, pageIndex: Int) -> Unit,
    onRemoveFromDock: (componentKey: String) -> Unit,
    onOpenAppInfo: (packageName: String) -> Unit,
    onUninstallApp: (packageName: String) -> Unit
) {
    val isDarkGlass = glassStyle != GlassStyle.LIQUID_LIGHT
    val textColor = glassTextColorFor(glassStyle)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 28.dp)
            .testTag("ios_context_menu"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (target) {
                is ContextMenuTarget.AppOnHome -> AppPreviewHeader(
                    target.app, useIosIcons, useIosNames, iconFinish, glassStyle,
                    globalIconShape, appCustomizations[target.app.componentKey], customIconBitmaps[target.app.componentKey], deviceStatus
                )
                is ContextMenuTarget.AppInDock -> AppPreviewHeader(
                    target.app, useIosIcons, useIosNames, iconFinish, glassStyle,
                    globalIconShape, appCustomizations[target.app.componentKey], customIconBitmaps[target.app.componentKey], deviceStatus
                )
                is ContextMenuTarget.AppInLibrary -> AppPreviewHeader(
                    target.app, useIosIcons, useIosNames, iconFinish, glassStyle,
                    globalIconShape, appCustomizations[target.app.componentKey], customIconBitmaps[target.app.componentKey], deviceStatus
                )
                is ContextMenuTarget.FolderOnHome -> {
                    Text(
                        text = target.folder.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                is ContextMenuTarget.WidgetOnHome -> {
                    Text(
                        text = stringResource(target.widget.type.displayNameRes),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(22.dp), elevation = 18.dp, intensify = true)
            ) {
                ContextMenuRow(
                    label = stringResource(R.string.edit_home_screen),
                    icon = Icons.Rounded.Edit,
                    tint = textColor,
                    onClick = onEnterEditMode
                )

                when (target) {
                    is ContextMenuTarget.AppOnHome -> {
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.customize_app_icon),
                            icon = Icons.Rounded.Palette,
                            tint = IosBlue,
                            onClick = { onCustomizeApp(target.app.componentKey) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_earlier),
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            tint = textColor,
                            onClick = {
                                onMoveEarlier(target.pageIndex, target.item.id)
                                onDismiss()
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_later),
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            tint = textColor,
                            onClick = {
                                onMoveLater(target.pageIndex, target.item.id)
                                onDismiss()
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_to_dock),
                            icon = Icons.Rounded.Dock,
                            tint = textColor,
                            onClick = {
                                onMoveToDock(target.app.componentKey, target.pageIndex, target.item.id)
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.create_folder),
                            icon = Icons.Rounded.CreateNewFolder,
                            tint = textColor,
                            onClick = {
                                onCreateFolder(target.app.componentKey, target.pageIndex, target.item.id)
                            }
                        )
                        if (availableFolders.isNotEmpty()) {
                            val firstFolder = availableFolders.first()
                            MenuDivider(isDarkGlass)
                            ContextMenuRow(
                                label = stringResource(R.string.add_to_folder_fmt, firstFolder.title),
                                icon = Icons.Rounded.FolderOpen,
                                tint = textColor,
                                onClick = {
                                    onAddToExistingFolder(
                                        firstFolder.id,
                                        target.app.componentKey,
                                        target.item.id,
                                        target.pageIndex
                                    )
                                }
                            )
                        }
                        MenuDivider(isDarkGlass)
                        val nextPage = if (target.pageIndex + 1 < totalPageCount) target.pageIndex + 1 else 0
                        ContextMenuRow(
                            label = stringResource(R.string.move_to_page_fmt, nextPage + 1),
                            icon = Icons.Rounded.DriveFileMove,
                            tint = textColor,
                            onClick = { onMoveToNextPage(target.pageIndex, target.item.id) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.app_info),
                            icon = Icons.Rounded.Info,
                            tint = textColor,
                            onClick = { onOpenAppInfo(target.app.packageName) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.remove_from_home),
                            icon = Icons.Rounded.RemoveCircleOutline,
                            tint = IosRed,
                            onClick = { onRemoveFromHome(target.item.id, target.pageIndex) }
                        )
                        if (!target.app.isSystemApp) {
                            MenuDivider(isDarkGlass)
                            ContextMenuRow(
                                label = stringResource(R.string.uninstall_app),
                                icon = Icons.Rounded.DeleteOutline,
                                tint = IosRed,
                                onClick = { onUninstallApp(target.app.packageName) }
                            )
                        }
                    }

                    is ContextMenuTarget.AppInDock -> {
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.customize_app_icon),
                            icon = Icons.Rounded.Palette,
                            tint = IosBlue,
                            onClick = { onCustomizeApp(target.app.componentKey) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_to_home_screen),
                            icon = Icons.Rounded.AddToHomeScreen,
                            tint = textColor,
                            onClick = {
                                onRemoveFromDock(target.app.componentKey)
                                onAddToHomeScreen(target.app.componentKey)
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.app_info),
                            icon = Icons.Rounded.Info,
                            tint = textColor,
                            onClick = { onOpenAppInfo(target.app.packageName) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.remove_from_dock),
                            icon = Icons.Rounded.RemoveCircleOutline,
                            tint = IosRed,
                            onClick = { onRemoveFromDock(target.app.componentKey) }
                        )
                    }

                    is ContextMenuTarget.AppInLibrary -> {
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.customize_app_icon),
                            icon = Icons.Rounded.Palette,
                            tint = IosBlue,
                            onClick = { onCustomizeApp(target.app.componentKey) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.add_to_home_screen),
                            icon = Icons.Rounded.AddToHomeScreen,
                            tint = textColor,
                            onClick = { onAddToHomeScreen(target.app.componentKey) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.pin_to_dock),
                            icon = Icons.Rounded.Dock,
                            tint = textColor,
                            onClick = { onMoveToDock(target.app.componentKey, null, null) }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.app_info),
                            icon = Icons.Rounded.Info,
                            tint = textColor,
                            onClick = { onOpenAppInfo(target.app.packageName) }
                        )
                        if (!target.app.isSystemApp) {
                            MenuDivider(isDarkGlass)
                            ContextMenuRow(
                                label = stringResource(R.string.uninstall_app),
                                icon = Icons.Rounded.DeleteOutline,
                                tint = IosRed,
                                onClick = { onUninstallApp(target.app.packageName) }
                            )
                        }
                    }

                    is ContextMenuTarget.FolderOnHome -> {
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_earlier),
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            tint = textColor,
                            onClick = {
                                onMoveEarlier(target.pageIndex, target.folder.id)
                                onDismiss()
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_later),
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            tint = textColor,
                            onClick = {
                                onMoveLater(target.pageIndex, target.folder.id)
                                onDismiss()
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.remove_folder_menu),
                            icon = Icons.Rounded.RemoveCircleOutline,
                            tint = IosRed,
                            onClick = { onRemoveFromHome(target.folder.id, target.pageIndex) }
                        )
                    }

                    is ContextMenuTarget.WidgetOnHome -> {
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_earlier),
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            tint = textColor,
                            onClick = {
                                onMoveEarlier(target.pageIndex, target.widget.id)
                                onDismiss()
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.move_later),
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            tint = textColor,
                            onClick = {
                                onMoveLater(target.pageIndex, target.widget.id)
                                onDismiss()
                            }
                        )
                        MenuDivider(isDarkGlass)
                        ContextMenuRow(
                            label = stringResource(R.string.remove_widget_menu),
                            icon = Icons.Rounded.RemoveCircleOutline,
                            tint = IosRed,
                            onClick = { onRemoveFromHome(target.widget.id, target.pageIndex) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPreviewHeader(
    app: AppItem,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    glassStyle: GlassStyle,
    globalIconShape: IconShapeOption,
    customization: AppCustomization?,
    customIconBitmap: ImageBitmap?,
    deviceStatus: DeviceStatus
) {
    val displayLabel = resolveDisplayLabel(app, useIosIcons, useIosNames, customization)
    val shape = shapeForIconOption(customization?.iconShape, globalIconShape)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(20.dp), elevation = 12.dp, intensify = true)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
        ) {
            AppSquircleGraphic(
                app = app,
                useIosIcons = useIosIcons,
                iconFinish = iconFinish,
                glassStyle = glassStyle,
                shape = shape,
                customIconBitmap = customIconBitmap,
                customization = customization,
                deviceStatus = deviceStatus
            )
        }
        Column {
            Text(
                text = displayLabel,
                color = glassTextColorFor(glassStyle),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(app.category.displayNameRes),
                color = glassTextColorFor(glassStyle).copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = tint,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun MenuDivider(isDarkGlass: Boolean) {
    HorizontalDivider(
        thickness = 0.5.dp,
        color = glassTextColor(isDarkGlass).copy(alpha = 0.14f)
    )
}
