package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.fakes.FakePetRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExpressInterestUseCaseTest {

    private lateinit var expressInterestUseCase: ExpressInterestUseCase
    private lateinit var petRepository: FakePetRepository

    @Before
    fun setUp() {
        petRepository = FakePetRepository()
        expressInterestUseCase = ExpressInterestUseCase(petRepository)
    }

    @Test
    fun `cuando se expresa interes se registra en el repositorio`() = runBlocking {
        val petId = "pet123"
        val userId = "user456"
        
        val result = expressInterestUseCase(petId, userId, true)
        
        assertTrue(result.isSuccess)
        assertTrue(petRepository.interests[petId]?.contains(userId) == true)
    }

    @Test
    fun `cuando se quita interes se elimina del repositorio`() = runBlocking {
        val petId = "pet123"
        val userId = "user456"
        
        // Primero agregar
        expressInterestUseCase(petId, userId, true)
        // Luego quitar
        val result = expressInterestUseCase(petId, userId, false)
        
        assertTrue(result.isSuccess)
        assertTrue(petRepository.interests[petId]?.contains(userId) == false)
    }
}
