package com.buildxide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildxide.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val username: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthStatus()
    }

    fun checkAuthStatus() {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true)
            try {
                if (authRepository.isLoggedIn()) {
                    val result = authRepository.validateToken()
                    result.onSuccess { user ->
                        _authState.value = AuthState(
                            isLoading = false,
                            isLoggedIn = true,
                            username = user.login
                        )
                    }.onFailure {
                        authRepository.clearAuth()
                        _authState.value = AuthState(
                            isLoading = false,
                            isLoggedIn = false
                        )
                    }
                } else {
                    _authState.value = AuthState(
                        isLoading = false,
                        isLoggedIn = false
                    )
                }
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isLoading = false,
                    isLoggedIn = false,
                    error = e.message
                )
            }
        }
    }

    fun saveToken(token: String) {
        authRepository.saveAuthToken(token)
        checkAuthStatus()
    }

    fun logout() {
        authRepository.clearAuth()
        _authState.value = AuthState(
            isLoading = false,
            isLoggedIn = false
        )
    }
}
