package com.example.media

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.LruCache
import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.WallpaperApplyTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

data class EncodedImageAsset(
    val base64Data: String,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val byteSize: Int,
)

object WallpaperMediaHelper {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    @DrawableRes
    fun resolveDrawableRes(resKey: String): Int? = when (resKey) {
        "img_amoled_supercar" -> R.drawable.img_amoled_supercar_1798306212364
        "img_amoled_anime" -> R.drawable.img_amoled_anime_1798306213470
        "img_amoled_gaming" -> R.drawable.img_amoled_gaming_1798306213380
        "img_amoled_hero_banner" -> R.drawable.img_amoled_hero_banner_1798306213481
        else -> null
    }

    fun decodeBase64Bitmap(cacheKey: String, base64Data: String): Bitmap? {
        bitmapCache.get(cacheKey)?.let { return it }
        return try {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            bitmapCache.put(cacheKey, bitmap)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    suspend fun compressUriForUpload(context: Context, uri: Uri): Result<EncodedImageAsset> =
        withContext(Dispatchers.IO) {
            try {
                val inputBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext Result.failure(IllegalStateException("Could not open selected image."))
                val original = BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size)
                    ?: return@withContext Result.failure(IllegalArgumentException("Selected file is not a valid image."))

                val maxDim = 1440
                val longest = max(original.width, original.height)
                val scaled = if (longest > maxDim) {
                    val ratio = maxDim.toFloat() / longest.toFloat()
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width * ratio).roundToInt().coerceAtLeast(1),
                        (original.height * ratio).roundToInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    original
                }

                // Target <= 540 KB binary so base64 stays cleanly under Firestore's 850k char rule bound.
                var quality = 86
                var jpegBytes: ByteArray
                do {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    jpegBytes = out.toByteArray()
                    quality -= 8
                } while (jpegBytes.size > 540_000 && quality >= 30)

                val finalWidth = scaled.width
                val finalHeight = scaled.height
                if (scaled !== original) scaled.recycle()
                original.recycle()

                if (jpegBytes.size > 640_000) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Image is too large after compression (${jpegBytes.size / 1024} KB). Please pick a smaller image or use an HTTPS URL.")
                    )
                }

                val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                Result.success(
                    EncodedImageAsset(
                        base64Data = b64,
                        mimeType = "image/jpeg",
                        width = finalWidth,
                        height = finalHeight,
                        byteSize = jpegBytes.size,
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun loadWallpaperBitmap(
        context: Context,
        imageUrl: String,
        resKey: String,
        assetBase64: String?,
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val drawableRes = resolveDrawableRes(resKey)
            if (drawableRes != null) {
                val bmp = BitmapFactory.decodeResource(context.resources, drawableRes)
                    ?: return@withContext Result.failure(IllegalStateException("Could not decode bundled wallpaper."))
                return@withContext Result.success(bmp)
            }
            if (!assetBase64.isNullOrBlank()) {
                val bytes = Base64.decode(assetBase64, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: return@withContext Result.failure(IllegalStateException("Could not decode uploaded wallpaper asset."))
                return@withContext Result.success(bmp)
            }
            if (imageUrl.startsWith("https://")) {
                val request = Request.Builder().url(imageUrl).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("Image download failed (HTTP ${response.code}).")
                        )
                    }
                    val bodyBytes = response.body?.bytes()
                        ?: return@withContext Result.failure(IllegalStateException("Empty image response."))
                    val bmp = BitmapFactory.decodeByteArray(bodyBytes, 0, bodyBytes.size)
                        ?: return@withContext Result.failure(IllegalStateException("Downloaded file is not a valid image."))
                    return@withContext Result.success(bmp)
                }
            }
            Result.failure(IllegalStateException("No valid image source available for this wallpaper."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        title: String,
        is2K: Boolean = false,
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val exportBitmap = if (is2K && bitmap.width < 1440 && bitmap.height < 2560) {
                val scale = max(1440f / bitmap.width.toFloat(), 1f).coerceAtMost(2.5f)
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).roundToInt(),
                    (bitmap.height * scale).roundToInt(),
                    true,
                )
            } else if (!is2K && bitmap.width > 1080) {
                val ratio = 1080f / bitmap.width.toFloat()
                Bitmap.createScaledBitmap(
                    bitmap,
                    1080,
                    (bitmap.height * ratio).roundToInt().coerceAtLeast(1),
                    true,
                )
            } else {
                bitmap
            }
            val jpegQuality = if (is2K) 98 else 86
            val qualityTag = if (is2K) "2k" else "hd"
            val sanitized = title
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "wallpaper" }
                .take(40)
            val fileName = "recap_hood_${sanitized}_${qualityTag}_${System.currentTimeMillis()}.jpg"

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/RecapHoodWallpapers",
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext Result.failure(IllegalStateException("Failed to create MediaStore entry."))
                    resolver.openOutputStream(uri)?.use { out ->
                        exportBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, out)
                    } ?: return@withContext Result.failure(IllegalStateException("Failed to open output stream."))
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    Result.success(
                        if (is2K) "Saved 2K Ultra HD to Pictures/RecapHoodWallpapers"
                        else "Saved Standard HD to Pictures/RecapHoodWallpapers"
                    )
                } else {
                    val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "RecapHoodWallpapers")
                    if (!dir.exists()) dir.mkdirs()
                    val outFile = File(dir, fileName)
                    FileOutputStream(outFile).use { out ->
                        exportBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, out)
                    }
                    Result.success(if (is2K) "Saved 2K Ultra HD (${outFile.name})" else "Saved HD (${outFile.name})")
                }
            } finally {
                if (exportBitmap !== bitmap) exportBitmap.recycle()
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun applyWallpaper(
        context: Context,
        bitmap: Bitmap,
        target: WallpaperApplyTarget,
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val manager = WallpaperManager.getInstance(context)
            when (target) {
                WallpaperApplyTarget.HOME -> {
                    manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                    Result.success("Applied to Home Screen")
                }
                WallpaperApplyTarget.LOCK -> {
                    manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                    Result.success("Applied to Lock Screen")
                }
                WallpaperApplyTarget.BOTH -> {
                    manager.setBitmap(
                        bitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK,
                    )
                    Result.success("Applied to Home & Lock Screens")
                }
                WallpaperApplyTarget.DOWNLOAD -> {
                    saveBitmapToGallery(context, bitmap, "recap_hood")
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
