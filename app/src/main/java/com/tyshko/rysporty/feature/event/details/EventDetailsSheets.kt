package com.tyshko.rysporty.feature.event.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tyshko.domain.model.enums.ReportReason
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.review.ReviewDraft
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.AppTextField
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.components.RatingInput
import com.tyshko.rysporty.ui.util.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportSheet(onSend: (EventReport) -> Unit, onDismiss: () -> Unit) {
    var reason by remember { mutableStateOf(ReportReason.SPAM) }
    var details by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp)
        ) {
            Text(stringResource(R.string.event_report_title), style = MaterialTheme.typography.titleLarge)
            ReportReason.entries.forEach { option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected = reason == option, onClick = { reason = option })
                ) {
                    RadioButton(selected = reason == option, onClick = { reason = option })
                    Text(stringResource(option.labelRes))
                }
            }
            AppTextField(
                value = details,
                onValueChange = { details = it },
                label = stringResource(R.string.event_report_details),
                singleLine = false,
                minLines = 2
            )
            PrimaryButton(
                text = stringResource(R.string.action_send),
                onClick = { onSend(EventReport(reason, details)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewSheet(onSend: (ReviewDraft) -> Unit, onDismiss: () -> Unit) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp)
        ) {
            Text(stringResource(R.string.event_review_title), style = MaterialTheme.typography.titleLarge)
            RatingInput(rating = rating, onRatingChange = { rating = it })
            AppTextField(
                value = comment,
                onValueChange = { comment = it },
                label = stringResource(R.string.event_review_comment),
                singleLine = false,
                minLines = 3
            )
            PrimaryButton(
                text = stringResource(R.string.action_send),
                onClick = { onSend(ReviewDraft(rating, comment)) }
            )
        }
    }
}
