package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.Match
import com.autistasgourmet.pethub.domain.repository.AuthRepository
import com.autistasgourmet.pethub.domain.repository.MatchRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

class GetConfirmedMatchesUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val matchRepository: MatchRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<Match>> {
        return authRepository.currentUser.flatMapLatest { user ->
            if (user == null) return@flatMapLatest flowOf(emptyList())
            
            // Combinamos las búsquedas por Email (dueño) y UID (adoptante) 
            // ya que el repositorio filtrará lo que coincida con este ID único.
            // Para ser totalmente seguros, pasamos AMBOS o manejamos la lógica en el Repositorio.
            // Según la implementación actual del Repo, busca si el string coincide con ownerId o adopterId.
            // Por lo tanto, necesitamos que el Repo reciba ambos.
            
            val emailFlow = matchRepository.getMatches(user.email)
            val uidFlow = matchRepository.getMatches(user.uid)
            
            combine(emailFlow, uidFlow) { emailMatches, uidMatches ->
                (emailMatches + uidMatches).distinctBy { it.id }
            }
        }
    }
}
