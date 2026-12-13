package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosPink
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosYellow

@Composable
fun ControlCenterOverlay(
    deviceStatus: DeviceStatus,
    focusModeEnabled: Boolean,
    glassStyle: GlassStyle,
    isVipUnlocked: Boolean,
    windowBrightness: Float?,
    isMediaPlaying: Boolean,
    onToggleFocusMode: () -> Unit,
    onCycleGlassStyle: () -> Unit,
    onToggleTorch: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onLockScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    val brightnessValue = windowBrightness ?: 0.75f
    val volumeFraction = if (deviceStatus.maxMediaVolume > 0) {
        deviceStatus.mediaVolume.toFloat() / deviceStatus.maxMediaVolume.toFloat()
    } else 0.5f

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
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("control_center_overlay"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.control_center_title),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    val batteryText = stringResource(R.string.battery_status_fmt, deviceStatus.batteryPercent) +
                        if (deviceStatus.isCharging) stringResource(R.string.battery_charging_suffix) else ""
                    Text(
                        text = batteryText,
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onLockScreen,
                        modifier = Modifier
                            .size(48.dp)
                            .liquidGlass(glassStyle = glassStyle, shape = CircleShape, elevation = 8.dp)
                            .testTag("control_center_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = stringResource(R.string.lock_screen_title),
                            tint = textColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .liquidGlass(glassStyle = glassStyle, shape = CircleShape, elevation = 8.dp)
                            .testTag("control_center_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_control_center_cd),
                            tint = textColor
                        )
                    }
                }
            }

            // Row 1: Connectivity 2x2 + Now Playing 2x2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Connectivity 2x2 Liquid Glass Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(28.dp), elevation = 14.dp)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ControlCircleButton(
                            icon = if (deviceStatus.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            label = stringResource(R.string.wifi_label),
                            active = deviceStatus.wifiConnected,
                            activeColor = IosBlue,
                            textColor = textColor,
                            onClick = onOpenWifiSettings
                        )
                        ControlCircleButton(
                            icon = Icons.Rounded.Bluetooth,
                            label = stringResource(R.string.bluetooth_label),
                            active = true,
                            activeColor = IosBlue,
                            textColor = textColor,
                            onClick = onOpenBluetoothSettings
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ControlCircleButton(
                            icon = Icons.Rounded.Settings,
                            label = stringResource(R.string.system_label),
                            active = false,
                            activeColor = IosGreen,
                            textColor = textColor,
                            onClick = onOpenSystemSettings
                        )
                        ControlCircleButton(
                            icon = Icons.Rounded.Home,
                            label = stringResource(R.string.launcher_label),
                            active = deviceStatus.isDefaultLauncher,
                            activeColor = IosGreen,
                            textColor = textColor,
                            onClick = onOpenLauncherSettings
                        )
                    }
                }

                // Now Playing Media Liquid Glass Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(28.dp), elevation = 14.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(IosPink, IosRed))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = stringResource(R.string.ios_icon_music),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(
                                if (isMediaPlaying) R.string.media_playing_status else R.string.media_paused_status
                            ),
                            color = textColor.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = stringResource(R.string.media_playback_title),
                        color = textColor,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.previous_cd),
                            tint = textColor,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onMediaPrevious() }
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.16f))
                                .clickable { onMediaPlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.play_pause_cd),
                                tint = textColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.next_cd),
                            tint = textColor,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onMediaNext() }
                        )
                    }
                }
            }

            // Row 2: Brightness & Volume Pill Sliders + Quick Tiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IosVerticalSlider(
                        fraction = brightnessValue,
                        icon = Icons.Rounded.Brightness6,
                        contentDescription = stringResource(R.string.display_brightness_cd),
                        glassStyle = glassStyle,
                        onFractionChange = onBrightnessChange,
                        onLongAction = onOpenDisplaySettings,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("control_center_brightness_slider")
                    )

                    IosVerticalSlider(
                        fraction = volumeFraction,
                        icon = Icons.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.media_volume_cd),
                        glassStyle = glassStyle,
                        onFractionChange = { frac ->
                            val newVol = (frac * deviceStatus.maxMediaVolume).toInt()
                            onVolumeChange(newVol)
                        },
                        onLongAction = onOpenSoundSettings,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("control_center_volume_slider")
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ControlTileButton(
                            icon = if (deviceStatus.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            label = stringResource(R.string.torch_label),
                            active = deviceStatus.isTorchOn,
                            activeColor = IosYellow,
                            glassStyle = glassStyle,
                            showVipBadge = false,
                            onClick = onToggleTorch,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("control_center_torch_button")
                        )

                        ControlTileButton(
                            icon = Icons.Rounded.DarkMode,
                            label = stringResource(glassStyle.shortNameRes),
                            active = glassStyle != GlassStyle.LIQUID_LIGHT,
                            activeColor = IosOrange,
                            glassStyle = glassStyle,
                            showVipBadge = !isVipUnlocked,
                            onClick = onCycleGlassStyle,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("control_center_theme_button")
                        )
                    }

                    // Focus Mode Pill
                    val focusInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .iosBounceScale(focusInteraction)
                            .then(
                                if (focusModeEnabled) {
                                    Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Color.White.copy(alpha = 0.94f))
                                } else {
                                    Modifier.liquidGlass(glassStyle, RoundedCornerShape(24.dp), elevation = 12.dp)
                                }
                            )
                            .clickable(
                                interactionSource = focusInteraction,
                                indication = null
                            ) { onToggleFocusMode() }
                            .padding(horizontal = 14.dp)
                            .testTag("control_center_focus_toggle"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (focusModeEnabled) IosIndigo else textColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = stringResource(R.string.focus_mode_cd),
                                tint = if (focusModeEnabled) Color.White else textColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.focus_label),
                                color = if (focusModeEnabled) Color(0xFF1C1C1E) else textColor,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(
                                    if (focusModeEnabled) R.string.focus_active_state else R.string.focus_off_state
                                ),
                                color = if (focusModeEnabled) Color(0xFF636366) else textColor.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // Row 3: Wallpapers & Layout Liquid Glass Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(24.dp), elevation = 12.dp)
                    .clickable { onOpenLauncherSettings() }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = stringResource(R.string.wallpapers_launcher_settings_cd),
                        tint = IosBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.liquid_glass_wallpapers),
                        color = textColor,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = stringResource(glassStyle.displayNameRes),
                    color = textColor.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun ControlCircleButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.iosBounceScale(interactionSource)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else textColor.copy(alpha = 0.16f))
                .clickable(interactionSource = interactionSource, indication = null) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else textColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            color = textColor.copy(alpha = 0.85f),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ControlTileButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    glassStyle: GlassStyle,
    showVipBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val textColor = glassTextColorFor(glassStyle)

    Box(
        modifier = modifier
            .iosBounceScale(interactionSource)
            .then(
                if (active) {
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.94f))
                } else {
                    Modifier.liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(24.dp), elevation = 12.dp)
                }
            )
            .clickable(interactionSource = interactionSource, indication = null) { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeColor else textColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = if (active) Color(0xFF1C1C1E) else textColor.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        if (showVipBadge) {
            VipCrownBadge(
                compact = true,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            )
        }
    }
}

@Composable
private fun IosVerticalSlider(
    fraction: Float,
    icon: ImageVector,
    contentDescription: String,
    glassStyle: GlassStyle,
    onFractionChange: (Float) -> Unit,
    onLongAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableFloatStateOf(1f) }
    val clamped = fraction.coerceIn(0.05f, 1f)

    Box(
        modifier = modifier
            .liquidGlass(glassStyle = glassStyle, shape = RoundedCornerShape(28.dp), elevation = 12.dp)
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / heightPx
                    onFractionChange((clamped + delta).coerceIn(0.05f, 1f))
                }
            }
            .clickable { onLongAction() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.96f), Color.White.copy(alpha = 0.84f))
                    )
                )
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = "${(clamped * 100).toInt()}%",
                color = if (clamped > 0.36f) Color(0xFF3A3A3C) else Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (clamped > 0.22f) Color(0xFF3A3A3C) else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
