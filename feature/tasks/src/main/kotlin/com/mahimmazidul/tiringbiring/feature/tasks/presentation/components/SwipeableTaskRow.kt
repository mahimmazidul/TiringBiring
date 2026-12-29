package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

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
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onComplete()
                    true
                }

                SwipeToDismissBoxValue.EndToStart -> {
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(Radii.md))
            .background(
                if (isCompleting) {
                    colors.leaf.copy(alpha = WASH_ALPHA)
                } else {
                    colors.danger.copy(alpha = WASH_ALPHA)
                },
            )
            .padding(horizontal = spacing.lg),
        contentAlignment = if (isCompleting) Alignment.CenterStart else Alignment.CenterEnd,
    ) {
        Icon(
            imageVector = if (isCompleting) Icons.Rounded.Check else Icons.Rounded.Delete,
            contentDescription = null,
            tint = if (isCompleting) colors.leaf else colors.danger,
            modifier = Modifier.size(WashIconSize),
        )
    }
}

private val WashIconSize = 22.dp
private const val WASH_ALPHA = 0.22f
