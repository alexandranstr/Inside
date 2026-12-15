package com.alexandranstr.inside.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alexandranstr.inside.R
import com.alexandranstr.inside.ui.components.AuthForm
import com.alexandranstr.inside.ui.components.CredentialsFields
import com.alexandranstr.inside.ui.viewmodels.AuthViewModel

@Composable
fun LoginScreen(
    initialEmail: String,
    onLoggedIn: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (initialEmail.isNotBlank() && state.email.isEmpty()) viewModel.onEmailChange(initialEmail)
    }
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onLoggedIn()
    }

    AuthForm(
        title = stringResource(R.string.login_title),
        submitText = stringResource(R.string.log_in),
        onSubmit = viewModel::onLogin,
        isLoading = state.isLoading,
        message = state.formMessage,
        onRetry = viewModel::onRetry,
        switchText = stringResource(R.string.no_account_create),
        onSwitch = onRegisterClick,
    ) {
        CredentialsFields(
            state = state,
            onEmailChange = viewModel::onEmailChange,
            onEmailBlur = viewModel::onEmailBlur,
            onPasswordChange = viewModel::onPasswordChange,
            onDone = viewModel::onLogin,
        )
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = viewModel::onForgotPassword, enabled = !state.isLoading) {
                Text(stringResource(R.string.forgot_password), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
