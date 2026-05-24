package com.autistasgourmet.pethub.data.repository

import com.autistasgourmet.pethub.data.mapper.toDomain
import com.autistasgourmet.pethub.data.mapper.toDto
import com.autistasgourmet.pethub.data.remote.dto.MessageDto
import com.autistasgourmet.pethub.domain.model.Message
import com.autistasgourmet.pethub.domain.repository.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepositoryImpl(
    private val firestore: FirebaseFirestore
) : ChatRepository {

    private val matchesCollection = firestore.collection("matches")

    override fun getMessages(matchId: String): Flow<List<Message>> = callbackFlow {
        val listener = matchesCollection.document(matchId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(MessageDto::class.java)?.copy(id = doc.id)?.toDomain()
                } ?: emptyList<Message>()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun sendMessage(matchId: String, message: Message): Result<Unit> {
        return try {
            val messageDto = message.toDto()
            val matchDoc = matchesCollection.document(matchId)
            
            // Usamos una transacción o batch para actualizar el mensaje y el lastMessage del match
            firestore.runTransaction { transaction ->
                val newMessageRef = matchDoc.collection("messages").document()
                transaction.set(newMessageRef, messageDto)
                transaction.update(matchDoc, "lastMessage", message.text)
                transaction.update(matchDoc, "lastSenderId", message.senderId)
                transaction.update(matchDoc, "timestamp", message.timestamp)
            }.await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
