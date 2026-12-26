package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.components.GlassCard
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.components.TypewriterText
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAction
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAddSpeedDial
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.TaskDonut

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val quickActions = listOf(
        QuickAction(
            label = stringResource(R.string.dashboard_quick_new_task),
            icon = Icons.Rounded.CheckCircle,
            onClick = onOpenTasks,
        ),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(colors.gradientStart, colors.gradientEnd)))
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                (fadeIn(TiringTween.enter()) + scaleIn(initialScale = CONTENT_ENTRY_SCALE)) togetherWith
                    fadeOut(TiringTween.exit())
            },
            label = "dashboardState",
        ) { state ->
            when (state) {
                DashboardUiState.Loading -> DashboardLoading()
                is DashboardUiState.Ready -> DashboardContent(
                    state = state,
                    onOpenSettings = onOpenSettings,
                    onOpenQuotes = onOpenQuotes,
                )
            }
        }

        QuickAddSpeedDial(
            actions = quickActions,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(spacing.screenGutter),
        )
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Ready,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
) {
    val spacing = TiringTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(spacing.xl))

        StaggeredEntrance(index = 0) {
            DashboardHeader(
                displayName = state.displayName,
                dayPhase = state.dayPhase,
                onOpenSettings = onOpenSettings,
            )
        }

        StaggeredEntrance(index = 1) {
            TaskCard(summary = state.taskSummary)
        }

        state.dailyQuote?.let { quote ->
            StaggeredEntrance(index = 2) {
                DailyQuoteCard(quote = quote, onOpenQuotes = onOpenQuotes)
            }
        }

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))
    }
}

@Composable
private fun DashboardHeader(
    displayName: String,
    dayPhase: DayPhase,
    onOpenSettings: () -> Unit,
) {
    val spacing = TiringTheme.spacing
    val typography = TiringTheme.typography
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DayPhaseBadge(dayPhase = dayPhase)

        Spacer(modifier = Modifier.width(spacing.md))

        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            TypewriterText(
                text = greetingFor(displayName = displayName, dayPhase = dayPhase),
                style = typography.headlineMedium,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = stringResource(dayPhaseLabel(dayPhase)),
                style = typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.mist,
            )
        }

        IconButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.dashboard_settings),
                tint = colors.mist,
            )
        }
    }
}

@Composable
private fun DayPhaseBadge(
    dayPhase: DayPhase,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val infinite = rememberInfiniteTransition(label = "dayPhaseBadge")

    val glow by infinite.animateFloat(
        initialValue = MIN_GLOW,
        targetValue = MAX_GLOW,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = GLOW_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )

    val tilt by infinite.animateFloat(
        initialValue = -TILT_DEGREES,
        targetValue = TILT_DEGREES,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = TILT_DURATION_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tilt",
    )

    val label = stringResource(dayPhaseLabel(dayPhase))

    Box(
        modifier = modifier
            .size(BadgeSize)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(BadgeSize)
                .graphicsLayer { alpha = glow }
                .clip(CircleShape)
                .background(colors.accent.copy(alpha = HALO_ALPHA)),
        )

        Box(
            modifier = Modifier
                .size(BadgeSize)
                .graphicsLayer { rotationZ = tilt }
                .clip(CircleShape)
                .background(colors.surfaceElevated)
                .border(width = BorderWidth, color = colors.outline.copy(alpha = BORDER_ALPHA), shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = dayPhaseIcon(dayPhase),
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(IconSize),
            )
        }
    }
}

/**
 * The same line the Quotes screen calls today's, kept on the dashboard because a quote only
 * works if you trip over it. Tapping it goes to the library.
 */
@Composable
private fun DailyQuoteCard(quote: Quote, onOpenQuotes: () -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val typography = TiringTheme.typography

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.dashboard_quote_open),
                onClick = onOpenQuotes,
            ),
    ) {
        Text(
            text = stringResource(R.string.dashboard_quote_eyebrow),
            style = typography.labelSmall,
            color = colors.sage,
        )

        Spacer(modifier = Modifier.height(spacing.sm))

        Text(
            text = quote.text,
            style = typography.titleMedium,
            color = colors.ink,
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        Text(
            text = quote.author,
            style = typography.labelMedium,
            color = colors.mist,
        )
    }
}

