package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GlassStyle
import com.example.model.LockNotificationCategory
import com.example.model.LockNotificationItem
import com.example.model.LockNotificationMode
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosPink
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosTeal
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun LockScreenNotificationsSection(
    notifications: List<LockNotificationItem>,
    mode: LockNotificationMode,
    isExpanded: Boolean,
    isMediaPlaying: Boolean,
    glassStyle: GlassStyle,
    onToggleExpanded: () -> Unit,
    onTapNotification: (LockNotificationItem) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenReminderComposer: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = glassTextColorFor(glassStyle)

    Column(
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isMediaPlaying) {
            LockScreenNowPlayingLiveCard(
                glassStyle = glassStyle,
                isMediaPlaying = isMediaPlaying,
                onPlayPause = onMediaPlayPause,
                onNext = onMediaNext,
                onPrevious = onMediaPrevious
            )
        }

        if (notifications.isEmpty()) {
            Row(
                modifier = Modifier
                    .liquidGlass(glassStyle = glassStyle, shape = CircleShape, elevation = 10.dp)
                    .clickable { onOpenReminderComposer() }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("lock_screen_add_reminder_empty"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = textColor.copy(alpha = 0.78f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.no_notifications_empty),
                    color = textColor.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            return@Column
        }

        val showExpandedList = isExpanded || mode == LockNotificationMode.LIST

        AnimatedContent(
            targetState = when {
                showExpandedList -> "list"
                mode == LockNotificationMode.COUNT -> "count"
                else -> "stack"
            },
            label = "lockNotifMode"
        ) { displayState ->
            when (displayState) {
                "count" -> {
                    Row(
                        modifier = Modifier
                            .liquidGlass(
                                glassStyle = glassStyle,
                                shape = CircleShape,
                                elevation = 10.dp,
                                intensify = true
                            )
                            .clickable { onToggleExpanded() }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("lock_screen_notification_count_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = IosBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (notifications.size == 1) {
                                stringResource(R.string.notif_count_one)
                            } else {
                                stringResource(R.string.notif_count_many_fmt, notifications.size)
                            },
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                "stack" -> {
                    val primary = notifications.first()
                    val extraCount = (notifications.size - 1).coerceAtLeast(0)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (extraCount > 0) 14.dp else 0.dp)
                            .testTag("lock_screen_notification_stack"),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        if (extraCount >= 2) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.88f)
                                    .height(72.dp)
                                    .offset(y = 14.dp)
                                    .alpha(0.65f)
                                    .liquidGlass(
                                        glassStyle = glassStyle,
                                        shape = RoundedCornerShape(24.dp),
                                        elevation = 6.dp
                                    )
                            )
                        }
                        if (extraCount >= 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.94f)
                                    .height(74.dp)
                                    .offset(y = 7.dp)
                                    .alpha(0.85f)
                                    .liquidGlass(
                                        glassStyle = glassStyle,
                                        shape = RoundedCornerShape(24.dp),
                                        elevation = 8.dp
                                    )
                            )
                        }
                        SwipeableLockNotificationCard(
                            item = primary,
                            glassStyle = glassStyle,
                            stackMoreBadge = if (extraCount > 0) {
                                stringResource(R.string.notif_more_fmt, extraCount)
                            } else null,
                            onTap = {
                                if (extraCount > 0) onToggleExpanded() else onTapNotification(primary)
                            },
                            onDismiss = { onDismissNotification(primary.id) }
                        )
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lock_screen_notification_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.notification_center_title),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .liquidGlass(glassStyle, CircleShape, elevation = 6.dp)
                                        .clickable { onOpenReminderComposer() }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("lock_screen_new_reminder_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.lock_screen_add_reminder),
                                            tint = textColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.reminder_chip),
                                            color = textColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                if (isExpanded && mode != LockNotificationMode.LIST) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .liquidGlass(glassStyle, CircleShape, elevation = 6.dp)
                                            .clickable { onToggleExpanded() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ExpandLess,
                                            contentDescription = stringResource(R.string.collapse_stack_cd),
                                            tint = textColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .liquidGlass(glassStyle, CircleShape, elevation = 6.dp)
                                        .clickable { onClearAll() }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                        .testTag("lock_screen_clear_all_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.clear_button),
                                        color = textColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 270.dp),
                            contentPadding = PaddingValues(vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(notifications, key = { it.id }) { item ->
                                SwipeableLockNotificationCard(
                                    item = item,
                                    glassStyle = glassStyle,
                                    stackMoreBadge = null,
                                    onTap = { onTapNotification(item) },
                                    onDismiss = { onDismissNotification(item.id) }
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
private fun SwipeableLockNotificationCard(
    item: LockNotificationItem,
    glassStyle: GlassStyle,
    stackMoreBadge: String?,
    onTap: () -> Unit,
    onDismiss: () -> Unit
) {
    var dragOffsetX by remember(item.id) { mutableFloatStateOf(0f) }
    val animatedX by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "notifSwipeX"
    )
    val cardAlpha = (1f - abs(animatedX) / 420f).coerceIn(0.25f, 1f)
    val textColor = glassTextColorFor(glassStyle)
    val (badgeIcon, badgeColor) = iconForCategory(item.category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(animatedX.roundToInt(), 0) }
            .graphicsLayer { alpha = cardAlpha }
            .pointerInput(item.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(dragOffsetX) > 190f) {
                            onDismiss()
                        } else {
                            dragOffsetX = 0f
                        }
                    },
                    onDragCancel = { dragOffsetX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetX += dragAmount
                    }
                )
            }
            .liquidGlass(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(24.dp),
                elevation = 12.dp,
                intensify = true
            )
            .clickable { onTap() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("lock_notif_card_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = item.appLabel,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.appLabel.uppercase(Locale.getDefault()),
                    color = textColor.copy(alpha = 0.68f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (stackMoreBadge != null) {
                        Text(
                            text = stackMoreBadge,
                            color = IosBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = item.timestampLabel,
                        color = textColor.copy(alpha = 0.60f),
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.title,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.body,
                color = textColor.copy(alpha = 0.80f),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(textColor.copy(alpha = 0.12f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.dismiss_notification_cd),
                tint = textColor.copy(alpha = 0.72f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun LockScreenNowPlayingLiveCard(
    glassStyle: GlassStyle,
    isMediaPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val textColor = glassTextColorFor(glassStyle)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(24.dp),
                elevation = 12.dp,
                intensify = true
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(IosPink, IosRed))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = stringResource(R.string.widget_media_name),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.widget_media_name),
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(
                        if (isMediaPlaying) R.string.system_media_active else R.string.media_paused_status
                    ),
                    color = textColor.copy(alpha = 0.68f),
                    fontSize = 11.sp
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = stringResource(R.string.previous_cd),
                tint = textColor,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onPrevious() }
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(textColor.copy(alpha = 0.16f))
                    .clickable { onPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.play_pause_cd),
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = stringResource(R.string.next_cd),
                tint = textColor,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable { onNext() }
            )
        }
    }
}

@Composable
fun LockReminderComposerDialog(
    glassStyle: GlassStyle,
    hasSystemNotificationPermission: Boolean,
    onRequestSystemPermission: () -> Unit,
    onCreateReminder: (title: String, body: String, postToSystemBar: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var postToSystemBar by remember { mutableStateOf(hasSystemNotificationPermission) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(20.dp)
                .testTag("lock_reminder_composer_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.new_lock_reminder_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.reminder_title_label)) },
                placeholder = { Text(stringResource(R.string.reminder_title_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text(stringResource(R.string.reminder_details_label)) },
                placeholder = { Text(stringResource(R.string.reminder_details_hint)) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = stringResource(R.string.post_status_bar_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            if (hasSystemNotificationPermission) R.string.post_status_bar_granted_sub
                            else R.string.post_status_bar_perm_sub
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = postToSystemBar,
                    onCheckedChange = { checked ->
                        if (checked && !hasSystemNotificationPermission) {
                            onRequestSystemPermission()
                        }
                        postToSystemBar = checked
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.cancel_button))
                }
                Button(
                    onClick = { onCreateReminder(title, body, postToSystemBar) },
                    colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("confirm_add_lock_reminder")
                ) {
                    Text(stringResource(R.string.add_button))
                }
            }
        }
    }
}

private fun iconForCategory(category: LockNotificationCategory): Pair<ImageVector, Color> {
    return when (category) {
        LockNotificationCategory.SYSTEM_BATTERY -> Icons.Rounded.BatteryChargingFull to IosGreen
        LockNotificationCategory.FOCUS -> Icons.Rounded.NightsStay to IosIndigo
        LockNotificationCategory.TIMER -> Icons.Rounded.Timer to IosOrange
        LockNotificationCategory.MEDIA -> Icons.Rounded.MusicNote to IosPink
        LockNotificationCategory.STORAGE -> Icons.Rounded.Storage to IosTeal
        LockNotificationCategory.REMINDER -> Icons.Rounded.NotificationsActive to IosBlue
        LockNotificationCategory.LAUNCHER_TIP -> Icons.Rounded.Home to IosBlue
    }
}
