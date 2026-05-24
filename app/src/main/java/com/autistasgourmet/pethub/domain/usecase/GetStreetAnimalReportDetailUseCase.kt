package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository

class GetStreetAnimalReportDetailUseCase(
    private val repository: StreetAnimalRepository
) {
    suspend operator fun invoke(id: String): StreetAnimalReport? = repository.getReportById(id)
}
