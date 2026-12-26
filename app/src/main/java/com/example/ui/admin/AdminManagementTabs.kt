package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.AdFormatStatusPill
import com.example.data.AppSettings
import com.example.data.BannerItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WallpaperCategory
import com.example.ui.components.AmoledEmptyState
import com.example.ui.components.AmoledLoadingBox
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText

private val PRESET_COVER_KEYS = listOf(
    "img_amoled_supercar" to "Supercar",
    "img_amoled_anime" to "Anime",
    "img_amoled_gaming" to "Gaming",
    "img_amoled_hero_banner" to "Titanium",
)

@Composable
fun AdminCategoriesTab(
    categoriesState: UiState<List<WallpaperCategory>>,
    isBusy: Boolean,
    onCreateCategory: (name: String, desc: String, coverUrl: String, coverResKey: String, sortOrder: Long, onDone: () -> Unit) -> Unit,
    onDeleteCategory: (String) -> Unit,
) {
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Category", style = MaterialTheme.typography.titleMedium)
            }
        }

        when (categoriesState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item { AmoledEmptyState(title = "Error", subtitle = categoriesState.message) }
            is UiState.Success -> {
                if (categories.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.Category,
                            title = "No categories created",
                            subtitle = "Create categories like Anime, Gaming, Cars, Nature, AMOLED, Aesthetic, and Supercars.",
                        )
                    }
                } else {
                    items(categories, key = { it.id }) { cat ->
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
                                    Text(cat.name, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(
                                        cat.description.ifBlank { "Order #${cat.sortOrder}" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SilverText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete category", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var coverUrl by remember { mutableStateOf("") }
        var coverResKey by remember { mutableStateOf("img_amoled_gaming") }
        var sortOrder by remember { mutableStateOf((categories.size + 1).toString()) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = CarbonSurface,
            title = { Text("New Category", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminField(name, { name = it.take(40) }, "Category Name")
                    AdminField(desc, { desc = it.take(240) }, "Description")
                    AdminField(coverUrl, { coverUrl = it }, "Optional HTTPS Cover URL")
                    AdminField(sortOrder, { sortOrder = it.filter(Char::isDigit).take(3) }, "Sort Order")
                    Text("Or Built-in Cover Preset", style = MaterialTheme.typography.labelSmall, color = SilverText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PRESET_COVER_KEYS) { (key, label) ->
                            FilterChip(
                                selected = coverResKey == key,
                                onClick = { coverResKey = key },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCategory(
                            name,
                            desc,
                            coverUrl,
                            if (coverUrl.isBlank()) coverResKey else "",
                            sortOrder.toLongOrNull() ?: 1L,
                        ) { showCreate = false }
                    },
                    enabled = !isBusy && name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel", color = SilverText) }
            },
        )
    }
}

@Composable
fun AdminUsersTab(
    usersState: UiState<List<UserProfile>>,
    currentAdminUid: String,
    onUpdateAccess: (UserProfile, newRole: String, newStatus: String) -> Unit,
) {
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (usersState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item { AmoledEmptyState(title = "Error", subtitle = usersState.message) }
            is UiState.Success -> {
                if (users.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.Group,
                            title = "No users found",
                            subtitle = "Registered users will appear here after signing in with Google.",
                        )
                    }
                } else {
                    items(users, key = { it.id }) { user ->
                        val isSelf = user.userId == currentAdminUid || user.id == currentAdminUid
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(0.75.dp, PlatinumStroke),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.displayName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "Downloads: ${user.downloadCount} · Status: ${user.accessStatus.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (user.accessStatus == "active") EmeraldVerified else CrimsonAlert,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CarbonSurface,
                                        border = BorderStroke(0.5.dp, PlatinumStroke),
                                    ) {
                                        Text(
                                            text = user.role.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (user.role == "admin") PureWhite else MutedZinc,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                if (!isSelf) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val nextRole = if (user.role == "admin") "user" else "admin"
                                                onUpdateAccess(user, nextRole, user.accessStatus)
                                            },
                                            modifier = Modifier.weight(1f),
                                            border = BorderStroke(0.75.dp, PlatinumStroke),
                                        ) {
                                            Text(
                                                if (user.role == "admin") "Revoke Admin" else "Make Admin",
                                                color = PureWhite,
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val nextStatus = if (user.accessStatus == "active") "suspended" else "active"
                                                onUpdateAccess(user, user.role, nextStatus)
                                            },
                                            modifier = Modifier.weight(1f),
                                            border = BorderStroke(
                                                0.75.dp,
                                                if (user.accessStatus == "active") CrimsonAlert.copy(alpha = 0.5f) else EmeraldVerified.copy(alpha = 0.5f)
                                            ),
                                        ) {
                                            Text(
                                                if (user.accessStatus == "active") "Suspend" else "Restore",
                                                color = if (user.accessStatus == "active") CrimsonAlert else EmeraldVerified,
                                                style = MaterialTheme.typography.labelLarge,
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
    }
}

@Composable
fun AdminBannersTab(
    bannersState: UiState<List<BannerItem>>,
    isBusy: Boolean,
    onSaveBanner: (
        id: String?,
        title: String,
        subtitle: String,
        imageUrl: String,
        resKey: String,
        ctaLabel: String,
        targetCategoryId: String,
        targetWallpaperId: String,
        sortOrder: Long,
        active: Boolean,
        onDone: () -> Unit,
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
) {
    val banners = (bannersState as? UiState.Success)?.data.orEmpty()
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BannerItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = {
                    editing = null
                    showEditor = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Home Banner", style = MaterialTheme.typography.titleMedium)
            }
        }
        when (bannersState) {
            is UiState.Loading -> item { AmoledLoadingBox() }
            is UiState.Error -> item { AmoledEmptyState(title = "Error", subtitle = bannersState.message) }
            is UiState.Success -> {
                if (banners.isEmpty()) {
                    item {
                        AmoledEmptyState(
                            icon = Icons.Outlined.ViewCarousel,
                            title = "No banners configured",
                            subtitle = "Add a hero banner to spotlight featured AMOLED drops on the home screen.",
                        )
                    }
                } else {
                    items(banners, key = { it.id }) { b ->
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
                                    Text(b.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(b.subtitle, style = MaterialTheme.typography.bodyMedium, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${if (b.active) "ACTIVE" else "HIDDEN"} · CTA: ${b.ctaLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (b.active) EmeraldVerified else MutedZinc,
                                    )
                                }
                                TextButton(onClick = { editing = b; showEditor = true }) {
                                    Text("Edit", color = PureWhite)
                                }
                                IconButton(onClick = { onDeleteBanner(b.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete banner", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        var title by remember { mutableStateOf(editing?.title.orEmpty()) }
        var subtitle by remember { mutableStateOf(editing?.subtitle.orEmpty()) }
        var imageUrl by remember { mutableStateOf(editing?.imageUrl.orEmpty()) }
        var resKey by remember { mutableStateOf(editing?.resKey?.ifBlank { "img_amoled_hero_banner" } ?: "img_amoled_hero_banner") }
        var cta by remember { mutableStateOf(editing?.ctaLabel ?: "Explore") }
        var targetCat by remember { mutableStateOf(editing?.targetCategoryId.orEmpty()) }
        var active by remember { mutableStateOf(editing?.active ?: true) }
        var sortOrder by remember { mutableStateOf((editing?.sortOrder ?: 1L).toString()) }

        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = CarbonSurface,
            title = { Text(if (editing == null) "New Banner" else "Edit Banner", color = PureWhite) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdminField(title, { title = it.take(80) }, "Banner Title")
                    AdminField(subtitle, { subtitle = it.take(160) }, "Subtitle")
                    AdminField(cta, { cta = it.take(32) }, "Button Label")
                    AdminField(targetCat, { targetCat = it.take(40) }, "Target Category ID (optional)")
                    AdminField(imageUrl, { imageUrl = it }, "Optional HTTPS Image URL")
                    AdminField(sortOrder, { sortOrder = it.filter(Char::isDigit).take(3) }, "Sort Order")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PRESET_COVER_KEYS) { (key, label) ->
                            FilterChip(selected = resKey == key, onClick = { resKey = key }, label = { Text(label) })
                        }
                    }
                    ToggleLine("Active on Home", active) { active = it }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveBanner(
                            editing?.id,
                            title,
                            subtitle,
                            imageUrl,
                            if (imageUrl.isBlank()) resKey else "",
                            cta,
                            targetCat,
                            editing?.targetWallpaperId.orEmpty(),
                            sortOrder.toLongOrNull() ?: 1L,
                            active,
                        ) { showEditor = false }
                    },
                    enabled = !isBusy && title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("Cancel", color = SilverText) } },
        )
    }
}

@Composable
fun AdminAdsAndSettingsTab(
    settingsState: UiState<AppSettings>,
    isAdsOnly: Boolean,
    isBusy: Boolean,
    onSaveSettings: (AppSettings) -> Unit,
) {
    val current = (settingsState as? UiState.Success)?.data ?: AppSettings()
    var tagline by remember(current) { mutableStateOf(current.appTagline) }
    var featuredTitle by remember(current) { mutableStateOf(current.featuredSectionTitle) }
    var trendingTitle by remember(current) { mutableStateOf(current.trendingSectionTitle) }
    var maintenance by remember(current) { mutableStateOf(current.maintenanceMode) }
    var highRes by remember(current) { mutableStateOf(current.allowHighResDownloads) }

    var bannerOn by remember(current) { mutableStateOf(current.bannerAdsEnabled) }
    var bannerUnit by remember(current) { mutableStateOf(current.bannerAdUnitId) }
    var interstitialOn by remember(current) { mutableStateOf(current.interstitialAdsEnabled) }
    var interstitialUnit by remember(current) { mutableStateOf(current.interstitialAdUnitId) }
    var intervalStr by remember(current) { mutableStateOf(current.interstitialIntervalDownloads.toString()) }
    var rewardedOn by remember(current) { mutableStateOf(current.rewardedAdsEnabled) }
    var rewardedUnit by remember(current) { mutableStateOf(current.rewardedAdUnitId) }
    var admobAppId by remember(current) { mutableStateOf(current.admobAppId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isAdsOnly) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdFormatStatusPill("BANNER", bannerOn)
                    AdFormatStatusPill("INTERSTITIAL", interstitialOn)
                    AdFormatStatusPill("REWARDED", rewardedOn)
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Google AdMob Placement Config", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(
                            "Pre-loaded with Google test AdMob IDs. Replace with production IDs after adding the Mobile Ads SDK before release.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SilverText,
                        )
                        AdminField(admobAppId, { admobAppId = it.take(100) }, "AdMob App ID")
                        ToggleLine("Banner Ads (Home Feed)", bannerOn) { bannerOn = it }
                        AdminField(bannerUnit, { bannerUnit = it.take(100) }, "Banner Ad Unit ID")
                        ToggleLine("Interstitial Ads (Download Cooldown)", interstitialOn) { interstitialOn = it }
                        AdminField(interstitialUnit, { interstitialUnit = it.take(100) }, "Interstitial Ad Unit ID")
                        AdminField(intervalStr, { intervalStr = it.filter(Char::isDigit).take(2) }, "Downloads Between Interstitials (1–20)")
                        ToggleLine("Rewarded Ads (Profile Preview)", rewardedOn) { rewardedOn = it }
                        AdminField(rewardedUnit, { rewardedUnit = it.take(100) }, "Rewarded Ad Unit ID")
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Global App Settings", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        AdminField(tagline, { tagline = it.take(120) }, "Header Tagline")
                        AdminField(featuredTitle, { featuredTitle = it.take(50) }, "Featured Section Title")
                        AdminField(trendingTitle, { trendingTitle = it.take(50) }, "Trending Section Title")
                        ToggleLine("Allow High-Res Downloads", highRes) { highRes = it }
                        ToggleLine("Maintenance Mode Notice", maintenance) { maintenance = it }
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CarbonSurface,
                    border = BorderStroke(0.75.dp, PlatinumStroke),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("External Configuration Checklist", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text("• Firebase Storage: optional upgrade for uncompressed 8K files.", style = MaterialTheme.typography.bodyMedium, color = SilverText)
                        Text("• Email/Password Auth: enable in Firebase Console if desired alongside Google Sign-In.", style = MaterialTheme.typography.bodyMedium, color = SilverText)
                        Text("• AdMob SDK: attach play-services-ads with live App/Unit IDs for production.", style = MaterialTheme.typography.bodyMedium, color = SilverText)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveSettings(
                        current.copy(
                            appTagline = tagline,
                            featuredSectionTitle = featuredTitle,
                            trendingSectionTitle = trendingTitle,
                            maintenanceMode = maintenance,
                            allowHighResDownloads = highRes,
                            bannerAdsEnabled = bannerOn,
                            bannerAdUnitId = bannerUnit,
                            interstitialAdsEnabled = interstitialOn,
                            interstitialAdUnitId = interstitialUnit,
                            interstitialIntervalDownloads = (intervalStr.toLongOrNull() ?: 3L).coerceIn(1L, 20L),
                            rewardedAdsEnabled = rewardedOn,
                            rewardedAdUnitId = rewardedUnit,
                            admobAppId = admobAppId,
                        )
                    )
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_save_settings_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
            ) {
                Text("Save Changes to Firestore", style = MaterialTheme.typography.titleMedium)
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}
