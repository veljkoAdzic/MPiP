package com.example.mpipcomunication.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.AppContainer
import com.example.mpipcomunication.data.auth.AuthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RegisterUiState(
    val role: UserRole? = null,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordError: String? = null,
)

class RegisterViewModel(private val repo: AuthRepository  = AppContainer.authRepository) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state = _state.asStateFlow()

    private val _success = MutableStateFlow(false)
    val success = _success.asStateFlow()

    private var busy = false

    fun update(change: (RegisterUiState) -> RegisterUiState) =
        _state.update { change(it).copy(passwordError = null) }

    fun onRoleSelect(role: UserRole) {
        _state.update { it.copy(role = role) }
    }

    fun onFullNameChange(fullName:String) {
        _state.update { it.copy(fullName = fullName) }
    }
    fun onEmailChange(email:String) {
        _state.update { it.copy(email = email) }
    }
    fun onPhoneChange(phone:String) {
        _state.update { it.copy(phone=phone) }
    }

    fun onPasswordChange(password:String) {
        _state.update { it.copy(password=password) }
    }
    fun onConfirmPasswordChange(confirmPassword:String) {
        _state.update { it.copy(confirmPassword = confirmPassword) }
    }

    fun register() {
        if (busy) return
        val r = _state.value
        val role = r.role
        if (role == null) return showError("Изберете улога.")
        if (listOf(r.fullName, r.email, r.phone, r.password).any { it.isBlank() })
            return showError("Пополнете ги сите полиња.")
        if (r.password != r.confirmPassword) return showError("Лозинките не се совпаѓаат.")

        val roleValue = when (role) {
            UserRole.Elder -> "elderly"
            UserRole.Caregiver -> "caretaker"
            UserRole.Doctor -> "doctor"
        }

        busy = true
        viewModelScope.launch {
            try {
                repo.register(r.email.trim(), r.password, r.fullName.trim(),
                    roleValue
                )
                _success.value = true
            } catch (e: Exception) {
                showError("Регистрацијата не успеа: ${e.localizedMessage}")
            } finally {
                busy = false
            }
        }
    }

    private fun showError(message: String) {
        _state.update { it.copy(passwordError = message) }
    }
}