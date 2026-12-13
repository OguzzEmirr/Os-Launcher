package com.example.ui.components

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.CustomIconSource
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class IosIconKind(@StringRes val displayNameRes: Int) {
    SAFARI(R.string.ios_icon_safari),
    APP_STORE(R.string.ios_icon_app_store),
    PHONE(R.string.ios_icon_phone),
    MESSAGES(R.string.ios_icon_messages),
    CONTACTS(R.string.ios_icon_contacts),
    CAMERA(R.string.ios_icon_camera),
    PHOTOS(R.string.ios_icon_photos),
    MAIL(R.string.ios_icon_mail),
    MAPS(R.string.ios_icon_maps),
    CALENDAR(R.string.ios_icon_calendar),
    CLOCK(R.string.ios_icon_clock),
    NOTES(R.string.ios_icon_notes),
    FILES(R.string.ios_icon_files),
    CALCULATOR(R.string.ios_icon_calculator),
    SETTINGS(R.string.ios_icon_settings),
    MUSIC(R.string.ios_icon_music),
    VOICE_MEMOS(R.string.ios_icon_voice_memos),
    TV_VIDEO(R.string.ios_icon_tv),
    WEATHER(R.string.ios_icon_weather),
    HEALTH(R.string.ios_icon_health),
    TRANSLATE(R.string.ios_icon_translate),
    NATIVE(R.string.ios_icon_native)
}

fun shapeForIconOption(option: IconShapeOption?, globalFallback: IconShapeOption): Shape {
    return when (option ?: globalFallback) {
        IconShapeOption.SQUIRCLE -> RoundedCornerShape(percent = 26)
        IconShapeOption.CIRCLE -> CircleShape
        IconShapeOption.ROUNDED_SQUARE -> RoundedCornerShape(percent = 16)
        IconShapeOption.CUT_CORNER -> CutCornerShape(percent = 22)
        IconShapeOption.TEARDROP -> RoundedCornerShape(
            topStartPercent = 50,
            topEndPercent = 50,
            bottomStartPercent = 50,
            bottomEndPercent = 14
        )
        IconShapeOption.LEAF -> RoundedCornerShape(
            topStartPercent = 46,
            topEndPercent = 12,
            bottomStartPercent = 12,
            bottomEndPercent = 46
        )
    }
}

