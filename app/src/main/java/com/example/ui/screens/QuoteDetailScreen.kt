package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.QuoteEntity
import com.example.data.model.QuoteCategory
import com.example.ui.components.CategoryChipBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.QuoteCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneAccent
import com.example.ui.theme.InkWhite
import com.example.ui.theme.OrchidGlow
import com.example.ui.theme.ReemKufiFontFamily
import com.example.ui.theme.RoseFavorite

@Composable
fun QuoteDetailScreen(
    quote: QuoteEntity?,
    relatedQuotes: List<QuoteEntity>,
    onBack: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onSelectQuote: (QuoteEntity) -> Unit,
    onPreviousQuote: (() -> Unit)?,
    onNextQuote: (() -> Unit)?,
    onToggleFavorite: (QuoteEntity) -> Unit,
    onCopy: (QuoteEntity) -> Unit,
    onShare: (QuoteEntity) -> Unit,
    onDesign: (QuoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (quote == null) {
        Column(modifier = modifier.fillMaxSize()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(8.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.quotes_back)
                )
            }
            EmptyStateView(
                icon = Icons.Rounded.AutoAwesome,
                title = stringResource(R.string.detail_title),
                body = stringResource(R.string.detail_not_found)
            )
        }
        return
    }

    val category = QuoteCategory.fromId(quote.categoryId)
    val wordCount = quote.text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    val heartScale by animateFloatAsState(
        targetValue = if (quote.isFavorite) 1.18f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "detail_heart_scale"
    )
    val heartColor by animateColorAsState(
        targetValue = if (quote.isFavorite) RoseFavorite else MaterialTheme.colorScheme.onBackground,
        label = "detail_heart_color"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("quote_detail_screen"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top App Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.quotes_back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.detail_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(
                    onClick = { onToggleFavorite(quote) },
                    modifier = Modifier.testTag("detail_favorite_button")
                ) {
                    Icon(
                        imageVector = if (quote.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (quote.isFavorite) R.string.action_unfavorite else R.string.action_favorite
                        ),
                        tint = heartColor,
                        modifier = Modifier
                            .size(24.dp)
                            .scale(heartScale)
                    )
                }
            }
        }

        // Dramatic Quote Showcase Card
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_hero_cosmos)
            } else {
                null
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("detail_showcase_card"),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF140C24),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            category.accentColor.copy(alpha = 0.6f),
                            OrchidGlow.copy(alpha = 0.45f),
                            ChampagneAccent.copy(alpha = 0.25f)
                        )
                    )
                ),
                shadowElevation = 10.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_hero_cosmos,
                        contentDescription = null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        category.gradientStart.copy(alpha = 0.72f),
                                        Color(0xC80A0810),
                                        category.gradientEnd.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(14.dp)
                            .border(
                                width = 1.dp,
                                color = Color(0xFFE9D5FF).copy(alpha = 0.18f),
                                shape = RoundedCornerShape(20.dp)
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 26.dp, vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onCategoryClick(category.id) }
                                .testTag("detail_category_chip")
                        ) {
                            CategoryChipBadge(
                                category = category,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "“",
                            fontFamily = AmiriFontFamily,
                            fontSize = 48.sp,
                            color = ChampagneAccent.copy(alpha = 0.65f)
                        )

                        AnimatedContent(
                            targetState = quote,
                            transitionSpec = {
                                fadeIn(tween(260)) togetherWith fadeOut(tween(180))
                            },
                            label = "detail_quote_anim"
                        ) { current ->
                            Text(
                                text = current.text,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 27.sp,
                                    lineHeight = 48.sp
                                ),
                                color = InkWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(1.dp)
                                .background(ChampagneAccent.copy(alpha = 0.4f))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "كلمة • KALIMA",
                                fontFamily = ReemKufiFontFamily,
                                fontSize = 12.sp,
                                color = InkWhite.copy(alpha = 0.72f)
                            )
                            Text(
                                text = "•",
                                color = OrchidGlow.copy(alpha = 0.7f)
                            )
                            Text(
                                text = stringResource(R.string.detail_word_count, wordCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkWhite.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }

        // Previous / Next Pager Row
        if (onPreviousQuote != null || onNextQuote != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onPreviousQuote?.invoke() },
                        enabled = onPreviousQuote != null,
                        modifier = Modifier.testTag("detail_previous_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.detail_previous))
                    }

                    TextButton(
                        onClick = { onNextQuote?.invoke() },
                        enabled = onNextQuote != null,
                        modifier = Modifier.testTag("detail_next_button")
                    ) {
                        Text(stringResource(R.string.detail_next))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Primary Actions: Copy, Share & Design Image
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onCopy(quote) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_copy))
                    }

                    OutlinedButton(
                        onClick = { onShare(quote) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_share))
                    }
                }

                Button(
                    onClick = { onDesign(quote) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("detail_design_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail_design_image),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // More from this category
        if (relatedQuotes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.detail_more_in_category),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = { onCategoryClick(category.id) },
                        modifier = Modifier.testTag("detail_open_category_button")
                    ) {
                        Text(
                            text = stringResource(R.string.detail_open_category),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            items(relatedQuotes, key = { it.id }) { related ->
                QuoteCard(
                    quote = related,
                    onToggleFavorite = { onToggleFavorite(related) },
                    onCopy = { onCopy(related) },
                    onShare = { onShare(related) },
                    onDesign = { onDesign(related) },
                    onCardClick = { onSelectQuote(related) },
                    showCategoryBadge = false,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}
