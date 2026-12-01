package com.morion.dashboard.feature.temperature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.database.TemperatureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TemperatureUiState(
    val specFilter: String = "",
    val mskFilter: String = "",
    val rows: List<Map<String, Any?>> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TemperatureViewModel @Inject constructor(
    private val repo: TemperatureRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(TemperatureUiState())
    val state = _state.asStateFlow()

    init { loadBatches() }

    fun onSpecFilter(v: String) = _state.update { it.copy(specFilter = v) }
    fun onMskFilter(v: String) = _state.update { it.copy(mskFilter = v) }

    fun loadBatches() {
        val spec = _state.value.specFilter.ifBlank { null }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.getMeasureBatches(spec)) {
                is AppResult.Success -> _state.update { it.copy(loading = false, rows = r.data) }
                is AppResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }

    fun loadMeasure() {
        val msk = _state.value.mskFilter
        if (msk.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.getMeasureData(msk)) {
                is AppResult.Success -> _state.update { it.copy(loading = false, rows = r.data) }
                is AppResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }
}
