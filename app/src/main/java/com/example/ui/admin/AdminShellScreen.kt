package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AdsClick
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.WallpaperAsset
import com.example.data.WallpaperRepository
import com.example.ui.AdminViewModel
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.google.firebase.firestore.FirebaseFirestore

enum class AdminTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Outlined.Dashboard),
    WALLPAPERS("Wallpapers", Icons.Outlined.Wallpaper),
    CATEGORIES("Categories", Icons.Outlined.Category),
    USERS("Users", Icons.Outlined.Group),
    BANNERS("Banners", Icons.Outlined.ViewCarousel),
    ADS("Ads", Icons.Outlined.AdsClick),
    SETTINGS("Settings", Icons.Outlined.Settings),
}

@Composable
fun AdminShellScreen(
    currentUserId: String,
    userEmail: String?,
    isAdminVerified: Boolean,
    assetCache: Map<String, WallpaperAsset>,
    onRequestAsset: (String) -> Unit,
    onExitAdmin: () -> Unit,
) {
    BackHandler(onBack = onExitAdmin)

    if (!isAdminVerified) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AmoledBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ObsidianSurface,
                border = BorderStroke(0.75.dp, PlatinumStroke),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = CrimsonAlert,
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = "Admin Access Restricted",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = "Your account (${userEmail.orEmpty()}) does not have server-verified administrator privileges in Cloud Firestore. Admin access is enforced by security rules and cannot be bypassed client-side.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onExitAdmin,
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = AmoledBlack),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Return to Gallery", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        return
    }

    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AdminViewModel(WallpaperRepository(db), currentUserId)
            }
        },
    )

    val wallpapersState by adminViewModel.wallpapersState.collectAsStateWithLifecycle()
    val categoriesState by adminViewModel.categoriesState.collectAsStateWithLifecycle()
    val bannersState by adminViewModel.bannersState.collectAsStateWithLifecycle()
    val usersState by adminViewModel.usersState.collectAsStateWithLifecycle()
    val downloadsState by adminViewModel.downloadsState.collectAsStateWithLifecycle()
    val settingsState by adminViewModel.settingsState.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(adminViewModel) {
        adminViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    var activeTab by remember { mutableStateOf(AdminTab.DASHBOARD) }

    Scaffold(
        containerColor = AmoledBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface)
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onExitAdmin,
                            modifier = Modifier.testTag("admin_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to user app",
                                tint = PureWhite,
                            )
                        }
                        Column {
                            Text(
                                text = "ADMIN CONSOLE",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                            Text(
                                text = userEmail.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverText,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CarbonSurface,
                        border = BorderStroke(0.5.dp, PureWhite.copy(alpha = 0.3f)),
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Text(
                            text = "VERIFIED",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(AdminTab.entries) { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            leadingIcon = {
                                Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PureWhite,
                                selectedLabelColor = AmoledBlack,
                                selectedLeadingIconColor = AmoledBlack,
                                containerColor = CarbonSurface,
                                labelColor = SilverText,
                                iconColor = SilverText,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = PlatinumStroke,
                                selectedBorderColor = PureWhite,
                            ),
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            when (activeTab) {
                AdminTab.DASHBOARD -> AdminDashboardTab(
                    wallpapersState = wallpapersState,
                    usersState = usersState,
                    downloadsState = downloadsState,
                    isBusy = isBusy,
                    assetCache = assetCache,
                    onRequestAsset = onRequestAsset,
                    onSeedStarterCatalog = adminViewModel::publishStarterPack,
                    onGoToWallpapers = { activeTab = AdminTab.WALLPAPERS },
                )
                AdminTab.WALLPAPERS -> AdminWallpapersTab(
                    wallpapersState = wallpapersState,
                    categoriesState = categoriesState,
                    isBusy = isBusy,
                    assetCache = assetCache,
                    onRequestAsset = onRequestAsset,
                    onSaveWallpaper = adminViewModel::saveWallpaper,
                    onToggleFlag = adminViewModel::toggleWallpaperFlag,
                    onDeleteWallpaper = adminViewModel::deleteWallpaper,
                )
                AdminTab.CATEGORIES -> AdminCategoriesTab(
                    categoriesState = categoriesState,
                    isBusy = isBusy,
                    onCreateCategory = adminViewModel::createCategory,
                    onDeleteCategory = adminViewModel::deleteCategory,
                )
                AdminTab.USERS -> AdminUsersTab(
                    usersState = usersState,
                    currentAdminUid = currentUserId,
                    onUpdateAccess = adminViewModel::updateUserAccess,
                )
                AdminTab.BANNERS -> AdminBannersTab(
                    bannersState = bannersState,
                    isBusy = isBusy,
                    onSaveBanner = adminViewModel::saveBanner,
                    onDeleteBanner = adminViewModel::deleteBanner,
                )
                AdminTab.ADS -> AdminAdsAndSettingsTab(
                    settingsState = settingsState,
                    isAdsOnly = true,
                    isBusy = isBusy,
                    onSaveSettings = adminViewModel::saveSettings,
                )
                AdminTab.SETTINGS -> AdminAdsAndSettingsTab(
                    settingsState = settingsState,
                    isAdsOnly = false,
                    isBusy = isBusy,
                    onSaveSettings = adminViewModel::saveSettings,
                )
            }
        }
    }
}
