package com.dgmltn.worldclock.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.WcPreview
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * A superellipse is a shape defined by the equation (x/a)^n + (y/b)^n = 1.
 * https://en.wikipedia.org/wiki/Superellipse
 *
 * n = 4.0 is the mathematically correct squircle.
 *
 * Since there's no way to draw a superellipse directly in Compose,
 * we approximate it with a series of (e.g. 90) line segments. For larger
 * sized superellipses, we can increase the number of steps to improve accuracy.
 */
class SuperellipseShape(
    private val n: Double = 4.0,
    private val steps: Int = 90
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = Outline.Generic(createPath(size))

    fun createPath(size: Size) = Path().apply {
        val a = size.width / 2
        val b = size.height / 2

        for (i in 0..steps) {
            val t = (i.toDouble() / steps) * 2 * PI
            val cosT = cos(t)
            val sinT = sin(t)
            // sign-preserving power, since cos/sin can be negative
            val x = a * cosT.absSign(2.0 / n)
            val y = b * sinT.absSign(2.0 / n)

            val px = (a + x).toFloat()
            val py = (b + y).toFloat()

            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
}

// sign(v) * |v|^p
private fun Double.absSign(p: Double): Double =
    sign(this) * abs(this).pow(p)

@Preview
@Composable
private fun Preview_SuperellipseShape() {
    WcPreview {
        Box(
            Modifier
                .size(128.dp)
                .clip(SuperellipseShape())
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Preview
@Composable
private fun Preview_SuperellipseShape_Rounder() {
    WcPreview {
        Box(
            Modifier
                .size(128.dp)
                .clip(SuperellipseShape(n = 2.6))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}
