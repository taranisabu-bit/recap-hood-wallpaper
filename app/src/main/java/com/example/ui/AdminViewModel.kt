package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRole
import com.example.data.AppSettings
import com.example.data.BannerItem
import com.example.data.DownloadRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.data.WallpaperRepository
import com.example.data.userFriendlyMessage
import com.example.media.WallpaperMediaHelper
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

class AdminViewModel(
    private val repository: WallpaperRepository,
    val adminUserId: String,
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(fallback: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallback, rootError)
                emit(UiState.Error(rootError.userFriendlyMessage(fallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val wallpapersState: StateFlow<UiState<List<WallpaperItem>>> =
        repository.observeAllWallpapersAdmin().toUiStateFlow("Failed to load wallpapers")

    val categoriesState: StateFlow<UiState<List<WallpaperCategory>>> =
        repository.observeAllCategoriesAdmin().toUiStateFlow("Failed to load categories")

    val bannersState: StateFlow<UiState<List<BannerItem>>> =
        repository.observeAllBannersAdmin().toUiStateFlow("Failed to load banners")

    val usersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsersAdmin().toUiStateFlow("Failed to load users")

    val adminsState: StateFlow<UiState<List<AdminRole>>> =
        repository.observeAllAdminsAdmin().toUiStateFlow("Failed to load admin roles")

    val downloadsState: StateFlow<UiState<List<DownloadRecord>>> =
        repository.observeAllDownloadsAdmin().toUiStateFlow("Failed to load download records")

    val settingsState: StateFlow<UiState<AppSettings>> =
        repository.observeAppSettings().toUiStateFlow("Failed to load app settings")

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun publishStarterPack() = runAction("Starter AMOLED catalog published!") {
        repository.seedStarterCatalog()
    }

    fun saveWallpaper(
        context: Context,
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
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                var finalAssetId = existingAssetId
                var finalResKey = existingResKey
                var finalUrl = imageUrl.trim()

                if (pickedUri != null) {
                    val encoded = WallpaperMediaHelper.compressUriForUpload(
                        context.applicationContext,
                        pickedUri,
                    ).getOrElse { err ->
                        _events.tryEmit(err.localizedMessage ?: "Failed to compress image.")
                        return@launch
                    }
                    finalAssetId = repository.uploadWallpaperAsset(
                        base64Data = encoded.base64Data,
                        mimeType = encoded.mimeType,
                        width = encoded.width,
                        height = encoded.height,
                        byteSize = encoded.byteSize,
                    ).getOrElse { err ->
                        _events.tryEmit(err.userFriendlyMessage("Image upload failed."))
                        return@launch
                    }
                    finalResKey = ""
                    finalUrl = ""
                } else if (finalUrl.startsWith("https://")) {
                    finalAssetId = ""
                    finalResKey = ""
                }

                val tags = tagsRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(10)
                val result = if (editingId.isNullOrBlank()) {
                    repository.createWallpaper(
                        title = title,
                        description = description,
                        categoryId = categoryId,
                        categoryName = categoryName,
                        imageUrl = finalUrl,
                        assetId = finalAssetId,
                        resKey = finalResKey,
                        resolution = resolution,
                        aspectRatio = aspectRatio,
                        tags = tags,
                        featured = featured,
                        trending = trending,
                        status = status,
                    ).map { }
                } else {
                    repository.updateWallpaper(
                        wallpaperId = editingId,
                        title = title,
                        description = description,
                        categoryId = categoryId,
                        categoryName = categoryName,
                        imageUrl = finalUrl,
                        assetId = finalAssetId,
                        resKey = finalResKey,
                        resolution = resolution,
                        aspectRatio = aspectRatio,
                        tags = tags,
                        featured = featured,
                        trending = trending,
                        status = status,
                    )
                }

                result.onSuccess {
                    _events.tryEmit(if (editingId.isNullOrBlank()) "Wallpaper published live!" else "Wallpaper updated.")
                    onComplete()
                }.onFailure { err ->
                    _events.tryEmit(err.userFriendlyMessage("Could not save wallpaper."))
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun toggleWallpaperFlag(wallpaperId: String, field: String, value: Boolean) =
        runAction("Updated wallpaper highlight.") {
            repository.toggleWallpaperFlag(wallpaperId, field, value)
        }

    fun deleteWallpaper(item: WallpaperItem) =
        runAction("Wallpaper deleted.") {
            repository.deleteWallpaper(item)
        }

    fun createCategory(
        name: String,
        description: String,
        coverUrl: String,
        coverResKey: String,
        sortOrder: Long,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.createCategory(
                    name = name,
                    description = description,
                    coverUrl = coverUrl,
                    coverResKey = coverResKey,
                    sortOrder = sortOrder,
                    active = true,
                ).onSuccess {
                    _events.tryEmit("Category saved.")
                    onComplete()
                }.onFailure { err ->
                    _events.tryEmit(err.userFriendlyMessage("Could not save category."))
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun deleteCategory(categoryId: String) =
        runAction("Category deleted.") {
            repository.deleteCategory(categoryId)
        }

    fun saveBanner(
        bannerId: String?,
        title: String,
        subtitle: String,
        imageUrl: String,
        resKey: String,
        ctaLabel: String,
        targetCategoryId: String,
        targetWallpaperId: String,
        sortOrder: Long,
        active: Boolean,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.upsertBanner(
                    bannerId = bannerId,
                    title = title,
                    subtitle = subtitle,
                    imageUrl = imageUrl,
                    assetId = "",
                    resKey = resKey,
                    ctaLabel = ctaLabel,
                    targetCategoryId = targetCategoryId,
                    targetWallpaperId = targetWallpaperId,
                    sortOrder = sortOrder,
                    active = active,
                ).onSuccess {
                    _events.tryEmit("Home banner saved.")
                    onComplete()
                }.onFailure { err ->
                    _events.tryEmit(err.userFriendlyMessage("Could not save banner."))
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun deleteBanner(bannerId: String) =
        runAction("Banner deleted.") {
            repository.deleteBanner(bannerId)
        }

    fun updateUserAccess(
        user: UserProfile,
        newRole: String,
        newAccessStatus: String,
    ) = runAction("Updated access for ${user.displayName}.") {
        repository.updateUserAccess(
            targetUserId = user.userId.ifBlank { user.id },
            targetEmail = user.email,
            newRole = newRole,
            newAccessStatus = newAccessStatus,
        )
    }

    fun saveSettings(settings: AppSettings) =
        runAction("Settings saved to Cloud Firestore.") {
            repository.saveAppSettings(settings)
        }

    private fun runAction(successMessage: String, block: suspend () -> Result<*>) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block()
                    .onSuccess { _events.tryEmit(successMessage) }
                    .onFailure { err -> _events.tryEmit(err.userFriendlyMessage("Operation failed.")) }
            } finally {
                _isBusy.value = false
            }
        }
    }

    private companion object {
        const val TAG = "AdminVM"
    }
}
