package com.example.ui.components

import android.content.ComponentCallbacks2
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

/**
 * Bounded LRU cache & downsampled decoder (`BitmapFactory.Options.inSampleSize`) for drawable
 * photos and illustrations so Compose never decodes multi-megabyte full-res bitmaps for
 * compact UI slots (avatars, thumbnails, cards).
 */
object SampledBitmapCache {
    private val maxCacheKb: Int = run {
        val maxAppKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        (maxAppKb / 20).coerceIn(2048, 6144) // 2 MB - 6 MB hard ceiling
    }

    private val cache = object : LruCache<String, ImageBitmap>(maxCacheKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // Estimate decoded size in KB (width * height * 4 bytes)
            return ((value.width * value.height * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    fun decodeSampled(
        resources: Resources,
        @DrawableRes resId: Int,
        reqWidthPx: Int,
        reqHeightPx: Int,
        preferRgb565: Boolean,
    ): ImageBitmap? {
        val safeW = reqWidthPx.coerceAtLeast(48)
        val safeH = reqHeightPx.coerceAtLeast(48)
        val cacheKey = "${resId}_${safeW}x${safeH}_$preferRgb565"
        cache.get(cacheKey)?.let { return it }

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeResource(resources, resId, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, safeW, safeH)
            inPreferredConfig = if (preferRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
        }
        val bitmap = runCatching {
            BitmapFactory.decodeResource(resources, resId, decodeOptions)
        }.getOrNull() ?: return null

        val imageBitmap = bitmap.asImageBitmap()
        cache.put(cacheKey, imageBitmap)
        return imageBitmap
    }

    fun trimMemory(level: Int) {
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> cache.evictAll()
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> cache.trimToSize(maxCacheKb / 2)
        }
    }

    fun clear() {
        cache.evictAll()
    }

    private fun calculateInSampleSize(
        outWidth: Int,
        outHeight: Int,
        reqWidth: Int,
        reqHeight: Int,
    ): Int {
        var inSampleSize = 1
        if (outHeight > reqHeight || outWidth > reqWidth) {
            val halfHeight = outHeight / 2
            val halfWidth = outWidth / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}

@Composable
fun rememberSampledImagePainter(
    @DrawableRes resId: Int,
    targetWidthDp: Dp,
    targetHeightDp: Dp,
    preferRgb565: Boolean = true,
): Painter {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reqWidthPx = with(density) { targetWidthDp.toPx().roundToInt() }.coerceAtLeast(64)
    val reqHeightPx = with(density) { targetHeightDp.toPx().roundToInt() }.coerceAtLeast(64)

    val sampled = remember(resId, reqWidthPx, reqHeightPx, preferRgb565) {
        runCatching {
            SampledBitmapCache.decodeSampled(
                resources = context.resources,
                resId = resId,
                reqWidthPx = reqWidthPx,
                reqHeightPx = reqHeightPx,
                preferRgb565 = preferRgb565,
            )
        }.getOrNull()
    }

    return if (sampled != null) {
        remember(sampled) { BitmapPainter(sampled) }
    } else {
        painterResource(id = resId)
    }
}
