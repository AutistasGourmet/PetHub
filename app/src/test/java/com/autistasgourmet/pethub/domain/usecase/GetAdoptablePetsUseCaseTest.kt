package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetAdoptablePetsUseCaseTest {

    private lateinit var getAdoptablePetsUseCase: GetAdoptablePetsUseCase
    private lateinit var petRepository: FakePetRepository
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var profileRepository: FakeAdopterProfileRepository
    private lateinit var matchRepository: FakeMatchRepository

    @Before
    fun setUp() {
        petRepository = FakePetRepository()
        authRepository = FakeAuthRepository()
        profileRepository = FakeAdopterProfileRepository()
        matchRepository = FakeMatchRepository()
        getAdoptablePetsUseCase = GetAdoptablePetsUseCase(
            petRepository, authRepository, profileRepository, matchRepository
        )
    }

    @Test
    fun `cuando no hay usuario regresa lista vacia`() = runBlocking {
        val result = getAdoptablePetsUseCase().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `excluye mascotas propias`() = runBlocking {
        val userEmail = "me@test.com"
        authRepository.login(userEmail, "pass")
        
        petRepository.savePet(createPet("1", userEmail)) // Mascota propia
        petRepository.savePet(createPet("2", "other@test.com")) // Mascota ajena
        
        val result = getAdoptablePetsUseCase().first()
        assertEquals(1, result.size)
        assertEquals("2", result.first().id)
    }

    @Test
    fun `excluye mascotas ya calificadas`() = runBlocking {
        val userEmail = "me@test.com"
        val user = authRepository.login(userEmail, "pass").getOrThrow()
        
        petRepository.savePet(createPet("1", "other@test.com"))
        petRepository.registerInterest("1", user.uid, true) // Ya calificada
        
        val result = getAdoptablePetsUseCase().first()
        assertTrue(result.isEmpty())
    }

    private fun createPet(id: String, ownerEmail: String) = Pet(
        id = id, ownerEmail = ownerEmail, name = "Pet $id", species = PetSpecies.PERRO, ageRange = PetAgeRange.ADULTO, size = PetSize.MEDIANO, gender = PetGender.MACHO, energyLevel = EnergyLevel.MEDIO, sociabilityKids = SociabilityLevel.BUENA, sociabilityDogs = SociabilityLevel.BUENA, sociabilityCats = SociabilityLevel.BUENA, traits = emptyList(), photos = emptyList(), description = "", isVaccinated = true, isSterilized = true, isDewormed = true, specialConditions = "", municipality = ZacatecasMunicipality.ZACATECAS
    )
}
