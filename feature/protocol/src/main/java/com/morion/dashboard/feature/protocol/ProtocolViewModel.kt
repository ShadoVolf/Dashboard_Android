package com.morion.dashboard.feature.protocol

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.database.ProtocolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProtocolUiState(
    val query: String = "",
    val rows: List<Map<String, Any?>> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ProtocolViewModel @Inject constructor(
    private val repo: ProtocolRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ProtocolUiState())
    val state = _state.asStateFlow()

    init { search() }

    fun onQuery(v: String) = _state.update { it.copy(query = v) }

    fun search() {
        val q = _state.value.query
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.searchProtocols(q.ifBlank { null })) {
                is AppResult.Success -> _state.update { it.copy(loading = false, rows = r.data) }
                is AppResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }
}
