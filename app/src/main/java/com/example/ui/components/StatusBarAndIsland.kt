package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.ui.theme.DynamicIslandBlack
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosPink
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosYellow
import java.util.Locale

@Composable
fun TopStatusBarAndDynamicIsland(
    deviceStatus: DeviceStatus,
    focusModeEnabled: Boolean,
    glassStyle: GlassStyle,
    isEditMode: Boolean,
    isDynamicIslandExpanded: Boolean,
    quickTimerRemainingSec: Int?,
    isMediaPlaying: Boolean,
    onToggleDynamicIsland: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onDoneEditing: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onToggleTorch: () -> Unit,
    onStartTimer: (Int) -> Unit,
    onStopTimer: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isEditMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .liquidGlass(glassStyle = glassStyle, shape = CircleShape, elevation = 8.dp)
                        .clickable { onOpenWidgetGallery() }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("edit_mode_add_widget_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_widget_button),
                        tint = glassTextColorFor(glassStyle),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.add_widget_short),
                        color = glassTextColorFor(glassStyle),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .liquidGlass(glassStyle = glassStyle, shape = CircleShape, elevation = 8.dp)
                        .clickable { onDoneEditing() }
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                        .testTag("edit_mode_done_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.done_button),
                        color = glassTextColorFor(glassStyle),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deviceStatus.timeFormatted,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenControlCenter() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("status_bar_control_center_trigger"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (deviceStatus.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            contentDescription = stringResource(R.string.open_control_center_cd),
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${deviceStatus.batteryPercent}%",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = if (deviceStatus.isCharging) {
                                    Icons.Rounded.BatteryChargingFull
                                } else {
                                    Icons.Rounded.BatteryFull
                                },
                                contentDescription = stringResource(R.string.battery_percent_cd, deviceStatus.batteryPercent),
                                tint = if (deviceStatus.isCharging) IosGreen else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                val islandShape = RoundedCornerShape(if (isDynamicIslandExpanded) 30.dp else 22.dp)
                val islandRim = when {
                    quickTimerRemainingSec != null -> Brush.linearGradient(
                        listOf(IosOrange.copy(alpha = 0.85f), Color.White.copy(alpha = 0.2f), IosOrange.copy(alpha = 0.65f))
                    )
                    focusModeEnabled -> Brush.linearGradient(
                        listOf(IosIndigo.copy(alpha = 0.85f), Color.White.copy(alpha = 0.25f), IosIndigo.copy(alpha = 0.65f))
                    )
                    else -> Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.22f))
                    )
                }

                Column(
                    modifier = Modifier
                        .shadow(12.dp, islandShape, clip = false)
                        .clip(islandShape)
                        .background(DynamicIslandBlack.copy(alpha = 0.94f))
                        .border(0.9.dp, islandRim, islandShape)
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        .clickable { onToggleDynamicIsland() }
                        .padding(
                            horizontal = if (isDynamicIslandExpanded) 16.dp else 12.dp,
                            vertical = if (isDynamicIslandExpanded) 14.dp else 6.dp
                        )
                        .testTag("dynamic_island_pill"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isDynamicIslandExpanded) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (quickTimerRemainingSec != null) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = stringResource(R.string.active_timer_cd),
                                    tint = IosOrange,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = formatSeconds(quickTimerRemainingSec),
                                    color = IosOrange,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else if (focusModeEnabled) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = stringResource(R.string.focus_active_cd),
                                    tint = IosIndigo,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(R.string.focus_label),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            } else if (deviceStatus.isCharging) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = stringResource(R.string.charging_label),
                                    tint = IosGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${deviceStatus.batteryPercent}%",
                                    color = IosGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1F2937))
                                )
                                Spacer(modifier = Modifier.width(36.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(IosGreen.copy(alpha = 0.85f))
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.94f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(
                                            if (quickTimerRemainingSec != null) R.string.quick_timer_title
                                            else R.string.dynamic_island_title
                                        ),
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.date_battery_fmt,
                                            deviceStatus.dateFormatted,
                                            deviceStatus.batteryPercent
                                        ),
                                        color = Color.White.copy(alpha = 0.68f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (quickTimerRemainingSec != null) {
                                        Text(
                                            text = formatSeconds(quickTimerRemainingSec),
                                            color = IosOrange,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(IosRed.copy(alpha = 0.25f))
                                                .clickable { onStopTimer() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Stop,
                                                contentDescription = stringResource(R.string.stop_timer_cd),
                                                tint = IosRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .clickable { onLockScreen() }
                                            .testTag("dynamic_island_lock_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = stringResource(R.string.lock_screen_title),
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Quick Media Strip inside Dynamic Island
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Brush.linearGradient(listOf(IosPink, IosRed))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.media_playback_title),
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipPrevious,
                                        contentDescription = stringResource(R.string.previous_cd),
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable { onMediaPrevious() }
                                    )
                                    Icon(
                                        imageVector = if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.play_pause_cd),
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable { onMediaPlayPause() }
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = stringResource(R.string.next_cd),
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable { onMediaNext() }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IslandActionChip(
                                    icon = Icons.Rounded.Timer,
                                    label = stringResource(R.string.timer_1m_label),
                                    active = quickTimerRemainingSec != null,
                                    activeColor = IosOrange,
                                    onClick = { onStartTimer(60) },
                                    modifier = Modifier.weight(1f)
                                )
                                IslandActionChip(
                                    icon = Icons.Rounded.NightsStay,
                                    label = stringResource(R.string.focus_label),
                                    active = focusModeEnabled,
                                    activeColor = IosIndigo,
                                    onClick = onToggleFocusMode,
                                    modifier = Modifier.weight(1f)
                                )
                                IslandActionChip(
                                    icon = if (deviceStatus.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                    label = stringResource(R.string.torch_label),
                                    active = deviceStatus.isTorchOn,
                                    activeColor = IosYellow,
                                    onClick = onToggleTorch,
                                    modifier = Modifier.weight(1f)
                                )
                                IslandActionChip(
                                    icon = Icons.Rounded.Settings,
                                    label = stringResource(R.string.setup_label),
                                    active = false,
                                    activeColor = IosBlue,
                                    onClick = onOpenSettings,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslandActionChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) activeColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else Color.White,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            color = if (active) activeColor else Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatSeconds(totalSec: Int): String {
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.getDefault(), "%d:%02d", min, sec)
}
