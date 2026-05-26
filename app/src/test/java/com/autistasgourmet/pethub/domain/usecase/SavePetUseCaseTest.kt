package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.FakePetRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SavePetUseCaseTest {

    private lateinit var savePetUseCase: SavePetUseCase
    private lateinit var petRepository: FakePetRepository

    @Before
    fun setUp() {
        petRepository = FakePetRepository()
        savePetUseCase = SavePetUseCase(petRepository)
    }

    private fun createValidPet() = Pet(
        ownerEmail = "owner@example.com",
        name = "Toby",
        species = PetSpecies.PERRO,
        ageRange = PetAgeRange.CACHORRO,
        size = PetSize.CHICO,
        gender = PetGender.MACHO,
        energyLevel = EnergyLevel.ALTO,
        sociabilityKids = SociabilityLevel.BUENA,
        sociabilityDogs = SociabilityLevel.BUENA,
        sociabilityCats = SociabilityLevel.BUENA,
        traits = listOf(PetTrait.JUGUETON),
        photos = listOf("photo1"),
        description = "Un perrito muy alegre",
        isVaccinated = true,
        isSterilized = false,
        isDewormed = true,
        specialConditions = "Ninguna",
        municipality = ZacatecasMunicipality.GUADALUPE
    )

    @Test
    fun `cuando nombre esta vacio regresa error EmptyName`() = runBlocking {
        val pet = createValidPet().copy(name = "")
        val result = savePetUseCase(pet)
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as SavePetError.InvalidFields
        assertTrue(error.errors.contains(SavePetError.EmptyName))
    }

    @Test
    fun `cuando pet es valido se guarda con exito`() = runBlocking {
        val pet = createValidPet()
        val result = savePetUseCase(pet)
        assertTrue(result.isSuccess)
        assertEquals("Toby", petRepository.pets.first().name)
    }
}
