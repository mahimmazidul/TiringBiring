package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.Shadows
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

enum class PillStyle {
    /** Ink on paper — the emphatic, unavoidable action. */
    Primary,

    /** Section accent with a hard offset edge — one per screen, at most. */
    Accent,

    /** Quiet outline for the second and third action. */
    Outline,

    /** No chrome until pressed. */
    Ghost,

    /** Destructive wording, never a filled red block. */
    Danger,
}

enum class PillSize(internal val height: Dp, internal val horizontal: Dp) {
    Small(32.dp, 14.dp),
    Medium(40.dp, 18.dp),
    Large(52.dp, 28.dp),
}

@Composable
fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PillStyle = PillStyle.Accent,
    size: PillSize = PillSize.Medium,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = TiringTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lift by animateDpAsState(
        targetValue = if (pressed) 1.dp else Shadows.button,
        label = "pillShadow",
    )

    val fill = when (style) {
        PillStyle.Primary -> colors.ink
        PillStyle.Accent -> colors.accent
        PillStyle.Outline -> Color.Transparent
        PillStyle.Ghost -> Color.Transparent
        PillStyle.Danger -> Color.Transparent
    }
    val textColor = when (style) {
        PillStyle.Primary -> colors.paper
        PillStyle.Accent -> colors.onAccent
        PillStyle.Outline -> colors.ink
        PillStyle.Ghost -> colors.soft
        PillStyle.Danger -> colors.danger
    }
    val borderColor = when (style) {
        PillStyle.Primary -> colors.ink
        PillStyle.Accent -> colors.ink
        PillStyle.Outline -> colors.line
        PillStyle.Ghost -> Color.Transparent
        PillStyle.Danger -> Color.Transparent
    }
    val shadows = style == PillStyle.Accent

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .drawBehind {
                if (shadows) {
                    val offset = lift.toPx()
                    drawRoundRect(
                        color = colors.ink,
                        topLeft = Offset(offset, offset),
                        size = Size(size.width - offset, size.height - offset),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier
                .offset(x = if (shadows) (-lift + Shadows.button) / 2 else 0.dp)
                .padding(end = if (shadows) lift else 0.dp, bottom = if (shadows) lift else 0.dp)
                .heightIn(min = size.height)
                .defaultMinSize(minHeight = size.height)
                .background(fill, PillShape)
                .border(Edges.hairline, borderColor, PillShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = size.horizontal, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides textColor,
                LocalTextStyle provides badgeStyle(),
            ) {
                ProvideTextStyle(value = buttonTextStyle(size), content = content)
            }
        }
    }
}

@Composable
private fun buttonTextStyle(size: PillSize) = when (size) {
    PillSize.Small -> TiringTheme.typography.bodySmall
    PillSize.Medium -> TiringTheme.typography.labelLarge
    PillSize.Large -> TiringTheme.typography.titleMedium
}

@Composable
private fun badgeStyle() = TiringTheme.typography.labelLarge

/** The old name, kept so every existing call site reads as before. */
@Composable
fun TiringButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    PillButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
}

@Composable
fun TiringTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val colors = TiringTheme.colors
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = TiringTheme.spacing.minTouchTarget),
        enabled = enabled,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.accent, content = content)
    }
}

@Composable
fun PillLabel(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, style = TiringTheme.typography.labelLarge)
}

private const val DISABLED_ALPHA = 0.45f
