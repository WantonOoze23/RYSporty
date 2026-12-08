package com.tyshko.rysporty.feature.event.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationRules
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.AppTextField
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.ErrorRed
import com.tyshko.rysporty.ui.theme.Outline
import com.tyshko.rysporty.ui.theme.SurfaceCard
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.theme.color
import com.tyshko.rysporty.ui.theme.icon
import com.tyshko.rysporty.ui.theme.soft
import com.tyshko.rysporty.ui.util.formatDate
import com.tyshko.rysporty.ui.util.formatTime
import com.tyshko.rysporty.ui.util.labelRes
import com.tyshko.rysporty.ui.util.messageRes
import com.tyshko.rysporty.ui.util.rememberMultiplePhotoPicker
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditorScreen(
    onBack: () -> Unit,
    onSaved: (eventId: Long, photoUploadFailed: Boolean) -> Unit,
    viewModel: EventEditorViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showLocationPicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.savedEventId) {
        state.savedEventId?.let { onSaved(it, state.photoUploadFailed) }
    }
    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    val pickPhotos = rememberMultiplePhotoPicker(ValidationRules.MAX_PHOTOS_PER_EVENT, viewModel::onPhotosPicked)
    fun error(field: FormField): Int? = state.fieldErrors[field]?.messageRes()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isEditMode) R.string.editor_edit_title else R.string.editor_new_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Label(stringResource(R.string.editor_photos))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
                items(state.existingPhotos, key = { "e${it.id}" }) { photo ->
                    PhotoThumb(model = photo.imageUrl, onRemove = { viewModel.removeExistingPhoto(photo) })
                }
                items(state.newPhotos, key = { "n${it.uri}" }) { photo ->
                    PhotoThumb(model = photo.uri, onRemove = { viewModel.removeNewPhoto(photo) })
                }
                if (state.photosCount < ValidationRules.MAX_PHOTOS_PER_EVENT) {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(AccentOrange.soft())
                                .clickable(onClick = pickPhotos)
                        ) {
                            Icon(Icons.Filled.AddAPhoto, contentDescription = stringResource(R.string.editor_add_photo), tint = AccentOrange)
                        }
                    }
                }
            }
            error(FormField.PHOTOS)?.let { ErrorText(stringResource(it)) }

            AppTextField(state.title, viewModel::onTitleChange, stringResource(R.string.field_title), error = error(FormField.TITLE))
            AppTextField(
                state.description,
                viewModel::onDescriptionChange,
                stringResource(R.string.field_description),
                error = error(FormField.DESCRIPTION),
                singleLine = false,
                minLines = 4
            )

            Label(stringResource(R.string.filter_sport_type))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportType.entries.forEach { type ->
                    FilterChip(
                        selected = state.sportType == type,
                        onClick = { viewModel.onSportTypeChange(type) },
                        label = { Text(stringResource(type.labelRes)) },
                        leadingIcon = { Icon(type.icon, contentDescription = null, tint = type.color, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            Label(stringResource(R.string.filter_environment))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventEnvironment.entries.forEach { env ->
                    FilterChip(
                        selected = state.environment == env,
                        onClick = { viewModel.onEnvironmentChange(env) },
                        label = { Text(stringResource(env.labelRes)) }
                    )
                }
            }

            Label(stringResource(R.string.filter_difficulty))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DifficultyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = state.difficulty == level,
                        onClick = { viewModel.onDifficultyChange(level) },
                        label = { Text(stringResource(level.labelRes)) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PickerButton(
                    icon = Icons.Filled.CalendarMonth,
                    text = state.date?.formatDate() ?: stringResource(R.string.field_date),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                PickerButton(
                    icon = Icons.Filled.Schedule,
                    text = state.time?.formatTime() ?: stringResource(R.string.field_time),
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
            error(FormField.START_TIME)?.let { ErrorText(stringResource(it)) }

            AppTextField(
                state.durationMinutes,
                viewModel::onDurationChange,
                stringResource(R.string.field_duration),
                keyboardType = KeyboardType.Number,
                error = error(FormField.DURATION)
            )

            Label(stringResource(R.string.editor_location))
            OutlinedButton(
                onClick = { showLocationPicker = true },
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, if (error(FormField.LOCATION) != null) ErrorRed else Outline),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = AccentOrange)
                Text(
                    text = state.location?.let { "%.5f, %.5f".format(it.latitude, it.longitude) }
                        ?: stringResource(R.string.editor_pick_location),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            error(FormField.LOCATION)?.let { ErrorText(stringResource(it)) }

            AppTextField(state.address, viewModel::onAddressChange, stringResource(R.string.field_address), error = error(FormField.ADDRESS))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField(
                    state.minAge, viewModel::onMinAgeChange, stringResource(R.string.field_min_age),
                    keyboardType = KeyboardType.Number, error = error(FormField.MIN_AGE), modifier = Modifier.weight(1f)
                )
                AppTextField(
                    state.maxAge, viewModel::onMaxAgeChange, stringResource(R.string.field_max_age),
                    keyboardType = KeyboardType.Number, error = error(FormField.MAX_AGE), modifier = Modifier.weight(1f)
                )
            }
            AppTextField(
                state.maxParticipants,
                viewModel::onMaxParticipantsChange,
                stringResource(R.string.field_max_participants),
                keyboardType = KeyboardType.Number,
                error = error(FormField.MAX_PARTICIPANTS)
            )

            PrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = viewModel::save,
                isLoading = state.isSaving,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    if (showDatePicker) {
        val todayUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        viewModel.onDateChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val initial = state.time ?: LocalTime.of(9, 0)
        val timeState = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onTimeChange(LocalTime.of(timeState.hour, timeState.minute))
                    showTimePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            },
            text = { TimePicker(state = timeState) }
        )
    }

    if (showLocationPicker) {
        LocationPickerDialog(
            initial = state.location ?: state.suggestedLocation,
            onPicked = {
                showLocationPicker = false
                viewModel.onLocationPicked(it)
            },
            onDismiss = { showLocationPicker = false }
        )
    }
}

@Composable
private fun PhotoThumb(model: Any, onRemove: () -> Unit) {
    Box(Modifier.size(96.dp).clip(MaterialTheme.shapes.medium)) {
        AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        IconButton(
            onClick = onRemove,
            modifier = Modifier.align(Alignment.TopEnd).size(28.dp).padding(4.dp).background(SurfaceCard, MaterialTheme.shapes.small)
        ) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_delete), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun PickerButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit, modifier: Modifier) {
    OutlinedButton(onClick = onClick, shape = MaterialTheme.shapes.medium, modifier = modifier.height(56.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(text, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = TextSecondary)
}

@Composable
private fun ErrorText(text: String) {
    Text(text, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
}
