package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import com.example.ui.theme.IosBlue

@Composable
fun AppLibraryScreen(
    installedApps: List<AppItem>,
    categorizedApps: Map<AppCategory, List<AppItem>>,
    glassStyle: GlassStyle,
    isDarkGlass: Boolean,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    isListMode: Boolean,
    onSetListMode: (Boolean) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenCategory: (AppCategory) -> Unit,
    onLongClickApp: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterQuery by remember { mutableStateOf("") }
    val showList = isListMode || filterQuery.isNotBlank()
    val textColor = glassTextColorFor(glassStyle)
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(20.dp), elevation = 10.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.search_app_library_cd),
                tint = textColor.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                singleLine = true,
                textStyle = TextStyle(
                    color = textColor,
                    fontSize = 16.sp
                ),
                cursorBrush = SolidColor(IosBlue),
                decorationBox = { inner ->
                    if (filterQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.app_library_search_hint),
                            color = textColor.copy(alpha = 0.6f),
                            fontSize = 16.sp
                        )
                    }
                    inner()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("app_library_search_input")
            )
            if (filterQuery.isNotEmpty()) {
                IconButton(
                    onClick = { filterQuery = "" },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.clear_search_cd),
                        tint = glassTextColor(isDarkGlass).copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = { onSetListMode(!isListMode) },
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("app_library_mode_toggle")
                ) {
                    Icon(
                        imageVector = if (isListMode) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                        contentDescription = stringResource(
                            if (isListMode) R.string.show_category_folders_cd else R.string.show_alpha_list_cd
                        ),
                        tint = glassTextColor(isDarkGlass),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (showList) {
            val filtered = remember(installedApps, filterQuery, appCustomizations, useIosIcons, useIosNames, context) {
                val base = if (filterQuery.isBlank()) installedApps
                else installedApps.filter { app ->
                    val label = resolveDisplayLabel(context, app, useIosIcons, useIosNames, appCustomizations[app.componentKey])
                    label.contains(filterQuery, ignoreCase = true) ||
                        app.label.contains(filterQuery, ignoreCase = true) ||
                        app.packageName.contains(filterQuery, ignoreCase = true)
                }
                base.sortedBy {
                    resolveDisplayLabel(context, it, useIosIcons, useIosNames, appCustomizations[it.componentKey]).lowercase()
                }
            }
            val grouped = remember(filtered, appCustomizations, useIosIcons, useIosNames, context) {
                filtered.groupBy { app ->
                    val label = resolveDisplayLabel(context, app, useIosIcons, useIosNames, appCustomizations[app.componentKey])
                    val ch = label.firstOrNull()?.uppercaseChar() ?: '#'
                    if (ch.isLetter()) ch.toString() else "#"
                }.toSortedMap()
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("app_library_alpha_list"),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                grouped.forEach { (letter, apps) ->
                    item(key = "header_$letter") {
                        Text(
                            text = letter,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp)
                        )
                    }
                    items(apps, key = { it.componentKey }) { app ->
                        val cust = appCustomizations[app.componentKey]
                        AppLibraryListRow(
                            app = app,
                            glassStyle = glassStyle,
                            useIosIcons = useIosIcons,
                            useIosNames = useIosNames,
                            iconFinish = iconFinish,
                            globalIconShape = globalIconShape,
                            customization = cust,
                            customIconBitmap = customIconBitmaps[app.componentKey],
                            deviceStatus = deviceStatus,
                            onClick = { onLaunchApp(app.componentKey) },
                            onLongClick = { onLongClickApp(app) }
                        )
                    }
                }
            }
        } else {
            val entries = categorizedApps.entries.toList()
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("app_library_category_grid")
            ) {
                items(entries, key = { it.key.name }) { (category, apps) ->
                    AppLibraryCategoryCard(
                        category = category,
                        apps = apps,
                        glassStyle = glassStyle,
                        useIosIcons = useIosIcons,
                        iconFinish = iconFinish,
                        globalIconShape = globalIconShape,
                        appCustomizations = appCustomizations,
                        customIconBitmaps = customIconBitmaps,
                        deviceStatus = deviceStatus,
                        onLaunchApp = onLaunchApp,
                        onOpenCategory = { onOpenCategory(category) },
                        onLongClickApp = onLongClickApp
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLibraryCategoryCard(
    category: AppCategory,
    apps: List<AppItem>,
    glassStyle: GlassStyle,
    useIosIcons: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    onLaunchApp: (String) -> Unit,
    onOpenCategory: () -> Unit,
    onLongClickApp: (AppItem) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(28.dp), elevation = 12.dp)
                .clickable { onOpenCategory() }
                .padding(14.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    CategorySlot(
                        app = apps.getOrNull(0),
                        useIosIcons = useIosIcons,
                        iconFinish = iconFinish,
                        glassStyle = glassStyle,
                        globalIconShape = globalIconShape,
                        appCustomizations = appCustomizations,
                        customIconBitmaps = customIconBitmaps,
                        deviceStatus = deviceStatus,
                        onLaunchApp = onLaunchApp,
                        onLongClickApp = onLongClickApp,
                        modifier = Modifier.weight(1f)
                    )
                    CategorySlot(
                        app = apps.getOrNull(1),
                        useIosIcons = useIosIcons,
                        iconFinish = iconFinish,
                        glassStyle = glassStyle,
                        globalIconShape = globalIconShape,
                        appCustomizations = appCustomizations,
                        customIconBitmaps = customIconBitmaps,
                        deviceStatus = deviceStatus,
                        onLaunchApp = onLaunchApp,
                        onLongClickApp = onLongClickApp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    CategorySlot(
                        app = apps.getOrNull(2),
                        useIosIcons = useIosIcons,
                        iconFinish = iconFinish,
                        glassStyle = glassStyle,
                        globalIconShape = globalIconShape,
                        appCustomizations = appCustomizations,
                        customIconBitmaps = customIconBitmaps,
                        deviceStatus = deviceStatus,
                        onLaunchApp = onLaunchApp,
                        onLongClickApp = onLongClickApp,
                        modifier = Modifier.weight(1f)
                    )

                    val extraApps = apps.drop(3)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenCategory() }
                    ) {
                        if (extraApps.size == 1) {
                            CategorySlot(
                                app = extraApps.first(),
                                useIosIcons = useIosIcons,
                                iconFinish = iconFinish,
                                glassStyle = glassStyle,
                                globalIconShape = globalIconShape,
                                appCustomizations = appCustomizations,
                                customIconBitmaps = customIconBitmaps,
                                deviceStatus = deviceStatus,
                                onLaunchApp = onLaunchApp,
                                onLongClickApp = onLongClickApp,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (extraApps.isNotEmpty()) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.fillMaxSize().padding(2.dp)
                            ) {
                                for (r in 0 until 2) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f).fillMaxWidth()
                                    ) {
                                        for (c in 0 until 2) {
                                            val mini = extraApps.getOrNull(r * 2 + c)
                                            val miniCust = mini?.let { appCustomizations[it.componentKey] }
                                            val miniShape = shapeForIconOption(miniCust?.iconShape, globalIconShape)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(miniShape)
                                            ) {
                                                if (mini != null) {
                                                    AppSquircleGraphic(
                                                        app = mini,
                                                        useIosIcons = useIosIcons,
                                                        iconFinish = iconFinish,
                                                        glassStyle = glassStyle,
                                                        shape = miniShape,
                                                        customIconBitmap = customIconBitmaps[mini.componentKey],
                                                        customization = miniCust,
                                                        deviceStatus = deviceStatus
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(
                R.string.category_count_fmt,
                stringResource(category.displayNameRes),
                apps.size
            ),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategorySlot(
    app: AppItem?,
    useIosIcons: Boolean,
    iconFinish: IconFinish,
    glassStyle: GlassStyle,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    onLaunchApp: (String) -> Unit,
    onLongClickApp: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val cust = app?.let { appCustomizations[it.componentKey] }
    val shape = shapeForIconOption(cust?.iconShape, globalIconShape)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .then(
                if (app != null) {
                    Modifier.combinedClickable(
                        onClick = { onLaunchApp(app.componentKey) },
                        onLongClick = { onLongClickApp(app) }
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (app != null) {
            AppSquircleGraphic(
                app = app,
                useIosIcons = useIosIcons,
                iconFinish = iconFinish,
                glassStyle = glassStyle,
                shape = shape,
                customIconBitmap = customIconBitmaps[app.componentKey],
                customization = cust,
                deviceStatus = deviceStatus
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppLibraryListRow(
    app: AppItem,
    glassStyle: GlassStyle,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    customization: AppCustomization?,
    customIconBitmap: ImageBitmap?,
    deviceStatus: DeviceStatus,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val displayLabel = resolveDisplayLabel(app, useIosIcons, useIosNames, customization)
    val textColor = glassTextColorFor(glassStyle)
    val shape = shapeForIconOption(customization?.iconShape, globalIconShape)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(18.dp), elevation = 6.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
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
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayLabel,
                color = textColor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(app.category.displayNameRes),
                color = textColor.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
