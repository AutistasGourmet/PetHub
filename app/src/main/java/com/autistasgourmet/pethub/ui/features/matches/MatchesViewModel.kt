package com.autistasgourmet.pethub.ui.features.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autistasgourmet.pethub.domain.model.Pet
import com.autistasgourmet.pethub.domain.repository.AdopterProfileRepository
import com.autistasgourmet.pethub.domain.repository.AuthRepository
import com.autistasgourmet.pethub.domain.repository.PetRepository
import com.autistasgourmet.pethub.domain.usecase.GetConfirmedMatchesUseCase
import com.autistasgourmet.pethub.domain.usecase.GetMatchesUseCase
import com.autistasgourmet.pethub.domain.usecase.RespondToInterestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MatchItemUiState(
    val userId: String,
    val petId: String = "",
    val matchId: String = "",
    val fullName: String,
    val interestedInPetName: String,
    val location: String,
    val description: String,
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val petPhotoId: String = "",
    val timestamp: Long = 0,
    val compatibilityScore: Int = 0
)

data class MatchesUiState(
    val isLoading: Boolean = false,
    val selectedTab: Int = 0,
    val requests: List<MatchItemUiState> = emptyList(),
    val confirmedMatches: List<MatchItemUiState> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val getMatchesUseCase: GetMatchesUseCase,
    private val getConfirmedMatchesUseCase: GetConfirmedMatchesUseCase,
    private val respondToInterestUseCase: RespondToInterestUseCase,
    private val authRepository: AuthRepository,
    val petRepository: PetRepository,
    private val adopterProfileRepository: AdopterProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    private var currentUserEmail: String? = null

    init {
        observeUser()
        loadData()
    }

    private fun observeUser() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                currentUserEmail = user?.email
            }
        }
    }

    fun isMessageMine(senderId: String): Boolean {
        return senderId == currentUserEmail
    }

    fun onTabSelected(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // solicitudes
            launch {
                getMatchesUseCase()
                    .catch { e -> _uiState.update { it.copy(error = e.message) } }
                    .flatMapLatest { requests ->
                        if (requests.isEmpty()) return@flatMapLatest flowOf(emptyList<MatchItemUiState>())
                        
                        val flows = requests.map { r ->
                            flow {
                                val pet = petRepository.getPetById(r.petId)
                                emit(r.copy(petPhotoId = pet?.photos?.firstOrNull() ?: ""))
                            }
                        }
                        combine(flows) { it.toList() }
                    }
                    .collect { requests ->
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                requests = requests.sortedByDescending { r -> r.compatibilityScore }
                            ) 
                        }
                    }
            }
            
            //matches
            launch {
                val currentUser = authRepository.currentUser.firstOrNull()
                
                getConfirmedMatchesUseCase()
                    .catch { e -> _uiState.update { it.copy(error = e.message) } }
                    .flatMapLatest { matches ->
                        if (matches.isEmpty()) return@flatMapLatest flowOf(emptyList<MatchItemUiState>())
                        
                        val flows = matches.map { m ->
                            flow {
                                val pet = petRepository.getPetById(m.petId)
                                val isOwner = m.ownerId == currentUser?.email
                                val otherUserId = if (isOwner) m.adopterId else m.ownerId

                                emit(MatchItemUiState(
                                    userId = otherUserId,
                                    petId = m.petId,
                                    matchId = m.id,
                                    // Siempre mostramos el nombre del adoptante (el interesado),
                                    // tanto al dueño como al propio adoptante
                                    fullName = m.adopterName,
                                    interestedInPetName = m.petName,
                                    location = "", 
                                    description = "",
                                    lastMessage = m.lastMessage,
                                    lastSenderId = m.lastSenderId,
                                    petPhotoId = pet?.photos?.firstOrNull() ?: "",
                                    timestamp = m.timestamp
                                ))
                            }
                        }
                        combine(flows) { it.toList() }
                    }
                    .collect { matchItems ->
                        _uiState.update { 
                            it.copy(confirmedMatches = matchItems) 
                        }
                    }
            }
        }
    }

    fun onAcceptInterest(petId: String, userId: String) {
        viewModelScope.launch {
            respondToInterestUseCase(petId, userId, true)
        }
    }

    fun onRejectInterest(petId: String, userId: String) {
        viewModelScope.launch {
            respondToInterestUseCase(petId, userId, false)
        }
    }
}
