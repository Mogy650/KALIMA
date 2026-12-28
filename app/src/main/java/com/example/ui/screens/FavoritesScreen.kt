package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuoteEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.QuoteCard

@Composable
fun FavoritesScreen(
    favorites: List<QuoteEntity>,
    onExploreClick: () -> Unit,
    onToggleFavorite: (QuoteEntity) -> Unit,
    onCopy: (QuoteEntity) -> Unit,
    onShare: (QuoteEntity) -> Unit,
    onDesign: (QuoteEntity) -> Unit,
    onQuoteClick: (QuoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("favorites_screen")
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp)) {
            Text(
                text = stringResource(R.string.favorites_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.favorites_subtitle, favorites.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (favorites.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.FavoriteBorder,
                title = stringResource(R.string.favorites_empty_title),
                body = stringResource(R.string.favorites_empty_body),
                actionLabel = stringResource(R.string.favorites_explore_cta),
                onAction = onExploreClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(favorites, key = { it.id }) { quote ->
                    QuoteCard(
                        quote = quote,
                        onToggleFavorite = { onToggleFavorite(quote) },
                        onCopy = { onCopy(quote) },
                        onShare = { onShare(quote) },
                        onDesign = { onDesign(quote) },
                        onCardClick = { onQuoteClick(quote) }
                    )
                }
            }
        }
    }
}
