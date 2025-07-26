package com.istudio.tunify.utils

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.istudio.tunify.application.TunifyApp
import java.io.File

object ImageCacheConfig {
    private const val DEFAULT_MEMORY_CACHE_PERCENT = 0.25
    private const val IMAGE_CACHE_DIRECTORY = "tunify_image_cache"
    private const val MAX_DISK_CACHE_BYTES = 100L * 1024 * 1024 // 100MB

    fun tunifyImageLoader(context: TunifyApp) = ImageLoader.Builder(context)
        .crossfade(true)
        .memoryCache { provideMemoryCache(context) }
        .diskCache { provideDiskCache(context) }
        .build()

    private fun provideMemoryCache(context: Context): MemoryCache {
        return MemoryCache.Builder(context)
            .maxSizePercent(DEFAULT_MEMORY_CACHE_PERCENT)
            .build()
    }

    private fun provideDiskCache(context: Context): DiskCache {
        return DiskCache.Builder()
            .directory(File(context.cacheDir, IMAGE_CACHE_DIRECTORY))
            .maxSizeBytes(MAX_DISK_CACHE_BYTES)
            .build()
    }
}