fun resolveIosIconKind(app: AppItem): IosIconKind {
    val pkg = app.packageName.lowercase()
    val lbl = app.label.lowercase()

    return when {
        pkg.contains("vending") || pkg.contains("aurora.store") ||
            pkg.contains("fdroid") || pkg.contains("galaxyapps") ||
            lbl.contains("play store") || lbl.contains("app store") -> IosIconKind.APP_STORE

        pkg.contains("chrome") || pkg.contains("firefox") || pkg.contains("emmx") ||
            pkg.contains("opera") || pkg.contains("sbrowser") || pkg.contains("duckduckgo") ||
            pkg.contains("brave") || pkg.contains("browser") ||
            lbl == "browser" || lbl == "chrome" || lbl == "internet" -> IosIconKind.SAFARI

        pkg.contains("dialer") || pkg.contains("telecom") || pkg == "com.android.phone" ||
            lbl == "phone" -> IosIconKind.PHONE

        pkg.contains("messaging") || pkg.contains("mms") || pkg.contains("sms") ||
            lbl == "messages" || lbl == "messaging" -> IosIconKind.MESSAGES

        pkg.contains("contacts") || lbl == "contacts" -> IosIconKind.CONTACTS

        pkg.contains("camera") || lbl == "camera" -> IosIconKind.CAMERA

        pkg.contains("photos") || pkg.contains("gallery") ||
            lbl == "photos" || lbl == "gallery" -> IosIconKind.PHOTOS

        pkg == "com.google.android.gm" || pkg.contains("gmail") || pkg.contains("email") ||
            pkg.contains("outlook") || pkg.contains("proton.android.mail") ||
            lbl == "gmail" || lbl == "mail" || lbl == "email" -> IosIconKind.MAIL

        pkg.contains("apps.maps") || pkg == "com.waze" ||
            lbl == "maps" -> IosIconKind.MAPS

        pkg.contains("calendar") || lbl == "calendar" -> IosIconKind.CALENDAR

        pkg.contains("deskclock") || pkg.contains(".clock") ||
            lbl == "clock" -> IosIconKind.CLOCK

        pkg.contains("android.keep") || pkg.contains("notes") || pkg.contains("colornote") ||
            lbl.contains("notes") || lbl == "keep notes" -> IosIconKind.NOTES

        pkg.contains("documentsui") || pkg.contains("nbu.files") || pkg.contains("filemanager") ||
            lbl == "files" -> IosIconKind.FILES

        pkg.contains("calculator") || lbl == "calculator" -> IosIconKind.CALCULATOR

        pkg == "com.android.settings" || lbl == "settings" -> IosIconKind.SETTINGS

        pkg.contains("youtube.music") || pkg.contains("spotify") ||
            pkg.contains("music") || lbl == "music" || lbl == "yt music" -> IosIconKind.MUSIC

        pkg.contains("recorder") || pkg.contains("soundrecorder") ||
            lbl.contains("recorder") -> IosIconKind.VOICE_MEMOS

        pkg.contains("youtube") || pkg.contains("videos") || pkg.contains("vlc") ||
            lbl == "youtube" || lbl == "tv" -> IosIconKind.TV_VIDEO

        pkg.contains("weather") || lbl == "weather" -> IosIconKind.WEATHER

        pkg.contains("apps.fitness") || pkg.contains("health") ||
            lbl == "fit" || lbl == "health" -> IosIconKind.HEALTH

        pkg.contains("translate") || lbl == "translate" -> IosIconKind.TRANSLATE

        else -> IosIconKind.NATIVE
    }
}

fun resolveDisplayLabel(
    context: Context,
    app: AppItem,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    customization: AppCustomization? = null
): String {
    val custom = customization?.customLabel?.trim()
    if (!custom.isNullOrEmpty()) return custom
    if (!useIosIcons || !useIosNames) return app.label
    val customSrc = customization?.customIconSource
    val kind = if (customSrc is CustomIconSource.BuiltinIosKind) {
        IosIconKind.entries.firstOrNull { it.name == customSrc.kindName } ?: resolveIosIconKind(app)
    } else {
        resolveIosIconKind(app)
    }
    return if (kind == IosIconKind.NATIVE) app.label else context.getString(kind.displayNameRes)
}

@Composable
fun resolveDisplayLabel(
    app: AppItem,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    customization: AppCustomization? = null
): String {
    val context = LocalContext.current
    return resolveDisplayLabel(context, app, useIosIcons, useIosNames, customization)
}

@Composable
fun AppSquircleGraphic(
    app: AppItem,
    useIosIcons: Boolean,
    deviceStatus: DeviceStatus,
    modifier: Modifier = Modifier,
    iconFinish: IconFinish = IconFinish.VIVID_IOS,
    glassStyle: GlassStyle = GlassStyle.LIQUID_CLEAR,
    shape: Shape = RoundedCornerShape(percent = 26),
    customIconBitmap: ImageBitmap? = null,
    customization: AppCustomization? = null
) {
    val forcedKind = (customization?.customIconSource as? CustomIconSource.BuiltinIosKind)?.let { src ->
        IosIconKind.entries.firstOrNull { it.name == src.kindName }
    }
    val kind = forcedKind ?: if (useIosIcons) resolveIosIconKind(app) else IosIconKind.NATIVE
    val isClearGlassIcons = iconFinish == IconFinish.LIQUID_GLASS

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isClearGlassIcons) {
                    Modifier.background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    )
                } else {
                    Modifier
                }
            )
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isClearGlassIcons) 0.36f else 0.18f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.38f
                    )
                )
            }
            .border(
                width = if (isClearGlassIcons) 1.dp else 0.55.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (isClearGlassIcons) 0.85f else 0.45f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = if (isClearGlassIcons) 0.55f else 0.22f)
                    )
                ),
                shape = shape
            )
    ) {
        val contentModifier = if (isClearGlassIcons) {
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.80f }
        } else {
            Modifier.fillMaxSize()
        }

        Box(modifier = contentModifier) {
            when {
                customIconBitmap != null -> {
                    CustomBitmapIcon(
                        bitmap = customIconBitmap,
                        label = app.label,
                        isClearGlass = isClearGlassIcons
                    )
                }
                kind == IosIconKind.NATIVE -> {
                    NativeFallbackIcon(app = app, isClearGlass = isClearGlassIcons)
                }
                else -> {
                    IosBuiltinIconGraphic(kind = kind, deviceStatus = deviceStatus, app = app, isClearGlass = isClearGlassIcons)
                }
            }
        }
    }
}

