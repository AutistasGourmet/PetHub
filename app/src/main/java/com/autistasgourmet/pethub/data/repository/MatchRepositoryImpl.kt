package com.autistasgourmet.pethub.data.repository

import com.autistasgourmet.pethub.data.mapper.toDomain
import com.autistasgourmet.pethub.data.mapper.toDto
import com.autistasgourmet.pethub.data.remote.dto.MatchDto
import com.autistasgourmet.pethub.domain.model.Match
import com.autistasgourmet.pethub.domain.repository.MatchRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class MatchRepositoryImpl(
    private val firestore: FirebaseFirestore
) : MatchRepository {

    private val matchesCollection = firestore.collection("matches")
    private val interestsCollection = firestore.collection("interests")

    override suspend fun createMatch(match: Match): Result<Unit> {
        return try {
            matchesCollection.add(match.toDto()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMatches(userId: String): Flow<List<Match>> = callbackFlow {
        // En un mundo ideal usaríamos un query OR de Firestore.
        // Dado que userId puede ser email o UID, buscamos en ambos campos.
        val listener = matchesCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val matches = snapshot?.documents?.mapNotNull { doc ->
                    val dto = doc.toObject(MatchDto::class.java)?.copy(id = doc.id)
                    // Comprobamos si el userId coincide con ownerId (email) O adopterId (UID)
                    if (dto?.ownerId == userId || dto?.adopterId == userId) {
                        dto.toDomain()
                    } else null
                } ?: emptyList()
                trySend(matches)
            }
        
        awaitClose { listener.remove() }
    }

    override suspend fun deleteInterest(petId: String, userId: String): Result<Unit> {
        return try {
            val query = interestsCollection
                .whereEqualTo("petId", petId)
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            for (doc in query.documents) {
                interestsCollection.document(doc.id).delete().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
