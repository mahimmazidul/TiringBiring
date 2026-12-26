package com.mahimmazidul.tiringbiring.feature.quotes.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.GlassCard
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        PageIntro(
            eyebrow = stringResource(R.string.quotes_eyebrow),
            title = stringResource(R.string.quotes_title),
            description = stringResource(R.string.quotes_description),
        )

        Spacer(modifier = Modifier.height(spacing.md))

        DailyCard(quote = uiState.daily, onIntent = onIntent, onShare = onShare)

        Spacer(modifier = Modifier.height(spacing.md))

        if (uiState.showSpotlight) {
            SpotlightCard(quote = uiState.spotlight, onIntent = onIntent)
            Spacer(modifier = Modifier.height(spacing.md))
        }

        LibraryControls(uiState = uiState, onIntent = onIntent)

        if (uiState.isEmptyLibrary) {
            AnimatedEmptyState(
                title = stringResource(R.string.quotes_empty_title),
                body = stringResource(R.string.quotes_empty_body),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                contentPadding = PaddingValues(bottom = spacing.xxl),
            ) {
                items(items = uiState.library, key = Quote::id) { quote ->
                    QuoteRow(
                        quote = quote,
                        onIntent = onIntent,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryControls(uiState: QuotesUiState, onIntent: (QuotesIntent) -> Unit) {
    val spacing = TiringTheme.spacing

    OutlinedTextField(
        value = uiState.query,
        onValueChange = { onIntent(QuotesIntent.QueryChanged(it)) },
        label = { Text(text = stringResource(R.string.quotes_search)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    Row(
        modifier = Modifier.padding(vertical = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        FilterChip(
            selected = uiState.favouritesOnly,
            onClick = { onIntent(QuotesIntent.ToggleFavouritesOnly) },
            label = { Text(text = stringResource(R.string.quotes_favourites)) },
        )

        TiringTextButton(onClick = { onIntent(QuotesIntent.SurpriseMe) }) {
            Text(text = stringResource(R.string.quotes_surprise))
        }
    }
}

@Composable
private fun DailyCard(quote: Quote?, onIntent: (QuotesIntent) -> Unit, onShare: (Quote) -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    GlassCard {
        Text(
            text = stringResource(R.string.quotes_today),
            style = TiringTheme.typography.labelMedium,
            color = colors.mist,
        )

        Text(
            text = quote?.text.orEmpty(),
            style = TiringTheme.typography.displayMedium,
            color = colors.ink,
        )

        Text(
            text = quote?.author.orEmpty(),
            style = TiringTheme.typography.bodyMedium,
            color = colors.sage,
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        quote?.let { current ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                FavouriteToggle(
                    isFavourite = current.isFavourite,
                    onClick = { onIntent(QuotesIntent.ToggleFavourite(current.id, !current.isFavourite)) },
                )

                TiringTextButton(onClick = { onShare(current) }) {
                    Text(text = stringResource(R.string.quotes_share))
                }
            }
        }
    }
}

@Composable
private fun SpotlightCard(quote: Quote?, onIntent: (QuotesIntent) -> Unit) {
    val colors = TiringTheme.colors

    GlassCard {
        Text(
            text = stringResource(R.string.quotes_surprise),
            style = TiringTheme.typography.labelMedium,
            color = colors.mist,
        )
        Text(
            text = quote?.text.orEmpty(),
            style = TiringTheme.typography.titleMedium,
            color = colors.ink,
        )
        Text(
            text = quote?.author.orEmpty(),
            style = TiringTheme.typography.labelSmall,
            color = colors.lavender,
        )

        quote?.let {
            FavouriteToggle(
                isFavourite = it.isFavourite,
                onClick = { onIntent(QuotesIntent.ToggleFavourite(it.id, !it.isFavourite)) },
            )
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = TiringTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = quote.category,
                style = TiringTheme.typography.labelSmall,
                color = colors.lavender,
            )

            FavouriteToggle(
                isFavourite = quote.isFavourite,
                onClick = { onIntent(QuotesIntent.ToggleFavourite(quote.id, !quote.isFavourite)) },
            )
        }

        Text(
            text = quote.text,
            style = TiringTheme.typography.bodyMedium,
            color = colors.ink,
        )

        Text(
            text = quote.author,
            style = TiringTheme.typography.labelSmall,
            color = colors.mist,
        )
    }
}

@Composable
private fun FavouriteToggle(isFavourite: Boolean, onClick: () -> Unit) {
    TiringTextButton(onClick = onClick) {
        Text(
            text = stringResource(
                if (isFavourite) R.string.quotes_unfavourite else R.string.quotes_favourite,
            ),
        )
    }
}
