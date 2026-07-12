package com.dgmltn.worldclock.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapboxStaticMapUrlProviderTest {

    private val provider = MapboxStaticMapUrlProvider(
        username = "user",
        styleId = "style",
        zoom = 2,
        accessToken = "TOKEN",
    )

    @Test
    fun `builds a static map url with marker overlay`() {
        val url = provider.url(latitude = 40.7128, longitude = -74.006, widthPx = 480, heightPx = 240)
        assertEquals(
            "https://api.mapbox.com/styles/v1/user/style/static/" +
                "pin-l+D81F72(-74.006,40.7128)/-74.006,40.7128,2/" +
                "240x120@2x?access_token=TOKEN&attribution=false&logo=false",
            url
        )
    }

    @Test
    fun `zero size yields empty url`() {
        assertTrue(provider.url(0.0, 0.0, 0, 240).isEmpty())
        assertTrue(provider.url(0.0, 0.0, 480, 0).isEmpty())
    }
}
