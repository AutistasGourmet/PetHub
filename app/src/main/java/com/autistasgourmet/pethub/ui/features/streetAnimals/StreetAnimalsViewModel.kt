package com.autistasgourmet.pethub.ui.features.streetAnimals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository
import com.autistasgourmet.pethub.domain.usecase.GetStreetAnimalReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StreetAnimalsUiState(
    val isLoading: Boolean = true,
    val reports: List<StreetAnimalReport> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class StreetAnimalsViewModel @Inject constructor(
    private val getReportsUseCase: GetStreetAnimalReportsUseCase,
    val streetAnimalRepository: StreetAnimalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StreetAnimalsUiState())
    val uiState: StateFlow<StreetAnimalsUiState> = _uiState.asStateFlow()

    init {
        loadReports()
    }

    private fun loadReports() {
        viewModelScope.launch {
            getReportsUseCase()
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { reports ->
                    _uiState.update { it.copy(isLoading = false, reports = reports) }
                }
        }
    }
}
