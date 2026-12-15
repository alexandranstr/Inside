package com.alexandranstr.inside.ui.viewmodels

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alexandranstr.inside.InsideApp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.AuthFailure
import com.alexandranstr.inside.models.AuthUiState
import com.alexandranstr.inside.models.FormMessage
import com.alexandranstr.inside.models.SkinType
import com.alexandranstr.inside.repository.AuthRepository
import com.alexandranstr.inside.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var lastAction: (() -> Unit)? = null

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(email = email, emailError = null, emailInUse = false, formMessage = it.formMessage.keptOnEdit())
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(password = password, passwordError = null, formMessage = it.formMessage.keptOnEdit())
        }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update {
            it.copy(confirmPassword = confirmPassword, confirmPasswordError = null, formMessage = it.formMessage.keptOnEdit())
        }
    }

    fun onSkinTypeChange(skinType: SkinType) {
        _uiState.update { it.copy(skinType = skinType, skinTypeError = null) }
    }

    fun onEmailBlur() {
        val email = _uiState.value.email
        if (email.isNotBlank()) _uiState.update { it.copy(emailError = it.emailError ?: emailError(email)) }
    }

    fun onNewPasswordBlur() {
        val password = _uiState.value.password
        if (password.isNotEmpty() && !isStrongEnough(password)) {
            _uiState.update { it.copy(passwordError = R.string.error_password_weak) }
        }
    }

    fun onConfirmPasswordBlur() {
        val state = _uiState.value
        if (state.confirmPassword.isNotEmpty() && state.confirmPassword != state.password) {
            _uiState.update { it.copy(confirmPasswordError = R.string.error_passwords_differ) }
        }
    }

    fun onLogin() {
        lastAction = ::onLogin
        if (!validateLogin()) return
        submit({ authRepository.login(it.email, it.password) }) {
            it.copy(isSuccess = true)
        }
    }

    fun onRegister() {
        lastAction = ::onRegister
        if (!validateRegister()) return
        submit({ state ->
            val failure = authRepository.register(state.email, state.password)
            if (failure == null) profileRepository.setSkinType(requireNotNull(state.skinType))
            failure
        }) {
            it.copy(isSuccess = true)
        }
    }

    fun onForgotPassword() {
        lastAction = ::onForgotPassword
        val error = emailError(_uiState.value.email)
        if (error != null) {
            _uiState.update {
                it.copy(emailError = error, formMessage = null, validationAttempt = it.validationAttempt + 1)
            }
            return
        }
        submit({ authRepository.sendPasswordReset(it.email) }) {
            it.copy(formMessage = FormMessage(R.string.reset_link_sent, isError = false, argument = it.email.trim()))
        }
    }

    fun onRetry() {
        lastAction?.invoke()
    }

    private fun submit(action: suspend (AuthUiState) -> AuthFailure?, onSuccess: (AuthUiState) -> AuthUiState) {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, formMessage = null) }
        viewModelScope.launch {
            val failure = action(state)
            _uiState.update {
                val done = it.copy(isLoading = false)
                if (failure == null) onSuccess(done) else done.withFailure(failure)
            }
        }
    }

    private fun AuthUiState.withFailure(failure: AuthFailure): AuthUiState =
        when (failure) {
            AuthFailure.INVALID_CREDENTIALS ->
                copy(formMessage = FormMessage(R.string.error_wrong_credentials, isError = true))
            AuthFailure.EMAIL_IN_USE ->
                copy(emailError = R.string.error_email_in_use, emailInUse = true, validationAttempt = validationAttempt + 1)
            AuthFailure.WEAK_PASSWORD ->
                copy(passwordError = R.string.error_password_weak, validationAttempt = validationAttempt + 1)
            AuthFailure.NETWORK ->
                copy(formMessage = FormMessage(R.string.error_no_internet, isError = true, canRetry = true))
            AuthFailure.TOO_MANY_REQUESTS ->
                copy(formMessage = FormMessage(R.string.error_too_many_attempts, isError = true))
            AuthFailure.UNKNOWN ->
                copy(formMessage = FormMessage(R.string.error_auth_unknown, isError = true, canRetry = true))
        }

    private fun FormMessage?.keptOnEdit(): FormMessage? = this?.takeIf { !it.isError }

    private fun validateLogin(): Boolean {
        val state = _uiState.value
        val emailError = emailError(state.email)
        val passwordError = if (state.password.isEmpty()) R.string.error_password_required else null
        val valid = emailError == null && passwordError == null
        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                validationAttempt = if (valid) it.validationAttempt else it.validationAttempt + 1,
            )
        }
        return valid
    }

    private fun validateRegister(): Boolean {
        val state = _uiState.value
        val emailError = emailError(state.email)
        val passwordError = when {
            state.password.isEmpty() -> R.string.error_password_required
            !isStrongEnough(state.password) -> R.string.error_password_weak
            else -> null
        }
        val confirmError = when {
            state.confirmPassword.isEmpty() -> R.string.error_confirm_required
            state.confirmPassword != state.password -> R.string.error_passwords_differ
            else -> null
        }
        val skinTypeError = if (state.skinType == null) R.string.error_skin_type_required else null
        val valid = listOf(emailError, passwordError, confirmError, skinTypeError).all { it == null }
        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmError,
                skinTypeError = skinTypeError,
                validationAttempt = if (valid) it.validationAttempt else it.validationAttempt + 1,
            )
        }
        return valid
    }

    @StringRes
    private fun emailError(email: String): Int? = when {
        email.isBlank() -> R.string.error_email_required
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> R.string.error_email_invalid
        else -> null
    }

    private fun isStrongEnough(password: String): Boolean =
        password.length >= MIN_PASSWORD_LENGTH &&
            password.any { it.isLetter() } &&
            password.any { it.isDigit() } &&
            password.none { it.isWhitespace() }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6

        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as InsideApp).container
                AuthViewModel(container.authRepository, container.profileRepository)
            }
        }
    }
}
