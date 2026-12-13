package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShapeLine
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BillingAvailability
import com.example.data.BillingUiState
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.VipGoldDeep
import com.example.ui.theme.VipGoldLight

@Composable
fun VipCrownBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(listOf(VipGoldLight, VipGoldDeep))
            )
            .padding(
                horizontal = if (compact) 7.dp else 10.dp,
                vertical = if (compact) 2.dp else 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = stringResource(R.string.vip_badge),
            tint = Color(0xFF1C1400),
            modifier = Modifier.size(if (compact) 11.dp else 14.dp)
        )
        Text(
            text = stringResource(if (compact) R.string.vip_badge else R.string.vip_lifetime_badge),
            color = Color(0xFF1C1400),
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipPaywallSheet(
    isVipUnlocked: Boolean,
    billing: BillingUiState,
    onDismiss: () -> Unit,
    onPurchaseVip: () -> Unit,
    onRestorePurchase: () -> Unit,
    onRetryConnection: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F1320).copy(alpha = 0.96f),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VipCrownBadge(compact = false)
                    Text(
                        text = stringResource(R.string.vip_one_time_pill),
                        color = VipGoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_vip_paywall_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.done_button),
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Hero Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                VipGoldDeep.copy(alpha = 0.28f),
                                Color(0xFF232946).copy(alpha = 0.92f),
                                IosBlue.copy(alpha = 0.22f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                VipGoldLight.copy(alpha = 0.72f),
                                Color.White.copy(alpha = 0.16f),
                                VipGoldDeep.copy(alpha = 0.48f)
                            )
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .padding(18.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(VipGoldLight, VipGoldDeep))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFF1F1600),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.vip_sheet_title),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.vip_sheet_subtitle),
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                }
            }

            if (isVipUnlocked) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(IosGreen.copy(alpha = 0.18f))
                        .border(1.dp, IosGreen.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = IosGreen,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.vip_unlocked_banner_title),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = stringResource(R.string.vip_unlocked_banner_desc),
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // Perks list
            VipPerkRow(
                icon = Icons.Rounded.Palette,
                title = stringResource(R.string.vip_perk_icon_packs_title),
                description = stringResource(R.string.vip_perk_icon_packs_desc)
            )
            VipPerkRow(
                icon = Icons.Rounded.Wallpaper,
                title = stringResource(R.string.vip_perk_glass_wallpapers_title),
                description = stringResource(R.string.vip_perk_glass_wallpapers_desc)
            )
            VipPerkRow(
                icon = Icons.Rounded.ShapeLine,
                title = stringResource(R.string.vip_perk_shapes_artwork_title),
                description = stringResource(R.string.vip_perk_shapes_artwork_desc)
            )
            VipPerkRow(
                icon = Icons.Rounded.Lock,
                title = stringResource(R.string.vip_perk_lock_screen_title),
                description = stringResource(R.string.vip_perk_lock_screen_desc)
            )

            if (!isVipUnlocked) {
                when (billing.availability) {
                    BillingAvailability.LOADING -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = VipGoldLight
                            )
                            Text(
                                text = stringResource(R.string.vip_store_loading),
                                color = Color.White.copy(alpha = 0.86f),
                                fontSize = 13.sp
                            )
                        }
                    }
                    BillingAvailability.READY -> {
                        if (billing.isPurchasePending) {
                            StatusMessageBanner(text = stringResource(R.string.vip_purchase_pending))
                        }
                    }
                    BillingAvailability.PRODUCT_NOT_CONFIGURED -> {
                        StatusMessageBanner(text = stringResource(R.string.vip_product_not_configured))
                    }
                    BillingAvailability.PLAY_UNAVAILABLE -> {
                        StatusMessageBanner(text = stringResource(R.string.vip_billing_unavailable))
                    }
                    BillingAvailability.ERROR -> {
                        StatusMessageBanner(
                            text = billing.statusDetail ?: stringResource(R.string.vip_billing_error)
                        )
                    }
                }

                val canPurchase = billing.availability == BillingAvailability.READY && !billing.isBusy
                Button(
                    onClick = onPurchaseVip,
                    enabled = canPurchase,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VipGoldDeep,
                        contentColor = Color(0xFF1A1200),
                        disabledContainerColor = Color.White.copy(alpha = 0.14f),
                        disabledContentColor = Color.White.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("buy_vip_lifetime_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (!billing.formattedPrice.isNullOrBlank()) {
                            stringResource(R.string.vip_buy_button_fmt, billing.formattedPrice)
                        } else {
                            stringResource(R.string.vip_buy_button_generic)
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRestorePurchase,
                        enabled = !billing.isBusy,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color.White.copy(alpha = 0.24f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("restore_vip_button")
                    ) {
                        Text(
                            text = stringResource(R.string.vip_restore_button),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (billing.availability != BillingAvailability.READY) {
                        OutlinedButton(
                            onClick = onRetryConnection,
                            enabled = !billing.isBusy,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                VipGoldLight.copy(alpha = 0.45f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("retry_billing_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = VipGoldLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.vip_retry_store_button),
                                color = VipGoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IosBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("vip_done_button")
                ) {
                    Text(
                        text = stringResource(R.string.done_button),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VipPerkRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(VipGoldLight.copy(alpha = 0.25f), VipGoldDeep.copy(alpha = 0.25f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VipGoldLight,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun StatusMessageBanner(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, VipGoldLight.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}
