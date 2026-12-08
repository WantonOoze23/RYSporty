package com.tyshko.rysporty.feature.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventSort
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.AppTextField
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.components.SecondaryButton
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.labelRes
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    initial: EventFilter,
    onApply: (EventFilter) -> Unit,
    onDismiss: () -> Unit
) {
    var filter by remember { mutableStateOf(initial) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text(stringResource(R.string.feed_filters), style = MaterialTheme.typography.titleLarge)

            AppTextField(
                value = filter.search.orEmpty(),
                onValueChange = { filter = filter.copy(search = it) },
                label = stringResource(R.string.filter_search)
            )

            Section(stringResource(R.string.filter_radius, filter.radiusKm.roundToInt()))
            Slider(
                value = filter.radiusKm.toFloat(),
                onValueChange = { filter = filter.copy(radiusKm = it.roundToInt().toDouble()) },
                valueRange = 1f..50f
            )

            Section(stringResource(R.string.filter_sport_type))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportType.entries.forEach { type ->
                    val selected = type in filter.sportTypes
                    FilterChip(
                        selected = selected,
                        onClick = {
                            filter = filter.copy(
                                sportTypes = if (selected) filter.sportTypes - type else filter.sportTypes + type
                            )
                        },
                        label = { Text(stringResource(type.labelRes)) }
                    )
                }
            }

            Section(stringResource(R.string.filter_difficulty))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DifficultyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = filter.difficulty == level,
                        onClick = { filter = filter.copy(difficulty = if (filter.difficulty == level) null else level) },
                        label = { Text(stringResource(level.labelRes)) }
                    )
                }
            }

            Section(stringResource(R.string.filter_environment))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filter.environment == null,
                    onClick = { filter = filter.copy(environment = null) },
                    label = { Text(stringResource(R.string.any)) }
                )
                EventEnvironment.entries.forEach { env ->
                    FilterChip(
                        selected = filter.environment == env,
                        onClick = { filter = filter.copy(environment = env) },
                        label = { Text(stringResource(env.labelRes)) }
                    )
                }
            }

            Section(stringResource(R.string.filter_sort))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filter.sort == EventSort.TIME,
                    onClick = { filter = filter.copy(sort = EventSort.TIME) },
                    label = { Text(stringResource(R.string.sort_time)) }
                )
                FilterChip(
                    selected = filter.sort == EventSort.DISTANCE,
                    onClick = { filter = filter.copy(sort = EventSort.DISTANCE) },
                    label = { Text(stringResource(R.string.sort_distance)) }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.action_reset),
                    onClick = { filter = EventFilter() },
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.action_apply),
                    onClick = { onApply(filter) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = TextSecondary)
}
