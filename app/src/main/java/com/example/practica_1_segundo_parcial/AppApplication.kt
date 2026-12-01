package com.example.practica_1_segundo_parcial

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class AppApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false)
            .build()
}
