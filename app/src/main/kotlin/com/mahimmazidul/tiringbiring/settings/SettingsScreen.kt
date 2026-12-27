package com.mahimmazidul.tiringbiring.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PaperSwitchRow
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.SegmentedPills
import com.mahimmazidul.tiringbiring.core.ui.components.StepperPair
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onOpenLicences: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .padding(horizontal = spacing.screenGutter),
    ) {
        SettingsHeader(onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = spacing.sm, bottom = spacing.xxl + spacing.xl),
        ) {
            item {
                PaperTextField(
                    value = uiState.displayName,
                    onValueChange = { onIntent(SettingsIntent.DisplayNameChanged(it)) },
                    label = stringResource(R.string.settings_name),
                    placeholder = stringResource(R.string.settings_name_hint),
                )
            }

            item { ThemeSection(uiState = uiState, onIntent = onIntent) }

            item { DynamicColourSection(uiState = uiState, onIntent = onIntent) }

            item { MonochromeSection(uiState = uiState, onIntent = onIntent) }

            item { QuoteTimeSection(uiState = uiState, onIntent = onIntent) }

            item { CadenceSection(uiState = uiState, onIntent = onIntent) }

            item { TimerSection(uiState = uiState, onIntent = onIntent) }

            item { BackupSection(onExport = onExport, onImport = onImport) }

            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Kicker(text = stringResource(R.string.settings_about))
                    Spacer(modifier = Modifier.height(10.dp))
                    PillButton(
                        onClick = onOpenLicences,
                        style = PillStyle.Outline,
                        size = PillSize.Small,
                    ) {
                        Text(text = stringResource(R.string.settings_licences))
                    }
                }
            }

            uiState.message?.let { message ->
                item {
                    Text(
                        text = message,
                        style = TiringTheme.type.meta,
                        color = colors.leaf,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.settings_back),
            onClick = onBack,
            tint = colors.ink,
            background = colors.card,
        )
        Kicker(text = stringResource(R.string.settings_kicker), dotColor = colors.accent)
    }
}

@Composable
private fun ThemeSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val colors = TiringTheme.colors
    val modes = ThemeMode.entries

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.settings_theme))
        Spacer(modifier = Modifier.height(10.dp))
        SegmentedPills(
            options = modes,
            selected = uiState.themeMode,
            onSelect = { onIntent(SettingsIntent.ThemeChanged(it)) },
        ) { mode -> mode.label() }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.settings_theme_hint),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )
    }
}

@Composable
private fun DynamicColourSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    PaperCard(modifier = Modifier.fillMaxWidth()) {
        PaperSwitchRow(
            title = stringResource(R.string.settings_dynamic_colour),
            description = stringResource(R.string.settings_dynamic_colour_hint),
            checked = uiState.useDynamicColor,
            onCheckedChange = { onIntent(SettingsIntent.DynamicColorChanged(it)) },
        )
    }
}

/**
 * Hue-free is a twin of light and dark rather than a third lightness, so it gets a switch next to
 * the theme control instead of a fourth pill there.
 */
@Composable
private fun MonochromeSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    PaperCard(modifier = Modifier.fillMaxWidth()) {
        PaperSwitchRow(
            title = stringResource(R.string.settings_monochrome),
            description = stringResource(R.string.settings_monochrome_hint),
            checked = uiState.monochrome,
            onCheckedChange = { onIntent(SettingsIntent.MonochromeChanged(it)) },
        )
    }
}

