package com.mahimmazidul.tiringbiring.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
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
import com.mahimmazidul.tiringbiring.notification.NotificationAccess
import com.mahimmazidul.tiringbiring.notification.rememberNotificationPermission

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
            .padding(horizontal = spacing.screenGutter)
            .padding(top = LocalChromeTopInset.current),
    ) {
        SettingsHeader(onBack = onBack)

        // The confirmation for an export or an import belongs where the eye already is: it used to
        // be the last row of the list, which meant it appeared below About, off the bottom of the
        // screen, several sections away from the button that caused it.
        uiState.message?.let { message ->
            Text(
                text = message,
                style = TiringTheme.type.meta,
                color = colors.leaf,
                modifier = Modifier.padding(top = spacing.sm, bottom = spacing.xs),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = spacing.sm, bottom = spacing.xxl + spacing.xl),
        ) {
            item {
                NameField(saved = uiState.displayName, onIntent = onIntent)
            }

            item { ThemeSection(uiState = uiState, onIntent = onIntent) }

            item { DynamicColourSection(uiState = uiState, onIntent = onIntent) }

            item { MonochromeSection(uiState = uiState, onIntent = onIntent) }

            item { QuoteTimeSection(uiState = uiState, onIntent = onIntent) }

            item { CadenceSection(uiState = uiState, onIntent = onIntent) }

            item { TimerSection(uiState = uiState, onIntent = onIntent) }

            item { NotificationSection() }

            item { BackupSection(onExport = onExport, onImport = onImport) }

            item {
                SampleSection(onSeed = { onIntent(SettingsIntent.SeedSampleWeek) })
            }

            item { AboutSection(onOpenLicences = onOpenLicences) }
        }
    }
}

/**
 * The name is written to DataStore on every keystroke, and the value comes back a frame or two
 * later. Binding the field straight to that flow makes the cursor jump to the end whenever the
 * round trip lands behind the typing, so the field keeps a draft of its own and only takes the
 * saved value when the two disagree.
 */
@Composable
private fun NameField(saved: String, onIntent: (SettingsIntent) -> Unit) {
    var draft by remember { mutableStateOf(saved) }

    LaunchedEffect(saved) {
        if (saved != draft) draft = saved
    }

    PaperTextField(
        value = draft,
        onValueChange = { typed ->
            draft = typed
            onIntent(SettingsIntent.DisplayNameChanged(typed))
        },
        label = stringResource(R.string.settings_name),
        placeholder = stringResource(R.string.settings_name_hint),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    )
}

/** For an app that is still empty: a week of ordinary rows, written once, editable afterwards. */
@Composable
private fun SampleSection(onSeed: () -> Unit) {
    val colors = TiringTheme.colors

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.settings_sample))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.settings_sample_body),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )
        Spacer(modifier = Modifier.height(10.dp))
        PillButton(onClick = onSeed, style = PillStyle.Outline, size = PillSize.Small) {
            Text(text = stringResource(R.string.settings_sample_action))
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
        Kicker(text = stringResource(R.string.settings_kicker))
    }
}

/**
 * Who made it, which build this is, and where the source lives. The version is read from the
 * package rather than pasted in, so an About box cannot go stale behind a release.
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun AboutSection(onOpenLicences: () -> Unit) {
    val colors = TiringTheme.colors
    val context = LocalContext.current
    val version = remember(context) { versionName(context) }

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.settings_about))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.settings_about_author),
            style = TiringTheme.type.subtitle,
            color = colors.ink,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.settings_about_body),
            style = TiringTheme.type.meta,
            color = colors.soft,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.settings_about_version, version),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )
        Spacer(modifier = Modifier.height(12.dp))
        // Every door out of the card, in one wrapping row: the code, the page, the person, and
        // what the app is made of. FlowRow so a 320dp screen or 200% text wraps onto a second line
        // instead of pushing a pill off the card, which is what a plain Row did.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LinkPill(text = stringResource(R.string.settings_about_source), url = AboutLinks.SOURCE)
            LinkPill(text = stringResource(R.string.settings_about_site), url = AboutLinks.SITE)
            LinkPill(text = stringResource(R.string.settings_about_github), url = AboutLinks.GITHUB)
            LinkPill(text = stringResource(R.string.settings_about_telegram), url = AboutLinks.TELEGRAM)
            LinkPill(text = stringResource(R.string.settings_about_facebook), url = AboutLinks.FACEBOOK)
            LinkPill(text = stringResource(R.string.settings_about_email), url = AboutLinks.EMAIL)
            PillButton(
                onClick = onOpenLicences,
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.settings_licences))
            }
        }
    }
}

/** An outline pill that opens a browser, drawn like every other pill in the app. */
@Composable
private fun LinkPill(text: String, url: String) {
    val context = LocalContext.current

    PillButton(
        onClick = {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        },
        style = PillStyle.Outline,
        size = PillSize.Small,
    ) {
        Text(text = text)
    }
}

private fun versionName(context: Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
}.getOrDefault("")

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

/**
 * The only place in the app that can change the notification answer once onboarding is behind you.
 * It reads the permission itself rather than through the view model: the state lives in the system,
 * not in the database, and it can change while the screen is open.
 */
@Composable
private fun NotificationSection() {
    val colors = TiringTheme.colors
    val notification = rememberNotificationPermission()
    val allowed = notification.access == NotificationAccess.Allowed

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.settings_notifications))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(
                if (allowed) {
                    R.string.settings_notifications_hint_on
                } else {
                    R.string.settings_notifications_hint_off
                },
            ),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )

        if (!allowed) {
            Spacer(modifier = Modifier.height(12.dp))
            PillButton(
                onClick = notification.ask,
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(
                    text = stringResource(
                        if (notification.access == NotificationAccess.NeedsSettings) {
                            R.string.settings_notifications_action_settings
                        } else {
                            R.string.settings_notifications_action
                        },
                    ),
                )
            }
        }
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


