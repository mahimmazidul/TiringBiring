package com.mahimmazidul.tiringbiring.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TiringTheme.colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = TiringTheme.spacing.screenGutter),
    ) {
        SettingsHeader(onBack = onBack)

        SettingsList(
            uiState = uiState,
            onIntent = onIntent,
            onExport = onExport,
            onImport = onImport,
            onOpenLicences = onOpenLicences,
        )
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    val colors = TiringTheme.colors

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.settings_back),
                tint = colors.ink,
            )
        }

        Text(
            text = stringResource(R.string.settings_title),
            style = TiringTheme.typography.titleLarge,
            color = colors.ink,
        )
    }
}

@Composable
private fun SettingsList(
    uiState: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onOpenLicences: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md),
        contentPadding = PaddingValues(bottom = TiringTheme.spacing.xxl),
    ) {
        item {
            OutlinedTextField(
                value = uiState.displayName,
                onValueChange = { onIntent(SettingsIntent.DisplayNameChanged(it)) },
                label = { Text(text = stringResource(R.string.settings_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item { ThemeSection(uiState = uiState, onIntent = onIntent) }

        item { DynamicColourSection(uiState = uiState, onIntent = onIntent) }

        item { QuoteTimeSection(uiState = uiState, onIntent = onIntent) }

        item { CadenceSection(uiState = uiState, onIntent = onIntent) }

        item { TimerSection(uiState = uiState, onIntent = onIntent) }

        item { BackupSection(onExport = onExport, onImport = onImport) }

        item {
            TiringTextButton(onClick = onOpenLicences) {
                Text(text = stringResource(R.string.settings_licences))
            }
        }

        uiState.message?.let { message ->
            item {
                Text(
                    text = message,
                    style = TiringTheme.typography.labelMedium,
                    color = TiringTheme.colors.sage,
                )
            }
        }
    }
}

@Composable
private fun ThemeSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    SectionLabel(text = stringResource(R.string.settings_theme))

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = uiState.themeMode == mode,
                onClick = { onIntent(SettingsIntent.ThemeChanged(mode)) },
                label = { Text(text = mode.label()) },
            )
        }
    }
}

@Composable
private fun DynamicColourSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SectionLabel(text = stringResource(R.string.settings_dynamic_colour))

        Switch(
            checked = uiState.useDynamicColor,
            onCheckedChange = { onIntent(SettingsIntent.DynamicColorChanged(it)) },
        )
    }
}

@Composable
private fun QuoteTimeSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val hour = uiState.quoteHour
    val minute = uiState.quoteMinute

    SectionLabel(text = stringResource(R.string.settings_quote_time, hour, minute))

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        StepperButton(label = HOUR_BACK_LABEL) {
            onIntent(SettingsIntent.QuoteHourChanged((hour + HOURS_PER_DAY - 1) % HOURS_PER_DAY))
        }

        StepperButton(label = HOUR_FORWARD_LABEL) {
            onIntent(SettingsIntent.QuoteHourChanged((hour + 1) % HOURS_PER_DAY))
        }

        StepperButton(label = QUARTER_BACK_LABEL) {
            onIntent(SettingsIntent.QuoteMinuteChanged((minute + MINUTES_PER_HOUR - QUARTER) % MINUTES_PER_HOUR))
        }

        StepperButton(label = QUARTER_FORWARD_LABEL) {
            onIntent(SettingsIntent.QuoteMinuteChanged((minute + QUARTER) % MINUTES_PER_HOUR))
        }
    }
}

@Composable
private fun CadenceSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    SectionLabel(text = stringResource(R.string.settings_cadence, uiState.contactCadenceDays))

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        StepperButton(label = WEEK_BACK_LABEL) {
            onIntent(SettingsIntent.ContactCadenceChanged(uiState.contactCadenceDays - WEEK_DAYS))
        }

        StepperButton(label = WEEK_FORWARD_LABEL) {
            onIntent(SettingsIntent.ContactCadenceChanged(uiState.contactCadenceDays + WEEK_DAYS))
        }
    }
}

@Composable
private fun TimerSection(uiState: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val focus = uiState.focusMinutes
    val shortBreak = uiState.shortBreakMinutes

    SectionLabel(text = stringResource(R.string.settings_focus_minutes, focus))

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        StepperButton(label = FOCUS_BACK_LABEL) {
            onIntent(SettingsIntent.FocusMinutesChanged(focus - FOCUS_STEP))
        }

        StepperButton(label = FOCUS_FORWARD_LABEL) {
            onIntent(SettingsIntent.FocusMinutesChanged(focus + FOCUS_STEP))
        }
    }

    SectionLabel(text = stringResource(R.string.settings_break_minutes, shortBreak))

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        StepperButton(label = BREAK_BACK_LABEL) {
            onIntent(SettingsIntent.ShortBreakMinutesChanged(shortBreak - BREAK_STEP))
        }

        StepperButton(label = BREAK_FORWARD_LABEL) {
            onIntent(SettingsIntent.ShortBreakMinutesChanged(shortBreak + BREAK_STEP))
        }
    }
}

@Composable
private fun BackupSection(onExport: () -> Unit, onImport: () -> Unit) {
    SectionLabel(text = stringResource(R.string.settings_backup))

    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        TiringTextButton(onClick = onExport) {
            Text(text = stringResource(R.string.settings_export))
        }

        TiringTextButton(onClick = onImport) {
            Text(text = stringResource(R.string.settings_import))
        }
    }

    Spacer(modifier = Modifier.height(TiringTheme.spacing.xs))

    Text(
        text = stringResource(R.string.settings_backup_hint),
        style = TiringTheme.typography.labelSmall,
        color = TiringTheme.colors.mist,
    )
}

@Composable
private fun StepperButton(label: String, onClick: () -> Unit) {
    TiringTextButton(onClick = onClick) {
        Text(text = label)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = TiringTheme.typography.labelMedium,
        color = TiringTheme.colors.mist,
        modifier = Modifier.padding(vertical = TiringTheme.spacing.xs),
    )
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "System"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

private const val HOUR_BACK_LABEL = "-1h"
private const val HOUR_FORWARD_LABEL = "+1h"
private const val QUARTER_BACK_LABEL = "-15m"
private const val QUARTER_FORWARD_LABEL = "+15m"
private const val WEEK_BACK_LABEL = "-7d"
private const val WEEK_FORWARD_LABEL = "+7d"
private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60
private const val QUARTER = 15
private const val WEEK_DAYS = 7
private const val FOCUS_STEP = 5
private const val BREAK_STEP = 1
private const val FOCUS_BACK_LABEL = "-5m"
private const val FOCUS_FORWARD_LABEL = "+5m"
private const val BREAK_BACK_LABEL = "-1m"
private const val BREAK_FORWARD_LABEL = "+1m"
