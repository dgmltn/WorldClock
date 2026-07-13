package com.dgmltn.worldclock.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.LocalColorPalette
import com.dgmltn.worldclock.design.NightBackground
import com.dgmltn.worldclock.design.Red
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.ic_location_pin
import com.dgmltn.worldclock.ui.resources.world_map
import com.dgmltn.worldclock.ui.resources.world_map_timezones
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.tan
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.vectorResource

// Web Mercator is undefined at the poles; this is the conventional square-map cutoff.
private const val MAX_MERCATOR_LATITUDE = 85.05112878

/** Fraction [0, 1] of the world-map width for a longitude in degrees. */
internal fun mercatorX(longitude: Double): Float =
    ((longitude + 180.0) / 360.0).toFloat()

/** Fraction [0, 1] of the world-map height for a latitude in degrees. */
internal fun mercatorY(latitude: Double): Float {
    val rad = latitude.coerceIn(-MAX_MERCATOR_LATITUDE, MAX_MERCATOR_LATITUDE) * PI / 180.0
    return ((1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0).toFloat()
}

/**
 * A map thumbnail cropped from the bundled world-map assets, centered on [latitude]/[longitude]
 * with a location pin there. Fully offline: the assets are white-on-transparent Web Mercator
 * masks — land polygons and timezone boundary lines — tinted with [landColor] /
 * [timezoneLineColor] at draw time (regenerate them with scripts/generate_world_map.py).
 *
 * [worldWidth] is the size the whole world is rendered at, i.e. the fixed "zoom level":
 * the default 1024.dp matches Web Mercator zoom 2 at 2x density, which is what the app
 * previously requested from Mapbox. The crop wraps across the antimeridian and clamps
 * vertically at the mercator limits (where the pin leaves center instead of the map).
 */
@Composable
fun WorldMapThumbnail(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier,
    worldWidth: Dp = 1024.dp,
    landColor: Color = Color.White,
    waterColor: Color = LocalColorPalette.current.searchResultMap,
    timezoneLineColor: Color = NightBackground.copy(alpha = 0.25f),
    pinColor: Color = Red,
    pinSize: Dp = 32.dp,
) {
    val worldMap = imageResource(Res.drawable.world_map)
    val timezoneLines = imageResource(Res.drawable.world_map_timezones)
    val pin = rememberVectorPainter(vectorResource(Res.drawable.ic_location_pin))
    val worldPx = with(LocalDensity.current) { worldWidth.toPx() }

    Canvas(modifier.clipToBounds()) {
        drawRect(waterColor)

        val cityX = mercatorX(longitude) * worldPx
        val cityY = mercatorY(latitude) * worldPx
        val viewportLeft = cityX - size.width / 2f
        val viewportTop = (cityY - size.height / 2f)
            .coerceIn(0f, (worldPx - size.height).coerceAtLeast(0f))

        drawWorldWrapped(worldMap, worldPx, viewportLeft, viewportTop, landColor)
        drawWorldWrapped(timezoneLines, worldPx, viewportLeft, viewportTop, timezoneLineColor)

        drawPin(
            pin = pin,
            tip = Offset(size.width / 2f, cityY - viewportTop),
            sizePx = pinSize.toPx(),
            color = pinColor,
        )
    }
}

/** Draws a world-mask image tinted with [tintColor], repeating it horizontally so any crop
 *  across ±180° is seamless. */
private fun DrawScope.drawWorldWrapped(
    worldMask: ImageBitmap,
    worldPx: Float,
    viewportLeft: Float,
    viewportTop: Float,
    tintColor: Color,
) {
    val worldSize = IntSize(worldPx.roundToInt(), worldPx.roundToInt())
    val tint = ColorFilter.tint(tintColor)
    var x = -viewportLeft.mod(worldPx)
    while (x < size.width) {
        drawImage(
            image = worldMask,
            dstOffset = IntOffset(x.roundToInt(), -viewportTop.roundToInt()),
            dstSize = worldSize,
            colorFilter = tint,
        )
        x += worldPx
    }
}

/** Draws the pin icon with its point at [tip]. The icon's point sits at (12, 22) of its
 *  24x24 viewport, hence the 22/24 vertical anchor. */
private fun DrawScope.drawPin(pin: VectorPainter, tip: Offset, sizePx: Float, color: Color) {
    translate(left = tip.x - sizePx / 2f, top = tip.y - sizePx * 22f / 24f) {
        with(pin) {
            draw(Size(sizePx, sizePx), colorFilter = ColorFilter.tint(color))
        }
    }
}

@Preview
@Composable
private fun Preview_WorldMapThumbnail() {
    WcPreview {
        WorldMapThumbnail(
            latitude = 40.7128, // New York
            longitude = -74.0060,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f),
        )
    }
}

@Preview
@Composable
private fun Preview_WorldMapThumbnail_AntimeridianWrap() {
    WcPreview {
        WorldMapThumbnail(
            latitude = -36.8485, // Auckland: crop spans ±180°
            longitude = 174.7633,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f),
        )
    }
}

@Preview
@Composable
private fun Preview_WorldMapThumbnail_HighLatitudeClamp() {
    WcPreview {
        WorldMapThumbnail(
            latitude = 64.1466, // Reykjavik: crop clamps at the top edge
            longitude = -21.9426,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f),
        )
    }
}
