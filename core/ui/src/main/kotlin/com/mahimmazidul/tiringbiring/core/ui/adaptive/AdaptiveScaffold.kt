package com.mahimmazidul.tiringbiring.core.ui.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
import com.mahimmazidul.tiringbiring.core.ui.components.SmoothBottomBar
import com.mahimmazidul.tiringbiring.core.ui.components.pressScale
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun AdaptiveScaffold(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val widthClass = rememberWindowWidthClass()
    val spacing = TiringTheme.spacing

    when (widthClass) {
        WindowWidthClass.COMPACT -> CompactLayout(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            content = content,
        )

        else -> WideLayout(
            widthClass = widthClass,
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            content = content,
            bottomInset = spacing.sm,
        )
    }
}

@Composable
private fun CompactLayout(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(WEIGHT_FILL)) {
            content(PaddingValues.Zero)
        }

        SmoothBottomBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = Modifier
                .padding(bottom = TiringTheme.spacing.sm)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun WideLayout(
    widthClass: WindowWidthClass,
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    content: @Composable (PaddingValues) -> Unit,
    bottomInset: androidx.compose.ui.unit.Dp,
) {
    Row(modifier = modifier.fillMaxSize()) {
        SideRail(items = items, selectedIndex = selectedIndex, onSelect = onSelect, bottomInset = bottomInset)

        Box(
            modifier = Modifier.weight(WEIGHT_FILL),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(modifier = Modifier.widthIn(max = contentMaxWidth(widthClass))) {
                content(PaddingValues.Zero)
            }
        }
    }
}

@Composable
private fun SideRail(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    bottomInset: androidx.compose.ui.unit.Dp,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(RailWidth)
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(vertical = spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        items.forEachIndexed { index, item ->
            RailItem(
                item = item,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }

        Box(modifier = Modifier.heightIn(min = bottomInset))
    }
}

@Composable
private fun RailItem(
    item: BottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor = if (selected) colors.amber else colors.mist

    Column(
        modifier = Modifier
            .width(RailItemWidth)
            .heightIn(min = spacing.minTouchTarget)
            .clip(RoundedCornerShape(Radii.md))
            .background(if (selected) colors.amber.copy(alpha = SELECTED_ALPHA) else colors.surface.copy(alpha = 0f))
            .selectable(
                selected = selected,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .pressScale(interactionSource)
            .semantics { contentDescription = item.label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(imageVector = item.icon, contentDescription = null, tint = contentColor)

        Text(
            text = item.label,
            style = TiringTheme.typography.labelSmall,
            color = contentColor,
        )
    }
}

private fun contentMaxWidth(widthClass: WindowWidthClass) = when (widthClass) {
    WindowWidthClass.EXPANDED -> ExpandedContentMaxWidth
    WindowWidthClass.MEDIUM -> MediumContentMaxWidth
    WindowWidthClass.COMPACT -> CompactContentMaxWidth
}

private val RailWidth = 88.dp
private val RailItemWidth = 72.dp
private val ExpandedContentMaxWidth = 960.dp
private val MediumContentMaxWidth = 720.dp
private val CompactContentMaxWidth = 560.dp
private const val SELECTED_ALPHA = 0.16f
private const val WEIGHT_FILL = 1f