@Composable
fun IosBuiltinIconGraphic(
    kind: IosIconKind,
    deviceStatus: DeviceStatus,
    app: AppItem? = null,
    isClearGlass: Boolean = false
) {
    when (kind) {
        IosIconKind.SAFARI -> SafariIosIcon()
        IosIconKind.APP_STORE -> AppStoreIosIcon()
        IosIconKind.PHONE -> PhoneIosIcon()
        IosIconKind.MESSAGES -> MessagesIosIcon()
        IosIconKind.CONTACTS -> ContactsIosIcon()
        IosIconKind.CAMERA -> CameraIosIcon()
        IosIconKind.PHOTOS -> PhotosIosIcon()
        IosIconKind.MAIL -> MailIosIcon()
        IosIconKind.MAPS -> MapsIosIcon()
        IosIconKind.CALENDAR -> CalendarIosIcon(deviceStatus)
        IosIconKind.CLOCK -> ClockIosIcon(deviceStatus)
        IosIconKind.NOTES -> NotesIosIcon()
        IosIconKind.FILES -> FilesIosIcon()
        IosIconKind.CALCULATOR -> CalculatorIosIcon()
        IosIconKind.SETTINGS -> SettingsIosIcon()
        IosIconKind.MUSIC -> MusicIosIcon()
        IosIconKind.VOICE_MEMOS -> VoiceMemosIosIcon()
        IosIconKind.TV_VIDEO -> TvIosIcon()
        IosIconKind.WEATHER -> WeatherIosIcon()
        IosIconKind.HEALTH -> HealthIosIcon()
        IosIconKind.TRANSLATE -> TranslateIosIcon()
        IosIconKind.NATIVE -> {
            if (app != null) {
                NativeFallbackIcon(app = app, isClearGlass = isClearGlass)
            }
        }
    }
}

