package com.tyshko.rysporty.feature.profile.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.AppTextField
import com.tyshko.rysporty.ui.components.DatePickerField
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.components.UserAvatar
import com.tyshko.rysporty.ui.theme.ErrorRed
import com.tyshko.rysporty.ui.util.messageRes
import com.tyshko.rysporty.ui.util.rememberSinglePhotoPicker
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    viewModel: EditProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val pickAvatar = rememberSinglePhotoPicker(viewModel::onAvatarPicked)

    LaunchedEffect(state.isSaved) { if (state.isSaved) onBack() }
    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    fun error(field: FormField): Int? = state.fieldErrors[field]?.messageRes()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_profile_title)) },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                UserAvatar(state.avatarUrl, state.fullName, size = 112.dp)
                if (state.isAvatarUploading) CircularProgressIndicator(Modifier.size(112.dp))
            }
            Row {
                TextButton(onClick = pickAvatar, enabled = !state.isAvatarUploading) {
                    Text(stringResource(R.string.edit_profile_change_photo))
                }
                if (state.avatarUrl != null) {
                    TextButton(onClick = viewModel::onDeleteAvatar, enabled = !state.isAvatarUploading) {
                        Text(stringResource(R.string.edit_profile_remove_photo), color = ErrorRed)
                    }
                }
            }

            AppTextField(state.firstName, viewModel::onFirstNameChange, stringResource(R.string.field_first_name), error = error(FormField.FIRST_NAME))
            AppTextField(state.lastName, viewModel::onLastNameChange, stringResource(R.string.field_last_name), error = error(FormField.LAST_NAME))
            AppTextField(state.nickname, viewModel::onNicknameChange, stringResource(R.string.field_nickname), error = error(FormField.NICKNAME))
            AppTextField(
                state.phone, viewModel::onPhoneChange, stringResource(R.string.field_phone),
                keyboardType = KeyboardType.Phone, error = error(FormField.PHONE)
            )
            DatePickerField(
                value = state.birthDate,
                onValueChange = viewModel::onBirthDateChange,
                label = stringResource(R.string.field_birth_date),
                error = state.fieldErrors[FormField.BIRTH_DATE]?.let {
                    if (it == ValidationReason.REQUIRED) it.messageRes() else R.string.validation_age_range
                }
            )

            PrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = viewModel::save,
                isLoading = state.isSaving,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
