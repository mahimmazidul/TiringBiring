package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.Shadows
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringColors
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

/**
 * The button from the design: a pill with a 1.5dp edge and a hard shadow that grows on hover and
 * collapses on press. Nothing blurs, nothing ripples.
 */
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
    val skin = pillSkin(style, colors)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lift by animateDpAsState(
        targetValue = if (pressed) PRESSED_LIFT else Shadows.button,
        label = "pillShadow",
    )

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .drawBehind {
                if (skin.hardShadow) {
                    val offset = lift.toPx()
                    drawRoundRect(
                        color = colors.ink,
                        topLeft = Offset(offset, offset),
                        size = Size(this.size.width - offset, this.size.height - offset),
                        cornerRadius = CornerRadius(this.size.height / 2f, this.size.height / 2f),
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier
                .offset(x = if (skin.hardShadow) (-lift + Shadows.button) / 2 else 0.dp)
                .padding(
                    end = if (skin.hardShadow) lift else 0.dp,
                    bottom = if (skin.hardShadow) lift else 0.dp,
                )
                .heightIn(min = size.height)
                .defaultMinSize(minHeight = size.height)
                .background(skin.fill, PillShape)
                .border(Edges.hairline, skin.border, PillShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = size.horizontal, vertical = VERTICAL_PADDING),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides skin.text,
                LocalTextStyle provides labelStyle(),
            ) {
                ProvideTextStyle(value = buttonTextStyle(size)) { content() }
            }
        }
    }
}

/** Fill, edge, text and whether the pill carries the offset shadow — one place per style. */
private data class PillSkin(
    val fill: Color,
    val border: Color,
    val text: Color,
    val hardShadow: Boolean,
)

@Composable
private fun pillSkin(style: PillStyle, colors: TiringColors): PillSkin = when (style) {
    PillStyle.Primary -> PillSkin(colors.ink, colors.ink, colors.paper, hardShadow = true)
    PillStyle.Accent -> PillSkin(colors.accent, colors.ink, colors.onAccent, hardShadow = true)
    PillStyle.Outline -> PillSkin(Color.Transparent, colors.line, colors.ink, hardShadow = false)
    PillStyle.Ghost -> PillSkin(Color.Transparent, Color.Transparent, colors.soft, hardShadow = false)
    PillStyle.Danger -> PillSkin(Color.Transparent, Color.Transparent, colors.danger, hardShadow = false)
}

@Composable
private fun buttonTextStyle(size: PillSize): TextStyle = when (size) {
    PillSize.Small -> TiringTheme.typography.bodySmall
    PillSize.Medium -> TiringTheme.typography.labelLarge
    PillSize.Large -> TiringTheme.typography.titleMedium
}

@Composable
private fun labelStyle(): TextStyle = TiringTheme.typography.labelLarge

@Composable
fun PillLabel(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, style = TiringTheme.typography.labelLarge)
}

private val VERTICAL_PADDING = 6.dp
private val PRESSED_LIFT = 1.dp
private const val DISABLED_ALPHA = 0.45f
