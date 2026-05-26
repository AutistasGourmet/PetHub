package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CompleteAdopterProfileUseCaseTest {

    private lateinit var completeAdopterProfileUseCase: CompleteAdopterProfileUseCase
    private lateinit var repository: FakeAdopterProfileRepository

    @Before
    fun setUp() {
        repository = FakeAdopterProfileRepository()
        completeAdopterProfileUseCase = CompleteAdopterProfileUseCase(repository)
    }

    private fun createValidProfile() = AdopterProfile(
        userId = "user123", name = "Juan", lastName = "Perez", age = 25, occupation = "Estudiante", municipality = ZacatecasMunicipality.GUADALUPE, housingType = HousingType.CASA, hasPatio = true, spaceRoutineDetails = "Mucho espacio", petExperience = AdopterExperience.PRIMERA_VEZ, hasDogs = false, hasCats = false, hasKids = false, vetVisits = true, vaccination = true, deworming = true, properHygiene = true, cleanWater = true, kibbleFeeding = true
    )

    @Test
    fun `cuando nombre esta vacio regresa error EmptyName`() = runBlocking {
        val profile = createValidProfile().copy(name = "")
        val result = completeAdopterProfileUseCase(profile)
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as AdopterProfileError.InvalidFields
        assertTrue(error.errors.contains(AdopterProfileError.EmptyName))
    }

    @Test
    fun `cuando edad es invalida regresa error InvalidAge`() = runBlocking {
        val profile = createValidProfile().copy(age = 0)
        val result = completeAdopterProfileUseCase(profile)
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as AdopterProfileError.InvalidFields
        assertTrue(error.errors.contains(AdopterProfileError.InvalidAge))
    }

    @Test
    fun `cuando perfil es valido se guarda con exito`() = runBlocking {
        val profile = createValidProfile()
        val result = completeAdopterProfileUseCase(profile)
        assertTrue(result.isSuccess)
        assertEquals("Juan", repository.profiles["user123"]?.name)
    }
}
