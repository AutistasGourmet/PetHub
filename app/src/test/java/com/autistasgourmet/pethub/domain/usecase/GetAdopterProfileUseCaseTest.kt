package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.fakes.FakeAdopterProfileRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetAdopterProfileUseCaseTest {

    private lateinit var getAdopterProfileUseCase: GetAdopterProfileUseCase
    private lateinit var repository: FakeAdopterProfileRepository

    @Before
    fun setUp() {
        repository = FakeAdopterProfileRepository()
        getAdopterProfileUseCase = GetAdopterProfileUseCase(repository)
    }

    @Test
    fun `cuando perfil existe lo regresa correctamente`() = runBlocking {
        val userId = "user123"
        val profile = AdopterProfile(
            userId = userId, name = "Juan", lastName = "Perez", age = 25, occupation = "Estudiante", municipality = ZacatecasMunicipality.ZACATECAS, housingType = HousingType.CASA, hasPatio = true, spaceRoutineDetails = "Mucho espacio", petExperience = AdopterExperience.PRIMERA_VEZ, hasDogs = false, hasCats = false, hasKids = false, vetVisits = true, vaccination = true, deworming = true, properHygiene = true, cleanWater = true, kibbleFeeding = true
        )
        repository.saveProfile(profile)

        val result = getAdopterProfileUseCase(userId)
        assertEquals("Juan", result?.name)
    }

    @Test
    fun `cuando perfil no existe regresa null`() = runBlocking {
        val result = getAdopterProfileUseCase("non-existent")
        assertNull(result)
    }
}
