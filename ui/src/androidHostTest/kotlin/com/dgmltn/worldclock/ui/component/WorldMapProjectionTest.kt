package com.dgmltn.worldclock.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals

class WorldMapProjectionTest {

    private val tolerance = 1e-5f

    @Test
    fun `longitude maps linearly across the world`() {
        assertEquals(0f, mercatorX(-180.0), tolerance)
        assertEquals(0.5f, mercatorX(0.0), tolerance)
        assertEquals(1f, mercatorX(180.0), tolerance)
    }

    @Test
    fun `equator maps to the vertical center`() {
        assertEquals(0.5f, mercatorY(0.0), tolerance)
    }

    @Test
    fun `mercator latitude limits map to the image edges`() {
        assertEquals(0f, mercatorY(85.05112878), tolerance)
        assertEquals(1f, mercatorY(-85.05112878), tolerance)
    }

    @Test
    fun `latitudes beyond the mercator limit clamp to the edges`() {
        assertEquals(0f, mercatorY(90.0), tolerance)
        assertEquals(1f, mercatorY(-90.0), tolerance)
    }

    @Test
    fun `known cities project to reference coordinates`() {
        // Reference values computed independently (see scripts/generate_world_map.py).
        assertEquals(0.375981f, mercatorY(40.7128), tolerance) // New York
        assertEquals(0.265762f, mercatorY(64.1466), tolerance) // Reykjavik
        assertEquals(0.610244f, mercatorY(-36.8485), tolerance) // Auckland
        assertEquals(0.294428f, mercatorX(-74.0060), tolerance) // New York
        assertEquals(0.985454f, mercatorX(174.7633), tolerance) // Auckland
    }
}
