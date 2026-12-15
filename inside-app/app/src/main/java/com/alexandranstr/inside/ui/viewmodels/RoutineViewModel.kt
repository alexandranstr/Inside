package com.alexandranstr.inside.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alexandranstr.inside.InsideApp
import com.alexandranstr.inside.repository.AuthRepository

class RoutineViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    fun onLogout() {
        authRepository.logout()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as InsideApp).container
                RoutineViewModel(container.authRepository)
            }
        }
    }
}
