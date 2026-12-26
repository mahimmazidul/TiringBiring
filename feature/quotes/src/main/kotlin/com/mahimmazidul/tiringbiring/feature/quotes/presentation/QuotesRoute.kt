package com.mahimmazidul.tiringbiring.feature.quotes.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mahimmazidul.tiringbiring.feature.quotes.share.QuoteSharer

@Composable
fun QuotesRoute(
    modifier: Modifier = Modifier,
    viewModel: QuotesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    QuotesScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onShare = { quote -> QuoteSharer.share(context, quote) },
        modifier = modifier,
    )
}
