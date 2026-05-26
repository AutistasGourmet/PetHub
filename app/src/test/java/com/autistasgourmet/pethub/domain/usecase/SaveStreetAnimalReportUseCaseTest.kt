package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.StreetAnimalReport
import com.autistasgourmet.pethub.fakes.FakeStreetAnimalRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SaveStreetAnimalReportUseCaseTest {

    private lateinit var saveStreetAnimalReportUseCase: SaveStreetAnimalReportUseCase
    private lateinit var repository: FakeStreetAnimalRepository

    @Before
    fun setUp() {
        repository = FakeStreetAnimalRepository()
        saveStreetAnimalReportUseCase = SaveStreetAnimalReportUseCase(repository)
    }

    @Test
    fun `cuando descripcion esta vacia falla`() = runBlocking {
        val report = StreetAnimalReport(description = "", address = "Calle 1", photos = listOf("photo1"))
        val result = saveStreetAnimalReportUseCase(report)
        assertTrue(result.isFailure)
        val error = result.exceptionOrNull() as SaveReportError.InvalidFields
        assertTrue(error.errors.contains(SaveReportError.EmptyDescription))
    }

    @Test
    fun `cuando reporte es valido se guarda con exito`() = runBlocking {
        val report = StreetAnimalReport(description = "Perro herido", address = "Calle 1", photos = listOf("photo1"))
        val result = saveStreetAnimalReportUseCase(report)
        assertTrue(result.isSuccess)
        assertTrue(repository.reports.size == 1)
    }
}
