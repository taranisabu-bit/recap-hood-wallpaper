package com.example.data

import android.content.Context
import com.example.R
import com.example.auth.OWNER_ADMIN_EMAIL
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WallpaperRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- User Profile & Trusted Admin Verification ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val docPath = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            val safePhoto = user.photoUrl?.toString()?.takeIf { it.startsWith("https://") && it.length <= 1000 }
            val safeName = user.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
                ?: user.email?.substringBefore("@")?.take(40)
                ?: "Recap Member"
            val safeEmail = user.email.orEmpty().take(160)

            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "role" to "user",
                    "accessStatus" to "active",
                    "emailVerified" to user.isEmailVerified,
                    "downloadCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "emailVerified" to user.isEmailVerified,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (snap.getString("displayName").isNullOrBlank()) {
                    updates["displayName"] = safeName
                }
                if (safePhoto != null && snap.getString("photoUrl").isNullOrBlank()) {
                    updates["photoUrl"] = safePhoto
                }
                docRef.update(updates.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user profile stream." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun updateDisplayName(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cannot edit another user's profile." }
            val trimmed = displayName.trim()
            require(trimmed.length in 1..80) { "Display name must be between 1 and 80 characters." }
            db.collection("users").document(userId).update(
                mapOf(
                    "displayName" to trimmed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeIsAdmin(userId: String): Flow<Boolean> = flow {
        val uid = requireUserId()
        val emailVerifiedOwner = auth.currentUser?.let { u ->
            u.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && u.isEmailVerified
        } ?: false
        val path = "admins/$userId"
        emitAll(
            db.collection("admins").document(userId)
                .snapshots()
                .map { snap -> emailVerifiedOwner || snap.exists() }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    // --- User Catalog Streams (Strictly Query-Aligned with Security Rules) ---

    fun observePublishedWallpapers(): Flow<List<WallpaperItem>> = flow {
        val uid = requireUserId()
        val path = "wallpapers"
        emitAll(
            db.collection("wallpapers")
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WallpaperItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeActiveCategories(): Flow<List<WallpaperCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        emitAll(
            db.collection("categories")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WallpaperCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<WallpaperCategory> { it.sortOrder }.thenBy { it.name })
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeActiveBanners(): Flow<List<BannerItem>> = flow {
        val uid = requireUserId()
        val path = "banners"
        emitAll(
            db.collection("banners")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BannerItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user favorites stream." }
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeUserDownloads(userId: String): Flow<List<DownloadRecord>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Refusing cross-user download stream." }
        val path = "downloads"
        emitAll(
            db.collection("downloads")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DownloadRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAppSettings(): Flow<AppSettings> = flow {
        val uid = requireUserId()
        val path = "app_settings/global"
        emitAll(
            db.collection("app_settings").document("global")
                .snapshots()
                .map { snap ->
                    snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppSettings()
                }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun getWallpaperAsset(assetId: String): Result<WallpaperAsset?> {
        if (assetId.isBlank()) return Result.success(null)
        val path = "wallpaper_assets/$assetId"
        return try {
            requireUserId()
            val snap = db.collection("wallpaper_assets").document(assetId).get().await()
            val asset = snap.toObject(WallpaperAsset::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(asset)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // --- User Actions (Favorites, Views, Downloads) ---

    suspend fun toggleFavorite(wallpaper: WallpaperItem, currentlyFavorite: Boolean): Result<Boolean> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/${wallpaper.id}"
        return try {
            val uid = requireUserId()
            require(wallpaper.id.isNotBlank()) { "Invalid wallpaper ID." }
            val favRef = db.collection("users").document(uid)
                .collection("favorites").document(wallpaper.id)
            if (currentlyFavorite) {
                favRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "wallpaperId" to wallpaper.id,
                    "title" to wallpaper.title.take(80),
                    "categoryId" to wallpaper.categoryId,
                    "categoryName" to wallpaper.categoryName.take(40),
                    "imageUrl" to wallpaper.imageUrl,
                    "assetId" to wallpaper.assetId,
                    "resKey" to wallpaper.resKey,
                    "resolution" to wallpaper.resolution.take(32),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                favRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordView(wallpaperId: String): Result<Unit> {
        if (wallpaperId.isBlank()) return Result.success(Unit)
        val path = "wallpapers/$wallpaperId"
        return try {
            requireUserId()
            db.collection("wallpapers").document(wallpaperId)
                .update("viewsCount", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordDownload(
        wallpaper: WallpaperItem,
        target: WallpaperApplyTarget,
    ): Result<Unit> {
        val path = "downloads"
        return try {
            val uid = requireUserId()
            val dlRef = db.collection("downloads").document()
            val payload = mapOf(
                "userId" to uid,
                "wallpaperId" to wallpaper.id,
                "wallpaperTitle" to wallpaper.title.take(80),
                "categoryName" to wallpaper.categoryName.take(40),
                "actionType" to target.actionKey,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            dlRef.set(payload).await()
            db.collection("wallpapers").document(wallpaper.id)
                .update("downloadsCount", FieldValue.increment(1L))
                .await()
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "downloadCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Admin Streams (Authorized Admins Only via Security Rules) ---

    fun observeAllWallpapersAdmin(): Flow<List<WallpaperItem>> = flow {
        val uid = requireUserId()
        val path = "wallpapers"
        emitAll(
            db.collection("wallpapers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WallpaperItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllCategoriesAdmin(): Flow<List<WallpaperCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        emitAll(
            db.collection("categories")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WallpaperCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<WallpaperCategory> { it.sortOrder }.thenBy { it.name })
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllBannersAdmin(): Flow<List<BannerItem>> = flow {
        val uid = requireUserId()
        val path = "banners"
        emitAll(
            db.collection("banners")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BannerItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllAdminsAdmin(): Flow<List<AdminRole>> = flow {
        val uid = requireUserId()
        val path = "admins"
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminRole::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllDownloadsAdmin(): Flow<List<DownloadRecord>> = flow {
        val uid = requireUserId()
        val path = "downloads"
        emitAll(
            db.collection("downloads")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DownloadRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    // --- Admin Mutations ---

    suspend fun uploadWallpaperAsset(
        base64Data: String,
        mimeType: String,
        width: Int,
        height: Int,
        byteSize: Int,
    ): Result<String> {
        val assetRef = db.collection("wallpaper_assets").document()
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "base64Data" to base64Data,
                "mimeType" to mimeType,
                "width" to width.toLong(),
                "height" to height.toLong(),
                "byteSize" to byteSize.toLong(),
                "uploadedBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            assetRef.set(payload).await()
            Result.success(assetRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, assetRef.path)
            Result.failure(e)
        }
    }

    suspend fun createWallpaper(
        title: String,
        description: String,
        categoryId: String,
        categoryName: String,
        imageUrl: String,
        assetId: String,
        resKey: String,
        resolution: String,
        aspectRatio: String,
        tags: List<String>,
        featured: Boolean,
        trending: Boolean,
        status: String,
    ): Result<String> {
        val docRef = db.collection("wallpapers").document()
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Title is required." }
            require(imageUrl.isNotBlank() || assetId.isNotBlank() || resKey.isNotBlank()) {
                "Pick an image or enter an HTTPS image URL."
            }
            if (imageUrl.isNotBlank() && !imageUrl.startsWith("https://")) {
                throw IllegalArgumentException("Image URL must start with https://")
            }
            val cleanTags = tags.map { it.trim().take(32) }.filter { it.isNotEmpty() }.take(10)
            val payload = mapOf(
                "title" to cleanTitle,
                "description" to description.trim().take(500),
                "categoryId" to categoryId,
                "categoryName" to categoryName.trim().take(40),
                "imageUrl" to imageUrl.trim().take(1000),
                "thumbnailUrl" to imageUrl.trim().take(1000),
                "assetId" to assetId,
                "resKey" to resKey,
                "resolution" to resolution.trim().ifEmpty { "4K AMOLED" }.take(32),
                "aspectRatio" to aspectRatio.trim().ifEmpty { "9:16" }.take(20),
                "tags" to cleanTags,
                "featured" to featured,
                "trending" to trending,
                "status" to if (status == "draft") "draft" else "published",
                "uploadedBy" to uid,
                "viewsCount" to 0L,
                "downloadsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateWallpaper(
        wallpaperId: String,
        title: String,
        description: String,
        categoryId: String,
        categoryName: String,
        imageUrl: String,
        assetId: String,
        resKey: String,
        resolution: String,
        aspectRatio: String,
        tags: List<String>,
        featured: Boolean,
        trending: Boolean,
        status: String,
    ): Result<Unit> {
        val path = "wallpapers/$wallpaperId"
        return try {
            requireUserId()
            require(wallpaperId.isNotBlank()) { "Invalid wallpaper ID." }
            if (imageUrl.isNotBlank() && !imageUrl.startsWith("https://")) {
                throw IllegalArgumentException("Image URL must start with https://")
            }
            val cleanTags = tags.map { it.trim().take(32) }.filter { it.isNotEmpty() }.take(10)
            db.collection("wallpapers").document(wallpaperId).update(
                mapOf(
                    "title" to title.trim().take(80),
                    "description" to description.trim().take(500),
                    "categoryId" to categoryId,
                    "categoryName" to categoryName.trim().take(40),
                    "imageUrl" to imageUrl.trim().take(1000),
                    "thumbnailUrl" to imageUrl.trim().take(1000),
                    "assetId" to assetId,
                    "resKey" to resKey,
                    "resolution" to resolution.trim().ifEmpty { "4K AMOLED" }.take(32),
                    "aspectRatio" to aspectRatio.trim().ifEmpty { "9:16" }.take(20),
                    "tags" to cleanTags,
                    "featured" to featured,
                    "trending" to trending,
                    "status" to if (status == "draft") "draft" else "published",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWallpaperFlag(
        wallpaperId: String,
        field: String,
        value: Boolean,
    ): Result<Unit> {
        require(field == "featured" || field == "trending") { "Unsupported wallpaper flag." }
        val path = "wallpapers/$wallpaperId"
        return try {
            requireUserId()
            db.collection("wallpapers").document(wallpaperId).update(
                mapOf(
                    field to value,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWallpaper(wallpaper: WallpaperItem): Result<Unit> {
        val path = "wallpapers/${wallpaper.id}"
        return try {
            requireUserId()
            db.collection("wallpapers").document(wallpaper.id).delete().await()
            if (wallpaper.assetId.isNotBlank()) {
                db.collection("wallpaper_assets").document(wallpaper.assetId).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createCategory(
        name: String,
        description: String,
        coverUrl: String,
        coverResKey: String,
        sortOrder: Long,
        active: Boolean = true,
        customId: String? = null,
    ): Result<Unit> {
        val cleanName = name.trim().take(40)
        val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "category" }.take(48)
        val docRef = if (customId != null) db.collection("categories").document(customId)
        else db.collection("categories").document(slug)
        return try {
            requireUserId()
            require(cleanName.isNotEmpty()) { "Category name is required." }
            if (coverUrl.isNotBlank() && !coverUrl.startsWith("https://")) {
                throw IllegalArgumentException("Cover URL must start with https://")
            }
            docRef.set(
                mapOf(
                    "name" to cleanName,
                    "slug" to slug,
                    "description" to description.trim().take(240),
                    "coverUrl" to coverUrl.trim().take(1000),
                    "coverResKey" to coverResKey.trim().take(80),
                    "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireUserId()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertBanner(
        bannerId: String?,
        title: String,
        subtitle: String,
        imageUrl: String,
        assetId: String,
        resKey: String,
        ctaLabel: String,
        targetCategoryId: String,
        targetWallpaperId: String,
        sortOrder: Long,
        active: Boolean,
    ): Result<Unit> {
        val docRef = if (bannerId.isNullOrBlank()) db.collection("banners").document()
        else db.collection("banners").document(bannerId)
        return try {
            requireUserId()
            if (imageUrl.isNotBlank() && !imageUrl.startsWith("https://")) {
                throw IllegalArgumentException("Banner URL must start with https://")
            }
            if (bannerId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "title" to title.trim().take(80),
                        "subtitle" to subtitle.trim().take(160),
                        "imageUrl" to imageUrl.trim().take(1000),
                        "assetId" to assetId,
                        "resKey" to resKey,
                        "ctaLabel" to ctaLabel.trim().ifEmpty { "Explore" }.take(32),
                        "targetCategoryId" to targetCategoryId,
                        "targetWallpaperId" to targetWallpaperId,
                        "sortOrder" to sortOrder.coerceIn(0L, 100L),
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title.trim().take(80),
                        "subtitle" to subtitle.trim().take(160),
                        "imageUrl" to imageUrl.trim().take(1000),
                        "assetId" to assetId,
                        "resKey" to resKey,
                        "ctaLabel" to ctaLabel.trim().ifEmpty { "Explore" }.take(32),
                        "targetCategoryId" to targetCategoryId,
                        "targetWallpaperId" to targetWallpaperId,
                        "sortOrder" to sortOrder.coerceIn(0L, 100L),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireUserId()
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserAccess(
        targetUserId: String,
        targetEmail: String,
        newRole: String,
        newAccessStatus: String,
    ): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            val adminUid = requireUserId()
            val safeRole = if (newRole == "admin") "admin" else "user"
            val safeAccess = if (newAccessStatus == "suspended") "suspended" else "active"
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "role" to safeRole,
                    "accessStatus" to safeAccess,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val adminRef = db.collection("admins").document(targetUserId)
            if (safeRole == "admin") {
                adminRef.set(
                    mapOf(
                        "userId" to targetUserId,
                        "email" to targetEmail.take(160),
                        "label" to "admin",
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                adminRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> {
        val path = "app_settings/global"
        return try {
            requireUserId()
            db.collection("app_settings").document("global").set(
                mapOf(
                    "appTagline" to settings.appTagline.trim().take(120),
                    "maintenanceMode" to settings.maintenanceMode,
                    "featuredSectionTitle" to settings.featuredSectionTitle.trim().ifEmpty { "Featured Drops" }.take(50),
                    "trendingSectionTitle" to settings.trendingSectionTitle.trim().ifEmpty { "Trending Now" }.take(50),
                    "allowHighResDownloads" to settings.allowHighResDownloads,
                    "bannerAdsEnabled" to settings.bannerAdsEnabled,
                    "bannerAdUnitId" to settings.bannerAdUnitId.trim().take(100),
                    "interstitialAdsEnabled" to settings.interstitialAdsEnabled,
                    "interstitialAdUnitId" to settings.interstitialAdUnitId.trim().take(100),
                    "interstitialIntervalDownloads" to settings.interstitialIntervalDownloads.coerceIn(1L, 20L),
                    "rewardedAdsEnabled" to settings.rewardedAdsEnabled,
                    "rewardedAdUnitId" to settings.rewardedAdUnitId.trim().take(100),
                    "admobAppId" to settings.admobAppId.trim().take(100),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Explicit Admin action to publish the 7 core categories, bundled AMOLED starter artwork,
     * hero banner, and default AdMob test configuration directly into Cloud Firestore.
     */
    suspend fun seedStarterCatalog(): Result<String> {
        return try {
            val uid = requireUserId()
            val categories = listOf(
                Triple("anime", "Anime", "img_amoled_anime" to "Monochrome anime silhouettes & obsidian night art"),
                Triple("gaming", "Gaming", "img_amoled_gaming" to "Sci-fi monoliths, minimal HUD & dark esports aesthetics"),
                Triple("cars", "Cars", "img_amoled_supercar" to "Matte dark coupes & midnight street machines"),
                Triple("nature", "Nature", "img_amoled_hero_banner" to "Moody nocturnal horizons & shadow landscapes"),
                Triple("amoled", "AMOLED", "img_amoled_gaming" to "True #000000 pixel-off battery-saving masterpieces"),
                Triple("aesthetic", "Aesthetic", "img_amoled_hero_banner" to "Brushed titanium curves & minimal luxury textures"),
                Triple("supercars", "Supercars", "img_amoled_supercar" to "Stealth carbon hypercars & razor LED DRLs"),
            )
            categories.forEachIndexed { index, (id, name, meta) ->
                val ref = db.collection("categories").document(id)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "name" to name,
                            "slug" to id,
                            "description" to meta.second,
                            "coverUrl" to "",
                            "coverResKey" to meta.first,
                            "sortOrder" to (index + 1).toLong(),
                            "active" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            val starterWalls = listOf(
                mapOf(
                    "docId" to "starter_obsidian_apex",
                    "title" to "Obsidian Apex",
                    "description" to "Stealth carbon-fiber hypercar emerging from pure #000000 darkness with razor-sharp LED blades.",
                    "categoryId" to "supercars",
                    "categoryName" to "Supercars",
                    "resKey" to "img_amoled_supercar",
                    "resolution" to "4K AMOLED",
                    "aspectRatio" to "9:16",
                    "tags" to listOf("supercar", "carbon", "amoled", "stealth"),
                    "featured" to true,
                    "trending" to true,
                ),
                mapOf(
                    "docId" to "starter_shadow_ronin",
                    "title" to "Shadow Ronin",
                    "description" to "Minimalist hooded cyber-ronin silhouette with crisp silver visor glare and drifting ash.",
                    "categoryId" to "anime",
                    "categoryName" to "Anime",
                    "resKey" to "img_amoled_anime",
                    "resolution" to "4K AMOLED",
                    "aspectRatio" to "9:16",
                    "tags" to listOf("anime", "ronin", "hood", "monochrome"),
                    "featured" to true,
                    "trending" to true,
                ),
                mapOf(
                    "docId" to "starter_eclipse_monolith",
                    "title" to "Eclipse Monolith",
                    "description" to "Floating obsidian shard framed by a pure white halo above mirror-still dark water.",
                    "categoryId" to "gaming",
                    "categoryName" to "Gaming",
                    "resKey" to "img_amoled_gaming",
                    "resolution" to "4K AMOLED",
                    "aspectRatio" to "9:16",
                    "tags" to listOf("gaming", "monolith", "scifi", "amoled"),
                    "featured" to true,
                    "trending" to false,
                ),
                mapOf(
                    "docId" to "starter_liquid_titanium",
                    "title" to "Liquid Titanium",
                    "description" to "Sculpted dark chrome ribbons dissolving into true black OLED negative space.",
                    "categoryId" to "aesthetic",
                    "categoryName" to "Aesthetic",
                    "resKey" to "img_amoled_hero_banner",
                    "resolution" to "4K UHD",
                    "aspectRatio" to "16:9",
                    "tags" to listOf("aesthetic", "titanium", "minimal", "luxury"),
                    "featured" to false,
                    "trending" to true,
                ),
            )
            for (wall in starterWalls) {
                val docId = wall["docId"] as String
                val ref = db.collection("wallpapers").document(docId)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "title" to wall["title"]!!,
                            "description" to wall["description"]!!,
                            "categoryId" to wall["categoryId"]!!,
                            "categoryName" to wall["categoryName"]!!,
                            "imageUrl" to "",
                            "thumbnailUrl" to "",
                            "assetId" to "",
                            "resKey" to wall["resKey"]!!,
                            "resolution" to wall["resolution"]!!,
                            "aspectRatio" to wall["aspectRatio"]!!,
                            "tags" to wall["tags"]!!,
                            "featured" to wall["featured"]!!,
                            "trending" to wall["trending"]!!,
                            "status" to "published",
                            "uploadedBy" to uid,
                            "viewsCount" to 0L,
                            "downloadsCount" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            val bannerRef = db.collection("banners").document("hero_launch")
            if (!bannerRef.get().await().exists()) {
                bannerRef.set(
                    mapOf(
                        "title" to "PURE BLACK LUXURY",
                        "subtitle" to "Curated 4K AMOLED drops engineered for deep OLED contrast.",
                        "imageUrl" to "",
                        "assetId" to "",
                        "resKey" to "img_amoled_hero_banner",
                        "ctaLabel" to "Explore Supercars",
                        "targetCategoryId" to "supercars",
                        "targetWallpaperId" to "starter_obsidian_apex",
                        "sortOrder" to 1L,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            val settingsRef = db.collection("app_settings").document("global")
            if (!settingsRef.get().await().exists()) {
                saveAppSettings(AppSettings()).getOrThrow()
            }
            Result.success("Starter AMOLED catalog published to Cloud Firestore.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "starter_catalog")
            Result.failure(e)
        }
    }
}
