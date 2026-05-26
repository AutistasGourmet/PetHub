package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.Message
import com.autistasgourmet.pethub.fakes.FakeChatRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetChatMessagesUseCaseTest {

    private lateinit var getChatMessagesUseCase: GetChatMessagesUseCase
    private lateinit var chatRepository: FakeChatRepository

    @Before
    fun setUp() {
        chatRepository = FakeChatRepository()
        getChatMessagesUseCase = GetChatMessagesUseCase(chatRepository)
    }

    @Test
    fun `obtiene mensajes de un chat correctamente`() = runBlocking {
        val matchId = "match123"
        chatRepository.sendMessage(matchId, Message(senderId = "user1", text = "Hola"))
        
        val messages = getChatMessagesUseCase(matchId).first()
        
        assertEquals(1, messages.size)
        assertEquals("Hola", messages.first().text)
    }
}