@Composable
private fun TaskCard(
    summary: TaskSummary,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val typography = TiringTheme.typography
    val hasTasks = summary.total > 0

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TaskDonut(summary = summary)

            Spacer(modifier = Modifier.width(spacing.lg))

            Column(
                modifier = Modifier.weight(WEIGHT_FILL),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(
                    text = stringResource(
                        if (hasTasks) R.string.dashboard_tasks_title else R.string.dashboard_empty_title,
                    ),
                    style = typography.headlineSmall,
                    color = colors.ink,
                )

                Text(
                    text = if (hasTasks) {
                        pluralStringResource(
                            R.plurals.dashboard_tasks_progress,
                            summary.total,
                            summary.completed,
                            summary.total,
                        )
                    } else {
                        stringResource(R.string.dashboard_empty_body)
                    },
                    style = typography.bodyMedium,
                    color = colors.mist,
                )
            }
        }
    }
}

@Composable
private fun DashboardLoading() {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val infinite = rememberInfiniteTransition(label = "dashboardLoading")

    val shimmer by infinite.animateFloat(
        initialValue = MIN_GLOW,
        targetValue = MAX_GLOW,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmer",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Spacer(modifier = Modifier.height(spacing.xl))

        Text(
            text = stringResource(R.string.dashboard_loading),
            style = TiringTheme.typography.headlineSmall,
            color = colors.mist.copy(alpha = shimmer),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ShimmerBlockHeight)
                .clip(RoundedCornerShape(Radii.md))
                .background(colors.surface.copy(alpha = shimmer)),
        )
    }
}

@Composable
private fun greetingFor(displayName: String, dayPhase: DayPhase): String {
    val base = stringResource(
        when (dayPhase) {
            DayPhase.DAWN -> R.string.dashboard_greeting_dawn
            DayPhase.MORNING -> R.string.dashboard_greeting_morning
            DayPhase.AFTERNOON -> R.string.dashboard_greeting_afternoon
            DayPhase.EVENING -> R.string.dashboard_greeting_evening
            DayPhase.NIGHT -> R.string.dashboard_greeting_night
        },
    )

    return if (displayName.isBlank()) {
        base
    } else {
        stringResource(R.string.dashboard_greeting_with_name, base, displayName)
    }
}

private fun dayPhaseLabel(dayPhase: DayPhase): Int = when (dayPhase) {
    DayPhase.DAWN -> R.string.dashboard_phase_dawn
    DayPhase.MORNING -> R.string.dashboard_phase_morning
    DayPhase.AFTERNOON -> R.string.dashboard_phase_afternoon
    DayPhase.EVENING -> R.string.dashboard_phase_evening
    DayPhase.NIGHT -> R.string.dashboard_phase_night
}

private fun dayPhaseIcon(dayPhase: DayPhase): ImageVector = when (dayPhase) {
    DayPhase.DAWN -> Icons.Rounded.WbTwilight
    DayPhase.MORNING -> Icons.Rounded.WbSunny
    DayPhase.AFTERNOON -> Icons.Rounded.LightMode
    DayPhase.EVENING -> Icons.Rounded.NightsStay
    DayPhase.NIGHT -> Icons.Rounded.DarkMode
}

private val BadgeSize = 56.dp
private val IconSize = 26.dp
private val ShimmerBlockHeight = 96.dp
private val BorderWidth = 1.dp
private const val BORDER_ALPHA = 0.6f
private const val HALO_ALPHA = 0.22f
private const val MIN_GLOW = 0.25f
private const val MAX_GLOW = 0.75f
private const val CONTENT_ENTRY_SCALE = 0.98f
private const val TILT_DEGREES = 7f
private const val GLOW_DURATION_MILLIS = 2600
private const val TILT_DURATION_MILLIS = 5200
private const val SHIMMER_DURATION_MILLIS = 1200
private const val WEIGHT_FILL = 1f

@Preview(name = "Dashboard — morning", showBackground = true)
@Composable
private fun DashboardScreenMorningPreview() {
    TiringBiringTheme {
        DashboardScreen(
            uiState = DashboardUiState.Ready(
                displayName = "Mahim",
                dayPhase = DayPhase.MORNING,
                taskSummary = TaskSummary(total = 5, completed = 2),
            ),
            onOpenTasks = {},
            onOpenSettings = {},
            onOpenQuotes = {},
        )
    }
}

@Preview(name = "Dashboard — empty night", showBackground = true)
@Composable
private fun DashboardScreenNightPreview() {
    TiringBiringTheme {
        DashboardScreen(
            uiState = DashboardUiState.Ready(
                displayName = "",
                dayPhase = DayPhase.NIGHT,
                taskSummary = TaskSummary.Empty,
            ),
            onOpenTasks = {},
            onOpenSettings = {},
            onOpenQuotes = {},
        )
    }
}
