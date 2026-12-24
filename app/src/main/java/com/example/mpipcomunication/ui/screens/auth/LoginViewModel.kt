package com.example.mpipcomunication.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.AppContainer
import com.example.mpipcomunication.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//import kotlinx.coroutines.launch

class LoginViewModel(private val repo: AuthRepository = AppContainer.authRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(_email:String) {
        _uiState.update { it.copy(email = _email) }
    }

    fun onPasswordChange(_pw: String) {
        _uiState.update { it.copy(password = _pw) }
    }

    fun onLoginClick(onSuccesssCallback: () -> Unit) {
        val currentState = _uiState.value

        if (currentState.email.isBlank() || currentState.password.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Внесете е-пошта и лозинка.", isLoggedIn = false)
            }
            return
        }

        // attempt login in corutine
        viewModelScope.launch {
            try{
                repo.login(
                    currentState.email,
                    currentState.password
                )
                _uiState.update {
                    it.copy(errorMessage = null, isLoggedIn = true)
                }
                onSuccesssCallback()
            } catch (e:Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Погрешна е-пошта или лозинка.",
                        isLoggedIn = false
                    )
                }
            }
        }
    }
}