package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetMatchesUseCaseTest {

    private lateinit var getMatchesUseCase: GetMatchesUseCase
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var petRepository: FakePetRepository
    private lateinit var adopterProfileRepository: FakeAdopterProfileRepository

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository()
        petRepository = FakePetRepository()
        adopterProfileRepository = FakeAdopterProfileRepository()
        getMatchesUseCase = GetMatchesUseCase(authRepository, petRepository, adopterProfileRepository)
    }

    @Test
    fun `cuando no hay usuario logueado regresa lista vacia`() = runBlocking {
        val matches = getMatchesUseCase().first()
        assertTrue(matches.isEmpty())
    }

    @Test
    fun `cuando hay matches los regresa correctamente`() = runBlocking {
        // 1. Loguear dueño
        val ownerEmail = "owner@test.com"
        authRepository.login(ownerEmail, "pass")

        // 2. Crear mascota
        val pet = Pet(id = "pet1", ownerEmail = ownerEmail, name = "Toby", species = PetSpecies.PERRO, ageRange = PetAgeRange.ADULTO, size = PetSize.MEDIANO, gender = PetGender.MACHO, energyLevel = EnergyLevel.MEDIO, sociabilityKids = SociabilityLevel.BUENA, sociabilityDogs = SociabilityLevel.BUENA, sociabilityCats = SociabilityLevel.BUENA, traits = emptyList(), photos = emptyList(), description = "", isVaccinated = true, isSterilized = true, isDewormed = true, specialConditions = "", municipality = ZacatecasMunicipality.ZACATECAS)
        petRepository.savePet(pet)

        // 3. Registrar interés de un adoptante
        val adopterId = "adopter123"
        petRepository.registerInterest("pet1", adopterId, true)

        // 4. Crear perfil del adoptante
        val profile = AdopterProfile(
            userId = adopterId, name = "Juan", lastName = "Perez", age = 30, occupation = "Dev", municipality = ZacatecasMunicipality.GUADALUPE, housingType = HousingType.CASA, hasPatio = true, spaceRoutineDetails = "", petExperience = AdopterExperience.ACTUALMENTE, hasDogs = true, hasCats = false, hasKids = false, vetVisits = true, vaccination = true, deworming = true, properHygiene = true, cleanWater = true, kibbleFeeding = true
        )
        adopterProfileRepository.saveProfile(profile)

        // 5. Verificar matches
        val matches = getMatchesUseCase().first()
        assertEquals(1, matches.size)
        assertEquals("Juan Perez", matches.first().fullName)
        assertEquals("Toby", matches.first().interestedInPetName)
    }
}
