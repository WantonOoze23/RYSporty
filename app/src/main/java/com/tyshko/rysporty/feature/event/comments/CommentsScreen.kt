package com.tyshko.rysporty.feature.event.comments

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.domain.model.comment.Comment
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.EmptyView
import com.tyshko.rysporty.ui.components.ErrorView
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.UserAvatar
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.TextMuted
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.formatShortDateTime
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsScreen(
    onBack: () -> Unit,
    onUserClick: (Long) -> Unit,
    viewModel: CommentsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    val listState = rememberLazyListState()
    val atEnd by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 2
        }
    }
    LaunchedEffect(atEnd) { if (atEnd) viewModel.loadMore() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.comments_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.navigationBarsPadding().imePadding().padding(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.input,
                        onValueChange = viewModel::onInputChange,
                        placeholder = { Text(stringResource(R.string.comments_hint)) },
                        shape = MaterialTheme.shapes.large,
                        maxLines = 4,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = viewModel::send, enabled = state.input.isNotBlank() && !state.isSending) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.action_send),
                            tint = if (state.input.isNotBlank()) AccentOrange else TextMuted
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val loadError = state.loadError
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            loadError != null -> ErrorView(loadError, viewModel::load, Modifier.padding(padding))
            state.comments.isEmpty() -> EmptyView(
                icon = Icons.AutoMirrored.Filled.Chat,
                title = stringResource(R.string.comments_empty),
                subtitle = null,
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(state.comments, key = { it.id }) { comment ->
                    CommentItem(comment, onUserClick = { onUserClick(comment.author.id) }, onDelete = { viewModel.delete(comment) })
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: Comment, onUserClick: () -> Unit, onDelete: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        UserAvatar(comment.author.avatarUrl, comment.author.fullName, modifier = Modifier.clickable(onClick = onUserClick))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.author.fullName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(comment.createdAt.formatShortDateTime(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Text(comment.content, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        if (comment.canDelete) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = TextMuted)
            }
        }
    }
}
