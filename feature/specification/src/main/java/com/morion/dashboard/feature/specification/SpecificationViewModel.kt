package com.morion.dashboard.feature.specification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.database.SpecificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SpecUiState(
    val typeFilter: String = "",
    val rows: List<Map<String, Any?>> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class SpecificationViewModel @Inject constructor(
    private val repo: SpecificationRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SpecUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun onTypeFilter(v: String) = _state.update { it.copy(typeFilter = v) }

    fun load() {
        val type = _state.value.typeFilter
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val r = if (type.isBlank()) repo.getAllSpecs() else repo.getSpecsByType(type)
            when (r) {
                is AppResult.Success -> _state.update { it.copy(loading = false, rows = r.data) }
                is AppResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }
}
