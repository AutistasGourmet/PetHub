package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.fakes.FakeStreetAnimalRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetStreetAnimalReportDetailUseCaseTest {

    private lateinit var getStreetAnimalReportDetailUseCase: GetStreetAnimalReportDetailUseCase
    private lateinit var repository: FakeStreetAnimalRepository

    @Before
    fun setUp() {
        repository = FakeStreetAnimalRepository()
        getStreetAnimalReportDetailUseCase = GetStreetAnimalReportDetailUseCase(repository)
    }

    @Test
    fun `obtiene detalle de un reporte correctamente`() = runBlocking {
        repository.saveReport(StreetAnimalReport(id = "123", description = "Test"))
        
        val report = getStreetAnimalReportDetailUseCase("123")
        
        assertEquals("Test", report?.description)
    }

    @Test
    fun `cuando reporte no existe regresa null`() = runBlocking {
        val report = getStreetAnimalReportDetailUseCase("non-existent")
        assertNull(report)
    }
}
