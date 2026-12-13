package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DeviceStatus
import com.example.model.FaceIdPhase
import com.example.model.GlassStyle
import com.example.model.LauncherPreferences
import com.example.model.LauncherWallpapers
import com.example.model.LockClockStyle
import com.example.model.LockClockTint
import com.example.model.LockNotificationItem
import com.example.model.LockNotificationMode
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosYellow
import com.example.ui.theme.VipGoldDeep

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LockScreenOverlay(
    preferences: LauncherPreferences,
    deviceStatus: DeviceStatus,
    notifications: List<LockNotificationItem>,
    faceIdPhase: FaceIdPhase,
    isNotificationsExpanded: Boolean,
    isCustomizeOpen: Boolean,
    isReminderComposerOpen: Boolean,
    quickTimerRemainingSec: Int?,
    isMediaPlaying: Boolean,
    hasPostNotificationsPermission: Boolean,
    onStartFaceIdUnlock: () -> Unit,
    onShowPasscodeEntry: () -> Unit,
    onCancelPasscodeEntry: () -> Unit,
    onVerifyPasscode: (String) -> Boolean,
    onToggleTorch: () -> Unit,
    onOpenCamera: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onToggleQuickTimer: () -> Unit,
    onToggleNotificationsExpanded: () -> Unit,
    onTapNotification: (LockNotificationItem) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onOpenReminderComposer: () -> Unit,
    onDismissReminderComposer: () -> Unit,
    onCreateReminder: (String, String, Boolean) -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onSetCustomizeOpen: (Boolean) -> Unit,
    onSetClockStyle: (LockClockStyle) -> Unit,
    onSetClockTint: (LockClockTint) -> Unit,
    onSetNotificationMode: (LockNotificationMode) -> Unit,
    onSetShowWidgets: (Boolean) -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onOpenVipPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val animatedDragY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "lockDragY"
    )
    val previewScale by animateFloatAsState(
        targetValue = if (isCustomizeOpen) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "lockPreviewScale"
    )
    val blurRadius by animateDpAsState(
        targetValue = if (faceIdPhase == FaceIdPhase.PASSCODE_ENTRY || isReminderComposerOpen) 22.dp else 0.dp,
        animationSpec = tween(220),
        label = "lockBlur"
    )
    val dragFade = (1f - (-animatedDragY / 950f)).coerceIn(0.45f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("ios_lock_screen_overlay")
    ) {
        // Main Lock Screen Container (scales smoothly during Customize mode & lifts during Swipe-Up)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = animatedDragY
                    scaleX = previewScale
                    scaleY = previewScale
                    alpha = dragFade
                }
                .then(
                    if (isCustomizeOpen) {
                        Modifier
                            .padding(top = 18.dp, bottom = 140.dp)
                            .clip(RoundedCornerShape(36.dp))
                            .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(36.dp))
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp) {
                        Modifier.blur(blurRadius)
                    } else Modifier
                )
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSetCustomizeOpen(!isCustomizeOpen)
                    }
                )
                .pointerInput(isCustomizeOpen, faceIdPhase) {
                    if (isCustomizeOpen || faceIdPhase == FaceIdPhase.PASSCODE_ENTRY) return@pointerInput
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffsetY < -140f) {
                                dragOffsetY = 0f
                                onStartFaceIdUnlock()
                            } else {
                                dragOffsetY = 0f
                            }
                        },
                        onDragCancel = { dragOffsetY = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            if (dragOffsetY + dragAmount <= 0f) {
                                change.consume()
                                dragOffsetY = (dragOffsetY + dragAmount * 0.85f).coerceAtLeast(-420f)
                            }
                        }
                    )
                }
        ) {
            // Wallpaper Backdrop
            if (preferences.customWallpaperUri != null) {
                AsyncImage(
                    model = preferences.customWallpaperUri,
                    contentDescription = stringResource(R.string.lock_wallpaper_cd),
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

            // Atmospheric Depth Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.08f),
                                Color.Black.copy(alpha = 0.42f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LockScreenStatusBarAndFaceIdIsland(
                    deviceStatus = deviceStatus,
                    focusModeEnabled = preferences.focusModeEnabled,
                    faceIdPhase = faceIdPhase,
                    onTapFaceId = { onStartFaceIdUnlock() }
                )

                Spacer(modifier = Modifier.height(14.dp))

                LockScreenClockAndWidgets(
                    deviceStatus = deviceStatus,
                    clockStyle = preferences.lockClockStyle,
                    clockTint = preferences.lockClockTint,
                    glassStyle = preferences.glassStyle,
                    focusModeEnabled = preferences.focusModeEnabled,
                    showWidgets = preferences.showLockScreenWidgets,
                    quickTimerRemainingSec = quickTimerRemainingSec,
                    faceIdPhase = faceIdPhase,
                    onTapPadlock = { onStartFaceIdUnlock() },
                    onToggleFocus = onToggleFocusMode,
                    onToggleQuickTimer = onToggleQuickTimer
                )

                // Notifications Section (anchored cleanly above Torch/Camera & Home Bar)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    LockScreenNotificationsSection(
                        notifications = notifications,
                        mode = preferences.lockNotificationMode,
                        isExpanded = isNotificationsExpanded,
                        isMediaPlaying = isMediaPlaying,
                        glassStyle = preferences.glassStyle,
                        onToggleExpanded = onToggleNotificationsExpanded,
                        onTapNotification = onTapNotification,
                        onDismissNotification = onDismissNotification,
                        onClearAll = onClearAllNotifications,
                        onOpenReminderComposer = onOpenReminderComposer,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaNext = onMediaNext,
                        onMediaPrevious = onMediaPrevious
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Action Bar: Torch (Left), Swipe/FaceID Hint & Quick Actions (Center), Camera (Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LockQuickCircleButton(
                        icon = if (deviceStatus.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = stringResource(R.string.lock_screen_torch),
                        active = deviceStatus.isTorchOn,
                        activeTint = IosYellow,
                        glassStyle = preferences.glassStyle,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTorch()
                        },
                        modifier = Modifier.testTag("lock_screen_torch_button")
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .liquidGlass(preferences.glassStyle, CircleShape, elevation = 6.dp)
                                    .clickable { onOpenReminderComposer() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("lock_screen_quick_add_reminder")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.lock_screen_add_reminder),
                                        tint = glassTextColorFor(preferences.glassStyle),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.lock_note_pill),
                                        color = glassTextColorFor(preferences.glassStyle),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .liquidGlass(preferences.glassStyle, CircleShape, elevation = 6.dp)
                                    .clickable { onSetCustomizeOpen(!isCustomizeOpen) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("lock_screen_customize_pill")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = stringResource(R.string.customize_lock_screen_title),
                                    tint = glassTextColorFor(preferences.glassStyle),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        if (preferences.lockPasscode != null) {
                            Text(
                                text = stringResource(R.string.enter_passcode),
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onShowPasscodeEntry() }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("lock_screen_passcode_trigger")
                            )
                        }
                    }

                    LockQuickCircleButton(
                        icon = Icons.Rounded.PhotoCamera,
                        contentDescription = stringResource(R.string.lock_screen_camera),
                        active = false,
                        activeTint = IosBlue,
                        glassStyle = preferences.glassStyle,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenCamera()
                        },
                        modifier = Modifier.testTag("lock_screen_camera_button")
                    )
                }

                // Bottom Home Indicator + Swipe up to unlock trigger
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onStartFaceIdUnlock() }
                        .padding(top = 4.dp, bottom = 10.dp)
                        .testTag("lock_screen_unlock_home_bar")
                ) {
                    Text(
                        text = when (faceIdPhase) {
                            FaceIdPhase.SCANNING -> stringResource(R.string.face_id_scanning_dots)
                            FaceIdPhase.VERIFIED -> stringResource(R.string.face_id_unlocked)
                            else -> stringResource(R.string.swipe_up_to_unlock)
                        },
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(138.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.88f))
                    )
                }
            }
        }

        // Customize Lock Screen Bottom Panel (iOS Long-Press Mode)
        AnimatedVisibility(
            visible = isCustomizeOpen,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        ) {
            LockScreenCustomizePanel(
                preferences = preferences,
                onSetClockStyle = onSetClockStyle,
                onSetClockTint = onSetClockTint,
                onSetNotificationMode = onSetNotificationMode,
                onSetShowWidgets = onSetShowWidgets,
                onOpenWallpaperSettings = onOpenWallpaperSettings,
                onOpenVipPaywall = onOpenVipPaywall,
                onDone = { onSetCustomizeOpen(false) }
            )
        }

        // Optional Passcode Overlay
        AnimatedVisibility(
            visible = faceIdPhase == FaceIdPhase.PASSCODE_ENTRY,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(180))
        ) {
            LockScreenPasscodeOverlay(
                glassStyle = preferences.glassStyle,
                onVerifyPin = onVerifyPasscode,
                onUseFaceId = onStartFaceIdUnlock,
                onCancel = onCancelPasscodeEntry
            )
        }

        // Reminder Composer Modal
        AnimatedVisibility(
            visible = isReminderComposerOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.fillMaxSize()
        ) {
            LockReminderComposerDialog(
                glassStyle = preferences.glassStyle,
                hasSystemNotificationPermission = hasPostNotificationsPermission,
                onRequestSystemPermission = onRequestNotificationsPermission,
                onCreateReminder = onCreateReminder,
                onDismiss = onDismissReminderComposer
            )
        }
    }
}

