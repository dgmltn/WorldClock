package com.dgmltn.worldclock.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.WcPreview

/**
 * A bold capitalised label: tab names, section headers, button text. Pass the text in its normal
 * case. With no [color] it takes the content colour of whatever it sits in.
 */
@Composable
fun CapsLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Preview
@Composable
private fun Preview_CapsLabel() {
    WcPreview {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CapsLabel("World clock", color = MaterialTheme.colorScheme.onBackground)
            CapsLabel("Time format", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
    }
}
