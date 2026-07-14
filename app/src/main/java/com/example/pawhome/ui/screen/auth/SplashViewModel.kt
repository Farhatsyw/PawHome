package com.example.pawhome.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawhome.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SplashUiState(val destination: String = "")

class SplashViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(2000)
            if (AuthRepository.isLoggedIn()) {
                val user = AuthRepository.getCurrentUser()
                if (user != null && user.bannedUntil > System.currentTimeMillis()) {
                    AuthRepository.logout()
                    _uiState.update { it.copy(destination = "welcome") }
                } else {
                    val dest = if (user?.role == "admin") "admin" else "home"
                    _uiState.update { it.copy(destination = dest) }
                }
            } else {
                _uiState.update { it.copy(destination = "welcome") }
            }
        }
    }
}