@Composable
private fun CustomBitmapIcon(
    bitmap: ImageBitmap,
    label: String,
    isClearGlass: Boolean = false
) {
    val desaturateMatrix = remember {
        ColorMatrix().apply { setToSaturation(0.35f) }
    }
    Image(
        bitmap = bitmap,
        contentDescription = label,
        contentScale = ContentScale.Crop,
        colorFilter = if (isClearGlass) ColorFilter.colorMatrix(desaturateMatrix) else null,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun NativeFallbackIcon(
    app: AppItem,
    modifier: Modifier = Modifier,
    isClearGlass: Boolean = false
) {
    val desaturateMatrix = remember {
        ColorMatrix().apply { setToSaturation(0.35f) }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isClearGlass) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.94f)),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = if (isClearGlass) ColorFilter.colorMatrix(desaturateMatrix) else null,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SafariIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        drawRect(Color.White)

        // Outer compass disc
        drawCircle(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF39C4FF), Color(0xFF007AFF))
            ),
            radius = s * 0.42f,
            center = center
        )

        // Perimeter radial compass ticks
        for (i in 0 until 24) {
            val angleRad = (i * 15.0) * PI / 180.0
            val innerR = if (i % 2 == 0) s * 0.33f else s * 0.36f
            val outerR = s * 0.40f
            drawLine(
                color = Color.White.copy(alpha = 0.88f),
                start = Offset(
                    center.x + (innerR * cos(angleRad)).toFloat(),
                    center.y + (innerR * sin(angleRad)).toFloat()
                ),
                end = Offset(
                    center.x + (outerR * cos(angleRad)).toFloat(),
                    center.y + (outerR * sin(angleRad)).toFloat()
                ),
                strokeWidth = (s * 0.018f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
        }

        // Diagonal compass needle rotated 45 deg
        rotate(degrees = 45f, pivot = center) {
            val redTip = Path().apply {
                moveTo(center.x, center.y - s * 0.32f)
                lineTo(center.x + s * 0.068f, center.y)
                lineTo(center.x - s * 0.068f, center.y)
                close()
            }
            drawPath(redTip, color = Color(0xFFFF3B30))

            val whiteTip = Path().apply {
                moveTo(center.x, center.y + s * 0.32f)
                lineTo(center.x + s * 0.068f, center.y)
                lineTo(center.x - s * 0.068f, center.y)
                close()
            }
            drawPath(whiteTip, color = Color.White)
        }

        drawCircle(
            color = Color(0xFFE5E5EA),
            radius = s * 0.025f,
            center = center
        )
    }
}

@Composable
private fun AppStoreIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val s = size.minDimension
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF28C0FF), Color(0xFF0066F5))
            )
        )

        val strokeW = (s * 0.095f).coerceAtLeast(1.8f)

        // Left diagonal leg
        drawLine(
            color = Color.White,
            start = Offset(w * 0.50f, h * 0.22f),
            end = Offset(w * 0.27f, h * 0.74f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )

        // Right diagonal leg
        drawLine(
            color = Color.White,
            start = Offset(w * 0.48f, h * 0.22f),
            end = Offset(w * 0.73f, h * 0.74f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )

        // Horizontal crossbar
        drawLine(
            color = Color.White,
            start = Offset(w * 0.21f, h * 0.61f),
            end = Offset(w * 0.79f, h * 0.61f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PhoneIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF66F278), Color(0xFF1BB738))
            )
        )

        val handset = Path().apply {
            moveTo(w * 0.30f, h * 0.24f)
            cubicTo(w * 0.24f, h * 0.24f, w * 0.20f, h * 0.32f, w * 0.23f, h * 0.42f)
            cubicTo(w * 0.28f, h * 0.59f, w * 0.41f, h * 0.72f, w * 0.58f, h * 0.77f)
            cubicTo(w * 0.68f, h * 0.80f, w * 0.76f, h * 0.76f, w * 0.76f, h * 0.70f)
            lineTo(w * 0.76f, h * 0.61f)
            cubicTo(w * 0.76f, h * 0.57f, w * 0.70f, h * 0.55f, w * 0.64f, h * 0.56f)
            lineTo(w * 0.57f, h * 0.58f)
            cubicTo(w * 0.52f, h * 0.55f, w * 0.45f, h * 0.48f, w * 0.42f, h * 0.43f)
            lineTo(w * 0.44f, h * 0.36f)
            cubicTo(w * 0.45f, h * 0.30f, w * 0.43f, h * 0.24f, w * 0.39f, h * 0.24f)
            close()
        }
        drawPath(handset, color = Color.White)
    }
}

@Composable
private fun MessagesIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF66F278), Color(0xFF1BB738))
            )
        )

        drawOval(
            color = Color.White,
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.68f, h * 0.50f)
        )

        val tail = Path().apply {
            moveTo(w * 0.30f, h * 0.65f)
            lineTo(w * 0.22f, h * 0.79f)
            lineTo(w * 0.43f, h * 0.69f)
            close()
        }
        drawPath(tail, color = Color.White)
    }
}

