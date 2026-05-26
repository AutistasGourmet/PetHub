package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.Match
import com.autistasgourmet.pethub.fakes.FakeAuthRepository
import com.autistasgourmet.pethub.fakes.FakeMatchRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetConfirmedMatchesUseCaseTest {

    private lateinit var getConfirmedMatchesUseCase: GetConfirmedMatchesUseCase
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var matchRepository: FakeMatchRepository

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository()
        matchRepository = FakeMatchRepository()
        getConfirmedMatchesUseCase = GetConfirmedMatchesUseCase(authRepository, matchRepository)
    }

    @Test
    fun `obtiene matches confirmados del usuario correctamente`() = runBlocking {
        authRepository.login("user@test.com", "pass")
        
        matchRepository.createMatch(Match(id = "match1", petId = "pet1", petName = "Toby", ownerId = "user@test.com", adopterId = "adopter1", adopterName = "Juan"))
        
        val matches = getConfirmedMatchesUseCase().first()
        
        assertEquals(1, matches.size)
        assertEquals("match1", matches.first().id)
    }
}
