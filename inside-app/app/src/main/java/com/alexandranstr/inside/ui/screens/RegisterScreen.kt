package com.alexandranstr.inside.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alexandranstr.inside.R
import com.alexandranstr.inside.ui.components.AuthForm
import com.alexandranstr.inside.ui.components.CredentialsFields
import com.alexandranstr.inside.ui.components.SkinTypePicker
import com.alexandranstr.inside.ui.viewmodels.AuthViewModel

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onLoginClick: (email: String) -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val skinTypeFocus = remember { FocusRequester() }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onRegistered()
    }
    LaunchedEffect(state.validationAttempt) {
        val credentialsValid = state.emailError == null && state.passwordError == null && state.confirmPasswordError == null
        if (state.validationAttempt > 0 && credentialsValid && state.skinTypeError != null) skinTypeFocus.requestFocus()
    }

    AuthForm(
        title = stringResource(R.string.register_title),
        submitText = stringResource(R.string.create_account),
        onSubmit = viewModel::onRegister,
        isLoading = state.isLoading,
        message = state.formMessage,
        onRetry = viewModel::onRetry,
        switchText = stringResource(R.string.have_account_log_in),
        onSwitch = { onLoginClick(state.email.trim()) },
    ) {
        CredentialsFields(
            state = state,
            onEmailChange = viewModel::onEmailChange,
            onEmailBlur = viewModel::onEmailBlur,
            onPasswordChange = viewModel::onPasswordChange,
            onDone = viewModel::onRegister,
            onPasswordBlur = viewModel::onNewPasswordBlur,
            passwordHint = R.string.password_rules,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onConfirmPasswordBlur = viewModel::onConfirmPasswordBlur,
            emailExtra = {
                if (state.emailInUse) {
                    TextButton(
                        onClick = { onLoginClick(state.email.trim()) },
                        modifier = Modifier.padding(bottom = 4.dp),
                    ) {
                        Text(
                            stringResource(R.string.log_in_instead),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
        SkinTypePicker(
            selected = state.skinType,
            onSelect = viewModel::onSkinTypeChange,
            enabled = !state.isLoading,
            error = state.skinTypeError,
            hint = R.string.skin_type_hint,
            fieldModifier = Modifier.focusRequester(skinTypeFocus),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
