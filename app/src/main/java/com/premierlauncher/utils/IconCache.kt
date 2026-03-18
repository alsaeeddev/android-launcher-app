package com.premierlauncher.utils

import android.graphics.drawable.Drawable
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory LRU cache for app [Drawable] icons.
 *
 * Why a [Drawable] cache instead of raw Bitmap?
 * Compose's [rememberDrawablePainter] / Coil work directly with Drawables,
 * avoiding unnecessary format conversions.
 *
 * @param maxSize Maximum number of icons to hold in memory at once.
 *                For 20 apps per page × 4 pages = 80 icons as a safe default.
 */
class IconCache(maxSize: Int = 80) {

    private val cache = object : LruCache<String, Drawable>(maxSize) {
        // Each entry counts as 1 (could be weighted by drawable byte size for precision)
        override fun sizeOf(key: String, value: Drawable): Int = 1
    }

    /**
     * Return the cached [Drawable] for [packageName], or load it via [loader]
     * and store it in the cache before returning.
     *
     * Thread-safe: [LruCache] is internally synchronised; the [loader] suspend
     * block is dispatched to [Dispatchers.IO].
     */
    suspend fun getOrLoad(packageName: String, loader: suspend () -> Drawable?): Drawable? {
        cache.get(packageName)?.let { return it }

        return withContext(Dispatchers.IO) {
            val drawable = loader()
            if (drawable != null) {
                cache.put(packageName, drawable)
            }
            drawable
        }
    }

    /** Remove a single icon (e.g., after an app is uninstalled). */
    fun evict(packageName: String) {
        cache.remove(packageName)
    }

    /** Wipe all cached icons. */
    fun clear() {
        cache.evictAll()
    }

    /** How many icons are currently held. */
    val size: Int get() = cache.size()
}
