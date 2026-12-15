package com.example.futabaviewer

import android.app.Application
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.futabaviewer.data.FutabaRepository
import okhttp3.OkHttpClient

class FutabaApp : Application(), SingletonImageLoader.Factory {
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "Mozilla/5.0 (Android) FutabaViewer/0.1")
                        .header("Referer", "https://${chain.request().url.host}/b/futaba.htm")
                        .build()
                )
            }
            .build()
    }
    val repository by lazy { FutabaRepository(client, this) }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { client }))
                if (Build.VERSION.SDK_INT >= 28) add(AnimatedImageDecoder.Factory()) else add(GifDecoder.Factory())
            }
            .build()
}
