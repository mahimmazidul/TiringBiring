package com.mahimmazidul.tiringbiring.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.LogoMark
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.Wordmark
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.notification.NotificationAccess

/**
 * Three quiet pages instead of an animation reel: who you are, whether the app may speak, and
 * what it is for. Everything here is skippable except finishing, and nothing is required.
 */
@Composable
fun OnboardingScreen(
    onFinish: (displayName: String) -> Unit,
    notificationAccess: NotificationAccess,
    onRequestNotifications: () -> Unit,
    modifier: Modifier = Modifier,
    /** Where it opens. The app always starts at the first page; the gallery photographs the others. */
    initialPage: Int = 0,
    initialName: String = "",
) {
    var page by rememberSaveable { mutableIntStateOf(initialPage) }
    var name by rememberSaveable { mutableStateOf(initialName) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TiringTheme.colors.paper)
            .statusBarsPadding()
            .padding(horizontal = TiringTheme.spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(TiringTheme.spacing.xl))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            LogoMark(size = 30.dp, awake = page == PAGE_PERMISSION)
            Wordmark(fontSize = 20.sp)
        }

        PageDots(page = page, count = PAGE_COUNT)

        Box(modifier = Modifier.weight(WEIGHT_FILL), contentAlignment = Alignment.TopStart) {
            when (page) {
                PAGE_WELCOME -> WelcomePage(name = name, onNameChanged = { name = it })
                PAGE_PERMISSION -> PermissionPage(
                    notificationAccess = notificationAccess,
                    onRequestNotifications = onRequestNotifications,
                )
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
            .padding(bottom = TiringTheme.spacing.xl),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (page > 0) {
            PillButton(onClick = onBack, style = PillStyle.Ghost, size = PillSize.Medium) {
                Text(text = stringResource(R.string.onboarding_back), color = TiringTheme.colors.soft)
            }
        }

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))

        if (page < PAGE_COUNT - 1) {
            PillButton(onClick = onNext, style = PillStyle.Accent, size = PillSize.Large) {
                Text(text = stringResource(R.string.onboarding_next))
            }
        } else {
            PillButton(onClick = onFinish, style = PillStyle.Accent, size = PillSize.Large) {
                Text(text = stringResource(R.string.onboarding_finish))
            }
        }
    }
}

@Composable
private fun WelcomePage(name: String, onNameChanged: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageKicker(text = stringResource(R.string.onboarding_welcome_kicker))
        PageTitle(text = stringResource(R.string.onboarding_welcome_title))
        PageBody(text = stringResource(R.string.onboarding_welcome_body))
        Spacer(modifier = Modifier.height(6.dp))
        PaperTextField(
            value = name,
            onValueChange = onNameChanged,
            label = stringResource(R.string.onboarding_name),
            placeholder = stringResource(R.string.onboarding_name_hint),
        )
    }
}

/**
 * One button, and what it says depends on whether the system will still show a dialog. When it
 * will not — the question has already been answered twice, or notifications are off system-wide —
 * saying "Allow notifications" again would be a lie, so the button offers the settings page instead.
 */
@Composable
private fun PermissionPage(
    notificationAccess: NotificationAccess,
    onRequestNotifications: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageKicker(text = stringResource(R.string.onboarding_permission_kicker))
        PageTitle(text = stringResource(R.string.onboarding_permission_title))
        PageBody(text = stringResource(R.string.onboarding_permission_body))
        Spacer(modifier = Modifier.height(6.dp))

        if (notificationAccess == NotificationAccess.Allowed) {
            Text(
                text = stringResource(R.string.onboarding_permission_on),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.accent,
            )
        } else {
            PillButton(
                onClick = onRequestNotifications,
                style = PillStyle.Outline,
                size = PillSize.Medium,
            ) {
                Text(
                    text = stringResource(
                        if (notificationAccess == NotificationAccess.NeedsSettings) {
                            R.string.onboarding_permission_settings
                        } else {
                            R.string.onboarding_permission_action
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun PurposePage() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageKicker(text = stringResource(R.string.onboarding_purpose_kicker))
        PageTitle(text = stringResource(R.string.onboarding_purpose_title))
        PageBody(text = stringResource(R.string.onboarding_purpose_body))
    }
}

@Composable
private fun PageKicker(text: String) {
    Kicker(text = text)
}

@Composable
private fun PageTitle(text: String) {
    Text(text = text, style = TiringTheme.type.display, color = TiringTheme.colors.ink)
}

@Composable
private fun PageBody(text: String) {
    Text(text = text, style = TiringTheme.type.body, color = TiringTheme.colors.soft)
}

@Composable
private fun PageDots(page: Int, count: Int) {
    val colors = TiringTheme.colors

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .size(width = if (index == page) DOT_ACTIVE_WIDTH else DOT_SIZE, height = DOT_SIZE)
                    .background(
                        if (index == page) colors.accent else colors.line,
                        CircleShape,
                    )
                    .then(
                        if (index == page) Modifier.border(Edges.hairline, colors.ink, CircleShape) else Modifier,
                    ),
            )
        }
    }
}

private val DOT_SIZE = 8.dp
private val DOT_ACTIVE_WIDTH = 22.dp
private const val WEIGHT_FILL = 1f
private const val PAGE_COUNT = 3
private const val PAGE_WELCOME = 0
private const val PAGE_PERMISSION = 1
