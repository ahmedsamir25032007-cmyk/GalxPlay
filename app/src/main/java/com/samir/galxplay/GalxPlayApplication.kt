package com.samir.galxplay

import android.app.Application
import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.samir.galxplay.engine.GalxDnsManager
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class GalxPlayApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("galxplay_prefs", Context.MODE_PRIVATE)
        GalxDnsManager.init(prefs)
    }

    override fun newImageLoader(): ImageLoader {
        val imageClient = OkHttpClient.Builder()
            .dns(GalxDnsManager.dns)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(imageClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(120L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }
}
