package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RespondToInterestUseCaseTest {

    private lateinit var respondToInterestUseCase: RespondToInterestUseCase
    private lateinit var matchRepository: FakeMatchRepository
    private lateinit var petRepository: FakePetRepository
    private lateinit var adopterProfileRepository: FakeAdopterProfileRepository
    private lateinit var authRepository: FakeAuthRepository

    @Before
    fun setUp() {
        matchRepository = FakeMatchRepository()
        petRepository = FakePetRepository()
        adopterProfileRepository = FakeAdopterProfileRepository()
        authRepository = FakeAuthRepository()
        respondToInterestUseCase = RespondToInterestUseCase(
            matchRepository, petRepository, adopterProfileRepository, authRepository
        )
    }

    @Test
    fun `cuando se acepta interes se crea un match`() = runBlocking {
        val petId = "pet1"
        val adopterId = "adopter1"
        
        petRepository.savePet(Pet(id = petId, ownerEmail = "owner@test.com", name = "Toby", species = PetSpecies.PERRO, ageRange = PetAgeRange.ADULTO, size = PetSize.MEDIANO, gender = PetGender.MACHO, energyLevel = EnergyLevel.MEDIO, sociabilityKids = SociabilityLevel.BUENA, sociabilityDogs = SociabilityLevel.BUENA, sociabilityCats = SociabilityLevel.BUENA, traits = emptyList(), photos = emptyList(), description = "", isVaccinated = true, isSterilized = true, isDewormed = true, specialConditions = "", municipality = ZacatecasMunicipality.ZACATECAS))
        
        adopterProfileRepository.saveProfile(AdopterProfile(
            userId = adopterId, name = "Juan", lastName = "Perez", age = 30, occupation = "Dev", municipality = ZacatecasMunicipality.GUADALUPE, housingType = HousingType.CASA, hasPatio = true, spaceRoutineDetails = "", petExperience = AdopterExperience.ACTUALMENTE, hasDogs = true, hasCats = false, hasKids = false, vetVisits = true, vaccination = true, deworming = true, properHygiene = true, cleanWater = true, kibbleFeeding = true
        ))

        val result = respondToInterestUseCase(petId, adopterId, true)
        
        assertTrue(result.isSuccess)
        assertEquals(1, matchRepository.matches.size)
        assertEquals("pet1", matchRepository.matches.first().petId)
    }

    @Test
    fun `cuando se rechaza interes no se crea match`() = runBlocking {
        val result = respondToInterestUseCase("pet1", "adopter1", false)
        
        assertTrue(result.isSuccess)
        assertTrue(matchRepository.matches.isEmpty())
    }
}
