package com.autistasgourmet.pethub.domain.repository

import com.autistasgourmet.pethub.domain.model.Match
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    suspend fun createMatch(match: Match): Result<Unit>
    fun getMatches(userId: String): Flow<List<Match>>
    suspend fun deleteInterest(petId: String, userId: String): Result<Unit>
}
