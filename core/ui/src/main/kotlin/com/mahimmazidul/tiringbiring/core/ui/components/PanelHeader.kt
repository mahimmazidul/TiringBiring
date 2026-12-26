package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/** Kicker over a bold title, with an optional arrow that goes somewhere. */
@Composable
fun PanelHeader(
    title: String,
    modifier: Modifier = Modifier,
    kicker: String? = null,
    onOpen: (() -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            if (kicker != null) {
                Kicker(text = kicker, modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(text = title, style = TiringTheme.type.title, color = colors.ink)
        }
        if (onOpen != null) {
            IconAction(
                icon = Icons.Rounded.ArrowOutward,
                contentDescription = title,
                onClick = onOpen,
            )
        }
    }
}

private const val WEIGHT_FILL = 1f
