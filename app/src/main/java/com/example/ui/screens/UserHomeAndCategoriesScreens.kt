package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.ads.AdBannerSlot
import com.example.data.AppSettings
import com.example.data.BannerItem
import com.example.data.FavoriteItem
import com.example.data.UiState
import com.example.data.WallpaperAsset
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.ui.components.AmoledEmptyState
import com.example.ui.components.AmoledLoadingBox
import com.example.ui.components.BrandWordmark
import com.example.ui.components.WallpaperGridCard
import com.example.ui.components.WallpaperMediaImage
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

@Composable
fun UserHomeScreen(
    wallpapersState: UiState<List<WallpaperItem>>,
    categoriesState: UiState<List<WallpaperCategory>>,
    bannersState: UiState<List<BannerItem>>,
    favorites: List<FavoriteItem>,
    settings: AppSettings,
    isAdmin: Boolean,
    searchQuery: String,
    selectedCategoryId: String?,
    assetCache: Map<String, WallpaperAsset>,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onRequestAsset: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
) {
    var searchVisible by remember { mutableStateOf(searchQuery.isNotBlank()) }
    var activeFilterMode by remember { mutableStateOf("all") } // all | featured | trending
    val favIds = remember(favorites) { favorites.map { it.wallpaperId }.toSet() }

    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val banners = (bannersState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Brand Header + Search Toggle + Admin shortcut when verified admin
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BrandWordmark(subtitle = settings.appTagline.ifBlank { "& WALLPAPER" })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier.testTag("home_admin_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = "Open Admin Panel",
                                tint = PureWhite,
                            )
                        }
                    }
                    IconButton(
                        onClick = { searchVisible = !searchVisible },
                        modifier = Modifier.testTag("home_search_toggle"),
                    ) {
                        Icon(
                            imageVector = if (searchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = "Search wallpapers",
                            tint = PureWhite,
                        )
                    }
                }
            }
        }

        // Animated Search Field
        item {
            AnimatedVisibility(visible = searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search Anime, Supercars, AMOLED...", color = MutedZinc) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = SilverText) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = SilverText)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = PlatinumStroke,
                        focusedContainerColor = CarbonSurface,
                        unfocusedContainerColor = ObsidianSurface,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = PureWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallpaper_search_input"),
                )
            }
        }

        // Maintenance Banner if enabled by Admin
        if (settings.maintenanceMode) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Scheduled maintenance active — new drops resume shortly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        // Hero Banner Carousel (Live from Firestore)
        if (searchQuery.isBlank() && selectedCategoryId == null) {
            item {
                if (banners.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(banners, key = { it.id }) { banner ->
                            HeroBannerCard(
                                banner = banner,
                                assetCache = assetCache,
                                onRequestAsset = onRequestAsset,
                                onClick = {
                                    when {
                                        banner.targetWallpaperId.isNotBlank() && wallpapersState is UiState.Success -> {
                                            val target = wallpapersState.data.firstOrNull { it.id == banner.targetWallpaperId }
                                            if (target != null) onOpenWallpaper(target)
                                            else if (banner.targetCategoryId.isNotBlank()) onSelectCategory(banner.targetCategoryId)
                                        }
                                        banner.targetCategoryId.isNotBlank() -> onSelectCategory(banner.targetCategoryId)
                                    }
                                },
                                modifier = Modifier.width(320.dp),
                            )
                        }
                    }
                } else {
                    HeroBannerCard(
                        banner = BannerItem(
                            id = "default_hero",
                            title = "PURE BLACK LUXURY",
                            subtitle = "Ultra-sharp 4K AMOLED drops crafted for deep OLED contrast.",
                            resKey = "img_amoled_hero_banner",
                            ctaLabel = "Explore Drops",
                        ),
                        assetCache = assetCache,
                        onRequestAsset = onRequestAsset,
                        onClick = { activeFilterMode = "featured" },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Quick Filter Chips (All / Featured / Trending / Categories)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    val selected = selectedCategoryId == null && activeFilterMode == "all"
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectCategory(null)
                            activeFilterMode = "all"
                        },
                        label = { Text("All", style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.24f),
                            selectedLabelColor = PureWhite,
                            containerColor = DeepGlassFill,
                            labelColor = SilverText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = PlatinumStroke,
                            selectedBorderColor = NeonCyan,
                        ),
                        modifier = Modifier.testTag("chip_filter_all"),
                    )
                }
                item {
                    val selected = selectedCategoryId == null && activeFilterMode == "featured"
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectCategory(null)
                            activeFilterMode = "featured"
                        },
                        label = { Text("Featured", style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarAmber.copy(alpha = 0.24f),
                            selectedLabelColor = PureWhite,
                            containerColor = DeepGlassFill,
                            labelColor = SilverText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = PlatinumStroke,
                            selectedBorderColor = SolarAmber,
                        ),
                        modifier = Modifier.testTag("chip_filter_featured"),
                    )
                }
                item {
                    val selected = selectedCategoryId == null && activeFilterMode == "trending"
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectCategory(null)
                            activeFilterMode = "trending"
                        },
                        label = { Text("Trending", style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VividMagenta.copy(alpha = 0.24f),
                            selectedLabelColor = PureWhite,
                            containerColor = DeepGlassFill,
                            labelColor = SilverText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = PlatinumStroke,
                            selectedBorderColor = VividMagenta,
                        ),
                        modifier = Modifier.testTag("chip_filter_trending"),
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    val selected = selectedCategoryId == cat.id
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectCategory(if (selected) null else cat.id)
                            activeFilterMode = "all"
                        },
                        label = { Text(cat.name, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberViolet.copy(alpha = 0.28f),
                            selectedLabelColor = PureWhite,
                            containerColor = DeepGlassFill,
                            labelColor = SilverText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = PlatinumStroke,
                            selectedBorderColor = CyberViolet,
                        ),
                    )
                }
            }
        }

        // Main Catalog Content
        when (wallpapersState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item {
                AmoledEmptyState(
                    icon = Icons.Outlined.Wallpaper,
                    title = "Unable to sync catalog",
                    subtitle = wallpapersState.message,
                )
            }
            is UiState.Success -> {
                val allWalls = wallpapersState.data
                val filtered = allWalls.filter { item ->
                    val matchesCategory = selectedCategoryId == null || item.categoryId == selectedCategoryId
                    val matchesMode = when (activeFilterMode) {
                        "featured" -> item.featured
                        "trending" -> item.trending
                        else -> true
                    }
                    val q = searchQuery.trim().lowercase()
                    val matchesQuery = q.isEmpty() ||
                        item.title.lowercase().contains(q) ||
                        item.categoryName.lowercase().contains(q) ||
                        item.description.lowercase().contains(q) ||
                        item.tags.any { it.lowercase().contains(q) }
                    matchesCategory && matchesMode && matchesQuery
                }

                if (allWalls.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.Wallpaper,
                            title = "No wallpapers published yet",
                            subtitle = if (isAdmin) {
                                "Open the Admin Panel to publish the starter AMOLED pack or upload your first wallpaper from Photo Picker."
                            } else {
                                "Fresh 4K AMOLED drops appear here automatically as soon as the admin publishes them."
                            },
                            actionLabel = if (isAdmin) "Open Admin Panel" else null,
                            onAction = if (isAdmin) onOpenAdmin else null,
                        )
                    }
                } else {
                    // Featured Rail when browsing home unfiltered
                    val featuredList = allWalls.filter { it.featured }
                    if (searchQuery.isBlank() && selectedCategoryId == null && activeFilterMode == "all" && featuredList.isNotEmpty()) {
                        item {
                            SectionHeading(
                                title = settings.featuredSectionTitle.ifBlank { "Featured Drops" },
                                badge = "${featuredList.size} LIVE",
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(featuredList, key = { "feat_${it.id}" }) { wall ->
                                    WallpaperGridCard(
                                        item = wall,
                                        isFavorite = favIds.contains(wall.id),
                                        assetCache = assetCache,
                                        onRequestAsset = onRequestAsset,
                                        onClick = { onOpenWallpaper(wall) },
                                        onToggleFavorite = { onToggleFavorite(wall, favIds.contains(wall.id)) },
                                        modifier = Modifier.width(176.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Policy-compliant AdMob Banner Slot separated from interactive buttons
                    item {
                        AdBannerSlot(
                            settings = settings,
                            placementLabel = "HOME FEED",
                        )
                    }

                    item {
                        val heading = when {
                            searchQuery.isNotBlank() -> "Search Results"
                            selectedCategoryId != null -> categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Category"
                            activeFilterMode == "featured" -> settings.featuredSectionTitle.ifBlank { "Featured Drops" }
                            activeFilterMode == "trending" -> settings.trendingSectionTitle.ifBlank { "Trending Now" }
                            else -> "Latest Wallpapers"
                        }
                        SectionHeading(title = heading, badge = "${filtered.size} WALLS")
                    }

                    if (filtered.isEmpty()) {
                        item {
                            AmoledEmptyState(
                                icon = Icons.Outlined.Search,
                                title = "No matches found",
                                subtitle = "Try another keyword or clear your active filter.",
                                actionLabel = "Reset Filters",
                                onAction = {
                                    onSearchQueryChange("")
                                    onSelectCategory(null)
                                    activeFilterMode = "all"
                                },
                            )
                        }
                    } else {
                        val rows = filtered.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { wall ->
                                    WallpaperGridCard(
                                        item = wall,
                                        isFavorite = favIds.contains(wall.id),
                                        assetCache = assetCache,
                                        onRequestAsset = onRequestAsset,
                                        onClick = { onOpenWallpaper(wall) },
                                        onToggleFavorite = { onToggleFavorite(wall, favIds.contains(wall.id)) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroBannerCard(
    banner: BannerItem,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("hero_banner_${banner.id}"),
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, AmoledGradients.glassCardBorder),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperMediaImage(
                imageUrl = banner.imageUrl,
                resKey = banner.resKey.ifBlank { "img_amoled_hero_banner" },
                assetId = banner.assetId,
                contentDescription = banner.title,
                assetCache = assetCache,
                onRequestAsset = onRequestAsset,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                AmoledBlack.copy(alpha = 0.90f),
                                AmoledBlack.copy(alpha = 0.55f),
                                Color.Transparent,
                            )
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .fillMaxWidth(0.78f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PureWhite.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = "COLLECTION DROP",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (banner.subtitle.isNotBlank()) {
                    Text(
                        text = banner.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                AuroraGradientButton(
                    onClick = onClick,
                    brush = AmoledGradients.primaryAurora,
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = banner.ctaLabel.ifBlank { "Explore" },
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, badge: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CarbonSurface,
            border = BorderStroke(0.5.dp, PlatinumStroke),
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = SilverText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun UserCategoriesScreen(
    categoriesState: UiState<List<WallpaperCategory>>,
    wallpapersState: UiState<List<WallpaperItem>>,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onCategoryPicked: (String) -> Unit,
) {
    val allWalls = (wallpapersState as? UiState.Success)?.data.orEmpty()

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
                    text = "Categories",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                )
                Text(
                    text = "Curated obsidian collections updated live from Firebase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverText,
                )
            }
        }

        when (categoriesState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item {
                AmoledEmptyState(
                    icon = Icons.Outlined.Category,
                    title = "Could not load categories",
                    subtitle = categoriesState.message,
                )
            }
            is UiState.Success -> {
                val categories = categoriesState.data
                if (categories.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.Category,
                            title = "No categories yet",
                            subtitle = "Admins can create Anime, Gaming, Cars, Nature, AMOLED, Aesthetic, and Supercars collections from the Admin Panel.",
                        )
                    }
                } else {
                    items(categories, key = { it.id }) { cat ->
                        val count = allWalls.count { it.categoryId == cat.id }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(116.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onCategoryPicked(cat.id) }
                                .testTag("category_card_${cat.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(0.75.dp, PlatinumStroke),
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                WallpaperMediaImage(
                                    imageUrl = cat.coverUrl,
                                    resKey = cat.coverResKey.ifBlank { "img_amoled_hero_banner" },
                                    assetId = "",
                                    contentDescription = cat.name,
                                    assetCache = assetCache,
                                    onRequestAsset = onRequestAsset,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    AmoledBlack.copy(alpha = 0.92f),
                                                    AmoledBlack.copy(alpha = 0.60f),
                                                    AmoledBlack.copy(alpha = 0.25f),
                                                )
                                            )
                                        ),
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = PureWhite,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = cat.description.ifBlank { "Explore curated ${cat.name} walls" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SilverText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AmoledBlack.copy(alpha = 0.75f),
                                        border = BorderStroke(0.75.dp, PlatinumStroke),
                                    ) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
