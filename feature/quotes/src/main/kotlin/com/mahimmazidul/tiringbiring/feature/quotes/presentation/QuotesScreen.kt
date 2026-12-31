package com.mahimmazidul.tiringbiring.feature.quotes.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.Shadows
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.quotes.R

@Composable
fun QuotesScreen(
    uiState: QuotesUiState,
    onIntent: (QuotesIntent) -> Unit,
    onShare: (Quote) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        contentPadding = PaddingValues(
            top = spacing.md + LocalChromeTopInset.current,
            bottom = spacing.xxl + spacing.xl,
        ),
    ) {
        item {
            PageIntro(
                kicker = stringResource(R.string.quotes_kicker),
                title = stringResource(R.string.quotes_heading),
                accent = stringResource(R.string.quotes_heading_accent),
            )
        }

        item {
            DailyCard(quote = uiState.daily, onIntent = onIntent, onShare = onShare)
        }

        if (uiState.showSpotlight) {
            item {
                SpotlightCard(quote = uiState.spotlight, onIntent = onIntent)
            }
        }

        item {
            LibraryControls(uiState = uiState, onIntent = onIntent)
        }

        if (uiState.isEmptyLibrary) {
            item {
                Text(
                    text = stringResource(R.string.quotes_empty_title),
                    style = TiringTheme.type.meta,
                    color = colors.faint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
                        .padding(20.dp),
                )
            }
        } else {
            items(items = uiState.library, key = Quote::id) { quote ->
                QuoteRow(quote = quote, onIntent = onIntent, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun LibraryControls(uiState: QuotesUiState, onIntent: (QuotesIntent) -> Unit) {
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchField(
            value = uiState.query,
            placeholder = stringResource(R.string.quotes_search),
            onValueChange = { onIntent(QuotesIntent.QueryChanged(it)) },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoicePill(
                text = stringResource(R.string.quotes_favourites),
                active = uiState.favouritesOnly,
                fill = colors.lake,
                onClick = { onIntent(QuotesIntent.ToggleFavouritesOnly) },
            )
            PillButton(
                onClick = { onIntent(QuotesIntent.SurpriseMe) },
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.quotes_surprise))
            }
        }
    }
}

@Composable
private fun SearchField(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, TiringTheme.shapes.medium)
            .border(Edges.hairline, colors.line, TiringTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.faint,
        )
        Box(modifier = Modifier.weight(WEIGHT_FILL)) {
            if (value.isEmpty()) {
                Text(text = placeholder, style = type.body, color = colors.faint)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = type.body.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
    }
}

/** Lake stock, a hard ink edge, the line set in the serif. The loudest thing on the screen. */
@Composable
private fun DailyCard(quote: Quote?, onIntent: (QuotesIntent) -> Unit, onShare: (Quote) -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        fill = colors.lake,
        border = colors.ink,
        borderWidth = Edges.strong,
        lift = Shadows.hero,
    ) {
        Kicker(
            text = stringResource(R.string.quotes_today),
            color = colors.onLake.copy(alpha = KICKER_ALPHA),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "“${quote?.text.orEmpty()}”",
            style = type.serif.copy(fontSize = type.serif.fontSize * HERO_SCALE),
            color = colors.onLake,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "— ${quote?.author.orEmpty()}".uppercase(),
            style = type.kicker,
            color = colors.onLake,
        )

        Spacer(modifier = Modifier.height(16.dp))

        quote?.let { current ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(
                    onClick = { onIntent(QuotesIntent.ToggleFavourite(current.id, !current.isFavourite)) },
                    style = PillStyle.Primary,
                    size = PillSize.Small,
                ) {
                    Text(
                        text = stringResource(
                            if (current.isFavourite) R.string.quotes_unfavourite else R.string.quotes_favourite,
                        ),
                    )
                }
                PillButton(onClick = { onShare(current) }, style = PillStyle.Ghost, size = PillSize.Small) {
                    Text(text = stringResource(R.string.quotes_share), color = colors.onLake)
                }
            }
        }
    }
}

@Composable
private fun SpotlightCard(quote: Quote?, onIntent: (QuotesIntent) -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.quotes_surprise))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "“${quote?.text.orEmpty()}”", style = type.serifSmall, color = colors.ink)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "— ${quote?.author.orEmpty()}".uppercase(),
            style = type.kicker,
            color = colors.soft,
        )
        Spacer(modifier = Modifier.height(12.dp))
        quote?.let {
            PillButton(
                onClick = { onIntent(QuotesIntent.ToggleFavourite(it.id, !it.isFavourite)) },
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(
                    text = stringResource(
                        if (it.isFavourite) R.string.quotes_unfavourite else R.string.quotes_favourite,
                    ),
                )
            }
        }
    }
}

@Composable
private fun QuoteRow(
    quote: Quote,
    onIntent: (QuotesIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card, TiringTheme.shapes.large)
            .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PillChip(
                text = quote.category,
                fill = colors.lake.copy(alpha = CATEGORY_ALPHA),
                textColor = colors.ink,
            )
            FavouriteToggle(
                isFavourite = quote.isFavourite,
                onClick = { onIntent(QuotesIntent.ToggleFavourite(quote.id, !quote.isFavourite)) },
            )
        }

        Text(text = "“${quote.text}”", style = type.serifSmall, color = colors.ink)

        Text(
            text = "— ${quote.author}".uppercase(),
            style = type.kicker,
            color = colors.faint,
        )
    }
}

@Composable
private fun FavouriteToggle(isFavourite: Boolean, onClick: () -> Unit) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .background(
                if (isFavourite) colors.lake.copy(alpha = CATEGORY_ALPHA) else colors.ink.copy(alpha = CHIP_ALPHA),
                CircleShape,
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        PillButton(onClick = onClick, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(
                text = stringResource(
                    if (isFavourite) R.string.quotes_unfavourite else R.string.quotes_favourite,
                ),
                style = TiringTheme.type.kicker,
            )
        }
    }
}

private const val WEIGHT_FILL = 1f
private const val KICKER_ALPHA = 0.85f
private const val CATEGORY_ALPHA = 0.28f
private const val CHIP_ALPHA = 0.06f
private const val HERO_SCALE = 1.45f

@Preview(name = "Quotes", showBackground = true)
@Composable
private fun QuotesScreenPreview() {
    TiringBiringTheme(themeMode = ThemeMode.LIGHT) {
        QuotesScreen(
            uiState = QuotesUiState(
                isLoading = false,
                daily = Quote(
                    id = 7,
                    text = "The days are long, but the years are short.",
                    author = "Gretchen Rubin",
                    category = "Time",
                    isDailyRotation = true,
                    isFavourite = true,
                ),
                library = listOf(
                    Quote(
                        id = 8,
                        text = "Amateurs sit and wait for inspiration.",
                        author = "Chuck Close",
                        category = "Work",
                    ),
                ),
            ),
            onIntent = {},
            onShare = {},
        )
    }
}
