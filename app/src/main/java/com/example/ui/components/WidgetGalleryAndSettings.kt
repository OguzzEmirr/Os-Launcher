package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppItem
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.IconFinish
import com.example.model.IconPackSource
import com.example.model.IconShapeOption
import com.example.model.ImportedIconPack
import com.example.model.LauncherPreferences
import com.example.model.LauncherWallpapers
import com.example.model.LockClockStyle
import com.example.model.LockClockTint
import com.example.model.LockNotificationMode
import com.example.model.WidgetType
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosRed
import com.example.ui.theme.IosTeal
import com.example.ui.theme.VipGoldDeep
import com.example.ui.theme.VipGoldLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetGallerySheet(
    deviceStatus: DeviceStatus,
    preferences: LauncherPreferences,
    onAddWidget: (WidgetType) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("widget_gallery_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.widgets_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.widgets_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(WidgetType.entries) { widgetType ->
                    val widgetTitle = stringResource(widgetType.displayNameRes)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .clickable { onAddWidget(widgetType) }
                            .padding(14.dp)
                            .testTag("gallery_add_${widgetType.name.lowercase()}"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = widgetTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(widgetType.descriptionRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = stringResource(R.string.add_widget_cd_fmt, widgetTitle),
                                tint = IosBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(if (widgetType.isWide) 1f else 0.52f)
                        ) {
                            HomeWidgetCard(
                                widgetType = widgetType,
                                deviceStatus = deviceStatus,
                                quickNotes = preferences.quickNotes,
                                focusModeEnabled = preferences.focusModeEnabled,
                                glassStyle = preferences.glassStyle,
                                isEditMode = false,
                                onLongClick = {},
                                onRemoveClick = {},
                                onToggleFocusMode = {},
                                onOpenControlCenter = {},
                                onToggleNote = {},
                                onAddNote = {},
                                onDeleteNote = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherSettingsSheet(
    preferences: LauncherPreferences,
    installedApps: List<AppItem>,
    availableIconPacks: List<ImportedIconPack>,
    customIconBitmaps: Map<String, ImageBitmap>,
    deviceStatus: DeviceStatus,
    onOpenVipPaywall: () -> Unit,
    onSelectPresetWallpaper: (String) -> Unit,
    onPickCustomPhoto: () -> Unit,
    onSetGlassStyle: (GlassStyle) -> Unit,
    onSetIconFinish: (IconFinish) -> Unit,
    onSetGlobalIconShape: (IconShapeOption) -> Unit,
    onImportZipIconPack: () -> Unit,
    onImportImagesPack: () -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onDeleteIconPack: (String) -> Unit,
    onCustomizeApp: (String) -> Unit,
    onClearLauncherCache: () -> Unit,
    onOpenStorageManager: () -> Unit,
    onSetShowLabels: (Boolean) -> Unit,
    onSetUseIosIcons: (Boolean) -> Unit,
    onSetUseIosNames: (Boolean) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onEnterEditMode: () -> Unit,
    onResetLayout: () -> Unit,
    onSetLockScreenEnabled: (Boolean) -> Unit,
    onSetLockClockStyle: (LockClockStyle) -> Unit,
    onSetLockClockTint: (LockClockTint) -> Unit,
    onSetLockNotificationMode: (LockNotificationMode) -> Unit,
    onSetShowLockScreenWidgets: (Boolean) -> Unit,
    onSetLockPasscode: (String?) -> Unit,
    onLockScreenNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isVip = preferences.isVipUnlocked

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("launcher_settings_sheet")
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // VIP Lifetime Upgrade / Status Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                if (isVip) {
                                    listOf(IosGreen.copy(alpha = 0.22f), VipGoldDeep.copy(alpha = 0.16f))
                                } else {
                                    listOf(VipGoldDeep.copy(alpha = 0.28f), VipGoldLight.copy(alpha = 0.18f))
                                }
                            )
                        )
                        .border(
                            1.2.dp,
                            if (isVip) IosGreen.copy(alpha = 0.55f) else VipGoldDeep.copy(alpha = 0.72f),
                            RoundedCornerShape(22.dp)
                        )
                        .clickable { onOpenVipPaywall() }
                        .padding(16.dp)
                        .testTag("vip_settings_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VipGoldLight, VipGoldDeep))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = stringResource(R.string.vip_badge),
                            tint = Color(0xFF1A1200),
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.vip_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            VipCrownBadge(compact = true)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                if (isVip) R.string.vip_card_subtitle_unlocked
                                else R.string.vip_card_subtitle_locked
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isVip) IosGreen else VipGoldDeep)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isVip) R.string.vip_manage_button else R.string.vip_upgrade_button
                            ),
                            color = if (isVip) Color.White else Color(0xFF1A1200),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Default Home Launcher Status Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (deviceStatus.isDefaultLauncher) IosGreen.copy(alpha = 0.14f)
                            else IosBlue.copy(alpha = 0.14f)
                        )
                        .border(
                            1.dp,
                            if (deviceStatus.isDefaultLauncher) IosGreen.copy(alpha = 0.45f)
                            else IosBlue.copy(alpha = 0.45f),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onSetDefaultLauncher() }
                        .padding(16.dp)
                        .testTag("set_default_launcher_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (deviceStatus.isDefaultLauncher) IosGreen else IosBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (deviceStatus.isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                if (deviceStatus.isDefaultLauncher) R.string.active_default_launcher
                                else R.string.set_default_launcher
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (deviceStatus.isDefaultLauncher) R.string.active_default_launcher_sub
                                else R.string.set_default_launcher_sub
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Lock Screen & Face ID Card
            item {
                var pinDraft by remember(preferences.lockPasscode) {
                    mutableStateOf(preferences.lockPasscode.orEmpty())
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = IosBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.lock_screen_face_id_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onLockScreenNow()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("settings_lock_screen_now_button")
                        ) {
                            Text(stringResource(R.string.lock_now_button), maxLines = 1)
                        }
                    }

                    SettingsToggleRow(
                        title = stringResource(R.string.show_lock_screen_launch),
                        subtitle = stringResource(R.string.show_lock_screen_launch_sub),
                        checked = preferences.lockScreenEnabled,
                        onCheckedChange = onSetLockScreenEnabled
                    )

                    SettingsToggleRow(
                        title = stringResource(R.string.lock_screen_widgets),
                        subtitle = stringResource(R.string.lock_screen_widgets_sub),
                        checked = preferences.showLockScreenWidgets,
                        onCheckedChange = onSetShowLockScreenWidgets
                    )

                    Text(
                        text = stringResource(R.string.clock_font_style),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LockClockStyle.entries, key = { it.name }) { style ->
                            val selected = preferences.lockClockStyle == style
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) IosBlue
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { onSetLockClockStyle(style) }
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LockClockTint.entries.forEach { tint ->
                                val selected = preferences.lockClockTint == tint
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
                                                else -> Color.Gray.copy(alpha = 0.45f)
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable { onSetLockClockTint(tint) }
                                )
                            }
                            if (!isVip) {
                                VipCrownBadge(
                                    compact = true,
                                    modifier = Modifier.clickable { onOpenVipPaywall() }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LockNotificationMode.entries.forEach { mode ->
                                val selected = preferences.lockNotificationMode == mode
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) IosBlue
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { onSetLockNotificationMode(mode) }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { next ->
                                val digits = next.filter { it.isDigit() }.take(4)
                                pinDraft = digits
                            },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(stringResource(R.string.optional_passcode_label))
                                    if (!isVip) VipCrownBadge(compact = true)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (pinDraft.length == 4) {
                                    onSetLockPasscode(pinDraft)
                                }
                            },
                            enabled = pinDraft.length == 4,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.save_button))
                        }
                        if (preferences.lockPasscode != null) {
                            OutlinedButton(
                                onClick = {
                                    pinDraft = ""
                                    onSetLockPasscode(null)
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(stringResource(R.string.off_button))
                            }
                        }
                    }
                }
            }

            // Custom Icon Packs & Per-App Shapes Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.icon_packs_shapes_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isVip) {
                            VipCrownBadge(
                                compact = true,
                                modifier = Modifier.clickable { onOpenVipPaywall() }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onImportZipIconPack,
                            colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_zip_pack_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderZip,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.import_zip_pack),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onImportImagesPack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_images_pack_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.import_images_pack),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Active Pack Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val isDefaultActive = preferences.activeIconPackId == null
                        PackSelectionRow(
                            title = stringResource(
                                if (preferences.useIosIcons) R.string.builtin_ios_pack
                                else R.string.system_android_icons
                            ),
                            subtitle = stringResource(R.string.default_icon_set_sub),
                            selected = isDefaultActive,
                            canDelete = false,
                            showVipBadge = false,
                            onSelect = { onSelectIconPack(null) },
                            onDelete = {}
                        )
                        availableIconPacks.forEach { pack ->
                            val selected = preferences.activeIconPackId == pack.id
                            val kindLabel = when (pack.sourceType) {
                                IconPackSource.ZIP_ARCHIVE -> stringResource(
                                    R.string.pack_zip_fmt,
                                    pack.allIconEntries.size
                                )
                                IconPackSource.IMAGE_COLLECTION -> stringResource(
                                    R.string.pack_images_fmt,
                                    pack.allIconEntries.size
                                )
                                IconPackSource.INSTALLED_APP -> stringResource(
                                    R.string.pack_installed_fmt,
                                    pack.allIconEntries.size
                                )
                            }
                            PackSelectionRow(
                                title = pack.name,
                                subtitle = kindLabel,
                                selected = selected,
                                canDelete = pack.sourceType != IconPackSource.INSTALLED_APP,
                                showVipBadge = !isVip,
                                onSelect = { onSelectIconPack(pack.id) },
                                onDelete = { onDeleteIconPack(pack.id) }
                            )
                        }
                    }

                    // Global Icon Shape Row
                    Text(
                        text = stringResource(R.string.global_icon_shape),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IconShapeOption.entries, key = { it.name }) { option ->
                            val selected = preferences.globalIconShape == option
                            val shape = shapeForIconOption(option, option)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) IosBlue.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 0.5.dp,
                                        color = if (selected) IosBlue else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSetGlobalIconShape(option) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("global_shape_${option.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(shape)
                                        .background(
                                            if (selected) IosBlue
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                        )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = stringResource(option.displayNameRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) IosBlue else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (option.isVipOnly && !isVip) {
                                        VipCrownBadge(compact = true)
                                    }
                                }
                            }
                        }
                    }

                    // Quick Individual App Customizer Picker
                    if (installedApps.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = IosBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.tap_app_customize_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(installedApps.take(24), key = { it.componentKey }) { app ->
                                val cust = preferences.appCustomizations[app.componentKey]
                                val shape = shapeForIconOption(cust?.iconShape, preferences.globalIconShape)
                                val label = resolveDisplayLabel(app, preferences.useIosIcons, preferences.useIosNames, cust)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(58.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onDismiss()
                                            onCustomizeApp(app.componentKey)
                                        }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(shape)
                                    ) {
                                        AppSquircleGraphic(
                                            app = app,
                                            useIosIcons = preferences.useIosIcons,
                                            iconFinish = preferences.iconFinish,
                                            glassStyle = preferences.glassStyle,
                                            shape = shape,
                                            customIconBitmap = customIconBitmaps[app.componentKey],
                                            customization = cust,
                                            deviceStatus = deviceStatus
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Phone Storage & Cleanup Card
            item {
                val ratio = if (deviceStatus.storageTotalGb > 0f) {
                    (deviceStatus.storageUsedGb / deviceStatus.storageTotalGb).coerceIn(0f, 1f)
                } else 0.35f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = IosTeal,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.phone_storage_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = stringResource(R.string.storage_free_fmt, deviceStatus.storageFreeGb),
                            style = MaterialTheme.typography.labelMedium,
                            color = IosTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(IosBlue, IosTeal)))
                        )
                    }

                    Text(
                        text = stringResource(
                            R.string.storage_detail_fmt,
                            deviceStatus.storageUsedGb,
                            deviceStatus.storageTotalGb,
                            deviceStatus.launcherFootprintMb,
                            deviceStatus.launcherCacheMb
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearLauncherCache,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.clear_cache_button), maxLines = 1)
                        }
                        Button(
                            onClick = onOpenStorageManager,
                            colors = ButtonDefaults.buttonColors(containerColor = IosTeal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_storage_manager_button")
                        ) {
                            Text(stringResource(R.string.free_up_space), maxLines = 1)
                        }
                    }
                }
            }

            // Wallpaper Gallery
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.wallpapers_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(IosBlue.copy(alpha = 0.14f))
                                .clickable { onPickCustomPhoto() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("pick_custom_wallpaper_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = stringResource(R.string.choose_photo),
                                tint = IosBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.choose_photo),
                                color = IosBlue,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!isVip) {
                                VipCrownBadge(compact = true)
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (preferences.customWallpaperUri != null) {
                            item(key = "custom_uri") {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(86.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(9f / 16f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(3.dp, IosBlue, RoundedCornerShape(16.dp))
                                    ) {
                                        AsyncImage(
                                            model = preferences.customWallpaperUri,
                                            contentDescription = stringResource(R.string.wallpaper_custom),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.wallpaper_custom),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IosBlue
                                    )
                                }
                            }
                        }

                        items(LauncherWallpapers.presets, key = { it.id }) { preset ->
                            val isSelected = preferences.customWallpaperUri == null &&
                                preferences.selectedWallpaperId == preset.id
                            val title = stringResource(preset.titleRes)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(86.dp)
                                    .clickable { onSelectPresetWallpaper(preset.id) }
                                    .testTag("wallpaper_preset_${preset.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(9f / 16f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .then(
                                            if (isSelected) Modifier.border(3.dp, IosBlue, RoundedCornerShape(16.dp))
                                            else Modifier
                                        )
                                ) {
                                    Image(
                                        painter = painterResource(id = preset.drawableRes),
                                        contentDescription = title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (preset.isVipOnly && !isVip) {
                                        VipCrownBadge(
                                            compact = true,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) IosBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Liquid Glass Style & Icon Finish Selectors
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.liquid_glass_material),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassStyle.entries.forEach { style ->
                            val selected = preferences.glassStyle == style
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) IosBlue
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { onSetGlassStyle(style) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .testTag("glass_style_${style.name.lowercase()}")
                            ) {
                                Text(
                                    text = stringResource(style.shortNameRes),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                if (style.isVipOnly && !isVip) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VipCrownBadge(compact = true)
                                }
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.icon_finish_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconFinish.entries.forEach { finish ->
                            val selected = preferences.iconFinish == finish
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) IosBlue
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { onSetIconFinish(finish) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp)
                                    .testTag("icon_finish_${finish.name.lowercase()}")
                            ) {
                                Text(
                                    text = stringResource(finish.displayNameRes),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                if (finish.isVipOnly && !isVip) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    VipCrownBadge(compact = true)
                                }
                            }
                        }
                    }

                    SettingsToggleRow(
                        title = stringResource(R.string.ios_icon_pack_title),
                        subtitle = stringResource(R.string.ios_icon_pack_sub),
                        checked = preferences.useIosIcons,
                        onCheckedChange = onSetUseIosIcons
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.ios_app_names_title),
                        subtitle = stringResource(R.string.ios_app_names_sub),
                        checked = preferences.useIosNames,
                        onCheckedChange = onSetUseIosNames
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.show_app_labels_title),
                        subtitle = stringResource(R.string.show_app_labels_sub),
                        checked = preferences.showIconLabels,
                        onCheckedChange = onSetShowLabels
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = stringResource(R.string.home_grid_density),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.icons_per_row_fmt, preferences.gridColumns),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 5).forEach { cols ->
                                val selected = preferences.gridColumns == cols
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) IosBlue
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { onSetGridColumns(cols) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.grid_cols_fmt, cols),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenWidgetGallery()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.add_widget_button))
                    }
                    Button(
                        onClick = {
                            onDismiss()
                            onEnterEditMode()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.edit_home_button))
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IosRed.copy(alpha = 0.12f))
                        .clickable { onResetLayout() }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("reset_home_layout_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.reset_home_layout),
                        tint = IosRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.reset_home_layout),
                        color = IosRed,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PackSelectionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    canDelete: Boolean,
    showVipBadge: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) IosBlue.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = if (selected) 1.2.dp else 0.5.dp,
                color = if (selected) IosBlue else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onSelect() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) IosBlue else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (showVipBadge) {
                    VipCrownBadge(compact = true)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.active_pack_cd),
                    tint = IosBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_pack_cd),
                        tint = IosRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
