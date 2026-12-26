package com.mahimmazidul.tiringbiring.onboarding

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * Three quiet pages instead of an animation reel: who you are, whether the app may speak, and
 * what it is for. Everything here is skippable except finishing, and nothing is required.
 */
@Composable
fun OnboardingScreen(
    onFinish: (displayName: String) -> Unit,
    onRequestNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TiringTheme.colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = TiringTheme.spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(TiringTheme.spacing.xxl))

        PageDots(page = page, count = PAGE_COUNT)

        Box(modifier = Modifier.weight(WEIGHT_FILL), contentAlignment = Alignment.TopStart) {
            when (page) {
                PAGE_WELCOME -> WelcomePage(name = name, onNameChanged = { name = it })
                PAGE_PERMISSION -> PermissionPage(onRequestNotifications = onRequestNotifications)
                else -> PurposePage()
            }
        }

        OnboardingControls(
            page = page,
            onBack = { page -= 1 },
            onNext = { page += 1 },
            onFinish = { onFinish(name) },
        )
    }
}

@Composable
private fun OnboardingControls(
    page: Int,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = TiringTheme.spacing.xxl),
        horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (page > 0) {
            TiringTextButton(onClick = onBack) {
                Text(text = stringResource(R.string.onboarding_back))
            }
        }

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))

        if (page < PAGE_COUNT - 1) {
            TiringButton(onClick = onNext) {
                Text(text = stringResource(R.string.onboarding_next))
            }
        } else {
            TiringButton(onClick = onFinish) {
                Text(text = stringResource(R.string.onboarding_finish))
            }
        }
    }
}

@Composable
private fun WelcomePage(name: String, onNameChanged: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md)) {
        PageTitle(text = stringResource(R.string.onboarding_welcome_title))
        PageBody(text = stringResource(R.string.onboarding_welcome_body))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            label = { Text(text = stringResource(R.string.onboarding_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PermissionPage(onRequestNotifications: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md)) {
        PageTitle(text = stringResource(R.string.onboarding_permission_title))
        PageBody(text = stringResource(R.string.onboarding_permission_body))
        TiringTextButton(onClick = onRequestNotifications) {
            Text(text = stringResource(R.string.onboarding_permission_action))
        }
    }
}

@Composable
private fun PurposePage() {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md)) {
        PageTitle(text = stringResource(R.string.onboarding_purpose_title))
        PageBody(text = stringResource(R.string.onboarding_purpose_body))
    }
}

@Composable
private fun PageTitle(text: String) {
    Text(text = text, style = TiringTheme.typography.displayMedium, color = TiringTheme.colors.ink)
}

@Composable
private fun PageBody(text: String) {
    Text(text = text, style = TiringTheme.typography.bodyMedium, color = TiringTheme.colors.mist)
}

@Composable
private fun PageDots(page: Int, count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.xs)) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .size(DotSize)
                    .clip(CircleShape)
                    .background(if (index == page) TiringTheme.colors.accent else TiringTheme.colors.ringTrack),
            )
        }
    }
}

private val DotSize = 8.dp
private const val WEIGHT_FILL = 1f
private const val PAGE_COUNT = 3
private const val PAGE_WELCOME = 0
private const val PAGE_PERMISSION = 1