@Composable
private fun ContactsIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(Color(0xFFF2F2F7))

        // Right-edge iOS colored index tabs
        val tabColors = listOf(
            Color(0xFF8E8E93),
            Color(0xFF34C759),
            Color(0xFFFF9500),
            Color(0xFF007AFF)
        )
        tabColors.forEachIndexed { idx, color ->
            drawRect(
                color = color,
                topLeft = Offset(w * 0.85f, h * (idx * 0.25f)),
                size = Size(w * 0.15f, h * 0.25f)
            )
        }

        val cx = w * 0.44f
        drawCircle(
            color = Color(0xFF8E8E93),
            radius = s * 0.13f,
            center = Offset(cx, h * 0.37f)
        )
        drawArc(
            color = Color(0xFF8E8E93),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - s * 0.25f, h * 0.53f),
            size = Size(s * 0.50f, s * 0.44f)
        )
    }
}

@Composable
private fun CameraIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFEBEBF0), Color(0xFFAEAEB2))
            )
        )

        // Top viewfinder bump
        drawRoundRect(
            color = Color(0xFF1C1C1E),
            topLeft = Offset(w * 0.34f, h * 0.24f),
            size = Size(w * 0.32f, h * 0.14f),
            cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
        )

        // Camera body
        drawRoundRect(
            color = Color(0xFF1C1C1E),
            topLeft = Offset(w * 0.15f, h * 0.31f),
            size = Size(w * 0.70f, h * 0.46f),
            cornerRadius = CornerRadius(s * 0.09f, s * 0.09f)
        )

        val lensCenter = Offset(w * 0.5f, h * 0.55f)
        drawCircle(color = Color(0xFF636366), radius = s * 0.155f, center = lensCenter)
        drawCircle(color = Color(0xFF0A0A0C), radius = s * 0.125f, center = lensCenter)
        drawCircle(
            brush = Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF1C1C1E))),
            radius = s * 0.075f,
            center = lensCenter
        )
        // Amber flash dot
        drawCircle(
            color = Color(0xFFFFD60A),
            radius = s * 0.028f,
            center = Offset(w * 0.74f, h * 0.40f)
        )
    }
}

@Composable
private fun PhotosIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val s = size.minDimension
        drawRect(Color.White)

        val petalColors = listOf(
            Color(0xFFFF9500),
            Color(0xFFFFCC00),
            Color(0xFF7AD626),
            Color(0xFF34C759),
            Color(0xFF32ADE6),
            Color(0xFF007AFF),
            Color(0xFFAF52DE),
            Color(0xFFFF2D55)
        )

        petalColors.forEachIndexed { idx, color ->
            rotate(degrees = idx * 45f, pivot = center) {
                drawRoundRect(
                    color = color.copy(alpha = 0.86f),
                    topLeft = Offset(center.x - s * 0.095f, center.y - s * 0.39f),
                    size = Size(s * 0.19f, s * 0.31f),
                    cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
                )
            }
        }
    }
}

