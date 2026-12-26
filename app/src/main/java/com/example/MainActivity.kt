package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ads.AdMobAdController
import com.example.ads.AdMobPlacementPolicy
import com.example.auth.signOut
import com.example.data.UiState
import com.example.data.WallpaperItem
import com.example.data.WallpaperRepository
import com.example.ui.UserViewModel
import com.example.ui.admin.AdminShellScreen
import com.example.ui.components.AmoledBottomNavBar
import com.example.ui.components.AmoledNavigationRail
import com.example.ui.components.NavDestinationItem
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LocalPreviewScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UserCategoriesScreen
import com.example.ui.screens.UserFavoritesScreen
import com.example.ui.screens.UserHomeScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.WallpaperDetailScreen
import com.example.ui.theme.AmoledBlack
import com.example.ui.theme.RecapHoodTheme
import com.example.ui.theme.auroraBackdrop
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private enum class UserNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("Categories", Icons.Filled.Category, Icons.Outlined.Category),
    FAVORITES("Favorites", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Initialize Google Mobile Ads off the main thread so startup stays fast.
        val appCtx = applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            AdMobAdController.initialize(appCtx)
        }
        setContent {
            RecapHoodTheme {
                RecapHoodAppRoot()
            }
        }
    }
}

@Composable
private fun RecapHoodAppRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var showLocalPreview by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) showLocalPreview = false
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    Crossfade(targetState = showSplash, label = "splash_transition") { splash ->
        if (splash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            val user = currentUser
            when {
                user != null -> {
                    key(user.uid) {
                        AuthenticatedAppHost(
                            user = user,
                            onSignedOut = { currentUser = null },
                        )
                    }
                }
                showLocalPreview -> {
                    LocalPreviewScreen(onBackToSignIn = { showLocalPreview = false })
                }
                else -> {
                    AuthScreen(
                        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                        onPreviewGallery = { showLocalPreview = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppHost(
    user: FirebaseUser,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val userViewModel: UserViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                UserViewModel(WallpaperRepository(db), user.uid, user)
            }
        },
    )

    val profileState by userViewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by userViewModel.isAdmin.collectAsStateWithLifecycle()
    val wallpapersState by userViewModel.wallpapersState.collectAsStateWithLifecycle()
    val categoriesState by userViewModel.categoriesState.collectAsStateWithLifecycle()
    val bannersState by userViewModel.bannersState.collectAsStateWithLifecycle()
    val favoritesState by userViewModel.favoritesState.collectAsStateWithLifecycle()
    val downloadsState by userViewModel.downloadsState.collectAsStateWithLifecycle()
    val settings by userViewModel.appSettings.collectAsStateWithLifecycle()
    val searchQuery by userViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by userViewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val assetCache by userViewModel.assetCache.collectAsStateWithLifecycle()
    val isProcessingMedia by userViewModel.isProcessingMedia.collectAsStateWithLifecycle()
    val isLoadingRewardedAd by userViewModel.isLoadingRewardedAd.collectAsStateWithLifecycle()
    val unlocked2KIds by userViewModel.unlocked2KWallpaperIds.collectAsStateWithLifecycle()
    val showInterstitial by userViewModel.showInterstitialNotice.collectAsStateWithLifecycle()

    // Preload real AdMob Interstitial & Rewarded ads based on live Admin settings.
    LaunchedEffect(settings.interstitialAdUnitId, settings.interstitialAdsEnabled, settings.rewardedAdUnitId, settings.rewardedAdsEnabled) {
        if (settings.interstitialAdsEnabled) {
            AdMobAdController.preloadInterstitial(context, AdMobPlacementPolicy.resolveInterstitialUnitId(settings))
        }
        if (settings.rewardedAdsEnabled) {
            AdMobAdController.preloadRewarded(context, AdMobPlacementPolicy.resolveRewardedUnitId(settings))
        }
    }

    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()
    val allWallpapers = (wallpapersState as? UiState.Success)?.data.orEmpty()
    val favIds = remember(favorites) { favorites.map { it.wallpaperId }.toSet() }

    var activeTab by remember { mutableStateOf(UserNavTab.HOME) }
    var activeWallpaper by remember { mutableStateOf<WallpaperItem?>(null) }
    var inAdminMode by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(userViewModel) {
        userViewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    when {
        inAdminMode -> {
            AdminShellScreen(
                currentUserId = user.uid,
                userEmail = user.email,
                isAdminVerified = isAdmin,
                assetCache = assetCache,
                onRequestAsset = userViewModel::requestAssetIfNeeded,
                onExitAdmin = { inAdminMode = false },
            )
        }
        activeWallpaper != null -> {
            val latest = allWallpapers.firstOrNull { it.id == activeWallpaper?.id } ?: activeWallpaper!!
            WallpaperDetailScreen(
                wallpaper = latest,
                isFavorite = favIds.contains(latest.id),
                isProcessing = isProcessingMedia,
                isLoadingAd = isLoadingRewardedAd,
                is2KUnlocked = unlocked2KIds.contains(latest.id),
                showInterstitialNotice = showInterstitial,
                settings = settings,
                assetCache = assetCache,
                onRequestAsset = userViewModel::requestAssetIfNeeded,
                onToggleFavorite = { userViewModel.toggleFavorite(latest, favIds.contains(latest.id)) },
                onAction = { ctx, target -> userViewModel.performWallpaperAction(ctx, latest, target) },
                onUnlock2KDownload = { ctx -> userViewModel.unlock2KAndDownload(ctx, latest) },
                onDismissInterstitial = userViewModel::dismissInterstitialNotice,
                onBack = { activeWallpaper = null },
            )
        }
        else -> {
            val navItems = remember(favorites.size) {
                UserNavTab.entries.map { tab ->
                    NavDestinationItem(
                        key = tab.name.lowercase(),
                        label = tab.label,
                        selectedIcon = tab.selectedIcon,
                        unselectedIcon = tab.unselectedIcon,
                        badgeCount = if (tab == UserNavTab.FAVORITES) favorites.size else 0,
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize().auroraBackdrop()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = AmoledBlack.copy(alpha = 0f),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            AmoledBottomNavBar(
                                items = navItems,
                                selectedKey = activeTab.name.lowercase(),
                                onSelect = { key ->
                                    UserNavTab.entries.firstOrNull { it.name.lowercase() == key }
                                        ?.let { activeTab = it }
                                },
                            )
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (useRail) {
                            AmoledNavigationRail(
                                items = navItems,
                                selectedKey = activeTab.name.lowercase(),
                                isAdmin = isAdmin,
                                onSelect = { key ->
                                    UserNavTab.entries.firstOrNull { it.name.lowercase() == key }
                                        ?.let { activeTab = it }
                                },
                                onOpenAdmin = { inAdminMode = true },
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .statusBarsPadding(),
                        ) {
                            Crossfade(targetState = activeTab, label = "user_tab_crossfade") { tab ->
                                when (tab) {
                                    UserNavTab.HOME -> UserHomeScreen(
                                        wallpapersState = wallpapersState,
                                        categoriesState = categoriesState,
                                        bannersState = bannersState,
                                        favorites = favorites,
                                        settings = settings,
                                        isAdmin = isAdmin,
                                        searchQuery = searchQuery,
                                        selectedCategoryId = selectedCategoryId,
                                        assetCache = assetCache,
                                        onSearchQueryChange = userViewModel::updateSearchQuery,
                                        onSelectCategory = userViewModel::selectCategory,
                                        onRequestAsset = userViewModel::requestAssetIfNeeded,
                                        onOpenWallpaper = { wall ->
                                            userViewModel.onWallpaperOpened(wall)
                                            activeWallpaper = wall
                                        },
                                        onToggleFavorite = userViewModel::toggleFavorite,
                                        onOpenAdmin = { inAdminMode = true },
                                    )
                                    UserNavTab.CATEGORIES -> UserCategoriesScreen(
                                        categoriesState = categoriesState,
                                        wallpapersState = wallpapersState,
                                        assetCache = assetCache,
                                        onRequestAsset = userViewModel::requestAssetIfNeeded,
                                        onCategoryPicked = { catId ->
                                            userViewModel.selectCategory(catId)
                                            activeTab = UserNavTab.HOME
                                        },
                                    )
                                    UserNavTab.FAVORITES -> UserFavoritesScreen(
                                        favoritesState = favoritesState,
                                        allWallpapers = allWallpapers,
                                        assetCache = assetCache,
                                        onRequestAsset = userViewModel::requestAssetIfNeeded,
                                        onOpenWallpaper = { wall ->
                                            userViewModel.onWallpaperOpened(wall)
                                            activeWallpaper = wall
                                        },
                                        onRemoveFavorite = { wall -> userViewModel.toggleFavorite(wall, true) },
                                        onBrowseHome = { activeTab = UserNavTab.HOME },
                                    )
                                    UserNavTab.PROFILE -> UserProfileScreen(
                                        profileState = profileState,
                                        downloadsState = downloadsState,
                                        favoritesCount = favorites.size,
                                        settings = settings,
                                        isAdmin = isAdmin,
                                        firebaseEmail = user.email,
                                        firebaseEmailVerified = user.isEmailVerified,
                                        onUpdateDisplayName = userViewModel::updateProfileName,
                                        onOpenAdminPanel = { inAdminMode = true },
                                        onTriggerRewarded = { userViewModel.triggerRewardedPreview(context) },
                                        onSignOut = {
                                            signOut(
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onSignOutComplete = onSignedOut,
                                            )
                                        },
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
