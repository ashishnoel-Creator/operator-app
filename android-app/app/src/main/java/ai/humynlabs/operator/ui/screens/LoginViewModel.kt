package ai.humynlabs.operator.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ai.humynlabs.operator.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val emailOrPhone: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _ui = MutableStateFlow(LoginUiState())
    val ui: StateFlow<LoginUiState> = _ui.asStateFlow()

    fun onEmailOrPhoneChange(value: String) =
        _ui.update { it.copy(emailOrPhone = value, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _ui.update { it.copy(password = value, errorMessage = null) }

    fun submit(onSuccess: () -> Unit) {
        val s = _ui.value
        if (s.emailOrPhone.isBlank() || s.password.isBlank()) {
            _ui.update { it.copy(errorMessage = "Email/phone and password are required") }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, errorMessage = null) }
            val result = auth.login(s.emailOrPhone.trim(), s.password)
            result.onSuccess {
                _ui.update { it.copy(isLoading = false) }
                onSuccess()
            }.onFailure { e ->
                _ui.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Login failed",
                    )
                }
            }
        }
    }
}
