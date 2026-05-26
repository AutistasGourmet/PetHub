package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.fakes.FakeAuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var loginUseCase: LoginUseCase
    private lateinit var fakeRepository: FakeAuthRepository

    @Before
    fun setUp() {
        fakeRepository = FakeAuthRepository()
        loginUseCase = LoginUseCase(fakeRepository)
    }

    @Test
    fun `cuando email esta vacio regresa error EmptyEmail`() = runBlocking {
        val result = loginUseCase("", "password")
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as LoginError.InvalidFields
        assertTrue(error.errors.contains(LoginError.EmptyEmail))
    }

    @Test
    fun `cuando email es invalido regresa error InvalidEmail`() = runBlocking {
        val result = loginUseCase("email-invalido", "password")
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as LoginError.InvalidFields
        assertTrue(error.errors.contains(LoginError.InvalidEmail))
    }

    @Test
    fun `cuando password esta vacio regresa error EmptyPassword`() = runBlocking {
        val result = loginUseCase("test@example.com", "")
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as LoginError.InvalidFields
        assertTrue(error.errors.contains(LoginError.EmptyPassword))
    }

    @Test
    fun `cuando campos son validos regresa exito`() = runBlocking {
        val result = loginUseCase("test@example.com", "password123")
        assertTrue(result.isSuccess)
    }
}
