package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.fakes.FakeStreetAnimalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetStreetAnimalReportsUseCaseTest {

    private lateinit var getStreetAnimalReportsUseCase: GetStreetAnimalReportsUseCase
    private lateinit var repository: FakeStreetAnimalRepository

    @Before
    fun setUp() {
        repository = FakeStreetAnimalRepository()
        getStreetAnimalReportsUseCase = GetStreetAnimalReportsUseCase(repository)
    }

    @Test
    fun `obtiene lista de reportes correctamente`() = runBlocking {
        repository.saveReport(StreetAnimalReport(id = "1", description = "Reporte 1"))
        
        val reports = getStreetAnimalReportsUseCase().first()
        
        assertEquals(1, reports.size)
        assertEquals("Reporte 1", reports.first().description)
    }
}
