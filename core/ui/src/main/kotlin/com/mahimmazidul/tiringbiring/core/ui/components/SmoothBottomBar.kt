package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The navigation is a floating pill that sits above the content rather than a bar welded to the
 * bottom edge. It is chrome, not card: the last row of whatever you are reading shows through it
 * faintly, which is what tells the eye it is floating. The selected item gets its own colour, so
 * the current section is legible from across the room.
 */
@Composable
fun SmoothBottomBar(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.sm)
            .shadow(elevation = 18.dp, shape = PillShape, clip = false)
            .clip(PillShape)
            .background(colors.chrome)
            .border(Edges.hairline, colors.ink, PillShape)
            .padding(5.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val slotWidth = maxWidth / items.size
            // Six labels in a floating pill: at 320dp each slot is under 50dp, where a 9sp word
            // like "Reminders" is wider than the space it has and spills past the pill's edge.
            val labelSize = if (slotWidth < 52.dp) COMPACT_LABEL else LABEL
            val selectedColor = items.getOrNull(selectedIndex)?.color
            val pillColor = if (selectedColor == null || selectedColor == Color.Unspecified) {
                colors.accent
            } else {
                selectedColor
            }

            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = TiringSprings.snappy(),
                label = "navIndicator",
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .heightIn(min = NAV_HEIGHT)
                    .background(pillColor, PillShape)
                    .border(Edges.hairline, colors.ink, PillShape),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = NAV_HEIGHT),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                items.forEachIndexed { index, item ->
                    NavTab(
                        item = item,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) },
                        labelSize = labelSize,
                        modifier = Modifier.weight(ONE_WEIGHT),
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTab(
    item: BottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    labelSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor = when {
        selected -> colors.onAccent
        else -> colors.faint
    }

    Column(
        modifier = modifier
            .heightIn(min = NAV_HEIGHT)
            .selectable(
                selected = selected,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .semantics { contentDescription = item.label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.padding(top = 2.dp),
        )
        Text(
            text = item.label,
            style = TiringTheme.type.kicker.copy(fontSize = labelSize, letterSpacing = 0.2.sp),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private val NAV_HEIGHT = 52.dp
private const val ONE_WEIGHT = 1f
private val LABEL = 9.sp
private val COMPACT_LABEL = 8.sp
