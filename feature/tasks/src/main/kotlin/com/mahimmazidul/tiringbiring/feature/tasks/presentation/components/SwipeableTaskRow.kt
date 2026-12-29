package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableTaskRow(
    task: Task,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    tags: List<Tag> = emptyList(),
    grouped: Boolean = false,
    selected: Boolean = false,
    onLongPress: (() -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current

    // The buzz belongs to the thing that happened, not to the gesture that asked for it: a swipe
    // that springs back has nothing to confirm, so only the two committed values tap.
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onComplete()
                    true
                }

                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDelete()
                    true
                }

                SwipeToDismissBoxValue.Settled -> false
            }
        },
    )

    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = { SwipeWash(direction = state.dismissDirection) },
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
    ) {
        TaskRow(
            task = task,
            onToggle = onComplete,
            onOpen = onOpen,
            tags = tags,
            grouped = grouped,
            selected = selected,
            onLongPress = onLongPress,
        )
    }
}

@Composable
private fun SwipeWash(
    direction: SwipeToDismissBoxValue,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val isCompleting = direction == SwipeToDismissBoxValue.StartToEnd

    if (direction == SwipeToDismissBoxValue.Settled) {
        Box(modifier = modifier.fillMaxSize())
        return
    }

    val tint = if (isCompleting) colors.leaf else colors.danger
    val word = stringResource(
        if (isCompleting) R.string.tasks_swipe_complete else R.string.tasks_swipe_delete,
    )

    Row(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(Radii.md))
            .background(tint.copy(alpha = WASH_ALPHA))
            .padding(horizontal = spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isCompleting) Arrangement.Start else Arrangement.End,
    ) {
        // A word says what will happen; the glyph alone only hints at it.
        Icon(
            imageVector = if (isCompleting) Icons.Rounded.Check else Icons.Rounded.Delete,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(WashIconSize),
        )
        Spacer(modifier = Modifier.width(spacing.xs))
        Text(
            text = word,
            style = TiringTheme.type.subtitle,
            color = tint,
        )
    }
}

private val WashIconSize = 22.dp
private const val WASH_ALPHA = 0.22f
