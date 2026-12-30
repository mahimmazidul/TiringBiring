package com.mahimmazidul.tiringbiring.core.ui.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
import com.mahimmazidul.tiringbiring.core.ui.components.GrainOverlay
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.LogoMark
import com.mahimmazidul.tiringbiring.core.ui.components.SmoothBottomBar
import com.mahimmazidul.tiringbiring.core.ui.components.Wordmark
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * How much of the top of the window the chrome owns: the status bar, the bar itself, and its
 * hairline. Content that scrolls under the bar adds this to its own top padding, so the first card
 * starts below the bar and the rest of the list passes beneath it.
 *
 * It is zero on a wide window, where the bar sits in a column of its own and nothing passes under
 * anything.
 */
val LocalChromeTopInset = compositionLocalOf { 0.dp }

/**
 * Top bar with the wordmark, a floating pill of sections on phones and a drawn rail on tablets,
 * and the page content between them. The chrome is the same everywhere; only the selected pill
 * and the section accent change.
 */
@Composable
fun AdaptiveScaffold(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    miniTimer: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val widthClass = rememberWindowWidthClass()

    if (widthClass == WindowWidthClass.COMPACT) {
        CompactLayout(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            onSearch = onSearch,
            onSettings = onSettings,
            miniTimer = miniTimer,
            content = content,
        )
    } else {
        WideLayout(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            onSearch = onSearch,
            onSettings = onSettings,
            miniTimer = miniTimer,
            content = content,
        )
    }
}

@Composable
private fun CompactLayout(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    onSearch: (() -> Unit)?,
    onSettings: (() -> Unit)?,
    miniTimer: (@Composable () -> Unit)?,
    content: @Composable (PaddingValues) -> Unit,
) {
    // The bar is part of the material, not a shelf above it: the content fills the window, starts
    // below the bar through its own padding, and scrolls underneath it from there.
    val chromeTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() +
        TOP_BAR_HEIGHT +
        Edges.hairline

    Box(modifier = modifier.fillMaxSize().background(TiringTheme.colors.paper)) {
        CompositionLocalProvider(LocalChromeTopInset provides chromeTop) {
            content(
                PaddingValues(
                    bottom = if (miniTimer == null) ShellInsets.bottomBar else ShellInsets.bottomBarWithTimer,
                ),
            )
        }

        TopBar(
            onSearch = onSearch,
            onSettings = onSettings,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            miniTimer?.invoke()

            SmoothBottomBar(
                items = items,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
            )
        }

        GrainOverlay()
    }
}

@Composable
private fun WideLayout(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    onSearch: (() -> Unit)?,
    onSettings: (() -> Unit)?,
    miniTimer: (@Composable () -> Unit)?,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = TiringTheme.colors

    Box(modifier = modifier.fillMaxSize()) {
    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(RAIL_WIDTH)
                .fillMaxHeight()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.padding(start = 6.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                LogoMark(size = 34.dp)
                Wordmark(fontSize = 20.sp)
            }
            items.forEachIndexed { index, item ->
                RailItem(
                    item = item,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                )
            }
            Box(modifier = Modifier.weight(WEIGHT_FILL))
            if (onSearch != null) {
                RailTextAction(text = "Search", onClick = onSearch)
            }
            if (onSettings != null) {
                RailTextAction(text = "Settings", onClick = onSettings)
            }
        }

        VerticalDivider(thickness = Edges.hairline, color = colors.line)

        Box(modifier = Modifier.weight(WEIGHT_FILL)) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopBar(
                    onSearch = onSearch,
                    onSettings = onSettings,
                    showWordmark = false,
                    trailing = miniTimer,
                )
                Box(modifier = Modifier.weight(WEIGHT_FILL)) {
                    content(PaddingValues(bottom = 24.dp))
                }
            }
        }
    }
        GrainOverlay()
    }
}

@Composable
private fun RailItem(
    item: BottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = TiringTheme.colors
    val shape = RoundedCornerShape(Radii.md)
    val fill = when {
        !selected -> Color.Transparent
        item.color == Color.Unspecified -> colors.accent
        else -> item.color
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(fill, shape)
            .then(if (selected) Modifier.border(Edges.hairline, colors.ink, shape) else Modifier)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = if (selected) colors.onAccent else colors.soft,
            modifier = Modifier.width(18.dp),
        )
        Text(
            text = item.label,
            style = TiringTheme.type.subtitle,
            color = if (selected) colors.onAccent else colors.soft,
        )
    }
}

@Composable
private fun RailTextAction(text: String, onClick: () -> Unit) {
    val colors = TiringTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .selectable(selected = false, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, style = TiringTheme.type.subtitle, color = colors.soft)
    }
}

@Composable
private fun TopBar(
    onSearch: (() -> Unit)?,
    onSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showWordmark: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            // Chrome over content, and the strip swallows its own taps: without this, the gap
            // between the wordmark and the icons would tap straight through to a card sliding
            // under it.
            .background(colors.chrome)
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(TOP_BAR_HEIGHT)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            if (showWordmark) {
                LogoMark(size = 30.dp)
                Wordmark(fontSize = 20.sp)
            } else {
                Kicker(text = "TiringBiring", color = colors.faint)
            }
            Box(modifier = Modifier.weight(WEIGHT_FILL))
            trailing?.invoke()
            if (onSearch != null) {
                IconAction(
                    icon = Icons.Rounded.Search,
                    contentDescription = "Search",
                    onClick = onSearch,
                )
            }
            if (onSettings != null) {
                IconAction(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    onClick = onSettings,
                )
            }
        }
        HorizontalDivider(thickness = Edges.hairline, color = colors.line)
    }
}

private val RAIL_WIDTH = 240.dp
/**
 * How much room the floating bar takes at the bottom of a phone. Screens that scroll use it to end
 * their content above the bar, so the last card is never cut in half by it.
 */
object ShellInsets {
    val bottomBar = 88.dp
    val bottomBarWithTimer = 152.dp
}
private const val WEIGHT_FILL = 1f
private val TOP_BAR_HEIGHT = 56.dp
