package com.dgmltn.worldclock.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dgmltn.worldclock.design.resources.Res
import com.dgmltn.worldclock.design.resources.aileron_bold
import com.dgmltn.worldclock.design.resources.aileron_italic
import com.dgmltn.worldclock.design.resources.aileron_regular
import org.jetbrains.compose.resources.Font

private val Emphasis = FontWeight.Bold

@Composable
private fun aileronFamily(): FontFamily =
    FontFamily(
        Font(Res.font.aileron_regular, FontWeight.Normal),
        Font(Res.font.aileron_italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.aileron_bold, Emphasis),
    )

/**
 * The app's type ramp, on Material's slots: six sizes, Regular and [Emphasis] only. Every slot is
 * set, so stock components can never fall back to the system font.
 *
 * Screens use `displayLarge` (the time), `headlineLarge`, `titleLarge`, `bodyLarge`, and at 14sp
 * `bodyMedium` with `labelLarge` as its strong variant. The rest are for Material's own components.
 */
@Composable
fun worldClockTypography(): Typography {
    val aileron = aileronFamily()
    return remember(aileron) {
        fun style(
            size: Int,
            lineHeight: Int,
            weight: FontWeight = FontWeight.Normal,
        ) =
            TextStyle(
                fontFamily = aileron,
                fontSize = size.sp,
                lineHeight = lineHeight.sp,
                fontWeight = weight,
            )
        // No line height: the time is auto-sized to its container, and a fixed one would not shrink.
        val display = TextStyle(fontFamily = aileron, fontSize = 52.sp, fontWeight = FontWeight.Normal)
        val headline = style(32, 40, Emphasis)
        val title = style(24, 32)
        val body = style(16, 24)
        val bodyStrong = style(16, 24, Emphasis)
        val label = style(14, 20)
        val labelStrong = style(14, 20, Emphasis)
        val caption = style(12, 16)
        Typography(
            displayLarge = display,
            displayMedium = display,
            displaySmall = display,
            headlineLarge = headline,
            headlineMedium = headline,
            headlineSmall = headline,
            titleLarge = title,
            titleMedium = bodyStrong,
            titleSmall = labelStrong,
            bodyLarge = body,
            bodyMedium = label,
            bodySmall = caption,
            labelLarge = labelStrong,
            labelMedium = caption,
            labelSmall = caption,
        )
    }
}

@Preview
@Composable
private fun Preview_TypeRamp() {
    WcPreview {
        val t = MaterialTheme.typography
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "displayLarge" to t.displayLarge,
                "headlineLarge" to t.headlineLarge,
                "titleLarge" to t.titleLarge,
                "bodyLarge" to t.bodyLarge,
                "bodyMedium" to t.bodyMedium,
                "labelLarge" to t.labelLarge,
                "labelSmall" to t.labelSmall,
            ).forEach { (name, style) ->
                Text(
                    text = "$name · ${style.fontSize.value.toInt()}",
                    style = style,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}
