package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val role: String = "user",
    val accessStatus: String = "active",
    val emailVerified: Boolean = false,
    val downloadCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminRole(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val label: String = "admin",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WallpaperCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val coverResKey: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WallpaperItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val imageUrl: String = "",
    val thumbnailUrl: String = "",
    val assetId: String = "",
    val resKey: String = "",
    val resolution: String = "4K AMOLED",
    val aspectRatio: String = "9:16",
    val tags: List<String> = emptyList(),
    val featured: Boolean = false,
    val trending: Boolean = false,
    val status: String = "published",
    val uploadedBy: String = "",
    val viewsCount: Long = 0L,
    val downloadsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WallpaperAsset(
    @DocumentId val id: String = "",
    val base64Data: String = "",
    val mimeType: String = "image/jpeg",
    val width: Long = 0L,
    val height: Long = 0L,
    val byteSize: Long = 0L,
    val uploadedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val wallpaperId: String = "",
    val title: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val imageUrl: String = "",
    val assetId: String = "",
    val resKey: String = "",
    val resolution: String = "4K AMOLED",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BannerItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String = "",
    val assetId: String = "",
    val resKey: String = "",
    val ctaLabel: String = "Explore",
    val targetCategoryId: String = "",
    val targetWallpaperId: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DownloadRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wallpaperId: String = "",
    val wallpaperTitle: String = "",
    val categoryName: String = "",
    val actionType: String = "download",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val appTagline: String = "Pure Black Luxury Wallpapers",
    val maintenanceMode: Boolean = false,
    val featuredSectionTitle: String = "Featured Drops",
    val trendingSectionTitle: String = "Trending Now",
    val allowHighResDownloads: Boolean = true,
    val bannerAdsEnabled: Boolean = true,
    val bannerAdUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    val interstitialAdsEnabled: Boolean = true,
    val interstitialAdUnitId: String = "ca-app-pub-3940256099942544/1033173712",
    val interstitialIntervalDownloads: Long = 3L,
    val rewardedAdsEnabled: Boolean = true,
    val rewardedAdUnitId: String = "ca-app-pub-3940256099942544/5224354917",
    val admobAppId: String = "ca-app-pub-3940256099942544~3347511713",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class WallpaperApplyTarget(val actionKey: String, val label: String) {
    DOWNLOAD("download", "Download to Gallery"),
    HOME("set_home", "Home Screen"),
    LOCK("set_lock", "Lock Screen"),
    BOTH("set_both", "Both Screens"),
}