@Composable
private fun MailIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1D7CF2), Color(0xFF63CBFF))
            )
        )

        val left = w * 0.17f
        val top = h * 0.29f
        val rectW = w * 0.66f
        val rectH = h * 0.42f

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(rectW, rectH),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f)
        )

        // Envelope V crease
        val flap = Path().apply {
            moveTo(left + s * 0.02f, top + s * 0.02f)
            lineTo(w * 0.5f, top + rectH * 0.58f)
            lineTo(left + rectW - s * 0.02f, top + s * 0.02f)
        }
        drawPath(
            path = flap,
            color = Color(0xFF288AF4),
            style = Stroke(
                width = (s * 0.032f).coerceAtLeast(1.2f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun MapsIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(Color(0xFFF6F2E9))

        // Mint park quadrant
        drawRect(
            color = Color(0xFF8BE28B),
            topLeft = Offset(0f, 0f),
            size = Size(w * 0.46f, h * 0.48f)
        )
        // Coral building block
        drawRect(
            color = Color(0xFFFFD57A),
            topLeft = Offset(w * 0.56f, 0f),
            size = Size(w * 0.44f, h * 0.42f)
        )
        // Highway road bands
        drawLine(
            color = Color(0xFFFFFFFF),
            start = Offset(0f, h * 0.50f),
            end = Offset(w, h * 0.50f),
            strokeWidth = (s * 0.10f).coerceAtLeast(2f)
        )
        drawLine(
            color = Color(0xFF007AFF),
            start = Offset(w * 0.50f, 0f),
            end = Offset(w * 0.50f, h),
            strokeWidth = (s * 0.12f).coerceAtLeast(2f)
        )

        // Blue navigation badge
        val navCenter = Offset(w * 0.50f, h * 0.58f)
        drawCircle(color = Color.White, radius = s * 0.21f, center = navCenter)
        drawCircle(color = Color(0xFF007AFF), radius = s * 0.17f, center = navCenter)
        val arrow = Path().apply {
            moveTo(navCenter.x, navCenter.y - s * 0.09f)
            lineTo(navCenter.x + s * 0.075f, navCenter.y + s * 0.07f)
            lineTo(navCenter.x, navCenter.y + s * 0.035f)
            lineTo(navCenter.x - s * 0.075f, navCenter.y + s * 0.07f)
            close()
        }
        drawPath(arrow, color = Color.White)
    }
}

@Composable
private fun CalendarIosIcon(deviceStatus: DeviceStatus) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        val compact = maxWidth < 36.dp
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = if (compact) 1.dp else 4.dp)
        ) {
            Text(
                text = deviceStatus.dayOfWeekShort,
                color = Color(0xFFFF3B30),
                fontSize = if (compact) 5.sp else 10.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = if (compact) 6.sp else 11.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = deviceStatus.dayNumber,
                color = Color(0xFF1C1C1E),
                fontSize = if (compact) 10.sp else 27.sp,
                fontWeight = FontWeight.Light,
                lineHeight = if (compact) 11.sp else 29.sp
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ClockIosIcon(deviceStatus: DeviceStatus) {
    var tickSec by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.SECOND)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            tickSec = Calendar.getInstance().get(Calendar.SECOND)
        }
    }

    val cal = Calendar.getInstance()
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = tickSec
    val _tickKey = deviceStatus.timeFormatted

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val s = size.minDimension
        drawRect(Color(0xFF1C1C1E))
        drawCircle(color = Color.White, radius = s * 0.42f, center = center)

        // 12 hour markers
        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val r1 = s * 0.34f
            val r2 = s * 0.39f
            drawLine(
                color = Color(0xFF1C1C1E),
                start = Offset(center.x + (r1 * cos(angle)).toFloat(), center.y + (r1 * sin(angle)).toFloat()),
                end = Offset(center.x + (r2 * cos(angle)).toFloat(), center.y + (r2 * sin(angle)).toFloat()),
                strokeWidth = (s * 0.022f).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = (hour + minute / 60f) * 30f
        rotate(hourAngle, pivot = center) {
            drawLine(
                color = Color(0xFF1C1C1E),
                start = center,
                end = Offset(center.x, center.y - s * 0.22f),
                strokeWidth = (s * 0.042f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round
            )
        }

        // Minute hand
        val minuteAngle = minute * 6f
        rotate(minuteAngle, pivot = center) {
            drawLine(
                color = Color(0xFF1C1C1E),
                start = center,
                end = Offset(center.x, center.y - s * 0.32f),
                strokeWidth = (s * 0.030f).coerceAtLeast(1.2f),
                cap = StrokeCap.Round
            )
        }

        // Orange second hand
        val secondAngle = second * 6f
        rotate(secondAngle, pivot = center) {
            drawLine(
                color = Color(0xFFFF9500),
                start = Offset(center.x, center.y + s * 0.06f),
                end = Offset(center.x, center.y - s * 0.35f),
                strokeWidth = (s * 0.016f).coerceAtLeast(0.8f),
                cap = StrokeCap.Round
            )
        }

        drawCircle(color = Color(0xFFFF9500), radius = s * 0.032f, center = center)
    }
}

