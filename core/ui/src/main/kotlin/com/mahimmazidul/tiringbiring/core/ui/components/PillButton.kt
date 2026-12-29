package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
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
    Large(44.dp, 20.dp),
}

/**
 * The button from the design: a pill with a hairline edge and no drop shadow to speak of. Nothing
 * blurs, nothing ripples — the fill is what carries the weight.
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

    // Down, not up: the pill answers the finger that is already on it. A ghost pill has no fill of
    // its own, so the same wash is what "pressed" means for every style.
    val fill by animateColorAsState(
        targetValue = if (pressed) lerp(skin.fill, colors.ink, PRESS_INK) else skin.fill,
        label = "pillFill",
    )

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = size.height)
            .defaultMinSize(minHeight = size.height)
            .pressScale(interactionSource)
            .background(fill, PillShape)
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

/** Fill, edge, text and whether the pill carries the offset shadow — one place per style. */
private data class PillSkin(
    val fill: Color,
    val border: Color,
    val text: Color,
)

@Composable
private fun pillSkin(style: PillStyle, colors: TiringColors): PillSkin = when (style) {
    PillStyle.Primary -> PillSkin(colors.ink, colors.ink, colors.paper)
    PillStyle.Accent -> PillSkin(colors.accent, colors.accent, colors.onAccent)
    PillStyle.Outline -> PillSkin(Color.Transparent, colors.lineStrong, colors.soft)
    PillStyle.Ghost -> PillSkin(Color.Transparent, Color.Transparent, colors.soft)
    PillStyle.Danger -> PillSkin(Color.Transparent, Color.Transparent, colors.danger)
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
private const val DISABLED_ALPHA = 0.45f
private const val PRESS_INK = 0.06f
