package com.alexandranstr.inside.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.AuthUiState
import com.alexandranstr.inside.ui.theme.FieldShape
import com.alexandranstr.inside.ui.theme.insideFieldColors

@Composable
fun CredentialsFields(
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onDone: () -> Unit,
    onPasswordBlur: () -> Unit = {},
    @StringRes passwordHint: Int? = null,
    onConfirmPasswordChange: ((String) -> Unit)? = null,
    onConfirmPasswordBlur: () -> Unit = {},
    emailExtra: @Composable () -> Unit = {},
) {
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val confirmFocus = remember { FocusRequester() }
    val hasConfirm = onConfirmPasswordChange != null

    LaunchedEffect(state.validationAttempt) {
        when {
            state.validationAttempt == 0 -> Unit
            state.emailError != null -> emailFocus.requestFocus()
            state.passwordError != null -> passwordFocus.requestFocus()
            hasConfirm && state.confirmPasswordError != null -> confirmFocus.requestFocus()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            modifier = Modifier.fillMaxWidth().blurAware(emailFocus, onEmailBlur),
            label = { Text(stringResource(R.string.email)) },
            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.emailError != null,
            supportingText = { Text(state.emailError?.let { stringResource(it) } ?: "") },
            shape = FieldShape,
            colors = insideFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        emailExtra()
        PasswordInput(
            onValueChange = onPasswordChange,
            label = R.string.password,
            error = state.passwordError,
            hint = passwordHint,
            enabled = !state.isLoading,
            imeAction = if (hasConfirm) ImeAction.Next else ImeAction.Done,
            focusRequester = passwordFocus,
            onBlur = onPasswordBlur,
            onImeAction = if (hasConfirm) ({}) else onDone,
        )
        if (onConfirmPasswordChange != null) {
            PasswordInput(
                onValueChange = onConfirmPasswordChange,
                label = R.string.confirm_password,
                error = state.confirmPasswordError,
                hint = null,
                enabled = !state.isLoading,
                imeAction = ImeAction.Done,
                focusRequester = confirmFocus,
                onBlur = onConfirmPasswordBlur,
                onImeAction = onDone,
            )
        }
    }
}

@Composable
private fun PasswordInput(
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    @StringRes error: Int?,
    @StringRes hint: Int?,
    enabled: Boolean,
    imeAction: ImeAction,
    focusRequester: FocusRequester,
    onBlur: () -> Unit,
    onImeAction: () -> Unit,
) {
    val textState = rememberTextFieldState()
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    var visible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }.collect { currentOnValueChange(it) }
    }

    OutlinedSecureTextField(
        state = textState,
        modifier = Modifier.fillMaxWidth().blurAware(focusRequester, onBlur),
        label = { Text(stringResource(label)) },
        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        enabled = enabled,
        isError = error != null,
        supportingText = { Text((error ?: hint)?.let { stringResource(it) } ?: "") },
        textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = stringResource(if (visible) R.string.hide_password else R.string.show_password),
                )
            }
        },
        shape = FieldShape,
        colors = insideFieldColors(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        onKeyboardAction = { onImeAction() },
    )
}

@Composable
private fun Modifier.blurAware(focusRequester: FocusRequester, onBlur: () -> Unit): Modifier {
    var wasFocused by remember { mutableStateOf(false) }
    val currentOnBlur by rememberUpdatedState(onBlur)
    return this
        .focusRequester(focusRequester)
        .onFocusChanged {
            if (wasFocused && !it.isFocused) currentOnBlur()
            wasFocused = it.isFocused
        }
}
