package com.autistasgourmet.pethub.data.repository

import com.autistasgourmet.pethub.data.mapper.toDomain
import com.autistasgourmet.pethub.data.mapper.toDto
import com.autistasgourmet.pethub.data.remote.dto.StreetAnimalReportDto
import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.domain.repository.StreetAnimalRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class StreetAnimalRepositoryImpl(
    private val firestore: FirebaseFirestore
) : StreetAnimalRepository {

    private val reportsCollection = firestore.collection("street_animal_reports")
    private val reportPhotosCollection = firestore.collection("street_animal_photos")

    override fun getReports(): Flow<List<StreetAnimalReport>> = callbackFlow {
        val listener = reportsCollection
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val reports = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(StreetAnimalReportDto::class.java)?.copy(id = doc.id)?.toDomain()
                } ?: emptyList()
                trySend(reports)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getReportById(id: String): StreetAnimalReport? {
        return try {
            val doc = reportsCollection.document(id).get().await()
            doc.toObject(StreetAnimalReportDto::class.java)?.copy(id = doc.id)?.toDomain()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveReport(report: StreetAnimalReport): Result<Unit> {
        return try {
            val dto = report.toDto()
            if (report.id.isBlank()) {
                reportsCollection.add(dto).await()
            } else {
                reportsCollection.document(report.id).set(dto).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveReportPhoto(userId: String, base64: String): Result<String> {
        return try {
            val photoData = mapOf(
                "userId" to userId,
                "base64" to base64
            )
            val docRef = reportPhotosCollection.add(photoData).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReportPhotoBase64(photoId: String): Result<String> {
        return try {
            val doc = reportPhotosCollection.document(photoId).get().await()
            val base64 = doc.getString("base64") ?: ""
            Result.success(base64)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
