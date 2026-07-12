package com.dgmltn.worldclock.ui

import androidx.compose.runtime.Composable
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.dgmltn.worldclock.design.WorldClockTheme
import io.ktor.client.HttpClient
import org.koin.compose.koinInject

/**
 * Application root: theme + Coil image loader + global navigation.
 * Hosted by MainActivity on Android and MainViewController on iOS.
 */
@Composable
fun WorldClockApp() {
    val httpClient = koinInject<HttpClient>()
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components { add(KtorNetworkFetcherFactory(httpClient)) }
            .build()
    }

    WorldClockTheme {
        WorldClockGlobalNav()
    }
}
