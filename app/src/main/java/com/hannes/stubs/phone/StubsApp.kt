package com.hannes.stubs.phone

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.hannes.stubs.phone.core.ReminderScheduler
import com.hannes.stubs.phone.core.StubsClient
import com.hannes.stubs.phone.core.StubsStore
import com.hannes.stubs.phone.state.StubsAppViewModel
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class StubsApp : Application(), ImageLoaderFactory {

    lateinit var httpClient: OkHttpClient
        private set
    lateinit var store: StubsStore
        private set
    lateinit var client: StubsClient
        private set
    lateinit var appViewModel: StubsAppViewModel
        private set

    override fun onCreate() {
        super.onCreate()
        httpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request()
                val next = if (req.header("User-Agent") == null) {
                    req.newBuilder().header("User-Agent", StubsClient.USER_AGENT).build()
                } else {
                    req
                }
                chain.proceed(next)
            }
            .build()
        store = StubsStore(this)
        client = StubsClient(httpClient)
        ReminderScheduler.ensureChannel(this)
        appViewModel = StubsAppViewModel(
            appContext = applicationContext,
            store = store,
            client = client,
        )
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient(httpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("hero_art_image_cache"))
                    .maxSizeBytes(96L * 1024 * 1024)
                    .build()
            }
            .components {
                add(SvgDecoder.Factory())
            }
            .crossfade(200)
            .build()
}
