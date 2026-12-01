package com.morion.dashboard.feature.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.database.ArchiveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArchiveUiState(
    val mskFilter: String = "",
    val specFilter: String = "",
    val rows: List<Map<String, Any?>> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ArchiveViewModel @Inject constructor(
    private val repo: ArchiveRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ArchiveUiState())
    val state = _state.asStateFlow()

    init {
        search()
    }

    fun onMskFilter(v: String) = _state.update { it.copy(mskFilter = v) }
    fun onSpecFilter(v: String) = _state.update { it.copy(specFilter = v) }

    fun search() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.searchArchive(
                msk = s.mskFilter.ifBlank { null },
                specName = s.specFilter.ifBlank { null },
            )) {
                is AppResult.Success -> _state.update {
                    it.copy(loading = false, rows = r.data)
                }
                is AppResult.Error -> _state.update {
                    it.copy(loading = false, error = r.message)
                }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }
}
