package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.LauncherWallpapers
import com.example.model.QuickNote
import com.example.model.WidgetType
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosPink
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosTeal
import com.example.ui.theme.IosYellow
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeWidgetCard(
    widgetType: WidgetType,
    deviceStatus: DeviceStatus,
    quickNotes: List<QuickNote>,
    focusModeEnabled: Boolean,
    glassStyle: GlassStyle,
    isEditMode: Boolean,
    isMediaPlaying: Boolean = false,
    onLongClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onMediaPlayPause: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onMediaPrevious: () -> Unit = {},
    onToggleNote: (String) -> Unit,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val widgetHeight = 158.dp
    val interactionSource = remember { MutableInteractionSource() }
    var photoIndex by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(widgetHeight)
            .iosJiggle(isEditMode, seed = widgetType.ordinal)
            .iosBounceScale(interactionSource)
            .testTag("widget_${widgetType.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlass(
                    glassStyle = glassStyle,
                    shape = RoundedCornerShape(26.dp),
                    elevation = 12.dp
                )
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        when (widgetType) {
                            WidgetType.WEATHER_TIME -> onToggleFocusMode()
                            WidgetType.BATTERY, WidgetType.STORAGE -> onOpenControlCenter()
                            WidgetType.PHOTOS_FRAME -> {
                                photoIndex = (photoIndex + 1) % LauncherWallpapers.presets.size
                            }
                            else -> Unit
                        }
                    },
                    onLongClick = onLongClick
                )
        ) {
            when (widgetType) {
                WidgetType.WEATHER_TIME -> WeatherTimeWidgetContent(
                    deviceStatus = deviceStatus,
                    focusModeEnabled = focusModeEnabled
                )
                WidgetType.MEDIA_CONTROLS -> MediaWidgetContent(
                    glassStyle = glassStyle,
                    isMediaPlaying = isMediaPlaying,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onPrevious = onMediaPrevious
                )
                WidgetType.CALENDAR -> CalendarWidgetContent(
                    deviceStatus = deviceStatus,
                    glassStyle = glassStyle
                )
                WidgetType.BATTERY -> BatteryWidgetContent(
                    deviceStatus = deviceStatus,
                    glassStyle = glassStyle
                )
                WidgetType.STORAGE -> StorageWidgetContent(
                    deviceStatus = deviceStatus,
                    glassStyle = glassStyle
                )
                WidgetType.PHOTOS_FRAME -> PhotosFrameWidgetContent(photoIndex = photoIndex)
                WidgetType.NOTES -> NotesWidgetContent(
                    notes = quickNotes,
                    glassStyle = glassStyle,
                    onToggleNote = onToggleNote,
                    onAddNote = onAddNote,
                    onDeleteNote = onDeleteNote
                )
            }
        }

        if (isEditMode) {
            val widgetTitle = stringResource(widgetType.displayNameRes)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-4).dp, y = (-4).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E5EA).copy(alpha = 0.96f))
                    .border(0.5.dp, Color.White, CircleShape)
                    .clickable { onRemoveClick() }
                    .testTag("remove_widget_${widgetType.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.remove_widget_cd, widgetTitle),
                    tint = Color(0xFF1C1C1E),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun WeatherTimeWidgetContent(
    deviceStatus: DeviceStatus,
    focusModeEnabled: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0x991A3E78), Color(0x733262A8), Color(0x99121F3B))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = deviceStatus.timeFormatted,
                        color = Color.White,
                        style = MaterialTheme.typography.displayLarge
                    )
                    Text(
                        text = deviceStatus.dateFormatted,
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (focusModeEnabled) IosIndigo.copy(alpha = 0.85f)
                            else Color.White.copy(alpha = 0.20f)
                        )
                        .border(0.6.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = stringResource(R.string.focus_label),
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(if (focusModeEnabled) R.string.focus_on_pill else R.string.tap_focus_pill),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (deviceStatus.wifiConnected) R.string.wifi_connected_label else R.string.offline_label
                    ),
                    color = IosTeal,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                val batteryText = stringResource(R.string.battery_status_fmt, deviceStatus.batteryPercent) +
                    if (deviceStatus.isCharging) stringResource(R.string.battery_charging_suffix) else ""
                Text(
                    text = batteryText,
                    color = if (deviceStatus.isCharging) IosGreen else Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun MediaWidgetContent(
    glassStyle: GlassStyle,
    isMediaPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val textColor = glassTextColorFor(glassStyle)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(IosPink.copy(alpha = 0.28f), IosIndigo.copy(alpha = 0.24f))
                )
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(listOf(IosPink, IosRed))
                    )
                    .border(0.75.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = stringResource(R.string.widget_media_name),
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(if (isMediaPlaying) R.string.widget_media_name else R.string.media_controls_title),
                    color = textColor,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.media_controls_hint),
                    color = textColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.12f))
                    .clickable { onPrevious() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.previous_cd),
                    tint = textColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f))
                    .clickable { onPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.play_pause_cd),
                    tint = Color(0xFF1C1C1E),
                    modifier = Modifier.size(26.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.12f))
                    .clickable { onNext() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.next_cd),
                    tint = textColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PhotosFrameWidgetContent(photoIndex: Int) {
    val preset = LauncherWallpapers.presets[photoIndex % LauncherWallpapers.presets.size]
    val title = stringResource(preset.titleRes)
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = preset.drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = stringResource(R.string.memories_tag),
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalendarWidgetContent(
    deviceStatus: DeviceStatus,
    glassStyle: GlassStyle
) {
    val textColor = glassTextColorFor(glassStyle)
    val subColor = textColor.copy(alpha = 0.58f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = deviceStatus.monthShortName,
                color = IosRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deviceStatus.dayOfWeekShort} ${deviceStatus.dayNumber}",
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        val daysHeader = deviceStatus.weekdayInitials
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                daysHeader.forEach { d ->
                    Text(
                        text = d,
                        color = subColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            val totalCells = deviceStatus.firstDayOfWeekOffset + deviceStatus.daysInMonth
            val rows = ((totalCells + 6) / 7).coerceAtMost(6)
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0 until 7) {
                        val cell = r * 7 + c
                        val day = cell - deviceStatus.firstDayOfWeekOffset + 1
                        if (day in 1..deviceStatus.daysInMonth) {
                            val isToday = day == deviceStatus.currentDayOfMonth
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(15.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(if (isToday) IosRed else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format(Locale.getDefault(), "%d", day),
                                        color = if (isToday) Color.White else textColor,
                                        fontSize = 9.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryWidgetContent(
    deviceStatus: DeviceStatus,
    glassStyle: GlassStyle
) {
    val textColor = glassTextColorFor(glassStyle)
    val ringColors = when {
        deviceStatus.isCharging -> listOf(IosGreen, IosTeal)
        deviceStatus.batteryPercent <= 20 -> listOf(IosRed, IosOrange)
        deviceStatus.batteryPercent <= 40 -> listOf(IosYellow, IosOrange)
        else -> listOf(IosGreen, Color(0xFF4ADE80))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            val sweep = (deviceStatus.batteryPercent / 100f) * 360f
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = textColor.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    brush = Brush.sweepGradient(ringColors),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke
                )
            }
            Icon(
                imageVector = if (deviceStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Smartphone,
                contentDescription = stringResource(R.string.widget_battery_name),
                tint = if (deviceStatus.isCharging) IosGreen else textColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Column {
            Text(
                text = "${deviceStatus.batteryPercent}%",
                color = textColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(if (deviceStatus.isCharging) R.string.charging_label else R.string.device_power_label),
                color = textColor.copy(alpha = 0.68f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun StorageWidgetContent(
    deviceStatus: DeviceStatus,
    glassStyle: GlassStyle
) {
    val textColor = glassTextColorFor(glassStyle)
    val ratio = if (deviceStatus.storageTotalGb > 0f) {
        (deviceStatus.storageUsedGb / deviceStatus.storageTotalGb).coerceIn(0f, 1f)
    } else 0.4f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = textColor.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(IosBlue, IosTeal)),
                    startAngle = -90f,
                    sweepAngle = ratio * 360f,
                    useCenter = false,
                    style = stroke
                )
            }
            Icon(
                imageVector = Icons.Rounded.Storage,
                contentDescription = stringResource(R.string.widget_storage_name),
                tint = IosTeal,
                modifier = Modifier.size(22.dp)
            )
        }

        Column {
            Text(
                text = stringResource(R.string.storage_free_fmt, deviceStatus.storageFreeGb),
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(
                    R.string.storage_used_total_fmt,
                    deviceStatus.storageUsedGb,
                    deviceStatus.storageTotalGb
                ),
                color = textColor.copy(alpha = 0.68f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun NotesWidgetContent(
    notes: List<QuickNote>,
    glassStyle: GlassStyle,
    onToggleNote: (String) -> Unit,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val textColor = glassTextColorFor(glassStyle)
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(IosOrange.copy(alpha = 0.92f), IosYellow.copy(alpha = 0.92f)))
                )
                .padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.notes_widget_title),
                color = Color(0xFF1C1C1E),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.notes_pending_fmt, notes.count { !it.isDone }),
                color = Color(0xFF1C1C1E).copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                notes.take(3).forEach { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleNote(note.id) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (note.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.toggle_note_cd),
                            tint = if (note.isDone) IosOrange else textColor.copy(alpha = 0.55f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = note.text,
                            color = if (note.isDone) textColor.copy(alpha = 0.45f) else textColor,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (note.isDone) TextDecoration.LineThrough else null
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.delete_note_cd),
                            tint = textColor.copy(alpha = 0.4f),
                            modifier = Modifier
                                .size(15.dp)
                                .clickable { onDeleteNote(note.id) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(textColor.copy(alpha = 0.10f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    textStyle = TextStyle(color = textColor, fontSize = 12.sp),
                    cursorBrush = SolidColor(IosOrange),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (draft.isNotBlank()) {
                                onAddNote(draft)
                                draft = ""
                            }
                        }
                    ),
                    decorationBox = { inner ->
                        if (draft.isEmpty()) {
                            Text(
                                text = stringResource(R.string.notes_placeholder),
                                color = textColor.copy(alpha = 0.52f),
                                fontSize = 12.sp
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.save_reminder_cd),
                    tint = IosOrange,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {
                            if (draft.isNotBlank()) {
                                onAddNote(draft)
                                draft = ""
                            }
                        }
                )
            }
        }
    }
}
