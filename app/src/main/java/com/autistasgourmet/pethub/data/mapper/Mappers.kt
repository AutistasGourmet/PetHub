package com.autistasgourmet.pethub.data.mapper

import com.autistasgourmet.pethub.data.remote.dto.*
import com.autistasgourmet.pethub.domain.model.*
import com.autistasgourmet.pethub.data.remote.dto.StreetAnimalReportDto
import com.autistasgourmet.pethub.domain.model.StreetAnimalReport

// User ------------------------------------------------------------------

fun UserDto.toDomain(): User = User(
    uid = uid,
    email = email,
    name = name
)

fun User.toDto(): UserDto = UserDto(
    uid = uid,
    email = email,
    name = name
)


// Pet ------------------------------------------------------------------

fun PetDto.toDomain(): Pet = Pet(
    id = id,
    ownerEmail = ownerEmail,
    name = name,
    species = enumValueOf(species),
    ageRange = enumValueOf(ageRange),
    size = enumValueOf(size),
    gender = enumValueOf(gender),
    energyLevel = enumValueOf(energyLevel),
    sociabilityKids = enumValueOf(sociabilityKids),
    sociabilityDogs = enumValueOf(sociabilityDogs),
    sociabilityCats = enumValueOf(sociabilityCats),
    traits = traits.map { enumValueOf<PetTrait>(it) },
    photos = photos,
    description = description,
    isVaccinated = isVaccinated,
    isSterilized = isSterilized,
    isDewormed = isDewormed,
    specialConditions = specialConditions,
    municipality = enumValueOf(municipality)
)

fun Pet.toDto(): PetDto = PetDto(
    id = id,
    ownerEmail = ownerEmail,
    name = name,
    species = species.name,
    ageRange = ageRange.name,
    size = size.name,
    gender = gender.name,
    energyLevel = energyLevel.name,
    sociabilityKids = sociabilityKids.name,
    sociabilityDogs = sociabilityDogs.name,
    sociabilityCats = sociabilityCats.name,
    traits = traits.map { it.name },
    photos = photos,
    description = description,
    isVaccinated = isVaccinated,
    isSterilized = isSterilized,
    isDewormed = isDewormed,
    specialConditions = specialConditions,
    municipality = municipality.name
)


// AdopterProfile ------------------------------------------------------------------

fun AdopterProfileDto.toDomain(): AdopterProfile = AdopterProfile(
    userId = userId,
    name = name,
    lastName = lastName,
    age = age,
    occupation = occupation,
    municipality = enumValueOf(municipality),
    housingType = enumValueOf(housingType),
    hasPatio = hasPatio,
    spaceRoutineDetails = spaceRoutineDetails,
    petExperience = enumValueOf(petExperience),
    hasDogs = hasDogs,
    hasCats = hasCats,
    hasKids = hasKids,
    vetVisits = vetVisits,
    vaccination = vaccination,
    deworming = deworming,
    properHygiene = properHygiene,
    cleanWater = cleanWater,
    kibbleFeeding = kibbleFeeding
)

fun AdopterProfile.toDto(): AdopterProfileDto = AdopterProfileDto(
    userId = userId,
    name = name,
    lastName = lastName,
    age = age,
    occupation = occupation,
    municipality = municipality.name,
    housingType = housingType.name,
    hasPatio = hasPatio,
    spaceRoutineDetails = spaceRoutineDetails,
    petExperience = petExperience.name,
    hasDogs = hasDogs,
    hasCats = hasCats,
    hasKids = hasKids,
    vetVisits = vetVisits,
    vaccination = vaccination,
    deworming = deworming,
    properHygiene = properHygiene,
    cleanWater = cleanWater,
    kibbleFeeding = kibbleFeeding
)


// Match ------------------------------------------------------------------

fun MatchDto.toDomain(): Match = Match(
    id = id,
    petId = petId,
    petName = petName,
    ownerId = ownerId,
    ownerName = ownerName,
    adopterId = adopterId,
    adopterName = adopterName,
    lastMessage = lastMessage,
    lastSenderId = lastSenderId,
    timestamp = timestamp
)

fun Match.toDto(): MatchDto = MatchDto(
    id = id,
    petId = petId,
    petName = petName,
    ownerId = ownerId,
    ownerName = ownerName,
    adopterId = adopterId,
    adopterName = adopterName,
    lastMessage = lastMessage,
    lastSenderId = lastSenderId,
    timestamp = timestamp
)


// Message ------------------------------------------------------------------

fun MessageDto.toDomain(): Message = Message(
    id = id,
    senderId = senderId,
    text = text,
    timestamp = timestamp
)

fun Message.toDto(): MessageDto = MessageDto(
    id = id,
    senderId = senderId,
    text = text,
    timestamp = timestamp
)


// StreetAnimalReport ------------------------------------------------------------------

fun StreetAnimalReportDto.toDomain(): StreetAnimalReport =
    StreetAnimalReport(
        id = id,
        reporterEmail = reporterEmail,
        reporterName = reporterName,
        description = description,
        address = address,
        photos = photos,
        timestamp = timestamp
    )

fun StreetAnimalReport.toDto(): StreetAnimalReportDto =
    StreetAnimalReportDto(
        id = id,
        reporterEmail = reporterEmail,
        reporterName = reporterName,
        description = description,
        address = address,
        photos = photos,
        timestamp = timestamp
    )
