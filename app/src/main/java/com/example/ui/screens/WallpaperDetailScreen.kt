package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ads.AdMobPlacementPolicy
import com.example.data.AppSettings
import com.example.data.WallpaperApplyTarget
import com.example.data.WallpaperAsset
import com.example.data.WallpaperItem
import com.example.ui.components.WallpaperMediaImage
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.AmoledGradients
import com.example.ui.theme.AuroraGradientButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepGlassFill
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.frostedGlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperDetailScreen(
    wallpaper: WallpaperItem,
    isFavorite: Boolean,
    isProcessing: Boolean,
    isLoadingAd: Boolean = false,
    is2KUnlocked: Boolean = false,
    showInterstitialNotice: Boolean,
    settings: AppSettings,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onAction: (android.content.Context, WallpaperApplyTarget) -> Unit,
    onUnlock2KDownload: (android.content.Context) -> Unit = {},
    onDismissInterstitial: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var chromeVisible by remember { mutableStateOf(true) }
    var showApplySheet by remember { mutableStateOf(false) }
    val rewardedGateActive = AdMobPlacementPolicy.isRewardedAvailable(settings) && !is2KUnlocked

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { chromeVisible = !chromeVisible },
    ) {
        WallpaperMediaImage(
            imageUrl = wallpaper.imageUrl,
            resKey = wallpaper.resKey,
            assetId = wallpaper.assetId,
            contentDescription = wallpaper.title,
            assetCache = assetCache,
            onRequestAsset = onRequestAsset,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(listOf(AmoledBlack.copy(alpha = 0.85f), Color.Transparent))
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DeepGlassFill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = PureWhite,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { chromeVisible = false }
                            .testTag("detail_fullscreen_preview_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = DeepGlassFill,
                            border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VisibilityOff,
                                    contentDescription = "Hide UI for full-screen preview",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "PREVIEW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("detail_favorite_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DeepGlassFill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                                tint = if (isFavorite) VividMagenta else PureWhite,
                            )
                        }
                    }
                }

                // Frosted Glass Bottom Dock with colorful action buttons + 2K Ad Unlock
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .frostedGlassCard(cornerRadius = 26.dp, highlightColor = CyberViolet)
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NeonCyan.copy(alpha = 0.18f),
                            border = BorderStroke(0.6.dp, NeonCyan.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = wallpaper.categoryName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        if (is2KUnlocked) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonEmerald.copy(alpha = 0.2f),
                                border = BorderStroke(0.6.dp, NeonEmerald.copy(alpha = 0.6f)),
                            ) {
                                Text(
                                    text = "2K UNLOCKED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Visibility, contentDescription = null, tint = SilverText, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${wallpaper.viewsCount}", style = MaterialTheme.typography.labelSmall, color = SilverText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Download, contentDescription = null, tint = SilverText, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${wallpaper.downloadsCount}", style = MaterialTheme.typography.labelSmall, color = SilverText)
                        }
                    }

                    Text(
                        text = wallpaper.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )

                    if (wallpaper.description.isNotBlank()) {
                        Text(
                            text = wallpaper.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverText,
                            maxLines = 2,
                        )
                    }

                    if (wallpaper.tags.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(wallpaper.tags) { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(0.5.dp, CyberViolet.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SilverText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Primary Monetized 2K Ultra HD Download Button (Watch Ad to Unlock)
                    AuroraGradientButton(
                        onClick = { onUnlock2KDownload(context) },
                        enabled = !isProcessing && !isLoadingAd,
                        brush = if (rewardedGateActive) AmoledGradients.rewardGoldMagenta else AmoledGradients.emeraldCyan,
                        cornerRadius = 15.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("download_2k_rewarded_button"),
                    ) {
                        if (isLoadingAd || isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isLoadingAd) "Loading Ad..." else "Saving 2K...",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                        } else {
                            Icon(
                                imageVector = if (rewardedGateActive) Icons.Outlined.PlayCircle else Icons.Outlined.LockOpen,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (rewardedGateActive) "Watch Ad · Unlock 2K Download" else "Download 2K Ultra HD",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onAction(context, WallpaperApplyTarget.DOWNLOAD) },
                            enabled = !isProcessing && !isLoadingAd,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .testTag("download_wallpaper_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.65f)),
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Free HD", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }

                        AuroraGradientButton(
                            onClick = { showApplySheet = true },
                            enabled = !isProcessing && !isLoadingAd,
                            brush = AmoledGradients.primaryAurora,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("set_wallpaper_button"),
                        ) {
                            Icon(Icons.Outlined.Wallpaper, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set Wallpaper", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }
                    }

                    if (rewardedGateActive) {
                        Text(
                            text = "Sponsored ad supports free creators · Standard HD stays free",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    } else {
                        Text(
                            text = "Tap Preview above or the image to hide controls",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedZinc,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { chromeVisible = true }
                    .testTag("detail_exit_preview_button"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = DeepGlassFill,
                    border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.65f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = "Exit preview",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "EXIT PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                        )
                    }
                }
            }
        }
    }

    if (showApplySheet) {
        ModalBottomSheet(
            onDismissRequest = { showApplySheet = false },
            containerColor = CarbonSurface,
            contentColor = PureWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Apply Wallpaper",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
                ApplyTargetRow(Icons.Outlined.Home, "Set as Home Screen", NeonCyan) {
                    showApplySheet = false
                    onAction(context, WallpaperApplyTarget.HOME)
                }
                ApplyTargetRow(Icons.Outlined.Lock, "Set as Lock Screen", VividMagenta) {
                    showApplySheet = false
                    onAction(context, WallpaperApplyTarget.LOCK)
                }
                ApplyTargetRow(Icons.Outlined.Smartphone, "Set on Both Screens", NeonEmerald) {
                    showApplySheet = false
                    onAction(context, WallpaperApplyTarget.BOTH)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showInterstitialNotice) {
        AlertDialog(
            onDismissRequest = onDismissInterstitial,
            containerColor = CarbonSurface,
            title = { Text("AdMob Interstitial Active", color = PureWhite) },
            text = {
                Text(
                    "Interstitial cadence reached (every ${settings.interstitialIntervalDownloads} downloads).\n\nConfigured Unit ID:\n${settings.interstitialAdUnitId}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverText,
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissInterstitial) {
                    Text("Continue", color = NeonCyan)
                }
            },
        )
    }
}

@Composable
private fun ApplyTargetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlassCard(cornerRadius = 16.dp, highlightColor = accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent)
        Text(label, style = MaterialTheme.typography.titleMedium, color = PureWhite)
    }
}
