package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.fakes.FakeAuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RegisterUseCaseTest {

    private lateinit var registerUseCase: RegisterUseCase
    private lateinit var fakeRepository: FakeAuthRepository

    @Before
    fun setUp() {
        fakeRepository = FakeAuthRepository()
        registerUseCase = RegisterUseCase(fakeRepository)
    }

    @Test
    fun `cuando nombre esta vacio regresa error EmptyName`() = runBlocking {
        val result = registerUseCase("test@example.com", "password", "")
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as RegisterError.InvalidFields
        assertTrue(error.errors.contains(RegisterError.EmptyName))
    }

    @Test
    fun `cuando password es muy corto regresa error PasswordTooShort`() = runBlocking {
        val result = registerUseCase("test@example.com", "123", "Test")
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as RegisterError.InvalidFields
        assertTrue(error.errors.contains(RegisterError.PasswordTooShort))
    }

    @Test
    fun `cuando campos son validos registra usuario con exito`() = runBlocking {
        val result = registerUseCase("test@example.com", "password123", "Test User")
        assertTrue(result.isSuccess)
    }
}
