package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceStatus
import com.example.model.FaceIdPhase
import com.example.model.GlassStyle
import com.example.model.LockClockStyle
import com.example.model.LockClockTint
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.DynamicIslandBlack
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosTeal
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LockScreenStatusBarAndFaceIdIsland(
    deviceStatus: DeviceStatus,
    focusModeEnabled: Boolean,
    faceIdPhase: FaceIdPhase,
    onTapFaceId: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(faceIdPhase) {
        if (faceIdPhase == FaceIdPhase.VERIFIED) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val isExpandedFaceId = faceIdPhase == FaceIdPhase.SCANNING || faceIdPhase == FaceIdPhase.VERIFIED
    val islandShape = RoundedCornerShape(if (isExpandedFaceId) 32.dp else 22.dp)
    val rimColor by animateColorAsState(
        targetValue = when (faceIdPhase) {
            FaceIdPhase.SCANNING -> IosTeal.copy(alpha = 0.85f)
            FaceIdPhase.VERIFIED -> IosGreen.copy(alpha = 0.92f)
            else -> Color.White.copy(alpha = 0.28f)
        },
        animationSpec = tween(250),
        label = "islandRim"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (focusModeEnabled) R.string.focus_label else R.string.os_mobile_label
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (focusModeEnabled) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = stringResource(R.string.focus_active_cd),
                            tint = IosIndigo,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (deviceStatus.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${deviceStatus.batteryPercent}%",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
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

            // Dynamic Island -> Face ID Scanner Morphing Capsule
            Box(
                modifier = Modifier
                    .shadow(16.dp, islandShape, clip = false)
                    .clip(islandShape)
                    .background(DynamicIslandBlack.copy(alpha = 0.96f))
                    .border(
                        width = if (isExpandedFaceId) 1.4.dp else 0.9.dp,
                        color = rimColor,
                        shape = islandShape
                    )
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    .clickable { onTapFaceId() }
                    .padding(
                        horizontal = if (isExpandedFaceId) 22.dp else 14.dp,
                        vertical = if (isExpandedFaceId) 16.dp else 6.dp
                    )
                    .testTag("lock_screen_face_id_island"),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = faceIdPhase,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f)) togetherWith
                            (fadeOut(tween(140)) + scaleOut(targetScale = 0.85f))
                    },
                    label = "faceIdIslandContent"
                ) { phase ->
                    when (phase) {
                        FaceIdPhase.SCANNING -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FaceIdScannerGlyph(
                                    verified = false,
                                    modifier = Modifier.size(64.dp)
                                )
                                Text(
                                    text = stringResource(R.string.face_id_scanning),
                                    color = IosTeal,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        FaceIdPhase.VERIFIED -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FaceIdScannerGlyph(
                                    verified = true,
                                    modifier = Modifier.size(64.dp)
                                )
                                Text(
                                    text = stringResource(R.string.face_id_unlocked),
                                    color = IosGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(26.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1F2937))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (deviceStatus.isCharging) IosGreen
                                            else IosTeal.copy(alpha = 0.85f)
                                        )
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
fun FaceIdScannerGlyph(
    verified: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "faceIdScan")
    val sweepFraction by infinite.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.84f,
        animationSpec = infiniteRepeatable(
            animation = tween(540, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (verified) 1f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "checkProgress"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.068f
        val cornerLen = w * 0.22f
        val pad = strokeWidth

        if (!verified) {
            val bracketColor = IosTeal
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // 4 Face ID corner brackets
            val corners = Path().apply {
                // Top-left
                moveTo(pad, pad + cornerLen)
                lineTo(pad, pad + w * 0.08f)
                quadraticTo(pad, pad, pad + w * 0.08f, pad)
                lineTo(pad + cornerLen, pad)
                // Top-right
                moveTo(w - pad - cornerLen, pad)
                lineTo(w - pad - w * 0.08f, pad)
                quadraticTo(w - pad, pad, w - pad, pad + w * 0.08f)
                lineTo(w - pad, pad + cornerLen)
                // Bottom-right
                moveTo(w - pad, h - pad - cornerLen)
                lineTo(w - pad, h - pad - w * 0.08f)
                quadraticTo(w - pad, h - pad, w - pad - w * 0.08f, h - pad)
                lineTo(w - pad - cornerLen, h - pad)
                // Bottom-left
                moveTo(pad + cornerLen, h - pad)
                lineTo(pad + w * 0.08f, h - pad)
                quadraticTo(pad, h - pad, pad, h - pad - w * 0.08f)
                lineTo(pad, h - pad - cornerLen)
            }
            drawPath(corners, color = bracketColor, style = stroke)

            // Eyes
            val eyeY1 = h * 0.36f
            val eyeY2 = h * 0.45f
            drawLine(
                color = Color.White,
                start = Offset(w * 0.35f, eyeY1),
                end = Offset(w * 0.35f, eyeY2),
                strokeWidth = strokeWidth * 0.9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(w * 0.65f, eyeY1),
                end = Offset(w * 0.65f, eyeY2),
                strokeWidth = strokeWidth * 0.9f,
                cap = StrokeCap.Round
            )

            // Nose L-hook
            val nose = Path().apply {
                moveTo(w * 0.50f, h * 0.36f)
                lineTo(w * 0.50f, h * 0.56f)
                lineTo(w * 0.44f, h * 0.56f)
            }
            drawPath(nose, color = Color.White, style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Smile arc
            drawArc(
                color = Color.White,
                startAngle = 22f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.54f),
                size = Size(w * 0.32f, h * 0.18f),
                style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round)
            )

            // Animated scanning beam
            val beamY = h * sweepFraction
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, IosTeal, Color.White, IosTeal, Color.Transparent)
                ),
                start = Offset(w * 0.14f, beamY),
                end = Offset(w * 0.86f, beamY),
                strokeWidth = strokeWidth * 0.65f,
                cap = StrokeCap.Round
            )
        } else {
            // Verified emerald circle + animated checkmark
            drawCircle(
                color = IosGreen.copy(alpha = 0.22f),
                radius = w * 0.46f
            )
            drawCircle(
                color = IosGreen,
                radius = w * 0.43f,
                style = Stroke(width = strokeWidth)
            )

            val p1 = Offset(w * 0.29f, h * 0.51f)
            val p2 = Offset(w * 0.44f, h * 0.66f)
            val p3 = Offset(w * 0.72f, h * 0.35f)
            val checkStroke = Stroke(width = strokeWidth * 1.05f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val firstLegProgress = (checkProgress / 0.42f).coerceIn(0f, 1f)
            val secondLegProgress = ((checkProgress - 0.42f) / 0.58f).coerceIn(0f, 1f)

            val checkPath = Path().apply {
                moveTo(p1.x, p1.y)
                lineTo(
                    p1.x + (p2.x - p1.x) * firstLegProgress,
                    p1.y + (p2.y - p1.y) * firstLegProgress
                )
                if (secondLegProgress > 0f) {
                    lineTo(
                        p2.x + (p3.x - p2.x) * secondLegProgress,
                        p2.y + (p3.y - p2.y) * secondLegProgress
                    )
                }
            }
            drawPath(checkPath, color = Color.White, style = checkStroke)
        }
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
fun LockScreenClockAndWidgets(
    deviceStatus: DeviceStatus,
    clockStyle: LockClockStyle,
    clockTint: LockClockTint,
    glassStyle: GlassStyle,
    focusModeEnabled: Boolean,
    showWidgets: Boolean,
    quickTimerRemainingSec: Int?,
    faceIdPhase: FaceIdPhase,
    onTapPadlock: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleQuickTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintColor = Color(clockTint.colorHex)
    val fontFamily = when (clockStyle) {
        LockClockStyle.CLASSIC -> DisplayFontFamily
        LockClockStyle.EDITORIAL -> FontFamily.Serif
        LockClockStyle.ROUNDED -> DisplayFontFamily
        LockClockStyle.LIQUID_GLASS -> DisplayFontFamily
    }
    val fontWeight = when (clockStyle) {
        LockClockStyle.CLASSIC -> FontWeight.SemiBold
        LockClockStyle.EDITORIAL -> FontWeight.Bold
        LockClockStyle.ROUNDED -> FontWeight.ExtraBold
        LockClockStyle.LIQUID_GLASS -> FontWeight.Bold
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Padlock icon above Date
        val isUnlockedIcon = faceIdPhase == FaceIdPhase.VERIFIED
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable { onTapPadlock() }
                .testTag("lock_screen_padlock_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isUnlockedIcon) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                contentDescription = stringResource(
                    if (isUnlockedIcon) R.string.face_id_unlocked else R.string.padlock_locked_cd
                ),
                tint = if (isUnlockedIcon) IosGreen else tintColor.copy(alpha = 0.92f),
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Date Line
        Text(
            text = deviceStatus.dateFormatted,
            color = tintColor.copy(alpha = 0.92f),
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = fontFamily,
            style = TextStyle(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.35f),
                    offset = Offset(0f, 2f),
                    blurRadius = 8f
                )
            )
        )

        // Giant iOS Clock Numerals
        val clockStyleSpec = if (clockStyle == LockClockStyle.LIQUID_GLASS) {
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = 86.sp,
                lineHeight = 88.sp,
                letterSpacing = (-2.8).sp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tintColor.copy(alpha = 0.96f),
                        tintColor.copy(alpha = 0.62f),
                        tintColor.copy(alpha = 0.38f)
                    )
                ),
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.28f),
                    offset = Offset(0f, 6f),
                    blurRadius = 18f
                )
            )
        } else {
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = 86.sp,
                lineHeight = 88.sp,
                letterSpacing = if (clockStyle == LockClockStyle.ROUNDED) (-3.5).sp else (-2.0).sp,
                color = tintColor.copy(alpha = 0.96f),
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.35f),
                    offset = Offset(0f, 4f),
                    blurRadius = 14f
                )
            )
        }

        Text(
            text = deviceStatus.timeFormatted,
            style = clockStyleSpec,
            maxLines = 1,
            modifier = Modifier.testTag("lock_screen_clock")
        )

        if (showWidgets) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Battery Ring Mini Widget
                LockMiniGlassWidget(
                    glassStyle = glassStyle,
                    onClick = onTapPadlock
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
                        val frac = (deviceStatus.batteryPercent / 100f).coerceIn(0f, 1f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color.White.copy(alpha = 0.22f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = if (deviceStatus.isCharging) IosGreen else Color.White,
                                startAngle = -90f,
                                sweepAngle = 360f * frac,
                                useCenter = false,
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        if (deviceStatus.isCharging) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = stringResource(R.string.charging_label),
                                tint = IosGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${deviceStatus.batteryPercent}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Storage Mini Widget
                LockMiniGlassWidget(
                    glassStyle = glassStyle,
                    onClick = onTapPadlock
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = stringResource(R.string.widget_storage_name),
                            tint = IosTeal,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.free_storage_short_fmt, deviceStatus.storageFreeGb),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Quick Timer Mini Widget
                LockMiniGlassWidget(
                    glassStyle = glassStyle,
                    onClick = onToggleQuickTimer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = stringResource(R.string.quick_timer_cd),
                            tint = if (quickTimerRemainingSec != null) IosOrange else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (quickTimerRemainingSec != null) {
                                String.format(
                                    Locale.getDefault(),
                                    "%d:%02d",
                                    quickTimerRemainingSec / 60,
                                    quickTimerRemainingSec % 60
                                )
                            } else {
                                stringResource(R.string.timer_1m_label)
                            },
                            color = if (quickTimerRemainingSec != null) IosOrange else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Focus Mode Mini Widget
                LockMiniGlassWidget(
                    glassStyle = glassStyle,
                    onClick = onToggleFocus
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = stringResource(R.string.toggle_focus_cd),
                        tint = if (focusModeEnabled) IosIndigo else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LockMiniGlassWidget(
    glassStyle: GlassStyle,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .height(48.dp)
            .iosBounceScale(interaction)
            .liquidGlass(
                glassStyle = glassStyle,
                shape = RoundedCornerShape(24.dp),
                elevation = 8.dp
            )
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun LockScreenPasscodeOverlay(
    glassStyle: GlassStyle,
    onVerifyPin: (String) -> Boolean,
    onUseFaceId: () -> Unit,
    onCancel: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var shakeTrigger by remember { mutableStateOf(false) }
    var offsetTarget by remember { mutableFloatStateOf(0f) }
    val shakeOffset by animateFloatAsState(
        targetValue = offsetTarget,
        animationSpec = spring(dampingRatio = 0.25f, stiffness = Spring.StiffnessHigh),
        label = "pinShake"
    )

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger) {
            offsetTarget = 26f
            delay(70)
            offsetTarget = -26f
            delay(70)
            offsetTarget = 14f
            delay(70)
            offsetTarget = 0f
            shakeTrigger = false
        }
    }

    fun appendDigit(digit: String) {
        if (entered.length >= 4) return
        val next = entered + digit
        entered = next
        if (next.length == 4) {
            val ok = onVerifyPin(next)
            if (!ok) {
                shakeTrigger = true
                entered = ""
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("lock_screen_passcode_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = stringResource(R.string.enter_passcode),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.offset { IntOffset(shakeOffset.roundToInt(), 0) }
            ) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (filled) Color.White else Color.Transparent)
                            .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { digit ->
                            PasscodeKeyButton(
                                label = digit,
                                glassStyle = glassStyle,
                                onClick = { appendDigit(digit) }
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable { onUseFaceId() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.face_id_scanning),
                            color = IosTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                    PasscodeKeyButton(
                        label = "0",
                        glassStyle = glassStyle,
                        onClick = { appendDigit("0") }
                    )
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (entered.isNotEmpty()) {
                                    entered = entered.dropLast(1)
                                } else {
                                    onCancel()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (entered.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = stringResource(R.string.delete_button),
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.cancel_button),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasscodeKeyButton(
    label: String,
    glassStyle: GlassStyle,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(72.dp)
            .iosBounceScale(interaction)
            .liquidGlass(glassStyle = glassStyle, shape = CircleShape, elevation = 10.dp)
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .testTag("passcode_key_$label"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
