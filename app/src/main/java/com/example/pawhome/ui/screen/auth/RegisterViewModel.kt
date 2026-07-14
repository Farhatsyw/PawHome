package com.example.pawhome.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawhome.data.repository.AuthRepository
import com.google.firebase.auth.AuthCredential
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, error = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, error = null) }
    fun onConfirmPasswordChange(v: String) = _uiState.update { it.copy(confirmPassword = v, error = null) }

    fun register() {
        val s = _uiState.value
        when {
            s.name.isBlank() -> _uiState.update { it.copy(error = "Nama wajib diisi") }
            s.email.isBlank() -> _uiState.update { it.copy(error = "Email wajib diisi") }
            s.password.length < 6 -> _uiState.update { it.copy(error = "Password minimal 6 karakter") }
            s.password != s.confirmPassword -> _uiState.update { it.copy(error = "Password tidak cocok") }
            else -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true, error = null) }
                    val result = AuthRepository.register(s.name.trim(), s.email.trim(), s.password)
                    result.fold(
                        onSuccess = { _uiState.update { it.copy(isLoading = false, isSuccess = true) } },
                        onFailure = { e -> _uiState.update { it.copy(isLoading = false, error = e.message ?: "Registrasi gagal") } }
                    )
                }
            }
        }
    }

    /**
     * Dipanggil setelah mendapat AuthCredential dari Credential Manager / Google Identity SDK.
     */
    fun registerWithGoogle(credential: AuthCredential) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = AuthRepository.signInWithGoogle(credential)
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, isSuccess = true) } },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, error = e.message ?: "Daftar dengan Google gagal") } }
            )
        }
    }
}