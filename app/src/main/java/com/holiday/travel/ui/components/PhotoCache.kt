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

/**
 * Cache gambar di memori dengan format RGB_565 (hemat 50% RAM & upload GPU 2x lebih cepat)
 * sehingga perpindahan menu dan scrolling tidak pernah mendekode gambar di UI thread.
 */
internal object PhotoCache {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024L / 6L).toInt().coerceIn(12 * 1024, 28 * 1024)

    private val cache = object : LruCache<Int, ImageBitmap>(maxKb) {
        override fun sizeOf(key: Int, value: ImageBitmap): Int =
            ((value.width * value.height * 2) / 1024).coerceAtLeast(1)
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

    private fun decode(context: Context, @DrawableRes resId: Int): ImageBitmap? = runCatching {
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
            inScaled = false
        }
        BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
    }.getOrNull()
}
