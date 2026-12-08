package com.tyshko.rysporty.feature.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
fun LoginScreen(
    onBack: () -> Unit,
    onLoggedIn: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoggedIn()
    }

    Scaffold(topBar = { AuthTopBar(onBack) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.login_subtitle), color = TextSecondary)
            Spacer(Modifier.height(12.dp))

            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.field_email),
                keyboardType = KeyboardType.Email,
                error = state.fieldErrors[FormField.EMAIL]?.messageRes()
            )
            AppTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.field_password),
                isPassword = true,
                error = state.fieldErrors[FormField.PASSWORD]?.messageRes()
            )
            state.error?.let { Text(it.text(), color = ErrorRed, style = MaterialTheme.typography.bodyMedium) }

            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = stringResource(R.string.landing_login),
                onClick = viewModel::submit,
                isLoading = state.isLoading
            )
            TextButton(onClick = onRegisterClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.no_account))
            }
        }
    }
}