@Composable
private fun NotesIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(Color.White)

        // Yellow top band
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFD60A), Color(0xFFFFB300))),
            topLeft = Offset.Zero,
            size = Size(w, h * 0.28f)
        )

        // Horizontal ruled lines
        val linePositions = listOf(0.42f, 0.58f, 0.74f, 0.90f)
        linePositions.forEach { yFrac ->
            drawLine(
                color = Color(0xFFD1D1D6),
                start = Offset(0f, h * yFrac),
                end = Offset(w, h * yFrac),
                strokeWidth = (s * 0.018f).coerceAtLeast(0.8f)
            )
        }
    }
}

@Composable
private fun FilesIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(Color.White)

        // Folder back tab
        drawRoundRect(
            color = Color(0xFF007AFF),
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.32f, h * 0.18f),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f)
        )
        // Folder main body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF54C7FC), Color(0xFF0A84FF))),
            topLeft = Offset(w * 0.16f, h * 0.32f),
            size = Size(w * 0.68f, h * 0.44f),
            cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
        )
    }
}

@Composable
private fun CalculatorIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(Color(0xFF1C1C1E))

        // Display area
        drawRoundRect(
            color = Color(0xFF2C2C2E),
            topLeft = Offset(w * 0.16f, h * 0.14f),
            size = Size(w * 0.68f, h * 0.20f),
            cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
        )

        val btnR = s * 0.075f
        val xs = listOf(0.24f, 0.50f, 0.76f)
        val ys = listOf(0.49f, 0.67f, 0.85f)
        ys.forEachIndexed { r, y ->
            xs.forEachIndexed { c, x ->
                val color = if (c == 2) Color(0xFFFF9F0A) else Color(0xFF505054)
                drawCircle(
                    color = color,
                    radius = btnR,
                    center = Offset(w * x, h * y)
                )
            }
        }
    }
}

@Composable
private fun SettingsIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFB5B5BA), Color(0xFF636366))
            )
        )

        // Outer gear teeth
        for (i in 0 until 12) {
            rotate(i * 30f, pivot = center) {
                drawRoundRect(
                    color = Color(0xFF2C2C2E),
                    topLeft = Offset(center.x - s * 0.045f, center.y - s * 0.40f),
                    size = Size(s * 0.09f, s * 0.14f),
                    cornerRadius = CornerRadius(s * 0.02f, s * 0.02f)
                )
            }
        }

        drawCircle(
            color = Color(0xFF3A3A3C),
            radius = s * 0.31f,
            center = center
        )
        drawCircle(
            color = Color(0xFFE5E5EA),
            radius = s * 0.24f,
            center = center,
            style = Stroke(width = (s * 0.045f).coerceAtLeast(1.5f))
        )
        // Spokes
        for (i in 0 until 3) {
            rotate(i * 60f, pivot = center) {
                drawLine(
                    color = Color(0xFF8E8E93),
                    start = Offset(center.x, center.y - s * 0.22f),
                    end = Offset(center.x, center.y + s * 0.22f),
                    strokeWidth = (s * 0.035f).coerceAtLeast(1.2f)
                )
            }
        }
        drawCircle(color = Color(0xFF2C2C2E), radius = s * 0.11f, center = center)
    }
}

