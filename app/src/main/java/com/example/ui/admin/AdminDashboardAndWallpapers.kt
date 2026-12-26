package com.example.ui.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DownloadRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WallpaperAsset
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.ui.components.AdminCategoryBreakdownCard
import com.example.ui.components.AdminDownloadTrendChart
import com.example.ui.components.AdminSecurityStatusStrip
import com.example.ui.components.AdminTopPerformingCard
import com.example.ui.components.AmoledEmptyState
import com.example.ui.components.AmoledLoadingBox
import com.example.ui.components.WallpaperMediaImage
import com.example.ui.theme.amoledCard
import com.example.ui.theme.AmberFeatured
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText

@Composable
fun AdminDashboardTab(
    wallpapersState: UiState<List<WallpaperItem>>,
    usersState: UiState<List<UserProfile>>,
    downloadsState: UiState<List<DownloadRecord>>,
    isBusy: Boolean,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onSeedStarterCatalog: () -> Unit,
    onGoToWallpapers: () -> Unit,
) {
    val wallpapers = (wallpapersState as? UiState.Success)?.data.orEmpty()
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val downloads = (downloadsState as? UiState.Success)?.data.orEmpty()

    val totalViews = wallpapers.sumOf { it.viewsCount }
    val totalDownloads = maxOf(wallpapers.sumOf { it.downloadsCount }, downloads.size.toLong())
    val publishedCount = wallpapers.count { it.status == "published" }
    val draftCount = wallpapers.size - publishedCount
    val activeUsersCount = users.count { it.accessStatus == "active" }
    val avgViews = if (wallpapers.isNotEmpty()) totalViews / wallpapers.size else 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AdminSecurityStatusStrip(
                publishedCount = publishedCount,
                draftCount = draftCount,
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AdminKpiCard(
                    icon = Icons.Outlined.Wallpaper,
                    label = "WALLPAPERS",
                    value = "${wallpapers.size}",
                    meta = "$publishedCount live · $draftCount draft",
                    modifier = Modifier.weight(1f),
                )
                AdminKpiCard(
                    icon = Icons.Outlined.Group,
                    label = "USERS",
                    value = "${users.size}",
                    meta = "$activeUsersCount active",
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AdminKpiCard(
                    icon = Icons.Outlined.Download,
                    label = "DOWNLOADS",
                    value = "$totalDownloads",
                    meta = "${downloads.size} logged",
                    modifier = Modifier.weight(1f),
                )
                AdminKpiCard(
                    icon = Icons.Outlined.Visibility,
                    label = "VIEWS",
                    value = "$totalViews",
                    meta = "$avgViews avg / wall",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            AdminDownloadTrendChart(downloads = downloads)
        }

        item {
            AdminCategoryBreakdownCard(wallpapers = wallpapers)
        }

        if (wallpapers.isNotEmpty()) {
            item {
                AdminTopPerformingCard(wallpapers = wallpapers)
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CarbonSurface,
                border = BorderStroke(0.75.dp, PlatinumStroke),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Quick Operations",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = "All metrics above aggregate live Cloud Firestore documents.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onGoToWallpapers,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onSeedStarterCatalog,
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("admin_publish_starter_button"),
                            border = BorderStroke(0.75.dp, PlatinumStroke),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Seed Pack", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Uploads",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
        }
        if (wallpapersState is UiState.Loading) {
            item { AmoledLoadingBox() }
        } else if (wallpapers.isEmpty()) {
            item {
                AmoledEmptyState(
                    icon = Icons.Outlined.Wallpaper,
                    title = "No wallpapers uploaded",
                    subtitle = "Tap Seed Pack to publish the 7 core categories and AMOLED starter artwork, or upload your own.",
                )
            }
        } else {
            items(wallpapers.take(4), key = { "recent_w_${it.id}" }) { wall ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WallpaperMediaImage(
                            imageUrl = wall.imageUrl,
                            resKey = wall.resKey,
                            assetId = wall.assetId,
                            contentDescription = wall.title,
                            assetCache = assetCache,
                            onRequestAsset = onRequestAsset,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = wall.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${wall.categoryName} · ${wall.viewsCount} views · ${wall.downloadsCount} dl",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverText,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = GraphiteElevated,
                        ) {
                            Text(
                                text = wall.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (wall.status == "published") EmeraldVerified else AmberFeatured,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Registrations",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
        }
        if (users.isEmpty()) {
            item {
                AmoledEmptyState(
                    icon = Icons.Outlined.Group,
                    title = "No registered users yet",
                    subtitle = "Users appear here automatically after signing in with Google.",
                )
            }
        } else {
            items(users.take(4), key = { "recent_u_${it.id}" }) { user ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                maxLines = 1,
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = user.role.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (user.role == "admin") PureWhite else MutedZinc,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun AdminKpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    meta: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .amoledCard(cornerRadius = 18.dp, elevated = false, accented = true)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedZinc,
            )
            Icon(icon, contentDescription = null, tint = SilverText, modifier = Modifier.size(18.dp))
        }
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge,
            color = PureWhite,
            maxLines = 1,
        )
        Text(
            text = meta,
            style = MaterialTheme.typography.labelSmall,
            color = SilverText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AdminWallpapersTab(
    wallpapersState: UiState<List<WallpaperItem>>,
    categoriesState: UiState<List<WallpaperCategory>>,
    isBusy: Boolean,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onSaveWallpaper: (
        context: android.content.Context,
        editingId: String?,
        existingAssetId: String,
        existingResKey: String,
        pickedUri: Uri?,
        title: String,
        description: String,
        categoryId: String,
        categoryName: String,
        imageUrl: String,
        resolution: String,
        aspectRatio: String,
        tagsRaw: String,
        featured: Boolean,
        trending: Boolean,
        status: String,
        onComplete: () -> Unit,
    ) -> Unit,
    onToggleFlag: (String, String, Boolean) -> Unit,
    onDeleteWallpaper: (WallpaperItem) -> Unit,
) {
    val context = LocalContext.current
    val wallpapers = (wallpapersState as? UiState.Success)?.data.orEmpty()
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WallpaperItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = {
                    editingItem = null
                    showEditor = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_add_wallpaper_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload New Wallpaper", style = MaterialTheme.typography.titleMedium)
            }
        }

        when (wallpapersState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item {
                AmoledEmptyState(title = "Error", subtitle = wallpapersState.message)
            }
            is UiState.Success -> {
                if (wallpapers.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.Wallpaper,
                            title = "Catalog is empty",
                            subtitle = "Pick a photo from your device or add an HTTPS image URL to publish instantly.",
                        )
                    }
                } else {
                    items(wallpapers, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(0.75.dp, PlatinumStroke),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    WallpaperMediaImage(
                                        imageUrl = item.imageUrl,
                                        resKey = item.resKey,
                                        assetId = item.assetId,
                                        contentDescription = item.title,
                                        assetCache = assetCache,
                                        onRequestAsset = onRequestAsset,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${item.categoryName} · ${item.status.uppercase()} · ${item.resolution}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SilverText,
                                        )
                                        Text(
                                            text = "${item.viewsCount} views · ${item.downloadsCount} downloads",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedZinc,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingItem = item
                                            showEditor = true
                                        },
                                    ) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit wallpaper", tint = PureWhite)
                                    }
                                    IconButton(onClick = { onDeleteWallpaper(item) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "Delete wallpaper", tint = CrimsonAlert)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = item.featured,
                                        onClick = { onToggleFlag(item.id, "featured", !item.featured) },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("Featured") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PureWhite,
                                            selectedLabelColor = AmoledBlack,
                                            selectedLeadingIconColor = AmoledBlack,
                                            containerColor = CarbonSurface,
                                            labelColor = SilverText,
                                        ),
                                    )
                                    FilterChip(
                                        selected = item.trending,
                                        onClick = { onToggleFlag(item.id, "trending", !item.trending) },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("Trending") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PureWhite,
                                            selectedLabelColor = AmoledBlack,
                                            selectedLeadingIconColor = AmoledBlack,
                                            containerColor = CarbonSurface,
                                            labelColor = SilverText,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (showEditor) {
        WallpaperEditorDialog(
            editing = editingItem,
            categories = categories,
            isBusy = isBusy,
            onDismiss = { showEditor = false },
            onSave = { pickedUri, title, desc, catId, catName, url, res, ratio, tags, feat, trend, status ->
                onSaveWallpaper(
                    context,
                    editingItem?.id,
                    editingItem?.assetId.orEmpty(),
                    editingItem?.resKey.orEmpty(),
                    pickedUri,
                    title,
                    desc,
                    catId,
                    catName,
                    url,
                    res,
                    ratio,
                    tags,
                    feat,
                    trend,
                    status,
                ) { showEditor = false }
            },
        )
    }
}

@Composable
private fun WallpaperEditorDialog(
    editing: WallpaperItem?,
    categories: List<WallpaperCategory>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        pickedUri: Uri?,
        title: String,
        desc: String,
        catId: String,
        catName: String,
        url: String,
        res: String,
        ratio: String,
        tags: String,
        feat: Boolean,
        trend: Boolean,
        status: String,
    ) -> Unit,
) {
    var title by remember { mutableStateOf(editing?.title.orEmpty()) }
    var description by remember { mutableStateOf(editing?.description.orEmpty()) }
    var imageUrl by remember { mutableStateOf(editing?.imageUrl.orEmpty()) }
    var resolution by remember { mutableStateOf(editing?.resolution ?: "4K AMOLED") }
    var aspectRatio by remember { mutableStateOf(editing?.aspectRatio ?: "9:16") }
    var tagsRaw by remember { mutableStateOf(editing?.tags?.joinToString(", ").orEmpty()) }
    var featured by remember { mutableStateOf(editing?.featured ?: false) }
    var trending by remember { mutableStateOf(editing?.trending ?: false) }
    var published by remember { mutableStateOf((editing?.status ?: "published") == "published") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val defaultCat = categories.firstOrNull { it.id == editing?.categoryId } ?: categories.firstOrNull()
    var selectedCatId by remember { mutableStateOf(defaultCat?.id ?: "amoled") }
    var selectedCatName by remember { mutableStateOf(defaultCat?.name ?: "AMOLED") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            imageUrl = ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Text(
                if (editing == null) "Upload Wallpaper" else "Edit Wallpaper",
                color = PureWhite,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = PureWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (pickedUri != null) "Image Selected (Tap to Change)" else "Pick from Device Photos",
                        color = PureWhite,
                    )
                }

                if (pickedUri != null) {
                    AsyncImage(
                        model = pickedUri,
                        contentDescription = "Selected wallpaper preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }

                AdminField(title, { title = it.take(80) }, "Title")
                AdminField(description, { description = it.take(500) }, "Description", singleLine = false)
                AdminField(imageUrl, { imageUrl = it; if (it.isNotBlank()) pickedUri = null }, "Or HTTPS Image URL")

                Text("Category", style = MaterialTheme.typography.labelSmall, color = SilverText)
                if (categories.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCatId == cat.id,
                                onClick = {
                                    selectedCatId = cat.id
                                    selectedCatName = cat.name
                                },
                                label = { Text(cat.name) },
                            )
                        }
                    }
                } else {
                    AdminField(selectedCatName, { selectedCatName = it }, "Category Name")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminField(resolution, { resolution = it.take(32) }, "Resolution", modifier = Modifier.weight(1f))
                    AdminField(aspectRatio, { aspectRatio = it.take(20) }, "Aspect Ratio", modifier = Modifier.weight(1f))
                }
                AdminField(tagsRaw, { tagsRaw = it }, "Tags (comma separated)")

                ToggleLine("Featured on Home", featured) { featured = it }
                ToggleLine("Trending Highlight", trending) { trending = it }
                ToggleLine("Published (Visible to Users)", published) { published = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        pickedUri,
                        title,
                        description,
                        selectedCatId,
                        selectedCatName,
                        imageUrl,
                        resolution,
                        aspectRatio,
                        tagsRaw,
                        featured,
                        trending,
                        if (published) "published" else "draft",
                    )
                },
                enabled = !isBusy && title.isNotBlank() &&
                    (pickedUri != null || imageUrl.isNotBlank() || !editing?.assetId.isNullOrBlank() || !editing?.resKey.isNullOrBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
            ) {
                if (isBusy) CircularProgressIndicator(Modifier.size(18.dp), color = AmoledBlack, strokeWidth = 2.dp)
                else Text(if (editing == null) "Publish" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}

@Composable
internal fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PureWhite,
            unfocusedBorderColor = PlatinumStroke,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            cursorColor = PureWhite,
        ),
    )
}

@Composable
internal fun ToggleLine(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AmoledBlack,
                checkedTrackColor = PureWhite,
                uncheckedThumbColor = SilverText,
                uncheckedTrackColor = ObsidianSurface,
            ),
        )
    }
}
