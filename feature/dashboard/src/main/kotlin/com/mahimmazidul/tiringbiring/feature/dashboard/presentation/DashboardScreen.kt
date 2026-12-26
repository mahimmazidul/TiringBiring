package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.ProgressRing
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.components.TypewriterText
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.Shadows
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAction
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAddSpeedDial

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = TiringTheme.spacing
    val colors = TiringTheme.colors
    val quickActions = listOf(
        QuickAction(
            label = stringResource(R.string.dashboard_quick_new_task),
            icon = Icons.Rounded.CheckCircle,
            onClick = onOpenTasks,
        ),
    )

    Box(modifier = modifier.fillMaxSize().background(colors.paper)) {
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
                    onOpenTasks = onOpenTasks,
                )
            }
        }

        QuickAddSpeedDial(
            actions = quickActions,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(spacing.screenGutter)
                .padding(bottom = spacing.xxl + spacing.md),
        )
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Ready,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenTasks: () -> Unit,
) {
    val spacing = TiringTheme.spacing
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Spacer(modifier = Modifier.height(spacing.sm))

        StaggeredEntrance(index = 0) {
            DashboardHeader(
                displayName = state.displayName,
                dayPhase = state.dayPhase,
                summary = summaryFor(state.taskSummary),
                onOpenSettings = onOpenSettings,
            )
        }

        StaggeredEntrance(index = 1) {
            DayCard(summary = state.taskSummary, onOpenTasks = onOpenTasks)
        }

        state.dailyQuote?.let { quote ->
            StaggeredEntrance(index = 2) {
                DailyQuoteCard(quote = quote, onOpenQuotes = onOpenQuotes)
            }
        }

        Spacer(modifier = Modifier.height(spacing.xxl))
    }
}

@Composable
private fun DashboardHeader(
    displayName: String,
    dayPhase: DayPhase,
    summary: String,
    onOpenSettings: () -> Unit,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val first = displayName.trim().substringBefore(" ")
    val greeting = greetingFor(dayPhase = dayPhase)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Kicker(
                text = stringResource(dayPhaseLabel(dayPhase)),
                dotColor = colors.accent,
            )
            PhaseStamp(dayPhase = dayPhase, onClick = onOpenSettings)
        }

        TypewriterText(
            text = if (first.isBlank()) "$greeting." else "$greeting,\n$first.",
            style = type.hero,
            modifier = Modifier.fillMaxWidth(),
            accentSuffix = if (first.isBlank()) null else "$first.",
        )

        Text(text = summary, style = type.body, color = colors.soft)
    }
}

@Composable
private fun PhaseStamp(dayPhase: DayPhase, onClick: () -> Unit) {
    val colors = TiringTheme.colors
    val label = stringResource(dayPhaseLabel(dayPhase))

    Box(
        modifier = Modifier
            .size(STAMP_SIZE)
            .semantics { contentDescription = label }
            .clip(CircleShape)
            .background(colors.card)
            .border(Edges.hairline, colors.ink, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = dayPhaseIcon(dayPhase),
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(STAMP_ICON),
        )
    }
}

@Composable
private fun DayCard(summary: TaskSummary, onOpenTasks: () -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val hasTasks = summary.total > 0
    val done = summary.completed.coerceAtMost(summary.total)
    val progress = if (hasTasks) done.toFloat() / summary.total else 0f

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProgressRing(
                progress = progress,
                size = RING_SIZE,
                stroke = RING_STROKE,
                color = colors.tomato,
            ) {
                Text(
                    text = "$done",
                    style = type.mono,
                    color = colors.ink,
                )
            }

            Column(
                modifier = Modifier.weight(WEIGHT_FILL),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Kicker(text = stringResource(R.string.dashboard_phase_kicker))
                Text(
                    text = stringResource(
                        if (hasTasks) R.string.dashboard_tasks_title else R.string.dashboard_empty_title,
                    ),
                    style = type.title,
                    color = colors.ink,
                )
                Text(
                    text = if (hasTasks) {
                        pluralStringResource(
                            R.plurals.dashboard_tasks_progress,
                            summary.total,
                            done,
                            summary.total,
                        )
                    } else {
                        stringResource(R.string.dashboard_empty_body)
                    },
                    style = type.meta,
                    color = colors.soft,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PillButton(onClick = onOpenTasks, style = PillStyle.Accent) {
            Text(text = stringResource(R.string.dashboard_open_tasks))
        }
    }
}

/**
 * The same line the Quotes screen calls today's, kept here because a quote only works if you
 * trip over it. Lake stock, a hard edge, and the quote set in the serif.
 */
@Composable
private fun DailyQuoteCard(quote: Quote, onOpenQuotes: () -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.dashboard_quote_open),
                onClick = onOpenQuotes,
            ),
        fill = colors.lake,
        border = colors.ink,
        borderWidth = Edges.strong,
        hardShadow = Shadows.hero,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Kicker(
                text = stringResource(R.string.dashboard_quote_eyebrow),
                color = colors.onLake.copy(alpha = KICKER_ALPHA),
            )
            Icon(
                imageVector = Icons.Rounded.ArrowOutward,
                contentDescription = null,
                tint = colors.onLake,
                modifier = Modifier.size(18.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "“${quote.text}”",
            style = type.serif,
            color = colors.onLake,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "— ${quote.author}".uppercase(),
            style = type.kicker,
            color = colors.onLake,
        )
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
        Spacer(modifier = Modifier.height(spacing.lg))

        Text(
            text = stringResource(R.string.dashboard_loading),
            style = TiringTheme.type.title,
            color = colors.soft.copy(alpha = shimmer),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SHIMMER_BLOCK_HEIGHT)
                .clip(RoundedCornerShape(SHIMMER_RADIUS))
                .background(colors.card.copy(alpha = shimmer)),
        )
    }
}

@Composable
private fun summaryFor(summary: TaskSummary): String = if (summary.total == 0) {
    stringResource(R.string.dashboard_summary_empty)
} else {
    stringResource(
        R.string.dashboard_summary_todo,
        summary.total - summary.completed,
        summary.completed,
    )
}

@Composable
private fun greetingFor(dayPhase: DayPhase): String = stringResource(
    when (dayPhase) {
        DayPhase.DAWN -> R.string.dashboard_greeting_dawn
        DayPhase.MORNING -> R.string.dashboard_greeting_morning
        DayPhase.AFTERNOON -> R.string.dashboard_greeting_afternoon
        DayPhase.EVENING -> R.string.dashboard_greeting_evening
        DayPhase.NIGHT -> R.string.dashboard_greeting_night
    },
)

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

private val STAMP_SIZE = 38.dp
private val STAMP_ICON = 19.dp
private val RING_SIZE = 62.dp
private val RING_STROKE = 7.dp
private val SHIMMER_BLOCK_HEIGHT = 96.dp
private val SHIMMER_RADIUS = 24.dp
private const val CONTENT_ENTRY_SCALE = 0.99f
private const val MIN_GLOW = 0.35f
private const val MAX_GLOW = 0.8f
private const val SHIMMER_DURATION_MILLIS = 1200
private const val KICKER_ALPHA = 0.85f
private const val WEIGHT_FILL = 1f

@Preview(name = "Dashboard — morning", showBackground = true)
@Composable
private fun DashboardScreenMorningPreview() {
    TiringBiringTheme(themeMode = com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode.LIGHT) {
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
    TiringBiringTheme(themeMode = com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode.DARK) {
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
