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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.IconPackRepository
import com.example.model.AppCustomization
import com.example.model.AppItem
import com.example.model.CustomIconSource
import com.example.model.DeviceStatus
import com.example.model.GlassStyle
import com.example.model.IconFinish
import com.example.model.IconShapeOption
import com.example.model.ImportedIconPack
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCustomizeSheet(
    app: AppItem,
    customization: AppCustomization?,
    customIconBitmap: ImageBitmap?,
    globalIconShape: IconShapeOption,
    useIosIcons: Boolean,
    useIosNames: Boolean,
    iconFinish: IconFinish,
    glassStyle: GlassStyle,
    isVipUnlocked: Boolean,
    deviceStatus: DeviceStatus,
    availablePacks: List<ImportedIconPack>,
    iconPackRepository: IconPackRepository,
    onOpenVipPaywall: () -> Unit,
    onUpdateLabel: (String?) -> Unit,
    onUpdateShape: (IconShapeOption?) -> Unit,
    onPickCustomIconPhoto: () -> Unit,
    onSelectCustomSource: (CustomIconSource?) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameDraft by remember(app.componentKey, customization?.customLabel) {
        mutableStateOf(customization?.customLabel.orEmpty())
    }
    var selectedPackId by remember(availablePacks) {
        mutableStateOf(availablePacks.firstOrNull()?.id)
    }

    val effectiveShape = shapeForIconOption(customization?.iconShape, globalIconShape)
    val previewLabel = resolveDisplayLabel(app, useIosIcons, useIosNames, customization)
    val activeShapeName = stringResource((customization?.iconShape ?: globalIconShape).displayNameRes)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("app_customize_sheet")
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.customize_app_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onResetAll) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.reset_all_button),
                            tint = IosRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.reset_all_button), color = IosRed)
                    }
                }
            }

            // Live Icon & Name Preview Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(10.dp, effectiveShape, clip = false)
                            .clip(effectiveShape)
                    ) {
                        AppSquircleGraphic(
                            app = app,
                            useIosIcons = useIosIcons,
                            iconFinish = iconFinish,
                            glassStyle = glassStyle,
                            shape = effectiveShape,
                            customIconBitmap = customIconBitmap,
                            customization = customization,
                            deviceStatus = deviceStatus
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = previewLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.shape_label_fmt, activeShapeName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Rename App
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.app_name_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = {
                                nameDraft = it
                                onUpdateLabel(it)
                            },
                            placeholder = { Text(app.label) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customize_app_name_input")
                        )
                        if (!customization?.customLabel.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    nameDraft = ""
                                    onUpdateLabel(null)
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(stringResource(R.string.default_button))
                            }
                        }
                    }
                }
            }

            // Individual Icon Shape Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.icon_shape_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item(key = "shape_global") {
                            val selected = customization?.iconShape == null
                            ShapePreviewChip(
                                label = stringResource(
                                    R.string.shape_global_fmt,
                                    stringResource(globalIconShape.displayNameRes)
                                ),
                                shape = shapeForIconOption(null, globalIconShape),
                                selected = selected,
                                showVipBadge = false,
                                onClick = { onUpdateShape(null) }
                            )
                        }
                        items(IconShapeOption.entries, key = { it.name }) { option ->
                            val selected = customization?.iconShape == option
                            ShapePreviewChip(
                                label = stringResource(option.displayNameRes),
                                shape = shapeForIconOption(option, globalIconShape),
                                selected = selected,
                                showVipBadge = option.isVipOnly && !isVipUnlocked,
                                onClick = { onUpdateShape(option) }
                            )
                        }
                    }
                }
            }

            // Custom Icon Artwork Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.icon_artwork_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!isVipUnlocked) {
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
                            onClick = onPickCustomIconPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customize_pick_icon_photo")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.choose_photo))
                        }
                        OutlinedButton(
                            onClick = { onSelectCustomSource(null) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.default_icon_button))
                        }
                    }
                }
            }

            // Built-in iOS Icon Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = IosBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.assign_builtin_ios_icon),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isVipUnlocked) {
                            VipCrownBadge(
                                compact = true,
                                modifier = Modifier.clickable { onOpenVipPaywall() }
                            )
                        }
                    }
                    val builtinKinds = remember { IosIconKind.entries.filter { it != IosIconKind.NATIVE } }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(builtinKinds, key = { it.name }) { kind ->
                            val isSelected = (customization?.customIconSource as? CustomIconSource.BuiltinIosKind)?.kindName == kind.name
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectCustomSource(CustomIconSource.BuiltinIosKind(kind.name))
                                    }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(effectiveShape)
                                        .then(
                                            if (isSelected) Modifier.border(2.5.dp, IosBlue, effectiveShape)
                                            else Modifier
                                        )
                                ) {
                                    IosBuiltinIconGraphic(kind = kind, deviceStatus = deviceStatus)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(kind.displayNameRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) IosBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Pick from Imported Icon Packs (if any imported)
            if (availablePacks.isNotEmpty()) {
                item {
                    val activePack = availablePacks.firstOrNull { it.id == selectedPackId }
                        ?: availablePacks.first()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.pick_from_custom_packs),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isVipUnlocked) {
                                VipCrownBadge(
                                    compact = true,
                                    modifier = Modifier.clickable { onOpenVipPaywall() }
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availablePacks, key = { it.id }) { pack ->
                                val selected = pack.id == activePack.id
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) IosBlue
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { selectedPackId = pack.id }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.pack_count_fmt,
                                            pack.name,
                                            pack.allIconEntries.size
                                        ),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(activePack.allIconEntries.take(60), key = { "${activePack.id}_${it.key}" }) { entry ->
                                val bmp = remember(activePack.id, entry.resourceRef) {
                                    iconPackRepository.loadPackEntryBitmap(activePack, entry.resourceRef)
                                }
                                val isSelected = (customization?.customIconSource as? CustomIconSource.PackEntry)?.let {
                                    it.packId == activePack.id && it.entryKey == entry.key
                                } == true
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(64.dp)
                                        .clickable {
                                            onSelectCustomSource(
                                                CustomIconSource.PackEntry(activePack.id, entry.key)
                                            )
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(effectiveShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .then(
                                                if (isSelected) Modifier.border(2.5.dp, IosBlue, effectiveShape)
                                                else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = entry.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.displayName,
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
            }
        }
    }
}

@Composable
private fun ShapePreviewChip(
    label: String,
    shape: androidx.compose.ui.graphics.Shape,
    selected: Boolean,
    showVipBadge: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) IosBlue.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
            .border(
                width = if (selected) 1.5.dp else 0.5.dp,
                color = if (selected) IosBlue else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(shape)
                .background(if (selected) IosBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) IosBlue else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            if (showVipBadge) {
                VipCrownBadge(compact = true)
            }
        }
    }
}
