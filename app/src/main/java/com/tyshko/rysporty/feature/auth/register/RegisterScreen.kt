package com.tyshko.rysporty.feature.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.auth.AuthTopBar
import com.tyshko.rysporty.ui.components.AppTextField
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.theme.ErrorRed
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.messageRes
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegistered()
    }

    fun error(field: FormField): Int? = state.fieldErrors[field]?.messageRes()

    Scaffold(topBar = { AuthTopBar(onBack) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(stringResource(R.string.register_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.register_subtitle), color = TextSecondary)
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField(
                    value = state.firstName,
                    onValueChange = viewModel::onFirstNameChange,
                    label = stringResource(R.string.field_first_name),
                    error = error(FormField.FIRST_NAME),
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    value = state.lastName,
                    onValueChange = viewModel::onLastNameChange,
                    label = stringResource(R.string.field_last_name),
                    error = error(FormField.LAST_NAME),
                    modifier = Modifier.weight(1f)
                )
            }
            AppTextField(
                value = state.nickname,
                onValueChange = viewModel::onNicknameChange,
                label = stringResource(R.string.field_nickname),
                error = error(FormField.NICKNAME)
            )
            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.field_email),
                keyboardType = KeyboardType.Email,
                error = error(FormField.EMAIL)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField(
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = stringResource(R.string.field_phone),
                    keyboardType = KeyboardType.Phone,
                    error = error(FormField.PHONE),
                    modifier = Modifier.weight(2f)
                )
                AppTextField(
                    value = state.age,
                    onValueChange = viewModel::onAgeChange,
                    label = stringResource(R.string.field_age),
                    keyboardType = KeyboardType.Number,
                    error = state.fieldErrors[FormField.AGE]?.let { R.string.validation_age_range },
                    modifier = Modifier.weight(1f)
                )
            }
            AppTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.field_password),
                isPassword = true,
                error = state.fieldErrors[FormField.PASSWORD]?.let {
                    if (it == ValidationReason.TOO_SHORT) R.string.validation_password_short else it.messageRes()
                }
            )
            AppTextField(
                value = state.passwordConfirm,
                onValueChange = viewModel::onPasswordConfirmChange,
                label = stringResource(R.string.field_password_confirm),
                isPassword = true,
                error = if (state.passwordsMismatch) R.string.passwords_mismatch else null
            )
            state.error?.let { Text(it.text(), color = ErrorRed, style = MaterialTheme.typography.bodyMedium) }

            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = stringResource(R.string.landing_register),
                onClick = viewModel::submit,
                isLoading = state.isLoading
            )
            TextButton(onClick = onLoginClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.have_account))
            }
        }
    }
}
