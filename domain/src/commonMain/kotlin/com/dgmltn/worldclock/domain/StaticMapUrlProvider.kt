package com.dgmltn.worldclock.domain

/**
 * Builds a URL for a static map image centered on a coordinate, with a marker at that
 * coordinate. Implementations own the map vendor, style, and any access tokens.
 */
interface StaticMapUrlProvider {
    fun url(latitude: Double, longitude: Double, widthPx: Int, heightPx: Int): String
}
