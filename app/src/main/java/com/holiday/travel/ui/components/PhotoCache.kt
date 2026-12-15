package com.holiday.travel.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Cache gambar katalog (RGB_565, hemat 50% RAM) & cache foto profil lokal agar tidak pernah
 * mendekode bitmap di UI thread.
 */
internal object PhotoCache {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt().coerceIn(10 * 1024, 20 * 1024)

    private data class PhotoKey(@DrawableRes val id: Int, val thumbnail: Boolean)
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val decoder = Dispatchers.IO.limitedParallelism(2)
    private val cache = object : LruCache<PhotoKey, ImageBitmap>(maxKb) {
        override fun sizeOf(key: PhotoKey, value: ImageBitmap): Int =
            ((value.width * value.height * 2) / 1024).coerceAtLeast(1)
    }

    private val fileCache = object : LruCache<String, ImageBitmap>(4 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            ((value.width * value.height * 4) / 1024).coerceAtLeast(1)
    }

    fun peek(@DrawableRes resId: Int, thumbnail: Boolean = false): ImageBitmap? =
        cache.get(PhotoKey(resId, thumbnail))

    suspend fun load(context: Context, @DrawableRes resId: Int, thumbnail: Boolean = false): ImageBitmap? {
        val key = PhotoKey(resId, thumbnail)
        cache.get(key)?.let { return it }
        return withContext(decoder) {
            cache.get(key) ?: decode(context, key)?.also { cache.put(key, it) }
        }
    }

    suspend fun preload(context: Context, resIds: List<Int>) {
        resIds.forEach { load(context, it) }
    }

    fun peekFile(path: String): ImageBitmap? = if (path.isBlank()) null else fileCache.get(path)

    suspend fun loadFile(path: String): ImageBitmap? {
        if (path.isBlank()) return null
        fileCache.get(path)?.let { return it }
        return withContext(Dispatchers.IO) {
            fileCache.get(path)?.let { return@withContext it }
            runCatching {
                if (path.startsWith("http://") || path.startsWith("https://")) {
                    val conn = (java.net.URL(path).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = 10_000
                        readTimeout = 15_000
                    }
                    try {
                        conn.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                    } finally {
                        conn.disconnect()
                    }
                } else {
                    val f = File(path)
                    if (!f.exists()) null else BitmapFactory.decodeFile(path)?.asImageBitmap()
                }
            }.getOrNull()?.also { fileCache.put(path, it) }
        }
    }

    fun evictFile(path: String) {
        if (path.isNotBlank()) fileCache.remove(path)
    }

    private fun decode(context: Context, key: PhotoKey): ImageBitmap? = runCatching {
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
            inScaled = false
            inSampleSize = if (key.thumbnail) 2 else 1
        }
        BitmapFactory.decodeResource(context.resources, key.id, opts)?.apply { prepareToDraw() }?.asImageBitmap()
    }.getOrNull()
}