@Composable
private fun QuoteTimeSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val hour = uiState.quoteHour
    val minute = uiState.quoteMinute

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        StepperPair(
            title = stringResource(R.string.settings_quote_time, hour, minute),
            hint = stringResource(R.string.settings_quote_time_hint),
            onDecrease = {
                onIntent(SettingsIntent.QuoteHourChanged((hour + HOURS_PER_DAY - 1) % HOURS_PER_DAY))
            },
            onIncrease = {
                onIntent(SettingsIntent.QuoteHourChanged((hour + 1) % HOURS_PER_DAY))
            },
            decreaseLabel = HOUR_BACK_LABEL,
            increaseLabel = HOUR_FORWARD_LABEL,
        )

        Spacer(modifier = Modifier.height(10.dp))

        StepperPair(
            title = stringResource(R.string.settings_quote_minute, minute),
            onDecrease = {
                onIntent(SettingsIntent.QuoteMinuteChanged((minute + MINUTES_PER_HOUR - QUARTER) % MINUTES_PER_HOUR))
            },
            onIncrease = {
                onIntent(SettingsIntent.QuoteMinuteChanged((minute + QUARTER) % MINUTES_PER_HOUR))
            },
            decreaseLabel = QUARTER_BACK_LABEL,
            increaseLabel = QUARTER_FORWARD_LABEL,
        )
    }
}

@Composable
private fun CadenceSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    PaperCard(modifier = Modifier.fillMaxWidth()) {
        StepperPair(
            title = stringResource(R.string.settings_cadence, uiState.contactCadenceDays),
            hint = stringResource(R.string.settings_cadence_hint),
            onDecrease = {
                onIntent(SettingsIntent.ContactCadenceChanged(uiState.contactCadenceDays - WEEK_DAYS))
            },
            onIncrease = {
                onIntent(SettingsIntent.ContactCadenceChanged(uiState.contactCadenceDays + WEEK_DAYS))
            },
            decreaseLabel = WEEK_BACK_LABEL,
            increaseLabel = WEEK_FORWARD_LABEL,
        )
    }
}

@Composable
private fun TimerSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val focus = uiState.focusMinutes
    val shortBreak = uiState.shortBreakMinutes

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        StepperPair(
            title = stringResource(R.string.settings_focus_minutes, focus),
            onDecrease = { onIntent(SettingsIntent.FocusMinutesChanged(focus - FOCUS_STEP)) },
            onIncrease = { onIntent(SettingsIntent.FocusMinutesChanged(focus + FOCUS_STEP)) },
            decreaseLabel = FOCUS_BACK_LABEL,
            increaseLabel = FOCUS_FORWARD_LABEL,
        )

        Spacer(modifier = Modifier.height(10.dp))

        StepperPair(
            title = stringResource(R.string.settings_break_minutes, shortBreak),
            onDecrease = {
                onIntent(SettingsIntent.ShortBreakMinutesChanged(shortBreak - BREAK_STEP))
            },
            onIncrease = {
                onIntent(SettingsIntent.ShortBreakMinutesChanged(shortBreak + BREAK_STEP))
            },
            decreaseLabel = BREAK_BACK_LABEL,
            increaseLabel = BREAK_FORWARD_LABEL,
        )
    }
}

@Composable
private fun BackupSection(onExport: () -> Unit, onImport: () -> Unit) {
    val colors = TiringTheme.colors

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.settings_backup))
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(onClick = onExport, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.settings_export))
            }
            PillButton(onClick = onImport, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.settings_import))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.settings_backup_hint),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )
    }
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "System"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

private const val HOUR_BACK_LABEL = "−1h"
private const val HOUR_FORWARD_LABEL = "+1h"
private const val QUARTER_BACK_LABEL = "−15m"
private const val QUARTER_FORWARD_LABEL = "+15m"
private const val WEEK_BACK_LABEL = "−7d"
private const val WEEK_FORWARD_LABEL = "+7d"
private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60
private const val QUARTER = 15
private const val WEEK_DAYS = 7
private const val FOCUS_STEP = 5
private const val BREAK_STEP = 1
private const val FOCUS_BACK_LABEL = "−5m"
private const val FOCUS_FORWARD_LABEL = "+5m"
private const val BREAK_BACK_LABEL = "−1m"
private const val BREAK_FORWARD_LABEL = "+1m"
