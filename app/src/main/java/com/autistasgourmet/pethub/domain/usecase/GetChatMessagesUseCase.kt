package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.Message
import com.autistasgourmet.pethub.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetChatMessagesUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(matchId: String): Flow<List<Message>> {
        return chatRepository.getMessages(matchId)
    }
}
