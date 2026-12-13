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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosOrange

@Composable
fun SpotlightSearchOverlay(
    query: String,
    mathResult: String?,
    installedApps: List<AppItem>,
    glassStyle: GlassStyle,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    globalIconShape: IconShapeOption,
    appCustomizations: Map<String, AppCustomization>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenWebSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val textColor = glassTextColorFor(glassStyle)
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    val matchingApps = remember(query, installedApps, useIosIcons, useIosNames, appCustomizations, context) {
        if (query.isBlank()) installedApps.take(8)
        else installedApps.filter { app ->
            val cust = appCustomizations[app.componentKey]
            val customOrDisplay = resolveDisplayLabel(context, app, useIosIcons, useIosNames, cust)
            val iosName = resolveDisplayLabel(context, app, useIosIcons, useIosNames = true, customization = cust)
            customOrDisplay.contains(query, ignoreCase = true) ||
                app.label.contains(query, ignoreCase = true) ||
                iosName.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlass(
                            glassStyle = glassStyle,
                            shape = RoundedCornerShape(20.dp),
                            elevation = 12.dp,
                            intensify = true
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.search_placeholder),
                        tint = textColor.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = textColor,
                            fontSize = 17.sp
                        ),
                        cursorBrush = SolidColor(IosBlue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                val first = matchingApps.firstOrNull()
                                if (first != null && query.isNotBlank()) {
                                    onLaunchApp(first.componentKey)
                                } else if (query.isNotBlank()) {
                                    onOpenWebSearch(query)
                                }
                            }
                        ),
                        decorationBox = { inner ->
                            if (query.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.spotlight_hint),
                                    color = textColor.copy(alpha = 0.58f),
                                    fontSize = 16.sp
                                )
                            }
                            inner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .testTag("spotlight_search_input")
                    )
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.16f))
                                .clickable { onQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.clear_button),
                                tint = textColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.cancel_button),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("spotlight_cancel_button")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (mathResult != null) {
                    item(key = "math_result") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(22.dp), elevation = 12.dp)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IosOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = stringResource(R.string.spotlight_calc_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "$query =",
                                    color = textColor.copy(alpha = 0.65f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = mathResult,
                                    color = textColor,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (query.isBlank()) {
                    item(key = "suggestions_card") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(24.dp), elevation = 12.dp)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.spotlight_suggested_apps),
                                color = textColor.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            val row1 = matchingApps.take(4)
                            val row2 = matchingApps.drop(4).take(4)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                row1.forEach { app ->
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
                                        onLongClick = {},
                                        iconSize = 54.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (row2.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    row2.forEach { app ->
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
                                            onLongClick = {},
                                            iconSize = 54.dp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat((4 - row2.size).coerceAtLeast(0)) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(matchingApps, key = { it.componentKey }) { app ->
                        val cust = appCustomizations[app.componentKey]
                        val displayLabel = resolveDisplayLabel(app, useIosIcons, useIosNames, cust)
                        val shape = shapeForIconOption(cust?.iconShape, globalIconShape)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(20.dp), elevation = 8.dp)
                                .clickable { onLaunchApp(app.componentKey) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("spotlight_result_${app.packageName}"),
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
                                    customIconBitmap = customIconBitmaps[app.componentKey],
                                    customization = cust,
                                    deviceStatus = deviceStatus
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayLabel,
                                    color = textColor,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(app.category.displayNameRes),
                                    color = textColor.copy(alpha = 0.65f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = stringResource(R.string.open_button),
                                color = IosBlue,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    item(key = "web_search") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(20.dp), elevation = 8.dp)
                                .clickable { onOpenWebSearch(query) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("spotlight_web_search"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(IosBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = stringResource(R.string.spotlight_search_web_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.spotlight_search_web_fmt, query),
                                color = textColor,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
