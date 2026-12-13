package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassDarkSurface
import com.example.ui.theme.GlassLightSurface

val IosSquircleShape: Shape = RoundedCornerShape(24)

@Composable
fun glassBackgroundColor(isDarkGlass: Boolean, alphaOverride: Float? = null): Color {
    val base = if (isDarkGlass) GlassDarkSurface else GlassLightSurface
    return if (alphaOverride != null) base.copy(alpha = alphaOverride) else base
}

@Composable
fun glassBorderColor(isDarkGlass: Boolean): Color {
    return if (isDarkGlass) GlassBorderDark else GlassBorderLight
}

@Composable
fun glassTextColor(isDarkGlass: Boolean): Color {
    return if (isDarkGlass) Color.White else Color(0xFF1C1C1E)
}

fun glassTextColorFor(style: GlassStyle): Color {
    return if (style == GlassStyle.LIQUID_LIGHT) Color(0xFF1C1C1E) else Color.White
}

/**
 * Multi-layer Liquid Glass optical surface with:
 * - Translucent vertical refraction gradient
 * - Curved upper specular catchlight sheen
 * - Directional luminous rim border (top-left bright catchlight -> soft mid -> subtle bottom-right reflection)
 * - Soft ambient elevation shadow
 */
fun Modifier.liquidGlass(
    glassStyle: GlassStyle,
    shape: Shape,
    elevation: Dp = 10.dp,
    borderWidth: Dp = 1.dp,
    intensify: Boolean = false
): Modifier {
    val bodyBrush = when (glassStyle) {
        GlassStyle.LIQUID_CLEAR -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (intensify) 0.34f else 0.25f),
                Color.White.copy(alpha = if (intensify) 0.16f else 0.11f),
                Color(0xFF0E1424).copy(alpha = if (intensify) 0.34f else 0.24f)
            )
        )
        GlassStyle.LIQUID_DARK -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF282832).copy(alpha = if (intensify) 0.86f else 0.72f),
                Color(0xFF18181E).copy(alpha = if (intensify) 0.90f else 0.78f),
                Color(0xFF0E0E13).copy(alpha = if (intensify) 0.94f else 0.84f)
            )
        )
        GlassStyle.LIQUID_LIGHT -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (intensify) 0.92f else 0.80f),
                Color(0xFFF2F2F7).copy(alpha = if (intensify) 0.86f else 0.70f),
                Color(0xFFE5E5EE).copy(alpha = if (intensify) 0.84f else 0.66f)
            )
        )
    }

    val rimBrush = when (glassStyle) {
        GlassStyle.LIQUID_CLEAR -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.78f),
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.52f)
            )
        )
        GlassStyle.LIQUID_DARK -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.48f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.26f)
            )
        )
        GlassStyle.LIQUID_LIGHT -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.80f)
            )
        )
    }

    val sheenTopAlpha = when (glassStyle) {
        GlassStyle.LIQUID_CLEAR -> 0.26f
        GlassStyle.LIQUID_DARK -> 0.14f
        GlassStyle.LIQUID_LIGHT -> 0.42f
    }

    return this
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .background(bodyBrush)
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = sheenTopAlpha),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.42f
                )
            )
        }
        .border(width = borderWidth, brush = rimBrush, shape = shape)
}

