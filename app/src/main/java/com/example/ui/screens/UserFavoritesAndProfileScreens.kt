package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ads.AdMobPlacementPolicy
import com.example.data.AppSettings
import com.example.data.DownloadRecord
import com.example.data.FavoriteItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WallpaperAsset
import com.example.data.WallpaperItem
import com.example.ui.components.AmoledEmptyState
import com.example.ui.components.AmoledLoadingBox
import com.example.ui.components.WallpaperMediaImage
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.AmoledGradients
import com.example.ui.theme.AuroraGradientButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.frostedGlassCard

@Composable
fun UserFavoritesScreen(
    favoritesState: UiState<List<FavoriteItem>>,
    allWallpapers: List<WallpaperItem>,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onRemoveFavorite: (WallpaperItem) -> Unit,
    onBrowseHome: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Favorites",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                )
                Text(
                    text = "Your personal AMOLED vault synced to your account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverText,
                )
            }
        }

        when (favoritesState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item {
                AmoledEmptyState(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "Could not load favorites",
                    subtitle = favoritesState.message,
                )
            }
            is UiState.Success -> {
                val favs = favoritesState.data
                if (favs.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.FavoriteBorder,
                            title = "Your vault is empty",
                            subtitle = "Tap the heart icon on any wallpaper to save it here across devices.",
                            actionLabel = "Explore Wallpapers",
                            onAction = onBrowseHome,
                        )
                    }
                } else {
                    val rows = favs.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { fav ->
                                val resolved = allWallpapers.firstOrNull { it.id == fav.wallpaperId }
                                    ?: WallpaperItem(
                                        id = fav.wallpaperId,
                                        title = fav.title,
                                        categoryId = fav.categoryId,
                                        categoryName = fav.categoryName,
                                        imageUrl = fav.imageUrl,
                                        assetId = fav.assetId,
                                        resKey = fav.resKey,
                                        resolution = fav.resolution,
                                    )
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onOpenWallpaper(resolved) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = ObsidianSurface,
                                    border = BorderStroke(0.75.dp, PlatinumStroke),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(9f / 14f),
                                    ) {
                                        WallpaperMediaImage(
                                            imageUrl = fav.imageUrl,
                                            resKey = fav.resKey,
                                            assetId = fav.assetId,
                                            contentDescription = fav.title,
                                            assetCache = assetCache,
                                            onRequestAsset = onRequestAsset,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(92.dp)
                                                .align(Alignment.BottomCenter)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, AmoledBlack.copy(alpha = 0.92f))
                                                    )
                                                ),
                                        )
                                        IconButton(
                                            onClick = { onRemoveFavorite(resolved) },
                                            modifier = Modifier.align(Alignment.TopEnd),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(AmoledBlack.copy(alpha = 0.65f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Favorite,
                                                    contentDescription = "Remove favorite",
                                                    tint = PureWhite,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(12.dp),
                                        ) {
                                            Text(
                                                text = fav.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PureWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = fav.categoryName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SilverText,
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun UserProfileScreen(
    profileState: UiState<UserProfile?>,
    downloadsState: UiState<List<DownloadRecord>>,
    favoritesCount: Int,
    settings: AppSettings,
    isAdmin: Boolean,
    firebaseEmail: String?,
    firebaseEmailVerified: Boolean,
    onUpdateDisplayName: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onTriggerRewarded: () -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val downloads = (downloadsState as? UiState.Success)?.data.orEmpty()
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showSetupInfoDialog by remember { mutableStateOf(false) }
    var editNameDraft by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite,
            )
        }

        // Profile Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .frostedGlassCard(cornerRadius = 24.dp, highlightColor = NeonCyan),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CarbonSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            val photo = profile?.photoUrl
                            if (!photo.isNullOrBlank() && photo.startsWith("https://")) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = "User Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(
                                    text = (profile?.displayName ?: firebaseEmail ?: "R").take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName?.ifBlank { "Recap Member" } ?: "Recap Member",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = profile?.email ?: firebaseEmail.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (firebaseEmailVerified) EmeraldContainer else CarbonSurface,
                                    border = BorderStroke(
                                        0.5.dp,
                                        if (firebaseEmailVerified) EmeraldVerified.copy(alpha = 0.5f) else PlatinumStroke
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = if (firebaseEmailVerified) EmeraldVerified else SilverText,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = if (firebaseEmailVerified) "VERIFIED" else "UNVERIFIED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (firebaseEmailVerified) EmeraldVerified else SilverText,
                                        )
                                    }
                                }
                                if (isAdmin) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GraphiteElevated,
                                        border = BorderStroke(0.5.dp, PureWhite.copy(alpha = 0.35f)),
                                    ) {
                                        Text(
                                            text = "ADMIN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                editNameDraft = profile?.displayName.orEmpty()
                                showEditNameDialog = true
                            },
                            modifier = Modifier.testTag("edit_profile_name_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit display name",
                                tint = SilverText,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProfileStatTile("SAVED", "$favoritesCount", Modifier.weight(1f))
                        ProfileStatTile(
                            "DOWNLOADS",
                            "${profile?.downloadCount ?: downloads.size.toLong()}",
                            Modifier.weight(1f),
                        )
                        ProfileStatTile(
                            "STATUS",
                            (profile?.accessStatus ?: "active").uppercase(),
                            Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Secure Admin Panel Entry
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .frostedGlassCard(
                        cornerRadius = 20.dp,
                        highlightColor = if (isAdmin) VividMagenta else CyberViolet,
                    )
                    .clickable(onClick = onOpenAdminPanel)
                    .testTag("open_admin_panel_card"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (isAdmin) PureWhite else SilverText,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Console",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = if (isAdmin) {
                                "Verified admin access active · Manage catalog, users & ads"
                            } else {
                                "Protected by Firestore security rules & server role verification"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverText,
                        )
                    }
                }
            }
        }

        // Live Google AdMob Rewarded Video Test Action
        if (AdMobPlacementPolicy.isRewardedAvailable(settings)) {
            item {
                AuroraGradientButton(
                    onClick = onTriggerRewarded,
                    brush = AmoledGradients.rewardGoldMagenta,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("rewarded_ad_preview_button"),
                ) {
                    Icon(Icons.Outlined.PlayCircle, contentDescription = null, tint = PureWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Watch AdMob Rewarded Ad (Test)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                }
            }
        }

        // External Setup & Integration Status
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showSetupInfoDialog = true }
                    .testTag("setup_guide_button"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                border = BorderStroke(0.75.dp, PlatinumStroke),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = SilverText)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Setup & External Config Notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "Firebase Storage, Email Auth, live AdMob SDK & APK notes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedZinc,
                        )
                    }
                }
            }
        }

        // Recent Download History
        item {
            Text(
                text = "Recent Downloads",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
        }
        if (downloads.isEmpty()) {
            item {
                AmoledEmptyState(
                    icon = Icons.Outlined.Download,
                    title = "No downloads recorded yet",
                    subtitle = "Download or apply any wallpaper to build your real activity history.",
                )
            }
        } else {
            items(downloads.take(8), key = { it.id }) { record ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.wallpaperTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${record.categoryName} · ${record.actionType.replace('_', ' ').uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverText,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = null,
                            tint = MutedZinc,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Sign Out
        item {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, CrimsonAlert.copy(alpha = 0.55f)),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = CrimsonAlert,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrimsonAlert,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = CarbonSurface,
            title = { Text("Edit Display Name", color = PureWhite) },
            text = {
                OutlinedTextField(
                    value = editNameDraft,
                    onValueChange = { editNameDraft = it.take(80) },
                    singleLine = true,
                    label = { Text("Display Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = PlatinumStroke,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                    ),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateDisplayName(editNameDraft)
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel", color = SilverText)
                }
            },
        )
    }

    if (showSetupInfoDialog) {
        AlertDialog(
            onDismissRequest = { showSetupInfoDialog = false },
            containerColor = CarbonSurface,
            title = { Text("Configuration Status", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Live Now: Cloud Firestore database, hardened security rules, Google Sign-In, real Photo Picker uploads, Google Mobile Ads SDK (Banner, Interstitial & 2K Rewarded Ad Gate), MediaStore HD/2K downloads, and WallpaperManager apply.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite,
                    )
                    Text(
                        "• Before Play Store Launch: Replace the default Google test App ID & Ad Unit IDs with your real AdMob account IDs in Admin Settings and AndroidManifest to start earning real ad revenue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                    Text(
                        "• Current Upload Mode: Device images picked in the Admin Panel are compressed securely and synced via Cloud Firestore (/wallpaper_assets) so uploads appear immediately across devices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSetupInfoDialog = false }) {
                    Text("Close", color = PureWhite)
                }
            },
        )
    }
}

@Composable
private fun ProfileStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CarbonSurface,
        border = BorderStroke(0.5.dp, PlatinumStroke),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedZinc,
                maxLines = 1,
            )
        }
    }
}