@Composable
private fun LockQuickCircleButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeTint: Color,
    glassStyle: GlassStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val textColor = glassTextColorFor(glassStyle)

    Box(
        modifier = modifier
            .size(54.dp)
            .iosBounceScale(interaction)
            .then(
                if (active) {
                    Modifier
                        .shadow(16.dp, CircleShape, clip = false)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.96f))
                        .border(1.5.dp, activeTint.copy(alpha = 0.7f), CircleShape)
                } else {
                    Modifier.liquidGlass(
                        glassStyle = glassStyle,
                        shape = CircleShape,
                        elevation = 10.dp,
                        intensify = true
                    )
                }
            )
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) Color(0xFF1C1C1E) else textColor,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun LockScreenCustomizePanel(
    preferences: LauncherPreferences,
    onSetClockStyle: (LockClockStyle) -> Unit,
    onSetClockTint: (LockClockTint) -> Unit,
    onSetNotificationMode: (LockNotificationMode) -> Unit,
    onSetShowWidgets: (Boolean) -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onOpenVipPaywall: () -> Unit,
    onDone: () -> Unit
) {
    val isVip = preferences.isVipUnlocked
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(28.dp))
            .padding(16.dp)
            .testTag("lock_screen_customize_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.customize_lock_screen_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!isVip) {
                    VipCrownBadge(
                        compact = true,
                        modifier = Modifier.clickable { onOpenVipPaywall() }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onOpenWallpaperSettings() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wallpaper,
                            contentDescription = stringResource(R.string.wallpaper_settings),
                            tint = IosBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.wallpaper_short),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(IosBlue)
                        .clickable { onDone() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.done_button),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Clock Style Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LockClockStyle.entries, key = { it.name }) { style ->
                val selected = preferences.lockClockStyle == style
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) IosBlue else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onSetClockStyle(style) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(style.displayNameRes),
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (style.isVipOnly && !isVip) {
                        VipCrownBadge(compact = true)
                    }
                }
            }
        }

        // Clock Color Swatches + Notification Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LockClockTint.entries.forEach { tint ->
                    val selected = preferences.lockClockTint == tint
                    val tintName = stringResource(tint.displayNameRes)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(tint.colorHex))
                            .border(
                                width = if (selected) 2.5.dp else if (tint.isVipOnly && !isVip) 1.5.dp else 1.dp,
                                color = when {
                                    selected -> IosBlue
                                    tint.isVipOnly && !isVip -> VipGoldDeep
                                    else -> Color.Gray.copy(alpha = 0.5f)
                                },
                                shape = CircleShape
                            )
                            .clickable { onSetClockTint(tint) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = tintName,
                                tint = Color(0xFF1C1C1E),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LockNotificationMode.entries.forEach { mode ->
                    val selected = preferences.lockNotificationMode == mode
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) IosBlue else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onSetNotificationMode(mode) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = stringResource(mode.displayNameRes),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.lock_screen_widgets),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Switch(
                checked = preferences.showLockScreenWidgets,
                onCheckedChange = onSetShowWidgets
            )
        }
    }
}