@Composable
fun Modifier.iosBounceScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosBounceScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun Modifier.iosJiggle(enabled: Boolean, seed: Int = 0): Modifier {
    if (!enabled) return this
    val transition = rememberInfiniteTransition(label = "jiggle")
    val phaseOffset = (seed % 3) * 0.6f
    val angle by transition.animateFloat(
        initialValue = -1.6f + phaseOffset * 0.2f,
        targetValue = 1.6f - phaseOffset * 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 140 + (seed % 4) * 15, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggleAngle"
    )
    return this.graphicsLayer {
        rotationZ = angle
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppItem,
    showLabel: Boolean,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    useIosIcons: Boolean = true,
    useIosNames: Boolean = false,
    iconFinish: IconFinish = IconFinish.VIVID_IOS,
    glassStyle: GlassStyle = GlassStyle.LIQUID_CLEAR,
    globalIconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    customization: AppCustomization? = null,
    customIconBitmap: ImageBitmap? = null,
    deviceStatus: DeviceStatus = DeviceStatus(),
    iconSize: Dp = 60.dp,
    seed: Int = 0,
    modifier: Modifier = Modifier
) {
    val displayLabel = resolveDisplayLabel(app, useIosIcons, useIosNames, customization)
    val interactionSource = remember { MutableInteractionSource() }
    val iconShape = shapeForIconOption(customization?.iconShape, globalIconShape)

    Column(
        modifier = modifier
            .iosJiggle(isEditMode, seed)
            .iosBounceScale(interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(iconSize),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(elevation = 8.dp, shape = iconShape, clip = false)
                    .clip(iconShape)
            ) {
                AppSquircleGraphic(
                    app = app,
                    useIosIcons = useIosIcons,
                    iconFinish = iconFinish,
                    glassStyle = glassStyle,
                    shape = iconShape,
                    customIconBitmap = customIconBitmap,
                    customization = customization,
                    deviceStatus = deviceStatus
                )
            }

            if (isEditMode && onRemoveClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E5EA).copy(alpha = 0.96f))
                        .border(0.5.dp, Color.White, CircleShape)
                        .clickable { onRemoveClick() }
                        .testTag("remove_badge_${app.packageName}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.remove_item_cd, displayLabel),
                        tint = Color(0xFF1C1C1E),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = displayLabel,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.72f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 5f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherSettingsTile(
    showLabel: Boolean,
    isEditMode: Boolean,
    glassStyle: GlassStyle = GlassStyle.LIQUID_CLEAR,
    globalIconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    iconSize: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val iconShape = shapeForIconOption(null, globalIconShape)
    Column(
        modifier = modifier
            .iosJiggle(isEditMode, 7)
            .iosBounceScale(interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("launcher_settings_tile"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .liquidGlass(
                    glassStyle = glassStyle,
                    shape = iconShape,
                    elevation = 8.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.os_settings_label),
                tint = glassTextColorFor(glassStyle),
                modifier = Modifier.size(32.dp)
            )
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = stringResource(R.string.os_settings_label),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.72f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 5f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderIconTile(
    title: String,
    apps: List<AppItem>,
    glassStyle: GlassStyle,
    showLabel: Boolean,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    useIosIcons: Boolean = true,
    iconFinish: IconFinish = IconFinish.VIVID_IOS,
    globalIconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    appCustomizations: Map<String, AppCustomization> = emptyMap(),
    customIconBitmaps: Map<String, ImageBitmap> = emptyMap(),
    deviceStatus: DeviceStatus = DeviceStatus(),
    iconSize: Dp = 60.dp,
    seed: Int = 2,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerShape = shapeForIconOption(null, globalIconShape)
    Column(
        modifier = modifier
            .iosJiggle(isEditMode, seed)
            .iosBounceScale(interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("folder_tile_$title"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(iconSize)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlass(
                        glassStyle = glassStyle,
                        shape = containerShape,
                        elevation = 8.dp
                    )
                    .padding(7.dp)
            ) {
                val preview = apps.take(4)
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    for (row in 0 until 2) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            for (col in 0 until 2) {
                                val item = preview.getOrNull(row * 2 + col)
                                val itemCust = item?.let { appCustomizations[it.componentKey] }
                                val itemShape = shapeForIconOption(itemCust?.iconShape, globalIconShape)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(itemShape)
                                ) {
                                    if (item != null) {
                                        AppSquircleGraphic(
                                            app = item,
                                            useIosIcons = useIosIcons,
                                            iconFinish = iconFinish,
                                            glassStyle = glassStyle,
                                            shape = itemShape,
                                            customIconBitmap = customIconBitmaps[item.componentKey],
                                            customization = itemCust,
                                            deviceStatus = deviceStatus
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isEditMode && onRemoveClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E5EA).copy(alpha = 0.96f))
                        .border(0.5.dp, Color.White, CircleShape)
                        .clickable { onRemoveClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.remove_folder_cd),
                        tint = Color(0xFF1C1C1E),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.72f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 5f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
