package com.tyshko.rysporty.feature.profile.reviews

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.EmptyView
import com.tyshko.rysporty.ui.components.ErrorView
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.RatingStars
import com.tyshko.rysporty.ui.components.UserAvatar
import com.tyshko.rysporty.ui.theme.AccentYellow
import com.tyshko.rysporty.ui.theme.SurfaceCard
import com.tyshko.rysporty.ui.theme.TextMuted
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.formatShortDateTime
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    onBack: () -> Unit,
    onUserClick: (Long) -> Unit,
    onEventClick: (Long) -> Unit,
    viewModel: ReviewsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reviews_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        val reviews = state.reviews
        val error = state.error
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            error != null -> ErrorView(error, viewModel::load, Modifier.padding(padding))
            reviews == null || reviews.items.isEmpty() -> EmptyView(
                icon = Icons.Filled.StarBorder,
                title = stringResource(R.string.reviews_empty),
                subtitle = null,
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                item {
                    Text(
                        stringResource(R.string.reviews_average, String.format(Locale.US, "%.1f", reviews.averageRating ?: 0.0)),
                        style = MaterialTheme.typography.titleMedium,
                        color = AccentYellow
                    )
                }
                items(reviews.items, key = { it.id }) { review ->
                    Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                review.reviewer?.let { reviewer ->
                                    UserAvatar(
                                        reviewer.avatarUrl,
                                        reviewer.fullName,
                                        modifier = Modifier.clickable { onUserClick(reviewer.id) }
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(review.reviewer?.fullName.orEmpty(), style = MaterialTheme.typography.titleSmall)
                                    RatingStars(review.rating.toDouble())
                                }
                                Text(review.createdAt.formatShortDateTime(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            review.comment?.let { Text(it, color = TextSecondary) }
                            review.eventTitle?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted,
                                    modifier = Modifier.clickable { onEventClick(review.eventId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
