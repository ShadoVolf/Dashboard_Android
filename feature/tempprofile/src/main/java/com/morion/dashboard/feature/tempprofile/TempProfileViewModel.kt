package com.morion.dashboard.feature.tempprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.database.TempProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TempProfileUiState(
    val names: List<String> = emptyList(),
    val selectedProfile: String? = null,
    val profileRows: List<Map<String, Any?>> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TempProfileViewModel @Inject constructor(
    private val repo: TempProfileRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(TempProfileUiState())
    val state = _state.asStateFlow()

    init { loadNames() }

    fun loadNames() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.getProfileNames()) {
                is AppResult.Success -> _state.update {
                    it.copy(loading = false, names = r.data)
                }
                is AppResult.Error -> _state.update {
                    it.copy(loading = false, error = r.message)
                }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }

    fun selectProfile(name: String) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, selectedProfile = name) }
            when (val r = repo.getProfile(name)) {
                is AppResult.Success -> _state.update {
                    it.copy(loading = false, profileRows = r.data)
                }
                is AppResult.Error -> _state.update {
                    it.copy(loading = false, error = r.message)
                }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }

    fun clearSelection() = _state.update {
        it.copy(selectedProfile = null, profileRows = emptyList())
    }
}
