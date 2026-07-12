package com.dgmltn.worldclock.design

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dgmltn.worldclock.design.resources.Res
import com.dgmltn.worldclock.design.resources.aileron_bold
import com.dgmltn.worldclock.design.resources.aileron_italic
import com.dgmltn.worldclock.design.resources.aileron_light
import com.dgmltn.worldclock.design.resources.aileron_regular
import org.jetbrains.compose.resources.Font

@Composable
fun aileronFamily(): FontFamily = FontFamily(
    Font(Res.font.aileron_light, FontWeight.Light),
    Font(Res.font.aileron_regular, FontWeight.Normal),
    Font(Res.font.aileron_italic, FontWeight.Normal, FontStyle.Italic),
    Font(Res.font.aileron_bold, FontWeight.Bold),
)

@Composable
fun worldClockTypography(): Typography {
    val aileron = aileronFamily()
    return Typography(
        bodyLarge = TextStyle(
            fontFamily = aileron,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = aileron,
            fontWeight = FontWeight.Bold,
            fontSize = 33.sp,
        ),
        displayLarge = TextStyle(
            fontFamily = aileron,
            fontSize = 52.sp,
            fontWeight = FontWeight.Normal,
        ),
        labelLarge = TextStyle(
            fontFamily = aileron,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
        ),
        // Other default text styles to override
    )
}
