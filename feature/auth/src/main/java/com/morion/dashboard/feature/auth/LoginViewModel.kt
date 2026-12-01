package com.morion.dashboard.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.database.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val login: String = "",
    val password: String = "",
    val barcode: String = "",
    val loginNames: List<String> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onLoginChange(v: String) = _state.update { it.copy(login = v, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, error = null) }
    fun onBarcodeChange(v: String) = _state.update { it.copy(barcode = v, error = null) }

    fun loadLogins() {
        viewModelScope.launch {
            when (val r = auth.getLoginNames()) {
                is AppResult.Success -> _state.update { it.copy(loginNames = r.data) }
                is AppResult.Error -> { /* список опционален */ }
                else -> {}
            }
        }
    }

    fun loginByPassword() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = auth.loginByPassword(s.login, s.password)) {
                is AppResult.Success -> _state.update { it.copy(loading = false, success = true) }
                is AppResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }

    fun loginByBarcode() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = auth.loginByBarcode(s.barcode)) {
                is AppResult.Success -> _state.update { it.copy(loading = false, success = true) }
                is AppResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }
}
