package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.components.TypewriterText
import com.mahimmazidul.tiringbiring.core.ui.theme.MotionDefaults
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.gradientStart, colors.gradientEnd),
                ),
            )
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                (fadeIn(TiringTween.enter()) + scaleIn(initialScale = 0.98f)) togetherWith
                    fadeOut(TiringTween.exit())
            },
            label = "dashboardState",
        ) { state ->
            when (state) {
                DashboardUiState.Loading -> DashboardLoading()
                is DashboardUiState.Ready -> DashboardContent(state)
            }
        }
    }
}

@Composable
private fun DashboardContent(state: DashboardUiState.Ready) {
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
            )
        }

        StaggeredEntrance(index = 1) {
            QuietDayCard()
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DashboardHeader(
    displayName: String,
    dayPhase: DayPhase,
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

        Column(modifier = Modifier.weight(1f)) {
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
        initialValue = 0.25f,
        targetValue = 0.75f,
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
            .size(BADGE_SIZE)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(BADGE_SIZE)
                .graphicsLayer { alpha = glow }
                .clip(CircleShape)
                .background(colors.amber.copy(alpha = 0.22f)),
        )

        Box(
            modifier = Modifier
                .size(BADGE_SIZE)
                .graphicsLayer { rotationZ = tilt }
                .clip(CircleShape)
                .background(colors.surfaceElevated)
                .border(width = 1.dp, color = colors.outline.copy(alpha = 0.6f), shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = dayPhaseIcon(dayPhase),
                contentDescription = null,
                tint = colors.amber,
                modifier = Modifier.size(ICON_SIZE),
            )
        }
    }
}

@Composable
private fun QuietDayCard(modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val typography = TiringTheme.typography
    val shape = RoundedCornerShape(Radii.lg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(width = 1.dp, color = colors.outline.copy(alpha = 0.5f), shape = shape)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        BreathingOrbit()

        Text(
            text = stringResource(R.string.dashboard_empty_title),
            style = typography.headlineSmall,
            color = colors.ink,
        )

        Text(
            text = stringResource(R.string.dashboard_empty_body),
            style = typography.bodyMedium,
            color = colors.mist,
        )
    }
}

@Composable
private fun BreathingOrbit(modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val infinite = rememberInfiniteTransition(label = "breathingOrbit")

    val breath by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = BREATH_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    Canvas(modifier = modifier.size(ORBIT_SIZE)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f

        drawCircle(
            color = colors.amber.copy(alpha = 0.14f * breath),
            radius = radius,
            center = center,
        )
        drawCircle(
            color = colors.amber.copy(alpha = 0.5f),
            radius = radius * 0.5f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = STROKE_WIDTH_PX),
        )
        drawCircle(
            color = colors.amber,
            radius = radius * 0.18f * breath,
            center = center,
        )
    }
}

@Composable
private fun DashboardLoading() {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val infinite = rememberInfiniteTransition(label = "dashboardLoading")

    val shimmer by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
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
                .height(SHIMMER_BLOCK_HEIGHT)
                .clip(RoundedCornerShape(Radii.md))
                .background(colors.surface.copy(alpha = shimmer)),
        )
    }
}

@Composable
private fun StaggeredEntrance(
    index: Int,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(index * MotionDefaults.STAGGER_STEP)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(TiringTween.enter()) +
            slideInVertically(TiringSprings.gentle()) { fullHeight -> fullHeight / 3 },
    ) {
        content()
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

private val BADGE_SIZE = 56.dp
private val ICON_SIZE = 26.dp
private val ORBIT_SIZE = 64.dp
private val SHIMMER_BLOCK_HEIGHT = 96.dp
private const val STROKE_WIDTH_PX = 3f
private const val TILT_DEGREES = 7f
private const val GLOW_DURATION_MILLIS = 2600
private const val TILT_DURATION_MILLIS = 5200
private const val BREATH_DURATION_MILLIS = 3400
private const val SHIMMER_DURATION_MILLIS = 1200

@Preview(name = "Dashboard — dark", showBackground = true)
@Composable
private fun DashboardScreenDarkPreview() {
    TiringBiringTheme {
        DashboardScreen(
            uiState = DashboardUiState.Ready(
                displayName = "Mahim",
                dayPhase = DayPhase.MORNING,
            ),
        )
    }
}

@Preview(name = "Dashboard — night", showBackground = true)
@Composable
private fun DashboardScreenNightPreview() {
    TiringBiringTheme {
        DashboardScreen(
            uiState = DashboardUiState.Ready(
                displayName = "",
                dayPhase = DayPhase.NIGHT,
            ),
        )
    }
}
