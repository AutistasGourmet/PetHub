package com.autistasgourmet.pethub.ui.features.streetAnimals.reportDetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository
import com.autistasgourmet.pethub.domain.usecase.GetStreetAnimalReportDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportDetailViewModel @Inject constructor(
    private val getReportDetailUseCase: GetStreetAnimalReportDetailUseCase,
    val streetAnimalRepository: StreetAnimalRepository
) : ViewModel() {

    var report by mutableStateOf<StreetAnimalReport?>(null)
        private set
    var isLoading by mutableStateOf(true)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadReport(id: String) {
        viewModelScope.launch {
            isLoading = true
            val result = getReportDetailUseCase(id)
            if (result != null) {
                report = result
            } else {
                errorMessage = "No se pudo cargar el reporte."
            }
            isLoading = false
        }
    }
}
