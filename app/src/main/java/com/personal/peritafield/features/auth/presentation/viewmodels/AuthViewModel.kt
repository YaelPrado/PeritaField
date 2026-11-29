package com.personal.peritafield.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.peritafield.core.common.ValidationException
import com.personal.peritafield.core.common.userMessage
import com.personal.peritafield.features.auth.domain.entities.User
import com.personal.peritafield.features.auth.domain.usescases.LoginUseCase
import com.personal.peritafield.features.auth.domain.usescases.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    /** Campo con error (email, password, name, confirmation) y su mensaje. */
    val fieldErrors: Map<String, String> = emptyMap(),
    /** Error general (credenciales, sin conexión...). */
    val error: String? = null,
)

/** Login y registro. Al terminar bien, SessionViewModel detecta la sesión y la navegación cambia sola. */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val login: LoginUseCase,
    private val register: RegisterUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun onNameChange(v: String) = _state.update { it.copy(name = v, fieldErrors = it.fieldErrors - "name", error = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, fieldErrors = it.fieldErrors - "email", error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, fieldErrors = it.fieldErrors - "password", error = null) }
    fun onConfirmationChange(v: String) = _state.update { it.copy(confirmation = v, fieldErrors = it.fieldErrors - "confirmation", error = null) }

    fun toggleMode() = _state.update { AuthUiState(email = it.email, isRegisterMode = !it.isRegisterMode) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return
        _state.update { it.copy(isLoading = true, error = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val result: Result<User> =
                if (s.isRegisterMode) register(s.name, s.email, s.password, s.confirmation) else login(s.email, s.password)
            result.onSuccess {
                _state.update { it.copy(isLoading = false, password = "", confirmation = "") }
            }.onFailure { e ->
                _state.update {
                    if (e is ValidationException) it.copy(isLoading = false, fieldErrors = mapOf(e.field to e.userMessage()))
                    else it.copy(isLoading = false, error = e.userMessage())
                }
            }
        }
    }
}
