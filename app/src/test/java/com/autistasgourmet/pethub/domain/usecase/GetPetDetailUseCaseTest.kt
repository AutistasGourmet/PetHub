package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.FakePetRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetPetDetailUseCaseTest {

    private lateinit var getPetDetailUseCase: GetPetDetailUseCase
    private lateinit var petRepository: FakePetRepository

    @Before
    fun setUp() {
        petRepository = FakePetRepository()
        getPetDetailUseCase = GetPetDetailUseCase(petRepository)
    }

    @Test
    fun `cuando mascota existe la regresa correctamente`() = runBlocking {
        val pet = Pet(id = "123", ownerEmail = "test@test.com", name = "Fido", species = PetSpecies.PERRO, ageRange = PetAgeRange.JOVEN, size = PetSize.MEDIANO, gender = PetGender.MACHO, energyLevel = EnergyLevel.MEDIO, sociabilityKids = SociabilityLevel.BUENA, sociabilityDogs = SociabilityLevel.BUENA, sociabilityCats = SociabilityLevel.BUENA, traits = emptyList(), photos = emptyList(), description = "", isVaccinated = true, isSterilized = true, isDewormed = true, specialConditions = "", municipality = ZacatecasMunicipality.ZACATECAS)
        petRepository.savePet(pet)

        val result = getPetDetailUseCase("123")
        assertEquals("Fido", result?.name)
    }

    @Test
    fun `cuando mascota no existe regresa null`() = runBlocking {
        val result = getPetDetailUseCase("non-existent")
        assertNull(result)
    }
}
