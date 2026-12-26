package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdMobAdController
import com.example.ads.AdMobPlacementPolicy
import com.example.auth.findActivity
import com.example.data.AppSettings
import com.example.data.BannerItem
import com.example.data.DownloadRecord
import com.example.data.FavoriteItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WallpaperApplyTarget
import com.example.data.WallpaperAsset
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.data.WallpaperRepository
import com.example.data.userFriendlyMessage
import com.example.media.WallpaperMediaHelper
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(
    private val repository: WallpaperRepository,
    val currentUserId: String,
    private val initialFirebaseUser: FirebaseUser?,
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(tag: String, fallback: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(tag, fallback, rootError)
                emit(UiState.Error(rootError.userFriendlyMessage(fallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow(TAG, "Unable to load profile")

    val isAdmin: StateFlow<Boolean> =
        repository.observeIsAdmin(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(false)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val wallpapersState: StateFlow<UiState<List<WallpaperItem>>> =
        repository.observePublishedWallpapers()
            .toUiStateFlow(TAG, "Unable to load wallpapers")

    val categoriesState: StateFlow<UiState<List<WallpaperCategory>>> =
        repository.observeActiveCategories()
            .toUiStateFlow(TAG, "Unable to load categories")

    val bannersState: StateFlow<UiState<List<BannerItem>>> =
        repository.observeActiveBanners()
            .toUiStateFlow(TAG, "Unable to load home banners")

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
        repository.observeFavorites(currentUserId)
            .toUiStateFlow(TAG, "Unable to load favorites")

    val downloadsState: StateFlow<UiState<List<DownloadRecord>>> =
        repository.observeUserDownloads(currentUserId)
            .toUiStateFlow(TAG, "Unable to load download history")

    val appSettings: StateFlow<AppSettings> =
        repository.observeAppSettings()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(AppSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _assetCache = MutableStateFlow<Map<String, WallpaperAsset>>(emptyMap())
    val assetCache: StateFlow<Map<String, WallpaperAsset>> = _assetCache.asStateFlow()

    private val _isProcessingMedia = MutableStateFlow(false)
    val isProcessingMedia: StateFlow<Boolean> = _isProcessingMedia.asStateFlow()

    private val _isLoadingRewardedAd = MutableStateFlow(false)
    val isLoadingRewardedAd: StateFlow<Boolean> = _isLoadingRewardedAd.asStateFlow()

    private val _unlocked2KWallpaperIds = MutableStateFlow<Set<String>>(emptySet())
    val unlocked2KWallpaperIds: StateFlow<Set<String>> = _unlocked2KWallpaperIds.asStateFlow()

    private val _showInterstitialNotice = MutableStateFlow(false)
    val showInterstitialNotice: StateFlow<Boolean> = _showInterstitialNotice.asStateFlow()

    private val _showRewardedNotice = MutableStateFlow(false)
    val showRewardedNotice: StateFlow<Boolean> = _showRewardedNotice.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val viewedInSession = mutableSetOf<String>()
    private var completedDownloadsInSession = 0

    init {
        if (initialFirebaseUser != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(initialFirebaseUser)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun dismissInterstitialNotice() {
        _showInterstitialNotice.value = false
    }

    fun dismissRewardedNotice() {
        _showRewardedNotice.value = false
    }

    fun requestAssetIfNeeded(assetId: String) {
        if (assetId.isBlank() || _assetCache.value.containsKey(assetId)) return
        viewModelScope.launch {
            repository.getWallpaperAsset(assetId).onSuccess { asset ->
                if (asset != null) {
                    _assetCache.value = _assetCache.value + (assetId to asset)
                }
            }
        }
    }

    fun onWallpaperOpened(wallpaper: WallpaperItem) {
        if (wallpaper.assetId.isNotBlank()) requestAssetIfNeeded(wallpaper.assetId)
        if (wallpaper.id.isNotBlank() && viewedInSession.add(wallpaper.id)) {
            viewModelScope.launch {
                repository.recordView(wallpaper.id)
            }
        }
    }

    fun toggleFavorite(wallpaper: WallpaperItem, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(wallpaper, currentlyFavorite)
                .onSuccess { nowFav ->
                    _snackbarEvents.tryEmit(
                        if (nowFav) "Added to Favorites" else "Removed from Favorites"
                    )
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.userFriendlyMessage("Could not update favorites"))
                }
        }
    }

    fun updateProfileName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(currentUserId, name)
                .onSuccess { _snackbarEvents.tryEmit("Profile name updated") }
                .onFailure { err -> _snackbarEvents.tryEmit(err.userFriendlyMessage("Could not update profile")) }
        }
    }

    /**
     * Unlocks 2K Ultra HD download strictly after a real Google AdMob Rewarded Ad finishes,
     * unless Admin has disabled rewarded ads in Firestore AppSettings.
     */
    fun unlock2KAndDownload(
        context: Context,
        wallpaper: WallpaperItem,
    ) {
        val currentSettings = appSettings.value
        val alreadyUnlocked = _unlocked2KWallpaperIds.value.contains(wallpaper.id)
        if (alreadyUnlocked || !AdMobPlacementPolicy.isRewardedAvailable(currentSettings)) {
            performWallpaperAction(context, wallpaper, WallpaperApplyTarget.DOWNLOAD, is2K = true)
            return
        }

        val activity = context.findActivity()
        if (activity == null) {
            _snackbarEvents.tryEmit("Unable to open ad screen right now. Please try again.")
            return
        }

        val unitId = AdMobPlacementPolicy.resolveRewardedUnitId(currentSettings)
        AdMobAdController.loadAndShowRewarded(
            activity = activity,
            adUnitId = unitId,
            onLoadingChange = { loading -> _isLoadingRewardedAd.value = loading },
            onRewardEarned = {
                _unlocked2KWallpaperIds.value = _unlocked2KWallpaperIds.value + wallpaper.id
                _snackbarEvents.tryEmit("2K Ultra HD unlocked! Saving to Gallery...")
                performWallpaperAction(context, wallpaper, WallpaperApplyTarget.DOWNLOAD, is2K = true)
            },
            onDismissedWithoutReward = {
                _snackbarEvents.tryEmit("Watch the full ad to unlock 2K Ultra HD download.")
            },
            onUnavailable = { message ->
                _snackbarEvents.tryEmit(message)
            },
        )
    }

    fun performWallpaperAction(
        context: Context,
        wallpaper: WallpaperItem,
        target: WallpaperApplyTarget,
        is2K: Boolean = false,
    ) {
        if (_isProcessingMedia.value) return
        viewModelScope.launch {
            _isProcessingMedia.value = true
            try {
                var assetBase64 = _assetCache.value[wallpaper.assetId]?.base64Data
                if (wallpaper.assetId.isNotBlank() && assetBase64 == null) {
                    val fetched = repository.getWallpaperAsset(wallpaper.assetId).getOrNull()
                    if (fetched != null) {
                        _assetCache.value = _assetCache.value + (wallpaper.assetId to fetched)
                        assetBase64 = fetched.base64Data
                    }
                }
                val bitmap = WallpaperMediaHelper.loadWallpaperBitmap(
                    context = context.applicationContext,
                    imageUrl = wallpaper.imageUrl,
                    resKey = wallpaper.resKey,
                    assetBase64 = assetBase64,
                ).getOrElse { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to load wallpaper image.")
                    return@launch
                }

                val outcome = if (target == WallpaperApplyTarget.DOWNLOAD) {
                    WallpaperMediaHelper.saveBitmapToGallery(
                        context.applicationContext,
                        bitmap,
                        wallpaper.title,
                        is2K = is2K,
                    )
                } else {
                    WallpaperMediaHelper.applyWallpaper(
                        context.applicationContext,
                        bitmap,
                        target,
                    )
                }

                outcome.onSuccess { message ->
                    repository.recordDownload(wallpaper, target)
                    completedDownloadsInSession += 1
                    _snackbarEvents.tryEmit(message)
                    val currentSettings = appSettings.value
                    if (AdMobPlacementPolicy.shouldShowInterstitial(completedDownloadsInSession, currentSettings)) {
                        val activity = context.findActivity()
                        if (activity != null) {
                            AdMobAdController.showInterstitialIfReady(
                                activity = activity,
                                adUnitId = AdMobPlacementPolicy.resolveInterstitialUnitId(currentSettings),
                                onFinished = {},
                            )
                        }
                    }
                }.onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Action failed. Try again.")
                }
            } finally {
                _isProcessingMedia.value = false
            }
        }
    }

    fun triggerRewardedPreview(context: Context) {
        val currentSettings = appSettings.value
        if (!AdMobPlacementPolicy.isRewardedAvailable(currentSettings)) {
            _snackbarEvents.tryEmit("Rewarded ad placement is currently disabled by Admin.")
            return
        }
        val activity = context.findActivity() ?: return
        AdMobAdController.loadAndShowRewarded(
            activity = activity,
            adUnitId = AdMobPlacementPolicy.resolveRewardedUnitId(currentSettings),
            onLoadingChange = { loading -> _isLoadingRewardedAd.value = loading },
            onRewardEarned = { _snackbarEvents.tryEmit("Test Rewarded Ad completed!") },
            onDismissedWithoutReward = { _snackbarEvents.tryEmit("Ad closed before reward completed.") },
            onUnavailable = { message -> _snackbarEvents.tryEmit(message) },
        )
    }

    private companion object {
        const val TAG = "UserVM"
    }
}
