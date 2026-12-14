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

    private val cache = object : LruCache<Int, ImageBitmap>(maxKb) {
        override fun sizeOf(key: Int, value: ImageBitmap): Int =
            ((value.width * value.height * 2) / 1024).coerceAtLeast(1)
    }

    private val fileCache = object : LruCache<String, ImageBitmap>(4 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            ((value.width * value.height * 4) / 1024).coerceAtLeast(1)
    }

    fun peek(@DrawableRes resId: Int): ImageBitmap? = cache.get(resId)

    suspend fun load(context: Context, @DrawableRes resId: Int): ImageBitmap? {
        cache.get(resId)?.let { return it }
        return withContext(Dispatchers.IO) {
            cache.get(resId)?.let { return@withContext it }
            decode(context, resId)?.also { cache.put(resId, it) }
        }
    }

    suspend fun preload(context: Context, resIds: List<Int>) = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        resIds.forEach { id ->
            if (cache.get(id) == null) {
                decode(appCtx, id)?.let { cache.put(id, it) }
            }
        }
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

    private fun decode(context: Context, @DrawableRes resId: Int): ImageBitmap? = runCatching {
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
            inScaled = false
        }
        BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
    }.getOrNull()
}
