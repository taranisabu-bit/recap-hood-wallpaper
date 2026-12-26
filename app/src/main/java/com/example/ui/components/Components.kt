package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.WallpaperAsset
import com.example.data.WallpaperItem
import com.example.media.WallpaperMediaHelper
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.AmoledGradients
import com.example.ui.theme.AuroraGradientButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepGlassFill
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.frostedGlassCard

@Composable
fun WallpaperMediaImage(
    imageUrl: String,
    resKey: String,
    assetId: String,
    contentDescription: String?,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val drawableRes = WallpaperMediaHelper.resolveDrawableRes(resKey)
    LaunchedEffect(assetId) {
        if (assetId.isNotBlank() && !assetCache.containsKey(assetId)) {
            onRequestAsset(assetId)
        }
    }

    when {
        drawableRes != null -> {
            val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
            AsyncImage(
                model = drawableRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                modifier = modifier,
                contentScale = contentScale,
            )
        }
        assetId.isNotBlank() -> {
            val asset = assetCache[assetId]
            val bitmap = remember(assetId, asset?.base64Data) {
                asset?.base64Data?.let { WallpaperMediaHelper.decodeBase64Bitmap(assetId, it) }
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale,
                )
            } else {
                Box(
                    modifier = modifier.background(CarbonSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = SilverText,
                        strokeWidth = 2.dp,
                    )
                }
            }
        }
        imageUrl.startsWith("https://") -> {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = modifier.background(CarbonSurface),
                contentScale = contentScale,
            )
        }
        else -> {
            Box(
                modifier = modifier.background(CarbonSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.BrokenImage,
                    contentDescription = contentDescription,
                    tint = MutedZinc,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
fun WallpaperGridCard(
    item: WallpaperItem,
    isFavorite: Boolean,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = 0.9.dp,
            brush = if (item.featured) AmoledGradients.rewardGoldMagenta else AmoledGradients.glassCardBorder,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 14f),
        ) {
            WallpaperMediaImage(
                imageUrl = item.imageUrl,
                resKey = item.resKey,
                assetId = item.assetId,
                contentDescription = item.title,
                assetCache = assetCache,
                onRequestAsset = onRequestAsset,
                modifier = Modifier.fillMaxSize(),
            )

            // Bottom subtle dark scrim for crisp title contrast
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, AmoledBlack.copy(alpha = 0.92f))
                        )
                    ),
            )

            // Top row badges + accessible 48.dp favorite icon button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 2.dp, top = 2.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DeepGlassFill,
                    border = BorderStroke(0.6.dp, NeonCyan.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = item.resolution.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_btn_${item.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DeepGlassFill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                            tint = if (isFavorite) VividMagenta else PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                if (item.trending || item.featured) {
                    Text(
                        text = when {
                            item.featured && item.trending -> "FEATURED · TRENDING"
                            item.featured -> "FEATURED"
                            else -> "TRENDING"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.featured) SolarAmber else VividMagenta,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.categoryName,
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun AmoledEmptyState(
    icon: ImageVector = Icons.Outlined.HourglassEmpty,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .frostedGlassCard(cornerRadius = 22.dp, highlightColor = CyberViolet),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CyberViolet.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(26.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SilverText,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(6.dp))
                AuroraGradientButton(
                    onClick = onAction,
                    brush = AmoledGradients.primaryAurora,
                    cornerRadius = 14.dp,
                ) {
                    Text(text = actionLabel, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
            }
        }
    }
}

@Composable
fun AmoledLoadingBox(
    message: String = "Syncing with Cloud Firestore...",
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            color = PureWhite,
            trackColor = CarbonSurface,
            strokeWidth = 2.dp,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = SilverText,
        )
    }
}

@Composable
fun MetricBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CarbonSurface,
        border = BorderStroke(0.75.dp, PlatinumStroke),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MutedZinc,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite,
            )
        }
    }
}

@Composable
fun BrandWordmark(
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "RECAP HOOD",
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
            maxLines = 1,
        )
        Text(
            text = subtitle ?: "& WALLPAPER",
            style = MaterialTheme.typography.labelSmall,
            color = NeonCyan,
            maxLines = 1,
        )
    }
}
