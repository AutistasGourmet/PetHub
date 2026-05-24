package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository
import kotlinx.coroutines.flow.Flow

class GetStreetAnimalReportsUseCase(
    private val repository: StreetAnimalRepository
) {
    operator fun invoke(): Flow<List<StreetAnimalReport>> = repository.getReports()
}
