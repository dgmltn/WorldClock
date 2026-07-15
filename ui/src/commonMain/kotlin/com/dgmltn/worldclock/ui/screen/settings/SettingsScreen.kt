package com.dgmltn.worldclock.ui.screen.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.design.component.SuperellipseShape
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import com.dgmltn.worldclock.domain.currentLocalTime
import com.dgmltn.worldclock.ui.resources.App_icon
import com.dgmltn.worldclock.ui.resources.Clock
import com.dgmltn.worldclock.ui.resources.Dark
import com.dgmltn.worldclock.ui.resources.Light
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.System
import com.dgmltn.worldclock.ui.resources.Theme
import com.dgmltn.worldclock.ui.resources.Twelve_hour
import com.dgmltn.worldclock.ui.resources.Twenty_four_hour
import com.dgmltn.worldclock.ui.resources.Version_author
import com.dgmltn.worldclock.ui.resources.app_name
import com.dgmltn.worldclock.ui.resources.ic_launcher_art
import com.dgmltn.worldclock.ui.util.formatWithSetting
import com.dgmltn.worldclock.ui.util.rememberAppVersionName
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val AUTHOR = "Doug Melton"
private const val GITHUB_URL = "https://github.com/dgmltn/WorldClock"

// Stateful: ticks the example times along with the wall clock.
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onTimeFormatChange: (TimeFormatSetting) -> Unit,
    onThemeChange: (ThemeSetting) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeZone = TimeZone.currentSystemDefault()
    var now by remember { mutableStateOf(timeZone.currentLocalTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = timeZone.currentLocalTime()
            delay(1000)
        }
    }

    SettingsContent(
        settings = settings,
        now = now,
        versionName = rememberAppVersionName(),
        onTimeFormatChange = onTimeFormatChange,
        onThemeChange = onThemeChange,
        modifier = modifier,
    )
}

// Stateless: pure inputs → UI.
@Composable
fun SettingsContent(
    settings: AppSettings,
    now: LocalTime,
    versionName: String,
    onTimeFormatChange: (TimeFormatSetting) -> Unit,
    onThemeChange: (ThemeSetting) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        AboutHeader(versionName = versionName)
        Spacer(Modifier.height(32.dp))

        SettingsGroup(label = stringResource(Res.string.Clock)) {
            TimeFormatSetting.entries.forEach { option ->
                SettingsOptionCard(
                    caption = stringResource(option.caption()),
                    example = now.formatWithSetting(option),
                    selected = settings.timeFormat == option,
                    onClick = { onTimeFormatChange(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        SettingsGroup(label = stringResource(Res.string.Theme)) {
            ThemeSetting.entries.forEach { option ->
                SettingsOptionCard(
                    caption = stringResource(option.caption()),
                    example = null,
                    selected = settings.theme == option,
                    onClick = { onThemeChange(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun TimeFormatSetting.caption() = when (this) {
    TimeFormatSetting.TWELVE_HOUR -> Res.string.Twelve_hour
    TimeFormatSetting.TWENTY_FOUR_HOUR -> Res.string.Twenty_four_hour
    TimeFormatSetting.SYSTEM -> Res.string.System
}

private fun ThemeSetting.caption() = when (this) {
    ThemeSetting.LIGHT -> Res.string.Light
    ThemeSetting.DARK -> Res.string.Dark
    ThemeSetting.SYSTEM -> Res.string.System
}

@Composable
private fun AboutHeader(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The splash/launcher presentation: full-color artwork on a white squircle.
        Box(
            modifier = Modifier
                .size(108.dp)
                .clip(SuperellipseShape())
                .background(Color.White),
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_launcher_art),
                contentDescription = stringResource(Res.string.App_icon),
                modifier = Modifier
                    .fillMaxSize()
                    // The adaptive-icon safe zone padding is baked into the vector;
                    // scale up so the globe fills the circle like the masked launcher icon.
                    .scale(1.4f),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        if (versionName.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.Version_author, versionName, AUTHOR),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
        TextButton(onClick = { uriHandler.openUri(GITHUB_URL) }) {
            Text(text = GITHUB_URL)
        }
    }
}

@Composable
private fun SettingsGroup(
    label: String,
    modifier: Modifier = Modifier,
    // RowScope receiver so callers can use Modifier.weight() on the option cards.
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
fun SettingsOptionCard(
    caption: String,
    example: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = shape)
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = caption,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
        if (example != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = example,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
        }
    }
}

@Preview
@Composable
private fun Preview_SettingsOptionCard_Selected() {
    WcPreview {
        SettingsOptionCard(
            caption = "12 hour",
            example = "2:37 PM",
            selected = true,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SettingsOptionCard_Unselected_NoExample() {
    WcPreview {
        SettingsOptionCard(
            caption = "Dark",
            example = null,
            selected = false,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SettingsContent() {
    WcPreview {
        SettingsContent(
            settings = AppSettings(),
            now = LocalTime(14, 37),
            versionName = "1.0",
            onTimeFormatChange = {},
            onThemeChange = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SettingsContent_Dark() {
    WcPreview(darkTheme = true) {
        SettingsContent(
            settings = AppSettings(
                timeFormat = TimeFormatSetting.TWENTY_FOUR_HOUR,
                theme = ThemeSetting.DARK,
            ),
            now = LocalTime(14, 37),
            versionName = "1.0",
            onTimeFormatChange = {},
            onThemeChange = {},
        )
    }
}
