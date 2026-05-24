package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.Message
import com.autistasgourmet.pethub.domain.repository.AuthRepository
import com.autistasgourmet.pethub.domain.repository.ChatRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(matchId: String, text: String): Result<Unit> {
        val user = authRepository.currentUser.firstOrNull() ?: return Result.failure(Exception("Usuario no autenticado"))
        val message = Message(
            senderId = user.email,
            text = text
        )
        return chatRepository.sendMessage(matchId, message)
    }
}
