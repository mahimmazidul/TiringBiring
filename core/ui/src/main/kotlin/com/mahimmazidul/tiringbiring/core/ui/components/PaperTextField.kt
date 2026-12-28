package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * A 44dp field with a 14dp radius and a drawn edge, which picks up the accent when it holds
 * something. The label sits above as a kicker so the field itself stays a single line of type.
 */
@Composable
fun PaperTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helper: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    accent: Color = TiringTheme.colors.accent,
    trailing: @Composable (() -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    val edge = when {
        isError -> colors.danger
        value.isNotEmpty() -> accent
        else -> colors.lineStrong
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label != null) {
            Kicker(text = label, color = colors.faint, dotColor = if (isError) colors.danger else null)
        }

        FieldBox(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            edge = edge,
            accent = accent,
            trailing = trailing,
        )

        if (helper != null) {
            Text(
                text = helper,
                style = type.meta,
                color = if (isError) colors.danger else colors.faint,
            )
        }
    }
}

@Composable
private fun FieldBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String?,
    singleLine: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    edge: Color,
    accent: Color,
    trailing: @Composable (() -> Unit)?,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = FIELD_HEIGHT)
            .background(colors.paper, TiringTheme.shapes.medium)
            .border(Edges.hairline, edge, TiringTheme.shapes.medium)
            .padding(
                start = 14.dp,
                end = if (trailing == null) 14.dp else 8.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.weight(WEIGHT_FILL)) {
            if (value.isEmpty() && placeholder != null) {
                Text(text = placeholder, style = type.body, color = colors.faint)
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = type.body.copy(color = colors.ink) as TextStyle,
                cursorBrush = SolidColor(accent),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        trailing?.invoke()
    }
}

private val FIELD_HEIGHT = 44.dp
private const val WEIGHT_FILL = 1f
