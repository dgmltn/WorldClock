package com.dgmltn.worldclock.data

import com.dgmltn.worldclock.domain.StaticMapUrlProvider

// https://docs.mapbox.com/api/maps/static-images/
// https://console.mapbox.com/studio/styles/jesterwrestler/cmcu29qe2006001r47g1k3n4d/edit/#11/40.73/-74
class MapboxStaticMapUrlProvider(
    private val username: String = "jesterwrestler",
    private val styleId: String = "cmcu29qe2006001r47g1k3n4d",
    private val zoom: Int = 2,
    private val accessToken: String = MapboxConfig.ACCESS_TOKEN,
) : StaticMapUrlProvider {

    override fun url(latitude: Double, longitude: Double, widthPx: Int, heightPx: Int): String {
        if (widthPx == 0 || heightPx == 0) return ""
        val overlay = createMarkerOverlay(latitude, longitude)
        return "https://api.mapbox.com/styles/v1/${username}/${styleId}/static/" +
            "${overlay}/${longitude},${latitude},${zoom}/" +
            "${widthPx / 2}x${heightPx / 2}@2x" +
            "?access_token=${accessToken}&attribution=false&logo=false"
    }

    // https://docs.mapbox.com/api/maps/static-images/#marker
    private fun createMarkerOverlay(
        lat: Double,
        lon: Double,
        colorRgb: String = MARKER_COLOR_RGB,
    ): String = "pin-l+${colorRgb}(${lon},${lat})"

    companion object {
        private const val MARKER_COLOR_RGB = "D81F72"
    }
}
