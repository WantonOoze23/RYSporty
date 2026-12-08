package com.tyshko.rysporty.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.event.EventCard
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.theme.AccentGreen
import com.tyshko.rysporty.ui.theme.AccentViolet
import com.tyshko.rysporty.ui.theme.SurfaceCard
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.theme.soft
import com.tyshko.rysporty.ui.util.formatEventDate
import com.tyshko.rysporty.ui.util.formatKm

/**
 * Event card for lists. [onJoin] = null hides the action row (e.g. in a profile).
 */
@Composable
fun EventCardItem(
    event: EventCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onJoin: (() -> Unit)? = null,
    onBookmark: (() -> Unit)? = null
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = modifier.fillMaxWidth()
    ) {
        if (event.coverPhotoUrl != null) {
            AsyncImage(
                model = event.coverPhotoUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7f)
                    .clip(MaterialTheme.shapes.large)
            )
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SportTypePill(event.sportType)
                if (event.status != EventStatus.ACTIVE) StatusPill(event.status)
            }
            Text(
                event.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                event.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                InfoItem(Icons.Filled.CalendarMonth, event.startTime.formatEventDate())
                event.distanceKm?.let { InfoItem(Icons.Filled.Place, stringResource(R.string.event_distance, it.formatKm())) }
                InfoItem(
                    Icons.Filled.Group,
                    event.maxParticipants?.let { stringResource(R.string.event_participants, event.participantsCount, it) }
                        ?: stringResource(R.string.event_participants_unlimited, event.participantsCount)
                )
            }
            if (onJoin != null || onBookmark != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onJoin != null) {
                        JoinAction(event, onJoin, Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (onBookmark != null) {
                        Spacer(Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = onBookmark,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = AccentViolet.soft(),
                                contentColor = AccentViolet
                            )
                        ) {
                            Icon(
                                if (event.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = stringResource(
                                    if (event.isBookmarked) R.string.event_unbookmark else R.string.event_bookmark
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JoinAction(event: EventCard, onJoin: () -> Unit, modifier: Modifier) {
    when {
        event.isJoined -> TonalButton(
            text = stringResource(R.string.event_joined),
            color = AccentGreen,
            onClick = {},
            enabled = false,
            modifier = modifier
        )
        event.canJoin() -> androidx.compose.material3.Button(
            onClick = onJoin,
            shape = MaterialTheme.shapes.medium,
            modifier = modifier
        ) { Text(stringResource(R.string.event_join)) }
        event.status == EventStatus.FULL -> Text(
            stringResource(R.string.event_no_spots),
            color = TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            modifier = modifier
        )
        else -> Spacer(modifier)
    }
}

@Composable
fun InfoItem(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
