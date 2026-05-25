package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository

sealed class SaveReportError : Exception() {
    object EmptyDescription : SaveReportError()
    object EmptyAddress : SaveReportError()
    object NoPhotos : SaveReportError()
    data class InvalidFields(val errors: List<SaveReportError>) : SaveReportError()
}

class SaveStreetAnimalReportUseCase(
    private val repository: StreetAnimalRepository
) {
    suspend operator fun invoke(report: StreetAnimalReport): Result<Unit> {
        val errors = mutableListOf<SaveReportError>()
        if (report.description.isBlank()) errors += SaveReportError.EmptyDescription
        if (report.address.isBlank()) errors += SaveReportError.EmptyAddress
        if (report.photos.isEmpty()) errors += SaveReportError.NoPhotos
        if (errors.isNotEmpty()) return Result.failure(SaveReportError.InvalidFields(errors))
        return repository.saveReport(report)
    }
}
