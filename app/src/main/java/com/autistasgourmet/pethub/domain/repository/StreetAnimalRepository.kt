package com.autistasgourmet.pethub.domain.repository

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import kotlinx.coroutines.flow.Flow

interface StreetAnimalRepository {
    fun getReports(): Flow<List<StreetAnimalReport>>
    suspend fun getReportById(id: String): StreetAnimalReport?
    suspend fun saveReport(report: StreetAnimalReport): Result<Unit>
    suspend fun saveReportPhoto(userId: String, base64: String): Result<String>
    suspend fun getReportPhotoBase64(photoId: String): Result<String>
}
