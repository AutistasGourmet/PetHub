package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.fakes.FakeAuthRepository
import com.autistasgourmet.pethub.fakes.FakeChatRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SendMessageUseCaseTest {

    private lateinit var sendMessageUseCase: SendMessageUseCase
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var chatRepository: FakeChatRepository

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository()
        chatRepository = FakeChatRepository()
        sendMessageUseCase = SendMessageUseCase(authRepository, chatRepository)
    }

    @Test
    fun `cuando usuario no esta autenticado falla`() = runBlocking {
        val result = sendMessageUseCase("match1", "Hola")
        assertTrue(result.isFailure)
        assertEquals("Usuario no autenticado", result.exceptionOrNull()?.message)
    }

    @Test
    fun `cuando usuario esta autenticado envia mensaje correctamente`() = runBlocking {
        authRepository.login("test@test.com", "pass")
        
        val result = sendMessageUseCase("match1", "Hola")
        
        assertTrue(result.isSuccess)
    }
}
