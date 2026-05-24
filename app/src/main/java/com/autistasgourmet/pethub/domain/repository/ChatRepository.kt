package com.autistasgourmet.pethub.domain.repository

import com.autistasgourmet.pethub.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getMessages(matchId: String): Flow<List<Message>>
    suspend fun sendMessage(matchId: String, message: Message): Result<Unit>
}