@Composable
private fun MusicIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFA586A), Color(0xFFFA233B))
            )
        )

        val stemW = (s * 0.075f).coerceAtLeast(1.4f)
        // Note heads
        drawOval(
            color = Color.White,
            topLeft = Offset(w * 0.23f, h * 0.61f),
            size = Size(w * 0.20f, h * 0.16f)
        )
        drawOval(
            color = Color.White,
            topLeft = Offset(w * 0.55f, h * 0.55f),
            size = Size(w * 0.20f, h * 0.16f)
        )
        // Stems
        drawLine(
            color = Color.White,
            start = Offset(w * 0.40f, h * 0.67f),
            end = Offset(w * 0.40f, h * 0.27f),
            strokeWidth = stemW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.72f, h * 0.61f),
            end = Offset(w * 0.72f, h * 0.21f),
            strokeWidth = stemW,
            cap = StrokeCap.Round
        )
        // Top beam
        drawLine(
            color = Color.White,
            start = Offset(w * 0.40f, h * 0.27f),
            end = Offset(w * 0.72f, h * 0.21f),
            strokeWidth = (s * 0.11f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun VoiceMemosIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(Color(0xFF0A0A0C))

        val heights = listOf(0.14f, 0.28f, 0.48f, 0.34f, 0.62f, 0.44f, 0.24f, 0.14f)
        val barW = (s * 0.048f).coerceAtLeast(1f)
        heights.forEachIndexed { idx, frac ->
            val x = w * (0.17f + idx * 0.094f)
            val halfH = h * frac * 0.5f
            drawLine(
                color = if (idx == 4) Color(0xFFFF3B30) else Color.White,
                start = Offset(x, h * 0.5f - halfH),
                end = Offset(x, h * 0.5f + halfH),
                strokeWidth = barW,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TvIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF2C2C2E), Color(0xFF000000))
            )
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF32ADE6), Color(0xFF5E5CE6))),
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.44f),
            cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
        )
        val play = Path().apply {
            moveTo(w * 0.43f, h * 0.36f)
            lineTo(w * 0.62f, h * 0.46f)
            lineTo(w * 0.43f, h * 0.56f)
            close()
        }
        drawPath(play, color = Color.White)
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(w * 0.34f, h * 0.77f),
            end = Offset(w * 0.66f, h * 0.77f),
            strokeWidth = (s * 0.05f).coerceAtLeast(1.4f),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun WeatherIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF196FE8), Color(0xFF66C7FF))
            )
        )
        // Golden sun
        drawCircle(
            color = Color(0xFFFFD60A),
            radius = s * 0.16f,
            center = Offset(w * 0.38f, h * 0.38f)
        )
        // White puffy cloud
        drawCircle(color = Color.White.copy(alpha = 0.96f), radius = s * 0.16f, center = Offset(w * 0.50f, h * 0.50f))
        drawCircle(color = Color.White.copy(alpha = 0.96f), radius = s * 0.13f, center = Offset(w * 0.35f, h * 0.56f))
        drawCircle(color = Color.White.copy(alpha = 0.96f), radius = s * 0.13f, center = Offset(w * 0.65f, h * 0.56f))
        drawRoundRect(
            color = Color.White.copy(alpha = 0.96f),
            topLeft = Offset(w * 0.25f, h * 0.52f),
            size = Size(w * 0.50f, h * 0.17f),
            cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
        )
    }
}

@Composable
private fun HealthIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Color.White)

        val heart = Path().apply {
            moveTo(w * 0.64f, h * 0.54f)
            cubicTo(w * 0.44f, h * 0.40f, w * 0.44f, h * 0.22f, w * 0.56f, h * 0.22f)
            cubicTo(w * 0.61f, h * 0.22f, w * 0.64f, h * 0.26f, w * 0.64f, h * 0.28f)
            cubicTo(w * 0.64f, h * 0.26f, w * 0.67f, h * 0.22f, w * 0.72f, h * 0.22f)
            cubicTo(w * 0.84f, h * 0.22f, w * 0.84f, h * 0.40f, w * 0.64f, h * 0.54f)
            close()
        }
        drawPath(
            path = heart,
            brush = Brush.verticalGradient(listOf(Color(0xFFFF5E7E), Color(0xFFFF2D55)))
        )
    }
}

@Composable
private fun TranslateIosIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1C2538), Color(0xFF111827))
            )
        )
        drawRoundRect(
            color = Color(0xFF32ADE6),
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.44f, h * 0.36f),
            cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.40f, h * 0.42f),
            size = Size(w * 0.44f, h * 0.36f),
            cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
        )
    }
}
