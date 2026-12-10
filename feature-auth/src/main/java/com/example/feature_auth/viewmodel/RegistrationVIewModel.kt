package com.example.feature_auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ServiceLocator
import com.example.data.remote.model.ConfirmRegistrationRequest
import com.example.data.remote.model.UserRegistrationRequest
import com.example.feature_auth.state.RegistrationUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegistrationViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState

    fun registerUser(username: String, password: String, passCorrect: String, email: String) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState(isLoading = true)
            val repository = ServiceLocator.getUserRepository()
            val request = UserRegistrationRequest(username, password, passCorrect, email)

            repository.registerUser(request)
                .onSuccess {
                    repository.loginUser(username, password)
                        .onSuccess {
                            _uiState.value = RegistrationUiState(
                                isLoading = false,
                                isSuccess = true,
                                successMessage = "Регистрация завершена"
                            )
                        }
                        .onFailure { error ->
                            _uiState.value = RegistrationUiState(
                                isLoading = false,
                                error = error.message ?: "Не удалось выполнить вход"
                            )
                        }
                }
                .onFailure { error ->
                    _uiState.value = RegistrationUiState(
                        isLoading = false,
                        error = error.message
                    )
                }
        }
    }

    fun confirmRegistration(code: String, username: String, password: String, passCorrect: String, email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val userDto = UserRegistrationRequest(username, password, passCorrect, email)
            val request = ConfirmRegistrationRequest(email, code, userDto)
            val result = ServiceLocator.getUserRepository().confirmRegistration(request)
            result.onSuccess { message ->
                _uiState.value = RegistrationUiState(
                    isLoading = false,
                    isSuccess = true,
                    successMessage = message
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = RegistrationUiState()
    }
}
