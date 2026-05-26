package com.autistasgourmet.pethub.fakes

import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.domain.repository.*
import kotlinx.coroutines.flow.*

class FakeAuthRepository : AuthRepository {
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: Flow<User?> = _currentUser.asStateFlow()

    var shouldReturnError = false
    var registeredUser: User? = null

    override suspend fun login(email: String, pass: String): Result<User> {
        return if (shouldReturnError) {
            Result.failure(Exception("Login failed"))
        } else {
            val user = User("123", email, "Test User")
            _currentUser.value = user
            Result.success(user)
        }
    }

    override suspend fun register(email: String, pass: String, name: String): Result<User> {
        return if (shouldReturnError) {
            Result.failure(Exception("Registration failed"))
        } else {
            val user = User("123", email, name)
            registeredUser = user
            Result.success(user)
        }
    }

    override suspend fun logout() {
        _currentUser.value = null
    }
}

class FakePetRepository : PetRepository {
    val pets = mutableListOf<Pet>()
    val interests = mutableMapOf<String, MutableList<String>>() // petId -> list of userIds

    override fun getPets(): Flow<List<Pet>> = flowOf(pets)

    override fun getPetsByOwner(ownerEmail: String): Flow<List<Pet>> {
        return flowOf(pets.filter { it.ownerEmail == ownerEmail })
    }

    override suspend fun getPetById(id: String): Pet? {
        return pets.find { it.id == id }
    }

    override suspend fun savePet(pet: Pet): Result<Unit> {
        pets.add(pet)
        return Result.success(Unit)
    }

    override suspend fun deletePet(id: String): Result<Unit> {
        pets.removeIf { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun savePetPhoto(userId: String, base64: String): Result<String> {
        return Result.success("photo_url")
    }

    override suspend fun getPetPhoto(photoId: String): Result<String> {
        return Result.success("base64_data")
    }

    override suspend fun registerInterest(petId: String, userId: String, isInterested: Boolean): Result<Unit> {
        if (isInterested) {
            interests.getOrPut(petId) { mutableListOf() }.add(userId)
        } else {
            interests[petId]?.remove(userId)
        }
        return Result.success(Unit)
    }

    override fun getUserInterests(userId: String): Flow<List<String>> {
        return flowOf(interests.filter { it.value.contains(userId) }.keys.toList())
    }

    override fun getInterestsForPet(petId: String): Flow<List<String>> {
        return flowOf(interests[petId] ?: emptyList())
    }
}

class FakeChatRepository : ChatRepository {
    private val messagesMap = mutableMapOf<String, MutableList<Message>>()

    override fun getMessages(matchId: String): Flow<List<Message>> {
        return flowOf(messagesMap[matchId] ?: emptyList())
    }

    override suspend fun sendMessage(matchId: String, message: Message): Result<Unit> {
        messagesMap.getOrPut(matchId) { mutableListOf() }.add(message)
        return Result.success(Unit)
    }
}

class FakeMatchRepository : MatchRepository {
    val matches = mutableListOf<Match>()
    val interestsToRemove = mutableListOf<Pair<String, String>>()

    override suspend fun createMatch(match: Match): Result<Unit> {
        matches.add(match)
        return Result.success(Unit)
    }

    override fun getMatches(userId: String): Flow<List<Match>> {
        return flowOf(matches.filter { it.ownerId == userId || it.adopterId == userId })
    }

    override suspend fun deleteInterest(petId: String, userId: String): Result<Unit> {
        interestsToRemove.add(petId to userId)
        return Result.success(Unit)
    }
}

class FakeStreetAnimalRepository : StreetAnimalRepository {
    val reports = mutableListOf<StreetAnimalReport>()

    override fun getReports(): Flow<List<StreetAnimalReport>> = flowOf(reports)

    override suspend fun getReportById(id: String): StreetAnimalReport? = reports.find { it.id == id }

    override suspend fun saveReport(report: StreetAnimalReport): Result<Unit> {
        reports.add(report)
        return Result.success(Unit)
    }

    override suspend fun saveReportPhoto(userId: String, base64: String): Result<String> {
        return Result.success("photo_url")
    }

    override suspend fun getReportPhotoBase64(photoId: String): Result<String> {
        return Result.success("base64")
    }
}

class FakeAdopterProfileRepository : AdopterProfileRepository {
    val profiles = mutableMapOf<String, AdopterProfile>()

    override suspend fun getProfile(userId: String): AdopterProfile? {
        return profiles[userId]
    }

    override suspend fun saveProfile(profile: AdopterProfile): Result<Unit> {
        profiles[profile.userId] = profile
        return Result.success(Unit)
    }

    override suspend fun deleteProfile(userId: String): Result<Unit> {
        profiles.remove(userId)
        return Result.success(Unit)
    }
}
