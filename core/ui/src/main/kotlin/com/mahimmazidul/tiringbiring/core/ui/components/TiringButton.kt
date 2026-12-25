package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

private val HorizontalPadding = 24.dp
private val VerticalPadding = 14.dp

private val FilledContentPadding = PaddingValues(horizontal = HorizontalPadding, vertical = VerticalPadding)

@Composable
fun TiringButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = spacing.minTouchTarget)
            .pressScale(interactionSource),
        enabled = enabled,
        shape = RoundedCornerShape(Radii.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onAmber,
            disabledContainerColor = colors.surfaceElevated,
            disabledContentColor = colors.mist,
        ),
        interactionSource = interactionSource,
        contentPadding = FilledContentPadding,
        content = content,
    )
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
    val spacing = TiringTheme.spacing

    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = spacing.minTouchTarget)
            .pressScale(interactionSource)
            .semantics { role = Role.Button },
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = colors.accent),
        interactionSource = interactionSource,
        content = content,
    )
}

@Preview(name = "Buttons — dark", showBackground = true)
@Composable
private fun TiringButtonPreview() {
    TiringBiringTheme {
        TiringButton(onClick = {}) {
            Text(text = "Start focus session")
        }
    }
}

