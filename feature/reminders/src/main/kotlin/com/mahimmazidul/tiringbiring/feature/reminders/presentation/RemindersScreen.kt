package com.mahimmazidul.tiringbiring.feature.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.GlassCard
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.reminders.R

@Composable
fun RemindersScreen(modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        PageIntro(
            eyebrow = stringResource(R.string.reminders_eyebrow),
            title = stringResource(R.string.reminders_title),
            description = stringResource(R.string.reminders_description),
        )

        Spacer(modifier = Modifier.height(spacing.lg))

        GlassCard {
            Text(
                text = stringResource(R.string.reminders_status),
                style = TiringTheme.typography.labelMedium,
                color = colors.accentDeep,
            )

            Text(
                text = stringResource(R.string.reminders_next_step),
                style = TiringTheme.typography.bodyMedium,
                color = colors.mist,
            )
        }
    }
}
