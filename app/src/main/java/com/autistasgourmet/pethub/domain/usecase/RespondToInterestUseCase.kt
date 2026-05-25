package com.autistasgourmet.pethub.domain.usecase

import com.autistasgourmet.pethub.domain.model.Match
import com.autistasgourmet.pethub.domain.repository.AdopterProfileRepository
import com.autistasgourmet.pethub.domain.repository.AuthRepository
import com.autistasgourmet.pethub.domain.repository.MatchRepository
import com.autistasgourmet.pethub.domain.repository.PetRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class RespondToInterestUseCase @Inject constructor(
    private val matchRepository: MatchRepository,
    private val petRepository: PetRepository,
    private val adopterProfileRepository: AdopterProfileRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        petId: String,
        adopterId: String,
        accept: Boolean
    ): Result<Unit> {
        return try {
            if (accept) {
                val pet = petRepository.getPetById(petId) ?: return Result.failure(Exception("Mascota no encontrada"))
                val adopterProfile = adopterProfileRepository.getProfile(adopterId) ?: return Result.failure(Exception("Perfil de adoptante no encontrado"))
                val currentUser = authRepository.currentUser.firstOrNull()
                
                val match = Match(
                    petId = petId,
                    petName = pet.name,
                    ownerId = pet.ownerEmail,
                    ownerName = currentUser?.name ?: "Dueño",
                    adopterId = adopterId,
                    adopterName = "${adopterProfile.name} ${adopterProfile.lastName}"
                )
                
                matchRepository.createMatch(match).getOrThrow()
            }
            
            // En ambos casos (aceptar o rechazar), eliminamos el interés de la lista
            matchRepository.deleteInterest(petId, adopterId).getOrThrow()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
